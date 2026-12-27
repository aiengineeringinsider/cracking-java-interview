package lab10;

import java.util.*;

/** Shared expenses of a group. The sum of all balances is always 0. */
public final class Ledger {
    public record Payment(String from, String to, long cents) {}

    private record Open(String person, long cents) {}

    private final Map<String, Long> balances = new TreeMap<>();       // Above 0: gets money back

    public void add(String payer, long cents, Split split) {
        var shares = split.shares(cents);
        long sum = shares.values().stream().mapToLong(Long::longValue).sum();
        if (cents <= 0 || sum != cents)
            throw new IllegalArgumentException("the shares have a sum of " + sum + ", not " + cents);
        balances.merge(payer, cents, Long::sum);
        shares.forEach((person, share) -> balances.merge(person, -share, Long::sum));
    }

    public Map<String, Long> balances() { return Collections.unmodifiableMap(new TreeMap<>(balances)); }

    /** Payments that bring each balance to 0. The largest debt pays the largest credit. */
    public List<Payment> settle() {
        var largest = Comparator.comparingLong(Open::cents).reversed()
            .thenComparing(Open::person);
        var credits = new PriorityQueue<>(largest);
        var debts = new PriorityQueue<>(largest);
        balances.forEach((person, cents) -> {
            if (cents > 0) credits.add(new Open(person, cents));
            if (cents < 0) debts.add(new Open(person, -cents));
        });
        var payments = new ArrayList<Payment>();
        while (!debts.isEmpty()) {
            Open debt = debts.remove(), credit = credits.remove();
            long cents = Math.min(debt.cents(), credit.cents());
            payments.add(new Payment(debt.person(), credit.person(), cents));
            if (debt.cents() > cents)                 // One of the two is not at 0 yet
                debts.add(new Open(debt.person(), debt.cents() - cents));
            if (credit.cents() > cents)
                credits.add(new Open(credit.person(), credit.cents() - cents));
        }
        return payments;
    }
}
