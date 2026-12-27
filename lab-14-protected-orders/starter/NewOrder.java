package lab14;

/** What a client sends. The name of the customer is not here: it comes from the token. */
public record NewOrder(String isbn) {}
