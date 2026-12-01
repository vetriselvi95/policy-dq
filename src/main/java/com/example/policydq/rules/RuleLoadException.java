package com.example.policydq.rules;

/**
 * Thrown when a rules file cannot be read or is structurally invalid.
 * Callers must catch this and exit with code 4.
 */
public class RuleLoadException extends Exception {

    private final String source;

    public RuleLoadException(String source, String message) {
        super(message);
        this.source = source;
    }

    public RuleLoadException(String source, String message, Throwable cause) {
        super(message, cause);
        this.source = source;
    }

    public String source() {
        return source;
    }
}
