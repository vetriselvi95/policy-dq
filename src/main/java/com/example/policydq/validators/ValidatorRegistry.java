package com.example.policydq.validators;

import com.example.policydq.core.Dataset;
import com.example.policydq.core.ValidationFinding;
import com.example.policydq.models.PolicyRule;
import com.example.policydq.models.RuleDefinition;
import com.example.policydq.models.RuleType;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Maps each {@link RuleType} to its {@link Validator} and dispatches validation calls.
 * Throws {@link IllegalArgumentException} at construction if a type has no registered validator.
 */
@SuppressWarnings({"rawtypes", "unchecked"})
public class ValidatorRegistry {

    private final Map<RuleType, Validator> validators;

    public ValidatorRegistry() {
        validators = new EnumMap<>(RuleType.class);
        validators.put(RuleType.REQUIRED, new RequiredFieldValidator());
        validators.put(RuleType.TYPE, new TypeValidator());
        validators.put(RuleType.REGEX, new RegexValidator());
        validators.put(RuleType.NUMERIC_RANGE, new NumericRangeValidator());
        validators.put(RuleType.UNIQUENESS, new UniquenessValidator());
        validators.put(RuleType.CROSS_FIELD, new CrossFieldValidator());
    }

    /**
     * Dispatches a rule to its validator and returns all findings.
     *
     * @throws IllegalArgumentException if no validator is registered for the rule's type
     */
    public List<ValidationFinding> validate(Dataset dataset, PolicyRule rule) {
        Objects.requireNonNull(dataset, "dataset must not be null");
        Objects.requireNonNull(rule, "rule must not be null");

        RuleDefinition definition = rule.definition();
        RuleType type = definition.ruleType();
        Validator validator = validators.get(type);

        if (validator == null) {
            throw new IllegalArgumentException("No validator registered for rule type: " + type);
        }

        return validator.validate(dataset, rule, definition);
    }
}
