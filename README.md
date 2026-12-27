<p align="center">
  <a href="https://shop.beacons.ai/aiengineeringinsider/2f989fc4-c2cf-4919-b326-7063e7baaffa">
    <img src="docs/cover.jpg" width="340" alt="Cover of the book Cracking Java, Spring AI and Back-End System Design, 2027 Edition: a giraffe on navy blue">
  </a>
</p>

<h1 align="center">Cracking Java, Spring AI &amp; Back-End System Design: Labs</h1>

<p align="center">
  24 labs and 149 runnable examples for the Java back-end interview.<br>
  Java 25 · Spring Boot 4.2 · Spring AI 2.1 · PostgreSQL · RabbitMQ · Kafka · Redis
</p>

<p align="center">
  <a href="https://shop.beacons.ai/aiengineeringinsider/2f989fc4-c2cf-4919-b326-7063e7baaffa"><b>Get the book</b></a> ·
  <a href="#quick-start">Start</a> ·
  <a href="#the-24-labs">Labs</a> ·
  <a href="#commands">Commands</a> ·
  <a href="#if-something-fails">Help</a>
</p>

This is the code of the book *Cracking Java, Spring AI & Back-End System Design: The Complete Interview Preparation Guide for Modern Back-End Engineers (2027 Edition)* by AI Engineering Insider.

Each lab gives you a small program that is empty or broken, and tests that say when you are done. You write the code, run one command, and compare your work with our solution. The solutions pass 256 tests.

## See It Break First

The shop of Lab 6 has 50 seats, and 200 buyers come at the same time. This is the code you get:

```java
public boolean reserve(int seats) {
    if (free < seats) return false;
    Pause.here();                                 // Keep this line in your solution
    free -= seats;
    return true;
}
```

Run its tests with `java tools/Lab.java 6`:

```text
ShopTest.sellsEachSeatOneTime:29 seats sold ==> expected: <50> but was: <200>
BankTest.twoDirectionsDoNotStopEachOther:25 the JVM reports a deadlock ==> expected: <null> but was: <[28, 29]>
```

The shop sold 200 tickets for 50 seats, and the bank next door stopped completely. Your job is to repair both, and to explain why your repair is correct. That second part is what an interviewer asks for.

## Quick Start

**1. Check your tools.** You need Java 25 or later and Maven 3.9 or later. The labs with 🐳 also need Docker.

```bash
java -version
mvn -version
```

**2. Get the code.** The last word names the folder `java-lab`, so that all paths in the book fit.

```bash
git clone https://github.com/aiengineeringinsider/cracking-java-interview.git java-lab
cd java-lab
```

**3. Run a solution,** to see that your computer is ready. The first run needs an internet connection, because Maven downloads the libraries.

```bash
java tools/Lab.java 3 solution
```

```text
== lab-03-hash-table (solution)
All tests pass.
```

**4. Now it is your turn.** Run the same lab without the word `solution`. All 8 tests fail, because the methods are empty:

```bash
java tools/Lab.java 3
```

Open `lab-03-hash-table/starter`, write the code, and run the command again until all tests pass. Then read the code in `solution`.

## The 24 Labs

Lab 3 belongs to Chapter 3 of the book, Lab 4 to Chapter 4, and so on. There are two exceptions: Chapter 21 is a list of interview questions and has no lab, and Lab 21 belongs to Chapter 17.

🐳 = needs Docker

### Java Core and Coding

| Lab | What you build | Tests |
| --- | --- | --: |
| [01 Study plan](lab-01-study-plan) | A program that reads your self-test and prints the chapters to read first | 5 |
| [02 Payment model](lab-02-payment-model) | A money type, sealed payment types, and a `switch` that the compiler checks | 7 |
| [03 Hash table](lab-03-hash-table) | A hash table with a resize, compared with `HashMap` in 100,000 random steps | 8 |
| [04 Leak hunt](lab-04-leak-hunt) | A service with two memory leaks to find with `jcmd` and to repair | 3 |
| [05 Coding patterns](lab-05-coding-patterns) | 25 coding problems, grouped by idea | 25 |

