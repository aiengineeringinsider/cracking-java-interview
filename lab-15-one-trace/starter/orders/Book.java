package lab15.orders;

/** What this service needs from the catalog. It ignores all other fields. */
record Book(String isbn, long cents) {}
