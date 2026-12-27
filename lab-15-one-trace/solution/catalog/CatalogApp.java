package lab15.catalog;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

@SpringBootApplication
public class CatalogApp {
    public static void main(String[] args) {
        new SpringApplicationBuilder(CatalogApp.class).properties("spring.config.name=catalog").run(args);
    }
}
