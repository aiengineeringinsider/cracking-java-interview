---
name: failing-test-first
description: Repairs a bug with a test that fails first. Use when a result is wrong.
---
1. Say in one sentence what is wrong, and what is correct. If you do not know it, ask.
2. Write one test with the values of the report. Its name says the rule, not the bug number.
3. Run only this test. It must fail, and its message must show the reported problem.
   If it passes, you test the wrong thing. Go back to step 2.
4. Find the reason in the code. Say it in one sentence before you change a line.
5. Make the smallest change. Do not clean up other code in the same step.
6. Run the test, and then all tests of the module.
7. Look for the same mistake in other places, and report them. Do not change them.

Never make a test weaker, never skip it, and never add a special case for its values.
