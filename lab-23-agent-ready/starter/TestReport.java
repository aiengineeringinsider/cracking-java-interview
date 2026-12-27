package lab23;

import java.nio.file.*;

/** Makes a short text from the XML files of Maven. The model needs the failures, not 2,000 lines of log. */
public class TestReport {

    public static String of(Path reports) throws Exception {
        // TODO: read each TEST-*.xml. Return the number of tests, the number of failures, and for each failure
        // the class, the method, the line in the test, and the message. Show at most 10 failures.
        throw new UnsupportedOperationException("TODO: of");
    }

    /** With this exit code, a Stop hook sends the agent back to work. */
    public static void main(String[] args) throws Exception {
        String report = of(Path.of(args[0]));
        System.err.print(report);
        System.exit(report.contains(", 0 failed") ? 0 : 2);
    }
}
