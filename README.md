# Cracking Java, Spring AI & Back-End System Design: Labs

This folder has the code for the book *Cracking Java, Spring AI & Back-End System Design: The Complete Interview Preparation Guide for Modern Back-End Engineers (2027 Edition)* by AI Engineering Insider.

## Start

You need Java 25 or later and Maven 3.9 or later. Labs 13, 14, 17, 18, 20, 21, and 24 also need Docker, and so do some examples of Chapters 13, 17 to 21, and 24. Check the versions first:

```bash
java -version
mvn -version
docker version
java tools/Lab.java all
```

If `java -version` shows an older version, install a JDK 25 and put it first in your `PATH`. Maven then uses the same JDK, because `tools/Lab.java` tells it to.

## Commands

Run all commands from this folder.

| Command | Result |
| --- | --- |
| `java tools/Lab.java 3` | Test your work in the `starter` folder of Lab 3 |
| `java tools/Lab.java 3 solution` | Test the solution of Lab 3 |
| `java tools/Lab.java all` | Test all solutions and all examples. This needs about 20 minutes, and longer the first time |
| `java tools/Examples.java` | Run all examples and compare the output with the `// =>` marks |
| `java examples/ch02/Identity.java` | Run one example of Chapters 2 to 10 |
| `java tools/Examples.java ch13` | Run the examples of one chapter. For Chapters 11 to 24, this also loads the libraries |
| `java @target/lab-13 examples/ch13/States.java` | Run one example of Chapters 11 to 24. The first line of each file has its command. Use the command above one time before |
| `mvn -f lab-12-catalog-api/pom.xml spring-boot:run -Dcode=starter` | Start the application of Lab 12 with your code |
| `java --enable-preview --source 25 examples/ch07/Scope.java` | Run the only example that uses a preview API. With a later JDK, write its number and not 25 |

## Folders

| Folder | Content |
| --- | --- |
| `lab-01` to `lab-24` | One lab for each chapter, with `starter`, `solution`, and `tests`. The Spring labs have their own `pom.xml`. Chapter 21 has no lab. Lab 21 belongs to Chapter 17 |
| `examples` | The listings of the book, one folder for each chapter |
| `agent-kit` | Rules, skills, and hooks for a coding agent (Chapter 23). They do nothing until you copy them into your own project |
| `model-runs` | Programs that need a real language model, with our logs (Chapter 22) |
| `production` | A small service with files for Kubernetes, Prometheus, and GitHub Actions (Appendix E) |
| `tools` | The two programs that run the tests. They are Java files too. `test-config` has the settings of the log |

## Labs

| Lab | Build |
| --- | --- |
| `lab-01-study-plan` | A program that reads your self-test and prints the chapters to read first |
| `lab-02-payment-model` | A money type, sealed payment types, and a `switch` that the compiler checks |
| `lab-03-hash-table` | A hash table with a resize, compared with `HashMap` in 100,000 random steps |
| `lab-04-leak-hunt` | A service with two memory leaks to find with `jcmd` and to repair |
| `lab-05-coding-patterns` | 25 coding problems, grouped by idea |
| `lab-06-race-and-deadlock` | A shop that sells a seat two times, and a bank that stops. Repair both |
| `lab-07-product-page` | A page with three services and one time limit, which survives a dead service |
| `lab-08-concurrent-classics` | Two bounded queues, an LRU cache, and a token bucket |
| `lab-09-shipping-rules` | A long `if` chain, replaced with Spring beans, one for each country |
| `lab-10-three-designs` | A parking lot, an elevator, and shared expenses, 45 minutes each |
| `lab-11-own-starter` | A library that Spring Boot configures by itself, and that reports slow calls |
| `lab-12-catalog-api` | An API with good errors, pages, and one order for each idempotency key |
| `lab-13-books-in-postgres` | A shop that sells the last copy only one time, with a real PostgreSQL |
| `lab-14-protected-orders` | An API with tokens of a real Keycloak. Each customer sees only her own orders |
| `lab-15-one-trace` | Two services with one trace, one contract, and correct health probes |
| `lab-16-broken-catalog` | A shop that stays open while its catalog is slow, broken, or silent |
| `lab-17-order-events` | An order and its event in one transaction, RabbitMQ, and a consumer that reads each event only one time |
| `lab-18-catalog-cache` | A Redis cache that follows each change and does not stop the shop when it is off |
| `lab-19-estimates` | The estimates of the design round as small functions, with tests |
| `lab-20-gateway-limit` | One rate limit for two gateways, with Spring Cloud Gateway and a script in Redis |
| `lab-21-order-stream` | Kafka: order with a key, duplicates, a dead letter topic, the lag, and a replay |
| `lab-22-coding-agent` | A coding agent in plain Java: the loop, safe tools, skills, and a limit for the conversation |
| `lab-23-agent-ready` | A guard, a short test report, and a check for skills, for projects in which an agent works |
| `lab-24-book-assistant` | An assistant with Spring AI: tools, a confirmation, a search with access rights, sessions, a budget, and MCP |

