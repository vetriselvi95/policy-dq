# Hook: No Business Logic in CLI Classes

**Trigger:** after-file-save (src/main/java/**/cli/*.java)

## Instruction
When any file under the `cli/` package is saved:

1. Check that the file contains no direct instantiation of validator classes, no rule evaluation logic, and no report formatting logic.
2. Permitted in CLI classes: argument parsing, calling `ValidationEngine`, calling `ReportWriter`, mapping exit codes, printing errors to stderr.
3. If business logic is detected (e.g. a validator is instantiated, regex is evaluated, findings are filtered by field), warn: "CLI class `<FileName>` appears to contain business logic. Move it to `core`, `validators`, or `reporters`."
