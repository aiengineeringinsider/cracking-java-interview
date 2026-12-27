package lab15.catalog;

/** Changed last week: "price" is a better name. All tests of this service were green. */
public record Book(String isbn, String title, long price) {}
