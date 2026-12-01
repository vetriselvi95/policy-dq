package com.example.policydq.core;

import com.example.policydq.models.Severity;
import java.util.Objects;

/**
 * A single violation produced by a validator. Findings are data, not exceptions.
 *
 * <p>Sort order: {@code (recordIndex, ruleId)} — enforced by {@link ValidationEngine}.
 */
public record ValidationFinding(int recordIndex, String ruleId, String field, Severity severity, String message) {

    public ValidationFinding {
        Objects.requireNonNull(ruleId, "ruleId must not be null");
        Objects.requireNonNull(field, "field must not be null");
        Objects.requireNonNull(severity, "severity must not be null");
        Objects.requireNonNull(message, "message must not be null");
    }
}
