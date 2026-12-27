package lab19;

/** The arithmetic of the first ten minutes. Two digits are sufficient. */
public final class Estimates {
    private Estimates() {}

    /** Requests per second for this number per day, on average. */
    public static double perSecond(long perDay) { return 0; }                              // TODO

    /** Bytes for all copies of all items. */
    public static long storage(long itemsPerDay, int days, long bytesPerItem, int copies) {
        return itemsPerDay * days * bytesPerItem * copies;                                 // Too simple
    }

    /** Requests that are inside the system at the same time (the law of Little). */
    public static double inside(double perSecond, double milliseconds) { return 0; }       // TODO

    /** Servers if each one works at 60 percent, and one of them may be off. */
    public static int servers(double perSecond, double perServer) { return 0; }            // TODO

    /** Shortest code of 62 letters and digits that has at least 100 codes for each item. */
    public static int codeLength(long items) { return 0; }                                 // TODO

    /** Availability in percent of a request that needs all these services. */
    public static double allOf(double... percent) { return 0; }                            // TODO

    /** Minutes without service in 30 days. */
    public static double minutesOff(double percent) { return 0; }                          // TODO

    /** Two digits and a unit that a person can say: 21 TB, 3.9 GB, 740 KB. */
    public static String size(double bytes) { return bytes + " B"; }                       // TODO
}
