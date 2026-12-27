package lab17;

import java.util.UUID;

/** Something that happened. The id belongs to the event and not to the order. */
record OrderPlaced(UUID id, UUID order, String isbn) {}
