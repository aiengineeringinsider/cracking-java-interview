package lab12;

import java.util.UUID;

public record Order(UUID id, String isbn, int quantity, long cents) {}
