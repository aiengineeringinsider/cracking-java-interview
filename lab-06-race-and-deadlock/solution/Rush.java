package lab06;

/** Two threads move money in two directions. Without a repair, this program never ends. */
public final class Rush {
    static void main() throws InterruptedException {
        var bank = new Bank(2, 1_000_000);
        var morning = start("morning", bank, 0, 1);
        var evening = start("evening", bank, 1, 0);
        morning.join();
        evening.join();
        IO.println("finished, total " + bank.total());
    }

    private static Thread start(String name, Bank bank, int from, int to) {
        return Thread.ofPlatform().name(name).start(() -> {
            for (int i = 0; i < 1_000; i++) bank.transfer(from, to, 1);
        });
    }
}
