---
name: spring-boot-42
description: The names and starters of Spring Boot 4.2 that older examples have wrong. Use before you write or repair code, tests, or a pom.xml for Spring Boot 4.
---
Read the version in the `pom.xml` first. If it is not 4.x, stop here.

Most examples on the internet are for Spring Boot 2 and 3. These things are different:

| Old | In Spring Boot 4.2 |
| --- | --- |
| `@MockBean`, `@SpyBean` | Removed. Use `@MockitoBean`, `@MockitoSpyBean` from `org.springframework.test.context.bean.override.mockito` |
| `com.fasterxml.jackson.databind.ObjectMapper` | `tools.jackson.databind.json.JsonMapper`. The annotations keep their old package |
| `spring-boot-starter-web` | Deprecated. Use `spring-boot-starter-webmvc` |
| `spring-boot-starter-amqp` for RabbitMQ | `spring-boot-starter-rabbitmq`. The old name is now for AMQP 1.0 |
| `org.testcontainers.containers.PostgreSQLContainer` | Deprecated. Use `org.testcontainers.postgresql.PostgreSQLContainer`, artifact `testcontainers-postgresql` |
| JUnit 5 | JUnit 6, with the same package `org.junit.jupiter.api` |

If a name is not in this table and the compiler does not know it, look into the jar file and do not guess:
see [how to find a class](references/find-a-class.md).