### Concurrency

| Lab | What you build | Tests |
| --- | --- | --: |
| [06 Race and deadlock](lab-06-race-and-deadlock) | A shop that sells a seat two times, and a bank that stops. Repair both | 5 |
| [07 Product page](lab-07-product-page) | A page with three services and one time limit, which survives a dead service | 6 |
| [08 Concurrent classics](lab-08-concurrent-classics) | Two bounded queues, an LRU cache, and a token bucket | 19 |

### Object-Oriented Design

| Lab | What you build | Tests |
| --- | --- | --: |
| [09 Shipping rules](lab-09-shipping-rules) | A long `if` chain, replaced with Spring beans, one for each country | 9 |
| [10 Three designs](lab-10-three-designs) | A parking lot, an elevator, and shared expenses, 45 minutes each | 17 |

### Spring

| Lab | What you build | Tests |
| --- | --- | --: |
| [11 Own starter](lab-11-own-starter) | A library that Spring Boot configures by itself, and that reports slow calls | 9 |
| [12 Catalog API](lab-12-catalog-api) | An API with good errors, pages, and one order for each idempotency key | 12 |
| [13 Books in Postgres](lab-13-books-in-postgres) 🐳 | A shop that sells the last copy only one time, with a real PostgreSQL | 7 |
| [14 Protected orders](lab-14-protected-orders) 🐳 | An API with tokens of a real Keycloak. Each customer sees only her own orders | 10 |
| [15 One trace](lab-15-one-trace) | Two services with one trace, one contract, and correct health probes | 8 |

### Distributed Back End

| Lab | What you build | Tests |
| --- | --- | --: |
| [16 Broken catalog](lab-16-broken-catalog) | A shop that stays open while its catalog is slow, broken, or silent | 13 |
| [17 Order events](lab-17-order-events) 🐳 | An order and its event in one transaction, RabbitMQ, and a consumer that handles each event only one time | 8 |
| [18 Catalog cache](lab-18-catalog-cache) 🐳 | A Redis cache that follows each change and does not stop the shop when it is off | 9 |
| [21 Order stream](lab-21-order-stream) 🐳 | Kafka: order with a key, duplicates, a dead letter topic, the lag, and a replay | 6 |

### System Design

| Lab | What you build | Tests |
| --- | --- | --: |
| [19 Estimates](lab-19-estimates) | The estimates of the design round as small functions | 9 |
| [20 Gateway limit](lab-20-gateway-limit) 🐳 | One rate limit for two gateways, with Spring Cloud Gateway and a script in Redis | 8 |

### Java and AI

No test in these labs calls a language model, so you need no API key.

| Lab | What you build | Tests |
| --- | --- | --: |
| [22 Coding agent](lab-22-coding-agent) | A coding agent in plain Java: the loop, safe tools, skills, and a limit for the conversation | 13 |
| [23 Agent ready](lab-23-agent-ready) | A guard, a short test report, and a check for skills, for projects in which an agent works | 19 |
| [24 Book assistant](lab-24-book-assistant) 🐳 | An assistant with Spring AI: tools, a confirmation, a search with access rights, sessions, a budget, and MCP | 21 |

To talk to a real model on your own computer, read [model-runs](model-runs).

### Is Your Interview Soon?

Start with these five labs. Each one prepares you for a question that you should be able to answer with code:

| Question | Lab |
| --- | --- |
| How does a `HashMap` work inside? | [03](lab-03-hash-table) |
| How do you find and repair a race condition or a deadlock? | [06](lab-06-race-and-deadlock) |
| What happens when a client sends the same order two times? | [12](lab-12-catalog-api) |
| Two customers buy the last copy. Who gets it? | [13](lab-13-books-in-postgres) |
| How do you save an order and send its event, and lose neither? | [17](lab-17-order-events) |

