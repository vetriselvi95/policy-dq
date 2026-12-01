package com.example.policydq.unit.reporters;

import static org.junit.jupiter.api.Assertions.*;

import com.example.policydq.core.ValidationFinding;
import com.example.policydq.core.ValidationResult;
import com.example.policydq.models.Severity;
import com.example.policydq.reporters.MarkdownReportWriter;
import java.io.StringWriter;
import java.util.List;
import org.junit.jupiter.api.Test;

class MarkdownReportWriterTest {

    private final MarkdownReportWriter writer = new MarkdownReportWriter();

    @Test
    void containsHeaderWhenNoFindings() throws Exception {
        String output = write(new ValidationResult(List.of(), 5));
        assertTrue(output.contains("No violations found"));
    }

    @Test
    void containsTableHeaderForFindings() throws Exception {
        ValidationResult result = new ValidationResult(
                List.of(new ValidationFinding(1, "req-name", "name", Severity.ERROR, "Name required")), 1);
        String output = write(result);

        assertTrue(output.contains("| Row |"));
        assertTrue(output.contains("| Severity |"));
        assertTrue(output.contains("req-name"));
    }

    @Test
    void pipeCharactersInMessagesAreEscaped() throws Exception {
        ValidationFinding finding = new ValidationFinding(1, "r1", "f1", Severity.ERROR, "value|is|bad");
        String output = write(new ValidationResult(List.of(finding), 1));

        // Pipes within message cell should be escaped
        assertTrue(output.contains("value\\|is\\|bad"));
    }

    @Test
    void outputIsDeterministic() throws Exception {
        ValidationResult result =
                new ValidationResult(List.of(new ValidationFinding(1, "r1", "f1", Severity.INFO, "info")), 1);
        assertEquals(write(result), write(result));
    }

    private String write(ValidationResult result) throws Exception {
        StringWriter sw = new StringWriter();
        writer.write(result, sw);
        return sw.toString();
    }
}
