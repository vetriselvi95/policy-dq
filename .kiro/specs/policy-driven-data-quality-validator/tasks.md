# Implementation Plan

## Overview

Build `policy-dq`, a standalone CLI tool that validates structured data files (CSV, JSON) against configurable business and data-quality rules. The implementation is split into 12 sequential groups, each delivering a coherent slice of functionality. Groups 1–6 form the core pipeline (scaffold → model → parsers → rule loading → validators → engine). Groups 7–9 add output and integration surfaces. Groups 10–12 cover sample data, end-to-end tests, and documentation.

## Tasks

### Status Legend
`[ ]` not started · `[x]` done · `[-]` deferred

---

### 1 — Project Scaffold
- [ ] 1.1 Generate Maven project with `pom.xml` (Java 21, Picocli, Jackson, OpenCSV, JUnit 5, SLF4J/Logback, Spotless, SpotBugs)
- [ ] 1.2 Add Maven Wrapper (`mvnw`)
- [ ] 1.3 Create package skeleton matching `structure.md`
- [ ] 1.4 Add `PolicyDqApplication.java` main entry point

### 2 — Domain Model
- [ ] 2.1 Create `Severity` enum (`INFO`, `WARNING`, `ERROR`, `FATAL`)
- [ ] 2.2 Create `RuleType` enum
- [ ] 2.3 Create `Record` and `Dataset` records
- [ ] 2.4 Create `ValidationFinding` record
- [ ] 2.5 Create `ValidationResult` record
- [ ] 2.6 Create sealed `RuleDefinition` hierarchy with one permit per rule type
- [ ] 2.7 Create `PolicyRule` model (wraps `RuleDefinition` with id, severity, message)

### 3 — Parsers
- [ ] 3.1 Define `DatasetParser` interface
- [ ] 3.2 Implement `CsvDatasetParser` (OpenCSV)
- [ ] 3.3 Implement `JsonDatasetParser` (Jackson)
- [ ] 3.4 Unit test both parsers with valid and malformed inputs

### 4 — Rule Loading
- [ ] 4.1 Define `RuleLoader` interface
- [ ] 4.2 Implement `RuleParser` (YAML + JSON via Jackson)
- [ ] 4.3 Implement `LocalRuleLoader`
- [ ] 4.4 Unit test rule parsing for all six rule types

### 5 — Validators
- [ ] 5.1 Define `Validator` interface
- [ ] 5.2 Implement `RequiredFieldValidator`
- [ ] 5.3 Implement `TypeValidator`
- [ ] 5.4 Implement `RegexValidator`
- [ ] 5.5 Implement `NumericRangeValidator`
- [ ] 5.6 Implement `UniquenessValidator`
- [ ] 5.7 Implement `CrossFieldValidator`
- [ ] 5.8 Implement `ValidatorRegistry` (maps `RuleType` → `Validator`)
- [ ] 5.9 Unit test each validator: passing case, failing case, null field case

### 6 — Validation Engine
- [ ] 6.1 Implement `ValidationEngine` with builder
- [ ] 6.2 Enforce finding sort order `(recordIndex, ruleId)`
- [ ] 6.3 Unit test engine with multi-rule, multi-record datasets

### 7 — Reporters
- [ ] 7.1 Define `ReportWriter` interface
- [ ] 7.2 Implement `ConsoleReporter`
- [ ] 7.3 Implement `JsonReportWriter`
- [ ] 7.4 Implement `MarkdownReportWriter`
- [ ] 7.5 Unit test JSON and Markdown output for determinism

### 8 — CLI
- [ ] 8.1 Implement `ValidateCommand` (Picocli) — delegates to engine + reporters
- [ ] 8.2 Implement `SummarizeCommand` (Picocli) — reads JSON report, prints summary
- [ ] 8.3 Implement `CliRunner` top-level command with `--help`
- [ ] 8.4 Map severity threshold to exit codes per `error-handling.md`

