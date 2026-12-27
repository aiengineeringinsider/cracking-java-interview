package lab06;

/** Accounts with money in cents. */
public final class Bank {
    private static final class Account { long cents; }

    private final Account[] accounts;

    public Bank(int count, long centsInEach) {
        accounts = new Account[count];
        for (int i = 0; i < count; i++) {
            accounts[i] = new Account();
            accounts[i].cents = centsInEach;
        }
    }

    /** False if there is not sufficient money. Locks the lower account number first. */
    public boolean transfer(int from, int to, long cents) {
        if (cents <= 0) throw new IllegalArgumentException("cents must be more than 0");
        synchronized (accounts[Math.min(from, to)]) {
            Pause.here();                             // Keep this line in your solution
            synchronized (accounts[Math.max(from, to)]) {
                if (accounts[from].cents < cents) return false;
                accounts[from].cents -= cents;
                accounts[to].cents += cents;
                return true;
            }
        }
    }

    /** The money in all accounts, at one point in time. */
    public long total() { return totalFrom(0); }

    /** Holds each lock until all others are read. Same order as in transfer. */
    private long totalFrom(int index) {
        if (index == accounts.length) return 0;
        synchronized (accounts[index]) {
            return accounts[index].cents + totalFrom(index + 1);
        }
    }
}
