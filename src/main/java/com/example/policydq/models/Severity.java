package com.example.policydq.models;

/**
 * Ordered severity levels for validation findings.
 * INFO < WARNING < ERROR < FATAL
 */
public enum Severity {
    INFO,
    WARNING,
    ERROR,
    FATAL;

    /** Returns true if this severity is at or above the given threshold. */
    public boolean isAtLeast(Severity threshold) {
        return this.ordinal() >= threshold.ordinal();
    }
}
