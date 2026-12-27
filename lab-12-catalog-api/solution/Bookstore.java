package lab12;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Start it with: mvn -f lab-12-catalog-api/pom.xml spring-boot:run */
@SpringBootApplication
public class Bookstore {
    public static void main(String[] args) { SpringApplication.run(Bookstore.class, args); }
}
