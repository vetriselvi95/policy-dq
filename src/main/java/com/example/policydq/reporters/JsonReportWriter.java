package com.example.policydq.reporters;

import com.example.policydq.core.ValidationFinding;
import com.example.policydq.core.ValidationResult;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.IOException;
import java.io.Writer;
import java.util.List;

/**
 * Serialises {@link ValidationResult} to JSON with a fixed field order,
 * ensuring deterministic output across runs.
 */
public class JsonReportWriter implements ReportWriter {

    private final ObjectMapper mapper;

    public JsonReportWriter() {
        this.mapper = new ObjectMapper()
                .enable(SerializationFeature.INDENT_OUTPUT)
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Override
    public void write(ValidationResult result, Writer out) throws IOException {
        JsonReport report = new JsonReport(
                result.recordCount(),
                result.findings().size(),
                result.worstSeverity().map(Enum::name).orElse("NONE"),
                result.findings().stream().map(this::toDto).toList());
        mapper.writeValue(out, report);
    }

    private FindingDto toDto(ValidationFinding f) {
        return new FindingDto(
                f.recordIndex(), f.ruleId(), f.field(), f.severity().name(), f.message());
    }

    // DTO records with stable JSON field order

    @JsonPropertyOrder({"recordCount", "totalFindings", "worstSeverity", "findings"})
    record JsonReport(int recordCount, int totalFindings, String worstSeverity, List<FindingDto> findings) {}

    @JsonPropertyOrder({"recordIndex", "ruleId", "field", "severity", "message"})
    record FindingDto(int recordIndex, String ruleId, String field, String severity, String message) {}
}
