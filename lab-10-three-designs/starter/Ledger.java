package lab10;

import java.util.*;

/** Shared expenses of a group. The sum of all balances is always 0. */
public final class Ledger {
    public record Payment(String from, String to, long cents) {}

    /** One person paid for a group. Refuses shares with a wrong sum. */
    public void add(String payer, long cents, Split split) {
        throw new UnsupportedOperationException("TODO: add");
    }

    /** For each person: above 0 if this person gets money back. */
    public Map<String, Long> balances() { throw new UnsupportedOperationException("TODO: balances"); }

    /** Payments that bring each balance to 0. */
    public List<Payment> settle() { throw new UnsupportedOperationException("TODO: settle"); }
}
