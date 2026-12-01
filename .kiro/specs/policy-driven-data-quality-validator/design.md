# Design

## Overview

policy-dq is a standalone CLI tool that validates structured data files (CSV, JSON) against configurable business and data-quality rules, then produces console, JSON, and Markdown reports. It is intended to run as a gate in a data pipeline: ingest a dataset and a rules file, evaluate every rule against every record, and exit with a code reflecting the worst violation found.

The design prioritises correctness and determinism over throughput. All findings are collected before any report is written, findings are sorted to a canonical order, and report writers are pure functions over the result.

## Architecture

```
CLI Layer (Picocli)
  │
  ▼
ValidationEngine          ← orchestrates everything
  ├── DatasetParser        ← CSV or JSON → Dataset
  ├── RuleLoader           ← local file or MCP → List<PolicyRule>
  ├── ValidatorRegistry    ← maps RuleType → Validator
  │     ├── RequiredFieldValidator
  │     ├── TypeValidator
  │     ├── RegexValidator
  │     ├── NumericRangeValidator
  │     ├── UniquenessValidator
  │     └── CrossFieldValidator
  └── ValidationResult     ← ordered List<ValidationFinding>
        │
        ▼
  ReportWriter (console + JSON + Markdown)
```

**Module boundaries**

- `cli` depends on `core`, `rules`, and `reporters`; nothing in `core` or `validators` depends on `cli`.
- `core` holds only the domain model; it has no dependency on `cli`, `mcp`, or `reporters`.
- `validators` depend on `core` and `models` only.
- `mcp` depends on the `RuleLoader` interface only; it does not reference any concrete parser.

## Components and Interfaces

### CLI (`cli/`)

`ValidateCommand` (Picocli `@Command`) is the single entry point. It accepts `--data`, `--rules`, `--format`, and `--fail-on` options, constructs a `ValidationEngine`, runs it, delegates to `ReportWriter` implementations, and translates the worst `Severity` to an exit code.

### Core (`core/`)

`ValidationEngine` owns the validation loop. Its `validate(Dataset, List<PolicyRule>)` method iterates rules, dispatches each to `ValidatorRegistry`, collects all `ValidationFinding` instances, sorts them by `(recordIndex, ruleId)`, and returns a `ValidationResult`.

### Parsers (`parsers/`)

| Class | Input | Output |
|---|---|---|
| `CsvDatasetParser` | CSV file path | `Dataset` |
| `JsonDatasetParser` | JSON file path | `Dataset` |

Both implement `DatasetParser`. They throw `DatasetParseException` (checked) on IO or format errors.

### Rules (`rules/`)

`RuleLoader` is the loading interface. `LocalRuleLoader` reads YAML or JSON from disk. `RuleParser` converts raw maps to typed `RuleDefinition` instances.

### Validators (`validators/`)

Each validator implements `Validator<R extends RuleDefinition>`:

```java
public interface Validator<R extends RuleDefinition> {
    List<ValidationFinding> validate(Dataset dataset, R rule);
}
```

`ValidatorRegistry` maps each concrete `RuleDefinition` subtype to its `Validator` at startup. Unknown rule types cause `IllegalArgumentException` at registration time, not mid-run.

### Reporters (`reporters/`)

All three writers implement `ReportWriter`:

```java
public interface ReportWriter {
    void write(ValidationResult result, Writer out) throws IOException;
}
```

- `ConsoleReporter` — prints a summary table to stdout.
- `JsonReportWriter` — serialises `ValidationResult` with Jackson; field order is fixed via `@JsonPropertyOrder`.
- `MarkdownReportWriter` — builds a Markdown table row by row.

None of the writers modify `ValidationResult`.

### MCP (`mcp/`)

`McpRuleSource` implements `RuleLoader`. It sends an HTTP GET to the configured endpoint, parses the response with Jackson, and delegates to `RuleParser`. The CLI activates MCP loading when `--rules` starts with `mcp:`. A lightweight Node.js stub server in `mcp/` serves a static rules JSON file for local development.

## Data Models

### Core records

```java
// A parsed dataset
record Dataset(List<Record> records) {}

// One row; index is 1-based for human-readable error messages
record Record(int index, Map<String, String> fields) {}

// One validation finding
record ValidationFinding(
    int recordIndex,
    String ruleId,
    String field,
    Severity severity,
    String message
) {}

// Final output of a validation run
record ValidationResult(List<ValidationFinding> findings, int recordCount) {}
```

### Rule hierarchy

