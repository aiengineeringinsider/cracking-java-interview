package lab23;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;

/** Makes a short text from the XML files of Maven. The model needs the failures, not 2,000 lines of log. */
public class TestReport {
    static final int MAX = 10;                                 // One mistake can break 40 tests

    public static String of(Path reports) throws Exception {
        var factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        int tests = 0;
        var problems = new ArrayList<String>();
        try (var files = Files.newDirectoryStream(reports, "TEST-*.xml")) {
            for (Path file : files) {
                var document = factory.newDocumentBuilder().parse(file.toFile());
                var cases = document.getElementsByTagName("testcase");
                for (int i = 0; i < cases.getLength(); i++) {
                    tests++;
                    problem((Element) cases.item(i)).ifPresent(problems::add);
                }
            }
        }
        if (tests == 0) throw new IOException("No test ran. Look at the output of the compiler");
        Collections.sort(problems);
        return tests + " tests, " + problems.size() + " failed\n"
            + String.join("", problems.subList(0, Math.min(MAX, problems.size())))
            + (problems.size() > MAX ? "... and " + (problems.size() - MAX) + " more\n" : "");
    }

    private static Optional<String> problem(Element test) {
        for (var kind : List.of("failure", "error")) {
            var found = test.getElementsByTagName(kind);
            if (found.getLength() == 0) continue;
            String type = test.getAttribute("classname"), simple = type.substring(type.lastIndexOf('.') + 1);
            String trace = found.item(0).getTextContent();
            String message = ((Element) found.item(0)).getAttribute("message").strip();
            String line = trace.lines().filter(l -> l.contains("(" + simple + ".java:")).findFirst()
                .map(l -> l.substring(l.indexOf('('))).orElse("");
            return Optional.of("- " + simple + "." + test.getAttribute("name") + " " + line + "\n  "
                + message.lines().map(String::strip).filter(l -> !l.isEmpty()).limit(4)
                    .reduce((a, b) -> a + " " + b).orElse(trace.lines().findFirst().orElse("")) + "\n");
        }
        return Optional.empty();
    }

    /** With this exit code, a Stop hook sends the agent back to work. */
    public static void main(String[] args) throws Exception {
        String report = of(Path.of(args[0]));
        System.err.print(report);
        System.exit(report.contains(", 0 failed") ? 0 : 2);
    }
}
