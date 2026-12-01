package com.example.policydq.models;

/** Enumeration of every supported rule type. */
public enum RuleType {
    REQUIRED,
    TYPE,
    REGEX,
    NUMERIC_RANGE,
    UNIQUENESS,
    CROSS_FIELD
}
