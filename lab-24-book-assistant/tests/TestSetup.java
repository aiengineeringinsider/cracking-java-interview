package lab24;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
class TestSetup {
    @Bean @ServiceConnection PostgreSQLContainer postgres() {
        return new PostgreSQLContainer(DockerImageName.parse("pgvector/pgvector:pg18")
            .asCompatibleSubstituteFor("postgres"));
    }

    @Bean ScriptedModel model() { return new ScriptedModel(); }

    @Bean WordVectors embeddings() { return new WordVectors(); }
}