## How to Work With a Lab

```text
lab-06-race-and-deadlock
├── starter     you work here
├── solution    read this after your tests pass
└── tests       the same tests check both folders
```

1. Read the code in `starter`, then the tests. A comment with `TODO` shows most of the places to change. In Labs 4, 18, and 20, you find the place yourself.
2. Set a clock for the interview exercises: 25 minutes for each problem of Lab 5, and 45 minutes for each design of Lab 10.
3. Run the tests, and read the first message, not the last one.
4. Compare with `solution`, and say aloud what is different and why.

In Labs 1 to 3, 5, 8, 10, 12, 15, and 19, all tests fail at the start. In the other labs, some tests pass immediately. This is on purpose: these labs start with code that works in part, and the tests protect the part that is correct.

<details>
<summary><b>Open a lab in an IDE</b></summary>

For Labs 1 to 10 and Lab 19, change the values `lab` and `code` in `pom.xml`, and load the project again. For the other labs, open the `pom.xml` in the folder of the lab, and change `code` in `pom-spring.xml` to `starter`.

</details>

## Commands

Run all commands from this folder.

| Command | Result |
| --- | --- |
| `java tools/Lab.java 3` | Test your work in the `starter` folder of Lab 3 |
| `java tools/Lab.java 3 solution` | Test the solution of Lab 3 |
| `java tools/Lab.java all` | Test all solutions and all examples. This needs Docker and about 20 minutes, and longer the first time |
| `java examples/ch02/Identity.java` | Run one example of Chapters 2 to 10 |
| `java tools/Examples.java` | Run all examples and compare the output with the `// =>` marks |
| `java tools/Examples.java ch13` | Run the examples of one chapter. For Chapters 11 to 24, this also loads the libraries |
| `java @target/lab-13 examples/ch13/States.java` | Run one example of Chapters 11 to 24. Use the command above one time before. The first line of each file has its command |
| `java --enable-preview --source 25 examples/ch07/Scope.java` | Run the only example that uses a preview API. With a later JDK, write its number and not 25 |

Some examples of Chapters 13, 17 to 21, and 24 need Docker too.

## Run the Services

You can also start some labs as a service and call them with `curl`. These commands use Maven directly, and Maven takes the JDK from `JAVA_HOME`. Set it to your JDK 25 first. On a Mac:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 25)
```

### Lab 12: Send the Same Order Two Times

```bash
mvn -f lab-12-catalog-api/pom.xml spring-boot:run -Dcode=solution
```

The catalog is empty at the start, so add a book in a second terminal. Then send one order two times with the same key:

```bash
curl localhost:8080/books --json '{"isbn": "9780441172719", "title": "Dune", "cents": 1099, "stock": 5}'

curl localhost:8080/orders -H 'Idempotency-Key: order-1' --json '{"isbn": "9780441172719", "quantity": 2}'
curl localhost:8080/orders -H 'Idempotency-Key: order-1' --json '{"isbn": "9780441172719", "quantity": 2}'
```

Both calls return the same `id`, and `curl localhost:8080/orders` shows only one order. Your `id` will be different:

```json
{"id":"fda0ea3d-58ef-4166-bcf7-8832ecb8f27b","isbn":"9780441172719","quantity":2,"cents":2198}
```

Now use the same key with the quantity 3. The API refuses it:

```json
{"detail":"the key order-1 belongs to a different request","status":422,"title":"Unprocessable Content"}
```

To run your own code, write `-Dcode=starter`.

<details>
<summary><b>Lab 12: build a container image</b></summary>

```bash
mvn -f lab-12-catalog-api/pom.xml package spring-boot:repackage -DskipTests
docker build -f lab-12-catalog-api/Dockerfile -t catalog .
docker run --rm -p 8080:8080 catalog
```

</details>

<details>
<summary><b>Lab 15: two services with one trace</b></summary>

Start a collector for traces first. Its screen is on http://localhost:3000.

```bash
docker run -p 3000:3000 -p 4318:4318 grafana/otel-lgtm
```

Each service needs its own terminal. Without a collector, leave the setting `--management...` out.

```bash
mvn -f lab-15-one-trace/pom.xml spring-boot:run -Dcode=solution \
  -Dspring-boot.run.main-class=lab15.catalog.CatalogApp \
  "-Dspring-boot.run.arguments=--spring.config.name=catalog --management.opentelemetry.tracing.export.otlp.endpoint=http://localhost:4318/v1/traces"
