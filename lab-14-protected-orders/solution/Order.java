package lab14;

import java.util.UUID;

public record Order(UUID id, String customer, String isbn) {}
