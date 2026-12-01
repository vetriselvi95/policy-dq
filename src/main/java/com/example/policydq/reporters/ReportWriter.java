package com.example.policydq.reporters;

import com.example.policydq.core.ValidationResult;
import java.io.IOException;
import java.io.Writer;

/**
 * Writes a {@link ValidationResult} to an output stream.
 * Implementations must not modify the result.
 */
public interface ReportWriter {

    /**
     * Writes the report to {@code out}.
     *
     * @param result the validation result to report
     * @param out    the destination writer
     * @throws IOException on write failure
     */
    void write(ValidationResult result, Writer out) throws IOException;
}
