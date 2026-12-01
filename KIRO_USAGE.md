# Kiro Usage

Notes on how Kiro was used to build policy-dq.

## Spec-driven development

The project was built from a Kiro spec located in `.kiro/specs/policy-driven-data-quality-validator/`. The spec consists of three files:

- `requirements.md` — user-facing capabilities and acceptance criteria
- `design.md` — component architecture, data models, interfaces, and correctness properties
- `tasks.md` — 12 task groups with a wave-based dependency graph

Kiro generated the entire source tree from these documents, respecting the module boundaries and naming rules in `.kiro/steering/structure.md`.

## Steering files

Four workspace steering files constrain every Kiro action in this workspace:

| File | Purpose |
|------|---------|
| `error-handling.md` | Exception strategy, exit codes, severity levels |
| `product.md` | Purpose, target user, success criteria |
| `structure.md` | Folder layout, module boundaries, naming rules |
| `tech.md` | Stack, null safety, typing, testing rules |

## Hooks

Three hooks in `.kiro/hooks/` enforce constraints automatically:

- `check-no-logic-in-cli.md` — alerts when business logic leaks into the `cli/` package
- `enforce-validator-registration.md` — alerts when a new `Validator` subclass is not registered in `ValidatorRegistry`
- `run-tests-after-task.md` — runs `./mvnw test` after each task group is marked complete

## MCP

The MCP rule source (`mcp/stub-server.js`) enables rules to be served over HTTP. Configure the base URL with the `POLICY_DQ_MCP_URL` environment variable. The integration test for MCP (`ValidateCommandIntegrationTest`) uses a mock `McpClient` rather than a live server, so no Node.js process is required to run the test suite.

## Reproducing the build

```bash
# From the workspace root
./mvnw test          # run unit + integration tests
./mvnw verify        # also runs Spotless check and SpotBugs
./mvnw package       # build the fat JAR
```
