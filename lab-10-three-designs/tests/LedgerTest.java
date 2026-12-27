package lab10;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import lab10.Ledger.Payment;
import org.junit.jupiter.api.Test;

class LedgerTest {
    private final Ledger ledger = new Ledger();

    @Test void noCentIsLost() {
        ledger.add("Ana", 1_000, Split.equally(List.of("Ana", "Ben", "Cy")));
        assertEquals(Map.of("Ana", 666L, "Ben", -333L, "Cy", -333L), ledger.balances());
        assertEquals(Map.of("a", 4L, "b", 3L, "c", 3L), Split.equally(List.of("a", "b", "c")).shares(10));
    }

    @Test void acceptsExactShares() {
        ledger.add("Ana", 900, Split.exactly(Map.of("Ben", 500L, "Cy", 400L)));
        assertEquals(List.of(new Payment("Ben", "Ana", 500), new Payment("Cy", "Ana", 400)), ledger.settle());
    }

    @Test void refusesSharesWithAWrongSum() {
        assertThrows(IllegalArgumentException.class,
            () -> ledger.add("Ana", 900, Split.exactly(Map.of("Ben", 500L))));
        assertEquals(Map.of(), ledger.balances(), "a refused expense changes nothing");
    }

    @Test void aDebtInACircleDisappears() {
        ledger.add("Ana", 100, Split.exactly(Map.of("Ben", 100L)));
        ledger.add("Ben", 100, Split.exactly(Map.of("Cy", 100L)));
        ledger.add("Cy", 100, Split.exactly(Map.of("Ana", 100L)));
        assertEquals(List.of(), ledger.settle());
    }

    @Test void thePaymentsBringEachBalanceToZero() {
        var people = List.of("a", "b", "c", "d", "e", "f");
        var random = new Random(5);
        for (int i = 0; i < 1_000; i++) {
            var group = new ArrayList<>(people);
            Collections.shuffle(group, random);
            ledger.add(people.get(random.nextInt(6)), 1 + random.nextInt(10_000),
                Split.equally(group.subList(0, 1 + random.nextInt(6))));
        }
        var rest = new TreeMap<>(ledger.balances());
        assertEquals(0, rest.values().stream().mapToLong(Long::longValue).sum());
        var payments = ledger.settle();
        for (var p : payments) {
            assertTrue(p.cents() > 0);
            rest.merge(p.from(), p.cents(), Long::sum);
            rest.merge(p.to(), -p.cents(), Long::sum);
        }
        assertEquals(Set.of(0L), new HashSet<>(rest.values()));
        assertTrue(payments.size() < people.size(), payments.size() + " payments for 6 persons");
    }
}
