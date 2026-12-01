# Structure

## Folder Layout
```
policy-dq/
  src/main/java/com/example/policydq/
    PolicyDqApplication.java       # main entry point
    cli/                           # Picocli commands only — no business logic
    core/                          # domain model and engine
    models/                        # rule definitions and types
    parsers/                       # CSV and JSON dataset parsers
    rules/                         # rule loading and parsing
    validators/                    # one class per rule type + registry
    reporters/                     # console, JSON, Markdown writers
    mcp/                           # MCP client and rule source
  src/test/java/com/example/policydq/
    unit/                          # one test class per production class
    integration/                   # end-to-end CLI and report tests
  src/main/resources/
    sample-data/                   # valid and invalid CSV + JSON samples
    sample-rules/                  # YAML and JSON rule file samples
  .kiro/
    specs/
    steering/
    hooks/
  README.md
  DECISIONS.md
  KIRO_USAGE.md
  pom.xml
```

## Module Boundaries
- `cli` depends on `core`, `rules`, `reporters` — never the reverse
- `core` has no dependency on `cli`, `mcp`, or `reporters`
- `validators` depend on `core` and `models` only
- `mcp` depends on `rules` interfaces only — no concrete parsers

## Naming Rules
- Classes: `UpperCamelCase`
- Interfaces and sealed types: noun or noun phrase (e.g. `Validator`, `RuleDefinition`)
- Test classes: `<SubjectClass>Test`
- Record fields: `lowerCamelCase`
- Constants: `UPPER_SNAKE_CASE`
- No abbreviations except well-known ones (`Csv`, `Json`, `Mcp`)

## Test Layout
- Mirror the production package under `unit/` and `integration/`
- Integration tests that invoke the CLI must use `ProcessBuilder` or Picocli's `CommandLine` test harness
- Sample data files for tests live in `src/test/resources/`
