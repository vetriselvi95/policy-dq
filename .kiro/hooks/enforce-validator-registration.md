# Hook: Enforce Validator Registration

**Trigger:** after-file-save (src/main/java/**/validators/*.java)

## Instruction
When a new `*Validator.java` file is saved under the `validators/` package (excluding `Validator.java` itself and `ValidatorRegistry.java`):

1. Check whether `ValidatorRegistry.java` contains a registration entry for the new validator.
2. If the entry is missing, warn: "Validator `<ClassName>` was added but is not registered in `ValidatorRegistry`. Add it before the task is considered complete."
3. If the entry is present, confirm silently.
