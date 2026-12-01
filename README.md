# policy-dq

A standalone CLI tool that validates structured data files (CSV, JSON) against configurable business and data-quality rules, then produces console, JSON, and Markdown reports.

## Quick start

```bash
# Build
./mvnw package -DskipTests

# Validate a CSV file against a YAML rules file
java -jar target/policy-dq-*.jar validate \
  --data src/main/resources/sample-data/customers-invalid.csv \
  --rules src/main/resources/sample-rules/customer-rules.yaml

# Load rules from MCP (start the stub server first)
node mcp/stub-server.js &
java -jar target/policy-dq-*.jar validate \
  --data src/main/resources/sample-data/customers-invalid.csv \
  --rules mcp:customer-rules

# Summarise an existing JSON report
java -jar target/policy-dq-*.jar summarize --report validation-report.json
```

## Commands

### `validate`

| Option | Required | Description |
|--------|----------|-------------|
| `--data` / `-d` | ✓ | Path to CSV or JSON data file |
| `--rules` / `-r` | ✓ | Path to YAML/JSON rules file, or `mcp:<id>` |
| `--fail-on` / `-f` | — | Minimum severity for non-zero exit (default: `ERROR`) |
| `--output-dir` / `-o` | — | Directory for JSON + Markdown reports (default: `.`) |

### `summarize`

| Option | Required | Description |
|--------|----------|-------------|
| `--report` / `-r` | ✓ | Path to a JSON report produced by `validate` |

## Exit codes

| Code | Meaning |
|------|---------|
| 0 | Success, or all violations below threshold |
| 1 | At least one `ERROR` violation at or above threshold |
| 2 | At least one `FATAL` violation |
| 3 | Invalid arguments or configuration |
| 4 | IO or parse failure |

## Rule types

| Type | Required fields | Description |
|------|-----------------|-------------|
| `REQUIRED` | `field` | Field must be present and non-blank |
| `TYPE` | `field`, `expectedType` | Field must parse as the given type (`STRING`, `INTEGER`, `DECIMAL`, `BOOLEAN`, `DATE`, `DATETIME`) |
| `REGEX` | `field`, `pattern` | Field must match the full regex pattern |
| `NUMERIC_RANGE` | `field`, `min?`, `max?` | Numeric field must be within `[min, max]` |
| `UNIQUENESS` | `field` | Field value must be unique across all records |
| `CROSS_FIELD` | `expression` | Expression like `fieldA > fieldB` must hold for each record |

## Rules file format

```yaml
rules:
  - id: required-name
    type: REQUIRED
    field: name
    severity: ERROR        # INFO | WARNING | ERROR | FATAL (default: ERROR)
    message: Name is required
  - id: score-range
    type: NUMERIC_RANGE
    field: score
    min: 0
    max: 100
    severity: WARNING
    message: Score must be between 0 and 100
```

JSON format is also supported (replace the YAML structure with an equivalent JSON object with a `"rules"` key).

## MCP integration

The MCP stub server in `mcp/stub-server.js` serves rules files from `src/main/resources/sample-rules/` over HTTP. Add a file named `<id>.json` to that directory, then reference it with `--rules mcp:<id>`.

```bash
# Start stub server on a custom port
node mcp/stub-server.js 4000
# Set base URL via environment variable
export POLICY_DQ_MCP_URL=http://localhost:4000
```

## Development

```bash
# Run all tests
./mvnw test

# Run tests + Spotless + SpotBugs
./mvnw verify

# Format code
./mvnw spotless:apply
```
