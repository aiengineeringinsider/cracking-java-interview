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

    /** False if there is not sufficient money. TODO: two directions must not stop each other. */
    public boolean transfer(int from, int to, long cents) {
        if (cents <= 0) throw new IllegalArgumentException("cents must be more than 0");
        synchronized (accounts[from]) {
            Pause.here();                             // Keep this line in your solution
            synchronized (accounts[to]) {
                if (accounts[from].cents < cents) return false;
                accounts[from].cents -= cents;
                accounts[to].cents += cents;
                return true;
            }
        }
    }

    /** The money in all accounts. TODO: this must be correct while transfers run. */
    public long total() {
        long sum = 0;
        for (var account : accounts) {
            synchronized (account) { sum += account.cents; }
        }
        return sum;
    }
}
