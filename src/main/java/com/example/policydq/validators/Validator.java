package com.example.policydq.validators;

import com.example.policydq.core.Dataset;
import com.example.policydq.core.ValidationFinding;
import com.example.policydq.models.PolicyRule;
import com.example.policydq.models.RuleDefinition;
import java.util.List;

/**
 * Evaluates one rule against an entire dataset and returns all findings.
 *
 * @param <R> the concrete {@link RuleDefinition} subtype this validator handles
 */
public interface Validator<R extends RuleDefinition> {

    /**
     * Validates {@code dataset} against {@code rule}.
     *
     * @param dataset the data to validate
     * @param rule    the rule to apply, with its severity and message
     * @return list of findings; empty when every record passes; never null
     */
    List<ValidationFinding> validate(Dataset dataset, PolicyRule rule, R definition);
}
