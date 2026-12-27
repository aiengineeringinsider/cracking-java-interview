package lab15.orders;

import java.util.UUID;

public record Order(UUID id, String isbn, long cents) {}
