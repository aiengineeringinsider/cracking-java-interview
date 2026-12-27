package lab13;

/** One line of the catalog. It is not an entity, thus nobody can change it by accident. */
public record BookLine(String title, String author) {}
