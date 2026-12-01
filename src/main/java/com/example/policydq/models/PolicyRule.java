package com.example.policydq.models;

import java.util.Objects;

/**
 * Wraps a {@link RuleDefinition} with execution metadata: id, severity, and
 * a human-readable message template used in findings.
 */
public record PolicyRule(String id, Severity severity, String message, RuleDefinition definition) {

    public PolicyRule {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(severity, "severity must not be null");
        Objects.requireNonNull(message, "message must not be null");
        Objects.requireNonNull(definition, "definition must not be null");
    }
}
