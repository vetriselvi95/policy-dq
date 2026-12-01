# Product

## Purpose
policy-dq validates structured data files (CSV, JSON) against configurable business and data-quality rules, then produces human- and machine-readable reports.

## Target User
Data engineers and QA teams who need repeatable, auditable data validation without writing one-off scripts.

## Primary Use Case
Run `policy-dq validate` against an input file and a rules file before a data pipeline stage. Fail the pipeline when violations exceed a configured severity threshold.

## Success Criteria
- All six rule types (required, type, regex, numeric range, uniqueness, cross-field) are enforced correctly.
- Console, JSON, and Markdown reports are produced on every run.
- Exit code reflects the worst violation severity found.
- Rules can be loaded from a local file or an MCP source interchangeably.
- Tests are deterministic and pass with `./mvnw test`.
