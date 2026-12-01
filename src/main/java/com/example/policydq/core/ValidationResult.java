package com.example.policydq.core;

import com.example.policydq.models.Severity;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * The complete, sorted output of a validation run.
 *
 * <p>Findings are ordered by {@code (recordIndex, ruleId)} and are immutable after construction.
 */
public record ValidationResult(List<ValidationFinding> findings, int recordCount) {

    public ValidationResult {
        Objects.requireNonNull(findings, "findings must not be null");
        // Defensive sort: engine should already sort, but guard against external construction
        findings = findings.stream()
                .sorted(Comparator.comparingInt(ValidationFinding::recordIndex)
                        .thenComparing(ValidationFinding::ruleId))
                .toList();
        findings = Collections.unmodifiableList(findings);
    }

    /** Returns the highest severity found, or empty if there are no findings. */
    public Optional<Severity> worstSeverity() {
        return findings.stream().map(ValidationFinding::severity).max(Comparator.comparingInt(Severity::ordinal));
    }

    public boolean hasFindings() {
        return !findings.isEmpty();
    }
}
