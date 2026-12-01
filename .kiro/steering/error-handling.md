# Error Handling

## Principles
- Fail fast on configuration errors (bad rules file, unknown rule type) — throw at startup, not mid-validation
- Validation findings are data, not exceptions; never throw for a failed rule
- IO and parse failures are exceptions and must surface a clear message with the offending file/line

## Exception Strategy
- Use checked exceptions only for recoverable IO/parse failures (`RuleLoadException`, `DatasetParseException`)
- Use `IllegalArgumentException` / `IllegalStateException` for programmer errors (bad wiring, missing required config)
- Never swallow exceptions with an empty catch block; at minimum log at WARN with context

## CLI Error Display
- Print a one-line human-readable message to stderr for every error
- Include file name and line/column where available
- Exit codes:
  - `0` — success or violations below threshold
  - `1` — violations at or above ERROR threshold
  - `2` — violations at FATAL threshold
  - `3` — invalid arguments or configuration
  - `4` — IO / parse failure

## Validation Finding Severity
```
INFO < WARNING < ERROR < FATAL
```
The `--fail-on` threshold controls which severity triggers a non-zero exit.
Default threshold is `ERROR`.

## Null and Missing Values
- A missing field in a record is treated as `null` for rule evaluation
- `required` rules catch `null`; other rules skip `null` fields unless explicitly configured to fail on null
- Never throw `NullPointerException` from a validator — convert to a `ValidationFinding` with `ERROR` severity
