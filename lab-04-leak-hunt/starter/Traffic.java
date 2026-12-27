package lab04;

/** Sends requests to the service.   Traffic [requests] [customers] [pause] */
public final class Traffic {
    static void main(String[] args) throws Exception {
        int requests = args.length > 0 ? Integer.parseInt(args[0]) : 40_000;
        int customers = args.length > 1 ? Integer.parseInt(args[1]) : 50;
        var service = new ReportService();
        long bytes = 0;
        for (int i = 0; i < requests; i++)
            bytes += service.report("customer-" + i % customers, i % 12);
        IO.println("finished " + requests + " requests, " + bytes / 1_048_576 + " MB of reports");
        if (args.length > 2) Thread.sleep(600_000);      // Time to look at the heap
        IO.println(service.report("last", 1) > 0);       // The service stays reachable
    }
}
