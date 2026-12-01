# Decisions

Architectural and design choices made during development, with rationale.

## Sealed `RuleDefinition` hierarchy over a single class with nullable fields

Pattern matching over a sealed interface gives exhaustive coverage at compile time. Adding a new rule type causes a compile error on every unhandled `switch`, which is the right failure mode. A single class with nullable fields would require runtime null checks scattered across all validators.

## Java records for domain objects

Records (`Dataset`, `DataRecord`, `ValidationFinding`, `ValidationResult`) are immutable by construction and provide `equals`/`hashCode`/`toString` for free. They match the design constraint that validators must not modify shared state.

## Sort findings after all validators run, not per-validator

A single sort point in `ValidationEngine` guarantees determinism regardless of how many validators run or in what order. Per-validator sorting would require a merge step or rely on stable insertion order across threads.

## OpenCSV for CSV parsing

Manual `String.split` does not handle quoted fields, embedded commas, or multi-line values correctly. OpenCSV handles these edge cases with a well-tested library at minimal dependency cost.

## Plain JDK `HttpClient` for MCP transport

The JDK HTTP client (available since Java 11, improved in 21) keeps the dependency count minimal and avoids pulling in a large SDK for what is a single GET request. If the MCP protocol evolves to require more complex interactions, switching to an SDK remains straightforward.

## `--fail-on` threshold as an explicit CLI flag

An environment variable would create hidden state that changes behaviour depending on the shell. An explicit flag is visible in CI logs, testable with any input, and self-documenting in `--help` output.

## Picocli test harness over `ProcessBuilder` for integration tests

The Picocli `CommandLine` test harness runs in the same JVM as the tests, so there is no process startup overhead, and JUnit assertions work directly on return values. `ProcessBuilder`-based tests are reserved for scenarios that require a truly isolated process (e.g. verifying JVM exit behaviour outside the test runner).

## `ConsoleReporter` always writes to `System.out`, not to `Writer`

Report writers implement `ReportWriter` (which takes a `Writer`) for testability and to allow piping to files. `ValidateCommand` explicitly opens `System.out` as a `Writer` and passes it in, keeping the reporter pure while giving the CLI control over the output stream.
