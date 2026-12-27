---
name: review-java
description: Reviews the changes of this branch with the list of the team. Use only when the user asks for a review.
disable-model-invocation: true
---
Run `git diff main...HEAD`, and give the diff to the agent `reviewer` together with the task.

Then check these six points yourself. Each one has a command or a place to look at:

1. Tests: does `git diff main...HEAD -- '*Test.java'` remove an assertion, or add `@Disabled`?
2. Dependencies: is there a new one in `pom.xml`? Does it exist, who publishes it, and who said yes?
3. Transactions: does a method call a `@Transactional` method of its own class?
4. Threads: is there a field that changes in a bean?
5. Input: does each new endpoint check the size, the limits, and the owner of the data?
6. Errors: does a `catch` hide something that the caller must know?

Answer with a table: the place, the problem, the input that shows it, and how sure you are.
