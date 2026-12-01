package com.example.policydq.models;

import org.jetbrains.annotations.Nullable;

/**
 * Sealed hierarchy of rule definitions — one subtype per rule type.
 * Pattern-match exhaustively against this hierarchy; never use instanceof chains.
 */
public sealed interface RuleDefinition
        permits RuleDefinition.RequiredRule,
                RuleDefinition.TypeRule,
                RuleDefinition.RegexRule,
                RuleDefinition.NumericRangeRule,
                RuleDefinition.UniquenessRule,
                RuleDefinition.CrossFieldRule {

    /** The rule type tag, used by {@link com.example.policydq.validators.ValidatorRegistry}. */
    RuleType ruleType();

    // -------------------------------------------------------------------------
    // Subtypes
    // -------------------------------------------------------------------------

    record RequiredRule(String id, String field) implements RuleDefinition {
        public RuleType ruleType() {
            return RuleType.REQUIRED;
        }
    }

    record TypeRule(String id, String field, FieldType expectedType) implements RuleDefinition {
        public RuleType ruleType() {
            return RuleType.TYPE;
        }
    }

    record RegexRule(String id, String field, String pattern) implements RuleDefinition {
        public RuleType ruleType() {
            return RuleType.REGEX;
        }
    }

    record NumericRangeRule(String id, String field, @Nullable Double min, @Nullable Double max)
            implements RuleDefinition {
        public RuleType ruleType() {
            return RuleType.NUMERIC_RANGE;
        }
    }

    record UniquenessRule(String id, String field) implements RuleDefinition {
        public RuleType ruleType() {
            return RuleType.UNIQUENESS;
        }
    }

    record CrossFieldRule(String id, String expression) implements RuleDefinition {
        public RuleType ruleType() {
            return RuleType.CROSS_FIELD;
        }
    }
}
