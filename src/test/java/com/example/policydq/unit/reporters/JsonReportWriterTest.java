package com.example.policydq.unit.reporters;

import static org.junit.jupiter.api.Assertions.*;

import com.example.policydq.core.ValidationFinding;
import com.example.policydq.core.ValidationResult;
import com.example.policydq.models.Severity;
import com.example.policydq.reporters.JsonReportWriter;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.StringWriter;
import java.util.List;
import org.junit.jupiter.api.Test;

class JsonReportWriterTest {

    private final JsonReportWriter writer = new JsonReportWriter();
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void noFindingsProducesZeroTotalFindings() throws Exception {
        ValidationResult result = new ValidationResult(List.of(), 5);
        JsonNode json = write(result);

        assertEquals(5, json.get("recordCount").asInt());
        assertEquals(0, json.get("totalFindings").asInt());
        assertEquals("NONE", json.get("worstSeverity").asText());
        assertTrue(json.get("findings").isEmpty());
    }

    @Test
    void findingFieldsArePresent() throws Exception {
        ValidationFinding finding = new ValidationFinding(2, "req-name", "name", Severity.ERROR, "Name required");
        ValidationResult result = new ValidationResult(List.of(finding), 3);
        JsonNode json = write(result);

        JsonNode first = json.get("findings").get(0);
        assertEquals(2, first.get("recordIndex").asInt());
        assertEquals("req-name", first.get("ruleId").asText());
        assertEquals("name", first.get("field").asText());
        assertEquals("ERROR", first.get("severity").asText());
        assertEquals("Name required", first.get("message").asText());
    }

    @Test
    void outputIsDeterministicAcrossRuns() throws Exception {
        ValidationFinding finding = new ValidationFinding(1, "r1", "f1", Severity.WARNING, "warn");
        ValidationResult result = new ValidationResult(List.of(finding), 1);

        String first = writeToString(result);
        String second = writeToString(result);
        assertEquals(first, second);
    }

    @Test
    void worstSeverityReflectsHighestFinding() throws Exception {
        ValidationResult result = new ValidationResult(
                List.of(
                        new ValidationFinding(1, "r1", "f1", Severity.WARNING, "w"),
                        new ValidationFinding(2, "r2", "f2", Severity.FATAL, "f")),
                2);
        JsonNode json = write(result);
        assertEquals("FATAL", json.get("worstSeverity").asText());
    }

    private JsonNode write(ValidationResult result) throws Exception {
        return mapper.readTree(writeToString(result));
    }

    private String writeToString(ValidationResult result) throws Exception {
        StringWriter sw = new StringWriter();
        writer.write(result, sw);
        return sw.toString();
    }
}
