package lab19;

/** The arithmetic of the first ten minutes. Two digits are sufficient. */
public final class Estimates {
    private Estimates() {}

    private static final long SECONDS_PER_DAY = 86_400;

    /** Requests per second for this number per day, on average. */
    public static double perSecond(long perDay) { return (double) perDay / SECONDS_PER_DAY; }

    /** Bytes for all copies of all items. */
    public static long storage(long itemsPerDay, int days, long bytesPerItem, int copies) {
        return Math.multiplyExact(Math.multiplyExact(itemsPerDay * days, bytesPerItem), copies);
    }

    /** Requests that are inside the system at the same time (the law of Little). */
    public static double inside(double perSecond, double milliseconds) {
        return perSecond * milliseconds / 1_000;
    }

    /** Servers if each one works at 60 percent, and one of them may be off. */
    public static int servers(double perSecond, double perServer) {
        return (int) Math.ceil(perSecond / (perServer * 0.6)) + 1;
    }

    /** Shortest code of 62 letters and digits that has at least 100 codes for each item. */
    public static int codeLength(long items) {
        int length = 0;
        for (double codes = 1; codes < 100.0 * items; codes *= 62) length++;
        return length;
    }

    /** Availability in percent of a request that needs all these services. */
    public static double allOf(double... percent) {
        double all = 1;
        for (double p : percent) all *= p / 100;
        return 100 * all;
    }

    /** Minutes without service in 30 days. */
    public static double minutesOff(double percent) {
        return 30 * 24 * 60 * (1 - percent / 100);
    }

    /** Two digits and a unit that a person can say: 21 TB, 3.9 GB, 740 KB. */
    public static String size(double bytes) {
        String[] units = {"B", "KB", "MB", "GB", "TB", "PB", "EB"};
        int unit = 0;
        while (bytes >= 1_000 && unit < units.length - 1) { bytes /= 1_000; unit++; }
        String form = bytes < 10 ? "%.1f %s" : "%.0f %s";
        return form.formatted(bytes, units[unit]).replace(',', '.');
    }
}
