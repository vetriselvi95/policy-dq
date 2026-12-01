# Tech

## Stack
- Java 21
- Maven 3.9+ with Maven Wrapper (`mvnw`)
- JUnit 5 via Maven Surefire
- Jackson (`jackson-databind`, `jackson-dataformat-yaml`, `jackson-datatype-jsr310`)
- Picocli for CLI
- SLF4J + Logback for logging
- OpenCSV for CSV parsing

## Null Safety
- Never return `null` from public API methods; use `Optional<T>` at API boundaries where absence is meaningful
- Use `Objects.requireNonNull` in constructors
- Annotate with `@NonNull` / `@Nullable` (Jakarta or JetBrains) on public method signatures

## Typing
- No raw generic types
- Prefer Java records for immutable value objects
- Use sealed interfaces for closed hierarchies (e.g. `RuleDefinition`, `ValidationFinding`)
- Explicit types on all public APIs — no `var` on public signatures

## Dependency Policy
- Only add a dependency if it replaces meaningful boilerplate
- No Spring, no Quarkus — this is a standalone CLI tool
- Prefer widely-used, well-maintained libraries

## Static Analysis & Formatting
- Spotless with Palantir Java Format for consistent style
- SpotBugs for defect detection
- Both are bound to the `verify` lifecycle phase

## Testing
- Unit tests in `src/test/java/.../unit/`
- Integration tests in `src/test/java/.../integration/`
- Each test class has a single clear responsibility
- No `Thread.sleep` in tests; use deterministic inputs