```java
sealed interface RuleDefinition permits
    RequiredRule, TypeRule, RegexRule, NumericRangeRule,
    UniquenessRule, CrossFieldRule {}

record RequiredRule(String id, String field) implements RuleDefinition {}
record TypeRule(String id, String field, FieldType expectedType) implements RuleDefinition {}
record RegexRule(String id, String field, String pattern) implements RuleDefinition {}
record NumericRangeRule(String id, String field,
                        @Nullable Double min, @Nullable Double max) implements RuleDefinition {}
record UniquenessRule(String id, String field) implements RuleDefinition {}
record CrossFieldRule(String id, String expression) implements RuleDefinition {}
```

### Severity

```java
enum Severity { INFO, WARNING, ERROR, FATAL }
```

The `--fail-on` threshold (default `ERROR`) is compared against the worst `Severity` in `ValidationResult` to determine the exit code.

### Exit codes

| Code | Meaning |
|---|---|
| 0 | Success, or all violations below threshold |
| 1 | At least one `ERROR` violation at or above threshold |
| 2 | At least one `FATAL` violation |
| 3 | Invalid arguments or configuration |
| 4 | IO or parse failure |

## Correctness Properties

The following invariants must hold on every run:

1. **Determinism** — given the same dataset and rules file, the `ValidationResult` and all report outputs are byte-for-byte identical across runs and JVM instances.
2. **Completeness** — every rule is evaluated against every record; no rule is silently skipped.
3. **Null safety** — a missing field is treated as `null`; `required` rules report it; all other validators skip `null` unless explicitly configured to fail on null. No `NullPointerException` escapes a validator.
4. **No side-effects in validators** — validators read `Dataset` and emit findings; they do not modify any shared state.
5. **Sorted output** — findings in `ValidationResult` are always ordered by `(recordIndex, ruleId)` before any writer sees them.
6. **Exit code reflects worst severity** — the exit code is derived from the highest `Severity` across all findings, compared to the `--fail-on` threshold. No finding is ignored in this calculation.

## Error Handling

### Classification

| Situation | Type | Action |
|---|---|---|
| Malformed or missing rules file | `RuleLoadException` (checked) | Print message to stderr with file name, exit code 4 |
| Malformed or missing dataset file | `DatasetParseException` (checked) | Print message to stderr with file name and line/column, exit code 4 |
| Unknown rule type in rules file | `IllegalArgumentException` | Thrown at startup during registry wiring, exit code 3 |
| Failed rule evaluation (a violation) | `ValidationFinding` | Collected as data; never thrown |
| Null field value in a record | `ValidationFinding` with `ERROR` (for `required`) | Never throws `NullPointerException` |
| Invalid CLI arguments | Picocli `ParameterException` | Picocli prints usage, exit code 3 |

### Principles

- Fail fast on configuration errors: throw at startup, not mid-validation.
- Never swallow exceptions with an empty catch; log at WARN with context at minimum.
- Every error that reaches the CLI prints one human-readable line to stderr, including file name and line/column where available.

## Testing Strategy

### Unit tests (`src/test/java/.../unit/`)

One test class per production class, mirroring the production package structure.

- **Parser tests** — cover valid input, missing headers, malformed rows, empty files, and files with only a header row.
- **Validator tests** — cover the happy path, null fields, boundary values (e.g. range edges), and invalid types. Each validator is tested in isolation with a hand-constructed `Dataset`.
- **RuleParser tests** — cover each rule type, missing required fields, and unknown rule types.
- **ValidationEngine tests** — cover multi-rule runs, finding sort order, and empty datasets.

### Integration tests (`src/test/java/.../integration/`)

End-to-end tests that invoke `ValidateCommand` through Picocli's `CommandLine` test harness or `ProcessBuilder`. They assert exit codes and report content against known-good fixtures in `src/test/resources/`.

- One test per exit code path (0, 1, 2, 3, 4).
- Tests for each report format (console, JSON, Markdown) compare output against stored snapshots.
- MCP integration tests run against the Node.js stub server started in a `@BeforeAll` block via `ProcessBuilder`.

### Determinism requirement

No test uses `Thread.sleep`. All inputs are static files or hand-constructed objects. Snapshot comparisons use exact string equality, not regex, to catch any ordering or formatting regressions.

## Tradeoffs

| Decision | Chosen | Alternative | Reason |
|---|---|---|---|
| Rule model | Sealed interface per rule type | Single class with nullable fields | Type safety; exhaustive pattern matching |
| CSV parsing | OpenCSV | Manual split | Header handling and quoting edge cases |
| MCP transport | Plain HTTP (Jackson) | MCP SDK | Keeps dependencies minimal; MCP SDK is optional |
| Report ordering | Sort findings after all validators run | Sort per validator | Single sort point; simpler determinism guarantee |
| Severity threshold | CLI flag + default in config | Env var only | Explicit, testable, no hidden state |
