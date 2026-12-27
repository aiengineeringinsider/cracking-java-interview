# Commands
- All tests: `mvn -q test`
- One test class: `mvn -q test -Dtest=CartTest`
- One test method: `mvn -q test -Dtest=CartTest#total`
- The tests need Docker. If it is off, stop and say so. Do not replace PostgreSQL with H2.

# What the code does not tell you
- Money is an `int` in cents. The type `double` is a bug.
- `legacy/` is still in use, but do not copy its patterns.
- Never change a migration that is on `main`. Write a new one.
- A new dependency needs a yes from a person, with its reason and its version.

# Done means
- A test failed before the change, and it passes after it.
- Show the command that you ran and the last lines of its output.
