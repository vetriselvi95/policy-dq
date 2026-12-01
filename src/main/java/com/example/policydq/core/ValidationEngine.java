package com.example.policydq.core;

import com.example.policydq.models.PolicyRule;
import com.example.policydq.validators.ValidatorRegistry;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Orchestrates a full validation run: apply every rule to every record,
 * collect all findings, sort them by {@code (recordIndex, ruleId)}, and
 * return a {@link ValidationResult}.
 *
 * <p>Obtain an instance through the {@link Builder}.
 */
public final class ValidationEngine {

    private static final Logger log = LoggerFactory.getLogger(ValidationEngine.class);

    private final ValidatorRegistry registry;

    private ValidationEngine(Builder builder) {
        this.registry = Objects.requireNonNull(builder.registry, "registry must not be null");
    }

    /**
     * Validates {@code dataset} against each rule in {@code rules}.
     * Every rule is evaluated against every record; no rule is silently skipped.
     *
     * @param dataset the data to validate
     * @param rules   the ordered list of rules to apply
     * @return a sorted, immutable {@link ValidationResult}
     */
    public ValidationResult validate(Dataset dataset, List<PolicyRule> rules) {
        Objects.requireNonNull(dataset, "dataset must not be null");
        Objects.requireNonNull(rules, "rules must not be null");

        log.debug("Starting validation: {} records, {} rules", dataset.size(), rules.size());

        List<ValidationFinding> allFindings = new ArrayList<>();

        for (PolicyRule rule : rules) {
            List<ValidationFinding> findings = registry.validate(dataset, rule);
            allFindings.addAll(findings);
            log.debug("Rule '{}' produced {} findings", rule.id(), findings.size());
        }

        // Sort: (recordIndex, ruleId) for determinism
        allFindings.sort(
                Comparator.comparingInt(ValidationFinding::recordIndex).thenComparing(ValidationFinding::ruleId));

        log.debug("Validation complete: {} total findings", allFindings.size());

        return new ValidationResult(allFindings, dataset.size());
    }

    // -------------------------------------------------------------------------
    // Builder
    // -------------------------------------------------------------------------

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private ValidatorRegistry registry;

        private Builder() {}

        public Builder registry(ValidatorRegistry registry) {
            this.registry = registry;
            return this;
        }

        public ValidationEngine build() {
            if (registry == null) {
                registry = new ValidatorRegistry();
            }
            return new ValidationEngine(this);
        }
    }
}
