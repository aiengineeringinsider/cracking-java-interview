# Runs With a Real Model

These programs made the numbers of Chapters 22 and 24. They are not part of `tools/Lab.java all`, because they need a language model, some gigabytes, and patience. The folder `logs` has our output of December 25, 2026, without changes.

| Program | Question | Our model |
| --- | --- | --- |
| `Repair.java` | Can the agent of Lab 22 repair a broken project? | Qwen3.5 4B, Q4_K_M |
| `NextToken.java` | Which tokens are the most probable next ones? | Qwen3 1.7B, Q4_K_M |
| `Cache.java` | What does it cost if the time is in the first line? | Qwen3 1.7B, Q4_K_M |
| `Effort.java` | What does thinking bring, and what does it cost? | Qwen3 1.7B, Q4_K_M |
| `Vectors.java` | Makes `examples/ch22/vectors.txt` | EmbeddingGemma 300M, Q8_0 |
| `PolicySearch.java` | How good is the search of Lab 24, and which threshold fits? | EmbeddingGemma 300M, Q8_0 |
| `Mails.java` | How many of ten mails does `Triage` of Lab 24 sort correctly? | Qwen3.5 4B, Q4_K_M |
| `filter-plans.sql` | Three ways to search with a filter. This one needs PostgreSQL, and no model | |

Each program ran one time, on two processor cores without a graphics card. This is an illustration, not a benchmark. Your numbers will differ.

## What We Used

We used the server of llama.cpp in a container. Put a model file (GGUF) into a folder `models`, and start the server:

```bash
docker run -p 8090:8080 -v ./models:/m ghcr.io/ggml-org/llama.cpp:server -m /m/qwen3-1.7b-q4_K_M.gguf -c 8192 --jinja -np 1
java tools/Examples.java ch22
java @target/lab-22 model-runs/Repair.java http://localhost:8090/v1 qwen
```

For `Vectors.java`, start the server with `--embeddings` and without `--jinja`.

The same files are on Docker Hub as `ai/qwen3`, `ai/qwen3.5`, and `ai/embeddinggemma`. Docker Model Runner loads them with `docker model pull ai/qwen3:1.7b-q4_K_M`. Its address is the default of the programs, `http://localhost:12434/engines/v1`. We did not test this way. It needs the TCP access of the Model Runner, which you turn on in the settings of Docker Desktop.

## The Two Sentences

```bash
java @target/lab-22 model-runs/Repair.java http://localhost:8090/v1 qwen "Customers with three copies pay for one."
java @target/lab-22 model-runs/Repair.java http://localhost:8090/v1 qwen
```

## Talk to the Assistant of Lab 24

The folder `lab-24-book-assistant` has a `compose.yaml` with the database and two servers. Put `qwen3.5-4b-q4_K_M.gguf` and `embeddinggemma-300m-q8_0.gguf` into `lab-24-book-assistant/models`, and then:

```bash
docker compose -f lab-24-book-assistant/compose.yaml up -d
mvn spring-boot:run -f lab-24-book-assistant/pom.xml -Dspring-boot.run.profiles=local
curl -u anna:anna -H 'Content-Type: application/json' -d '{"text":"Where are my books?"}' localhost:8080/chats/1
curl -u anna:anna -H 'Content-Type: application/json' -d '{"text":"Please cancel the new one."}' localhost:8080/chats/1
curl -u anna:anna -H 'Content-Type: application/json' -d '{"yes":true}' localhost:8080/chats/1/decision
```

There are two users, `anna` and `ben`, and each password is the name. Wait until the chat server has loaded its model. Until then, the answer is the status 503. Add `-Dcode=starter` to the second line to talk to your own code.

For a model in the cloud, leave out the profile and set `CHAT_URL`, `CHAT_MODEL`, `EMBEDDING_URL`, `EMBEDDING_MODEL`, and `AI_KEY`. We did not test this way. The number `dimensions` in `application.yml` must fit your embedding model, and the threshold needs a new measurement:

```bash
java tools/Examples.java ch24
java @target/lab-24 model-runs/PolicySearch.java http://localhost:8092/v1
java @target/lab-24 model-runs/Mails.java http://localhost:8091/v1
```

The file `logs/assistant.txt` has our conversations: the first version, the version with a better threshold, and the solution.