```

```bash
mvn -f lab-15-one-trace/pom.xml spring-boot:run -Dcode=solution \
  -Dspring-boot.run.main-class=lab15.orders.OrdersApp \
  "-Dspring-boot.run.arguments=--spring.config.name=orders --management.opentelemetry.tracing.export.otlp.endpoint=http://localhost:4318/v1/traces"
```

Place an order, and look for the same trace number in the log of both services:

```bash
curl -X POST localhost:8080/orders/9780441172719
```

</details>

## If Something Fails

| Message | What to do |
| --- | --- |
| `release version 25 not supported` | Maven uses an older JDK. Set `JAVA_HOME` to a JDK 25 |
| `unnamed classes are a preview feature` | The command `java` is an older one. Put a JDK 25 first in your `PATH` |
| `Cannot start mvn. Install Maven 3.9 or later.` | Maven is missing, or it is not in your `PATH` |
| `Could not find a valid Docker environment` | Start Docker, and run the lab again |
| `UnsupportedOperationException: TODO: put` | Nothing is wrong. This method is waiting for your code |

The labs with 🐳 load container images on the first run, so the first run is slow. Keycloak for Lab 14 is the largest image.

Did you find a mistake? [Open an issue](https://github.com/aiengineeringinsider/cracking-java-interview/issues) with the command, the first error message, and the output of `java -version`.

## What Else Is Here

| Folder | Content |
| --- | --- |
| [examples](examples) | The 149 example programs of the book, one folder for each chapter |
| [agent-kit](agent-kit) | Rules, skills, and hooks for a coding agent (Chapter 23). They do nothing until you copy them into your own project |
| [model-runs](model-runs) | Programs that need a real language model, with our logs (Chapters 22 and 24) |
| [production](production) | A small service with files for Kubernetes, Prometheus, and GitHub Actions (Appendix E) |
| [tools](tools) | The two programs that run the tests, `Lab.java` and `Examples.java` |

## The Book

The labs work without the book. The book explains why each solution is correct, what goes wrong without it, and how to say it in an interview.

- 411 pages, 24 chapters, and five appendices
- 234 interview questions with sample answers. 212 of them were reported for 58 companies, and each of these names its source
- Eight worked system designs, from a URL shortener to a payment ledger
- One method for the 45 minutes of a design round, and scoring sheets for a mock interview

**[Get the book](https://shop.beacons.ai/aiengineeringinsider/2f989fc4-c2cf-4919-b326-7063e7baaffa)** · [Newsletter](https://aiengineeringinsider.substack.com/subscribe) · [All links](https://beacons.ai/aiengineeringinsider)

## Source Repositories

The plan of the book uses these free repositories. They are good to read next to the labs. The code here is new, and it does not copy them.

- [TheAlgorithms/Java](https://github.com/TheAlgorithms/Java)
- [iluwatar/java-design-patterns](https://github.com/iluwatar/java-design-patterns)
- [LeonardoZ/java-concurrency-patterns](https://github.com/LeonardoZ/java-concurrency-patterns)
- [spring-projects/spring-petclinic](https://github.com/spring-projects/spring-petclinic)

This is an independent project. The companies and projects named here did not write or approve it.
