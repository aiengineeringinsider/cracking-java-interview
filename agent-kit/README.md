# Agent Kit

Rules, skills, and hooks for a Maven project with Spring Boot and PostgreSQL. Chapter 23 of the book explains each file. Nothing here is active: a coding agent reads these files only after you copy them.

1. Read all files. They change what an agent does on your computer.
2. Copy `AGENTS.md` and `CLAUDE.md` to the top folder of your project.
3. Copy the folder `claude` to `.claude` in the same place.
4. Replace the sentences in `AGENTS.md` that are not true for your project, and delete the rest.
5. Start the agent, and ask it to change an existing migration. The guard must stop it.

The hooks need Java 25 in the `PATH`. `Guard.java` and `TestReport.java` are the classes of Lab 23 without the package line.
