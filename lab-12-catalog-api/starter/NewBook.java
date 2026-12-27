package lab12;

/** What a client sends. TODO: a rule for each field. */
public record NewBook(String isbn, String title, long cents, int stock) {}