## How to Work With a Lab

Write your code in `starter`. Compare it with `solution` when your tests pass.

In Labs 1 to 3, 5, 8, 10, 12, 15, and 19, all tests fail at the start. In the other labs, some tests pass immediately. This is on purpose: these labs start with code that works in part, and the tests protect the part that is correct.

The first run of a lab needs an internet connection, because Maven downloads the libraries. The labs that need Docker also load images. Keycloak for Lab 14 is the largest one. If a message says that Docker is not available, start Docker and run the lab again.

To open one of the Labs 1 to 10 or Lab 19 in an IDE, change the values `lab` and `code` in `pom.xml`, and load the project again. For a later lab, open the `pom.xml` in its folder, and change `code` in `pom-spring.xml` to `starter`.

## Start the Two Services of Lab 15

Each service needs its own terminal. If you have a collector for traces on port 4318, for example `docker run -p 3000:3000 -p 4318:4318 grafana/otel-lgtm`, the last setting sends the traces to it. Without a collector, leave this setting out.

```bash
mvn -f lab-15-one-trace/pom.xml spring-boot:run -Dcode=solution \
  -Dspring-boot.run.main-class=lab15.catalog.CatalogApp \
  "-Dspring-boot.run.arguments=--spring.config.name=catalog --management.opentelemetry.tracing.export.otlp.endpoint=http://localhost:4318/v1/traces"

mvn -f lab-15-one-trace/pom.xml spring-boot:run -Dcode=solution \
  -Dspring-boot.run.main-class=lab15.orders.OrdersApp \
  "-Dspring-boot.run.arguments=--spring.config.name=orders --management.opentelemetry.tracing.export.otlp.endpoint=http://localhost:4318/v1/traces"

curl -X POST localhost:8080/orders/9780441172719
```

## Build the Container Image of Lab 12

```bash
mvn -f lab-12-catalog-api/pom.xml package spring-boot:repackage -DskipTests
docker build -f lab-12-catalog-api/Dockerfile -t catalog .
docker run --rm -p 8080:8080 catalog
```

## Source Repositories

The plan of the book uses these free repositories. The code here is new, and it does not copy them.

- [TheAlgorithms/Java](https://github.com/TheAlgorithms/Java)
- [iluwatar/java-design-patterns](https://github.com/iluwatar/java-design-patterns)
- [LeonardoZ/java-concurrency-patterns](https://github.com/LeonardoZ/java-concurrency-patterns)
- [spring-projects/spring-petclinic](https://github.com/spring-projects/spring-petclinic)

## Links

- [Newsletter](https://aiengineeringinsider.substack.com/subscribe)
- [All links](https://beacons.ai/aiengineeringinsider)
# cracking-java-interview
