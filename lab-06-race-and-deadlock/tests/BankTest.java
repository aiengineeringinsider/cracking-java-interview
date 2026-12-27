package lab06;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.management.ManagementFactory;
import java.util.Random;
import org.junit.jupiter.api.*;

@Timeout(30)
class BankTest {
    @Test void movesMoney() {
        var bank = new Bank(2, 100);
        assertTrue(bank.transfer(0, 1, 60));
        assertFalse(bank.transfer(0, 1, 60), "account 0 has only 40");
        assertTrue(bank.transfer(1, 1, 160), "a transfer to the same account changes nothing");
        assertEquals(200, bank.total());
        assertThrows(IllegalArgumentException.class, () -> bank.transfer(0, 1, -5));
    }

    @Test void twoDirectionsDoNotStopEachOther() throws InterruptedException {
        var bank = new Bank(2, 1_000);
        var there = daemon(() -> { for (int i = 0; i < 300; i++) bank.transfer(0, 1, 1); });
        var back = daemon(() -> { for (int i = 0; i < 300; i++) bank.transfer(1, 0, 1); });
        while (there.isAlive() || back.isAlive()) {
            assertNull(ManagementFactory.getThreadMXBean().findDeadlockedThreads(), "the JVM reports a deadlock");
            Thread.sleep(20);
        }
        assertEquals(2_000, bank.total());
    }

    @Test void anAuditAlwaysSeesAllTheMoney() {
        var bank = new Bank(10, 1_000);
        var mover = daemon(() -> {
            var random = new Random(7);
            for (int i = 0; i < 1_000; i++) bank.transfer(random.nextInt(10), random.nextInt(10), 500);
        });
        while (mover.isAlive()) assertEquals(10_000, bank.total(), "the total during the transfers");
    }

    private static Thread daemon(Runnable work) { return Thread.ofPlatform().daemon().start(work); }
}
