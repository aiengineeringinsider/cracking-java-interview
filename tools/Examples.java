// Runs each file in examples/ and compares its output with the "// =>" marks.
// A file with no marks only has to run.   java tools/Examples.java [part of a path]
// The examples of chapters 11 and later use the libraries of a lab. Their first line names it.
import java.nio.file.*;

void main(String[] args) throws Exception {
    String wanted = args.length > 0 ? args[0] : "";
    List<Path> files;
    try (var walk = Files.walk(Path.of("examples"))) {
        files = walk.filter(p -> p.toString().endsWith(".java") && p.toString().contains(wanted)).sorted().toList();
    }
    int failed = 0;
    for (var file : files) {
        var expected = Files.readAllLines(file).stream()
            .filter(line -> line.contains("// => ")).map(line -> line.split("// => ", 2)[1].strip()).toList();
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        var command = new ArrayList<>(List.of(java));
        String text = Files.readString(file);                          // The first line has the options
        if (text.contains("--enable-preview"))
            command.addAll(List.of("--enable-preview", "--source", "" + Runtime.version().feature()));
        var lab = Pattern.compile("@target/(lab-\\d+)").matcher(text);
        if (lab.find()) command.add("@" + options(lab.group(1)));
        command.add(file.toString());
        var process = new ProcessBuilder(command).redirectError(ProcessBuilder.Redirect.INHERIT).start();
        var actual = new String(process.getInputStream().readAllBytes()).lines().map(String::strip).toList();
        boolean good = process.waitFor() == 0 && (expected.isEmpty() || expected.equals(actual));
        if (!good) {
            failed++;
            IO.println("FAIL " + file + "\n  expected " + expected + "\n  actual   " + actual);
        }
    }
    IO.println((files.size() - failed) + " of " + files.size() + " examples are correct.");
    if (failed > 0) System.exit(1);
}

final Map<String, Path> options = new HashMap<>();

/** Writes the class path of a Spring lab into target/lab-NN. Then "java @target/lab-NN File.java" works. */
Path options(String name) throws Exception {
    if (options.containsKey(name)) return options.get(name);
    Path file = Path.of("target", name), jars = Path.of("target", name + "-jars").toAbsolutePath(), pom;
    Files.createDirectories(file.getParent());
    try (var folders = Files.list(Path.of("."))) {
        pom = folders.filter(p -> p.getFileName().toString().startsWith(name)).findFirst().orElseThrow().resolve("pom.xml");
    }
    boolean classes = Integer.parseInt(name.substring(4)) > 21;        // These examples use the lab's own classes
    String mvn = System.getProperty("os.name").startsWith("Windows") ? "mvn.cmd" : "mvn";
    var maven = new ProcessBuilder(mvn, "-q", "-f", pom.toString(), "compile", "dependency:build-classpath",
        "-Dmdep.includeScope=test", "-Dmdep.outputFile=" + jars).inheritIO();
    maven.environment().put("JAVA_HOME", System.getProperty("java.home"));
    maven.environment().merge("MAVEN_OPTS", "--sun-misc-unsafe-memory-access=allow", (a, b) -> a + " " + b);
    if (maven.start().waitFor() != 0) throw new IllegalStateException("Maven cannot load the libraries");
    String path = Path.of("examples", "config") + File.pathSeparator + Files.readString(jars).strip()
        + (classes ? File.pathSeparator + Path.of("target", pom.getParent().getFileName().toString(), "solution", "classes") : "");
    var lines = new ArrayList<>(List.of("--enable-native-access=ALL-UNNAMED", "-Xshare:off",
        "--sun-misc-unsafe-memory-access=allow", "-Dspring.main.banner-mode=off"));
    for (var jar : path.split(File.pathSeparator))                     // Mockito wants to be an agent
        if (jar.contains("mockito-core")) lines.add("\"-javaagent:" + jar.replace("\\", "\\\\") + "\"");
    lines.addAll(List.of("-cp", "\"" + path.replace("\\", "\\\\") + "\""));
    Files.write(file, lines);
    options.put(name, file);
    return file;
}
