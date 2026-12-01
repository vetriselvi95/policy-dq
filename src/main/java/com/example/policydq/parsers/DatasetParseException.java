package com.example.policydq.parsers;

/**
 * Thrown when a dataset file cannot be read or its format is invalid.
 * Callers must catch this and exit with code 4.
 */
public class DatasetParseException extends Exception {

    private final String filePath;

    public DatasetParseException(String filePath, String message) {
        super(message);
        this.filePath = filePath;
    }

    public DatasetParseException(String filePath, String message, Throwable cause) {
        super(message, cause);
        this.filePath = filePath;
    }

    public String filePath() {
        return filePath;
    }
}
