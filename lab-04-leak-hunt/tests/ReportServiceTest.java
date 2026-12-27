package lab04;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/** Each test starts a new JVM with a heap of 64 MB. A leak ends with OutOfMemoryError. */
class ReportServiceTest {
    private static String traffic(int requests, int customers) throws Exception {
        var process = new ProcessBuilder(
            Path.of(System.getProperty("java.home"), "bin", "java").toString(), "-Xmx64m",
            "-cp", System.getProperty("java.class.path"), "lab04.Traffic", "" + requests, "" + customers)
            .redirectErrorStream(true).start();
        var output = new String(process.getInputStream().readAllBytes());
        assertEquals(0, process.waitFor(), output);
        return output;
    }

    @Test void returnsAReport() {
        assertEquals(4_096, new ReportService().report("ana", 1));
    }

    @Test void survivesManyRequestsFromFewCustomers() throws Exception {
        assertTrue(traffic(40_000, 50).contains("finished 40000 requests"));
    }

    @Test void survivesManyDifferentCustomers() throws Exception {
        assertTrue(traffic(40_000, 40_000).contains("finished 40000 requests"));
    }
}
