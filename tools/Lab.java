// Tests a lab.   java tools/Lab.java 3            your code in starter/
//                java tools/Lab.java 3 solution   the solution
//                java tools/Lab.java all          all solutions and all examples
import java.nio.file.*;

void main(String[] args) throws Exception {
    if (args.length == 0) {
        IO.println("Use: java tools/Lab.java <number> [solution]   or   java tools/Lab.java all");
        System.exit(2);
    }
    boolean all = args[0].equals("all");
    String code = all || args.length > 1 && args[1].equals("solution") ? "solution" : "starter";
    List<String> labs;
    try (var folders = Files.list(Path.of("."))) {
        String prefix = all ? "lab-" : "lab-%02d-".formatted(Integer.parseInt(args[0]));
        labs = folders.map(p -> p.getFileName().toString()).filter(n -> n.startsWith(prefix)).sorted().toList();
    }
    if (labs.isEmpty()) { IO.println("No lab has the number " + args[0]); System.exit(2); }

    int failed = 0;
    for (var lab : labs) {
        IO.println("== " + lab + " (" + code + ")");
        boolean spring = Files.exists(Path.of(lab, "pom.xml"));                // The Spring labs
        failed += (spring ? run(mvn(), "-q", "test", "-f", lab + "/pom.xml", "-Dcode=" + code)
            : run(mvn(), "-q", "test", "-Dlab=" + lab, "-Dcode=" + code)) == 0 ? 0 : 1;
    }
    if (all) failed += run(java(), "tools/Examples.java") == 0 ? 0 : 1;
    IO.println(failed == 0 ? "All tests pass." : "Some tests fail. Read the first message.");
    System.exit(failed == 0 ? 0 : 1);
}

String mvn() { return System.getProperty("os.name").startsWith("Windows") ? "mvn.cmd" : "mvn"; }

String java() { return Path.of(System.getProperty("java.home"), "bin", "java").toString(); }

int run(String... command) throws InterruptedException {
    var builder = new ProcessBuilder(command).inheritIO();
    builder.environment().put("JAVA_HOME", System.getProperty("java.home"));   // Maven uses this JDK too
    builder.environment().merge("MAVEN_OPTS", "--sun-misc-unsafe-memory-access=allow", (a, b) -> a + " " + b);
    try {
        return builder.start().waitFor();
    } catch (IOException e) {
        IO.println("Cannot start " + command[0] + ". Install Maven 3.9 or later. " + e.getMessage());
        return 1;
    }
}
