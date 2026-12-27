---
name: money-tests
description: How we test prices and totals. Use it when a task changes code that calculates money.
---
1. Write one test for the border value itself, for example exactly 5000 cents.
2. Write one test with a quantity of more than one.
3. Compare integers. A test with a tolerance hides an error of one cent.
