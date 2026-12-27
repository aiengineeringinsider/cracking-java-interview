package lab13;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** A real PostgreSQL in Docker. Spring Boot takes the address and the password from the container. */
@TestConfiguration(proxyBeanMethods = false)
class TestDatabase {
    @Bean @ServiceConnection
    PostgreSQLContainer postgres() { return new PostgreSQLContainer("postgres:18-alpine"); }
}