### 9 — MCP Integration
- [ ] 9.1 Implement `McpClient` (plain HTTP + Jackson)
- [ ] 9.2 Implement `McpRuleSource` and `McpRuleResponse` model
- [ ] 9.3 Implement `McpRuleLoader` (implements `RuleLoader`)
- [ ] 9.4 Wire MCP loading when `--rules mcp:<id>` is supplied
- [ ] 9.5 Add stub MCP server script (`mcp/stub-server.js`) + setup instructions
- [ ] 9.6 Integration test with mocked MCP response

### 10 — Sample Data
- [ ] 10.1 `customers-valid.csv` and `customers-invalid.csv`
- [ ] 10.2 `customers-valid.json` and `customers-invalid.json`
- [ ] 10.3 `customer-rules.yaml` and `customer-rules.json`
- [ ] 10.4 MCP stub rules file

### 11 — Integration Tests
- [ ] 11.1 CLI validate — valid CSV → exit 0
- [ ] 11.2 CLI validate — invalid CSV → exit 1
- [ ] 11.3 JSON report content assertions
- [ ] 11.4 Markdown report content assertions
- [ ] 11.5 Local rule file loading end-to-end
- [ ] 11.6 Mocked MCP rule loading end-to-end

### 12 — Documentation
- [ ] 12.1 `README.md`
- [ ] 12.2 `DECISIONS.md`
- [ ] 12.3 `KIRO_USAGE.md`

## Task Dependency Graph

```
1 (Scaffold)
└── 2 (Domain Model)
    ├── 3 (Parsers)
    │   └── 11 (Integration Tests)
    ├── 4 (Rule Loading)
    │   ├── 9 (MCP Integration)
    │   │   └── 11
    │   └── 5 (Validators)
    │       └── 6 (Validation Engine)
    │           ├── 7 (Reporters)
    │           │   └── 11
    │           └── 8 (CLI)
    │               └── 11
    └── 10 (Sample Data)
        └── 11
11 (Integration Tests)
    └── 12 (Documentation)
```

Groups 3, 4, and 10 may proceed in parallel once Group 2 is complete. Group 9 requires Group 4. Groups 7 and 8 require Group 6. All of Group 11 requires Groups 3, 6, 7, 8, 9, and 10.

```json
{
  "waves": [
    {
      "wave": 1,
      "groups": [1],
      "description": "Project scaffold — no dependencies"
    },
    {
      "wave": 2,
      "groups": [2],
      "description": "Domain model — requires wave 1"
    },
    {
      "wave": 3,
      "groups": [3, 4, 10],
      "description": "Parsers, rule loading, and sample data — parallel after wave 2"
    },
    {
      "wave": 4,
      "groups": [5, 9],
      "description": "Validators and MCP integration — requires wave 3"
    },
    {
      "wave": 5,
      "groups": [6],
      "description": "Validation engine — requires wave 4 (validators)"
    },
    {
      "wave": 6,
      "groups": [7, 8],
      "description": "Reporters and CLI — parallel after wave 5"
    },
    {
      "wave": 7,
      "groups": [11],
      "description": "Integration tests — requires waves 3, 6 (groups 3, 6, 7, 8, 9, 10)"
    },
    {
      "wave": 8,
      "groups": [12],
      "description": "Documentation — requires wave 7"
    }
  ]
}
```

## Notes

- Groups proceed roughly in order, but 3, 4, and 10 can be worked in parallel after 2 is done.
- Each task group must leave the build green (`./mvnw test`) before the next group starts.
- Spotless and SpotBugs run at `verify`; run `./mvnw verify` before marking a group done.
- MCP integration (9) depends only on the `RuleLoader` interface from group 4, not on `LocalRuleLoader`. The stub server in 9.5 is sufficient for 9.6; no live MCP endpoint is required.
- Exit-code mapping (8.4) must match the table in `error-handling.md` exactly: 0 success, 1 ERROR threshold, 2 FATAL threshold, 3 bad args/config, 4 IO/parse failure.
- Sample data (10) should cover both the happy path and at least one violation of every rule type to keep integration tests meaningful.
