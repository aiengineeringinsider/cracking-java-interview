// java examples/ch21/Q34Exit.java
import java.nio.file.*;
void main() throws Exception {
    String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
    Path file = Files.createTempFile("Exit", ".java");
    Files.writeString(file, "void main() { System.exit(-1); }");
    IO.println(new ProcessBuilder(java, file.toString()).start().waitFor());
}
