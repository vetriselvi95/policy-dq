# Hook: Run Tests After Task Execution

**Trigger:** after-task

## Instruction
After completing any implementation task, run `./mvnw test -q` from the project root.
If the build fails, report the failure output and do not mark the task complete.
If tests pass, confirm with the count of tests run.
