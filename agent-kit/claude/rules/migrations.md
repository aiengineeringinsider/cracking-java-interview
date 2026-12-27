---
paths:
  - "**/db/migration/**"
---
- The number of a new file is one more than the highest number on `main`.
- A new column that must not be null needs three steps: add it, fill it, and then set `not null`.
- Create an index on a large table with `concurrently`, in its own file.
