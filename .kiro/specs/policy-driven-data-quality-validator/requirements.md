# Requirements Document

## Introduction

policy-dq validates structured data files (CSV, JSON) against configurable business and data-quality rules, then produces human- and machine-readable reports. This document lists the functional and non-functional requirements that define correct behavior of the tool.

## Glossary

| Term | Definition |
|------|------------|
| **Finding** | A single validation result for one field in one record, carrying a severity and a human-readable message. |
| **Rule** | A named, typed constraint applied to a field or pair of fields in every record. |
| **Severity** | Ordered label attached to a finding: `INFO < WARNING < ERROR < FATAL`. |
| **Threshold** | The minimum severity that causes a non-zero exit code, controlled by `--fail-on`. |
| **MCP source** | A remote rule repository addressable by a `mcp:<source-id>` URI. |
| **Record index** | Zero-based position of a data row within the input file, used for deterministic finding order. |

## Requirements

### Functional

#### Input
- R1: Accept CSV files, inferring format from `.csv` extension or `--format csv`
- R2: Accept JSON files, inferring format from `.json` extension or `--format json`

#### Rule Loading
- R3: Load rules from a local YAML or JSON file via `--rules <path>`
- R4: Load rules from an MCP source via `--rules mcp:<source-id>`

#### Rule Types
- R5: `required` — field must be present and non-null
- R6: `type` — field value must match a declared type (`string`, `integer`, `decimal`, `boolean`, `date`)
- R7: `regex` — field value must match a pattern
- R8: `numeric_range` — numeric field must satisfy `min` and/or `max`
- R9: `uniqueness` — field value must be unique across all records
- R10: `cross_field` — relationship between two fields must hold (`LESS_THAN_OR_EQUAL`, `GREATER_THAN`, etc.)

#### Outputs
- R11: Print a summary table to the console after every run
- R12: Write a `validation-report.json` to `--output-dir`
- R13: Write a `validation-report.md` to `--output-dir`

#### Exit Codes
- R14: Exit `0` when no violations meet or exceed the `--fail-on` threshold (default: `ERROR`)
- R15: Exit `1` for `ERROR`-level threshold breach
- R16: Exit `2` for `FATAL`-level threshold breach
- R17: Exit `3` for invalid arguments or configuration
- R18: Exit `4` for IO or parse failure

#### CLI Commands
- R19: `validate <input-file> --rules <source> --output-dir <path> [--fail-on <severity>]`
- R20: `summarize <report.json>` — print a summary from an existing JSON report
- R21: Both commands expose `--help` with meaningful descriptions

### Non-Functional
- R22: Findings within a report are ordered deterministically (by record index, then rule id)
- R23: Business logic lives in `core` and `validators` — zero logic in `cli` classes
- R24: Public API is usable without the CLI (see `ValidationEngine.builder()` pattern)
- R25: All tests pass with `./mvnw test` and are deterministic
