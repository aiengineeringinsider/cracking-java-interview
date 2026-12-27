package lab13;

import jakarta.persistence.*;

@Entity
public class Author {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    protected Author() {}                          // For JPA

    public Author(String name) { this.name = name; }

    public String getName() { return name; }
}
