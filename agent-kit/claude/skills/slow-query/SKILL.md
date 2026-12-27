---
name: slow-query
description: Finds the reason for a slow query in PostgreSQL and proves the repair with numbers. Use when a page, an endpoint, or a query is slow.
---
1. Get the real SQL and its real values. With JPA, count the statements of one request first.
   If the number grows with the rows, it is N+1. Repair the fetch, and stop here.
2. Run `explain (analyze, buffers)` on a database with a realistic number of rows. Ten rows prove nothing.
3. Compare the estimated rows with the actual rows. A factor of 100 means old statistics: run `analyze`.
4. Look for a sequential scan that removes most rows, and for a sort on disk.
5. Suggest one change. Say what it costs: each index makes each insert slower.
6. Run the same `explain` again, and show both plans and both times.

Do not run `explain analyze` with an `update` or a `delete` on real data. It executes the statement.
