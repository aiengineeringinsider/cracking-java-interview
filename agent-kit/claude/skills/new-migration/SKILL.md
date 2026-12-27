---
name: new-migration
description: Writes a Flyway migration that works while the old version of the service still runs. Use when a table, a column, or an index changes.
---
1. Find the highest number: `ls src/main/resources/db/migration | sort -V | tail -1`. Take the next one.
2. During the release, the old code and the new code use the same tables. So the change must fit both.
   Rename and delete need three releases: add the new column, write both, and remove the old one later.
3. Say how many rows the table has, and which lock the statement takes. If you do not know the number, ask.
4. Run the tests with an empty database, and also from the last version with some rows in it.
5. Write in the pull request how to go back. "Restore the backup" is not a plan.
