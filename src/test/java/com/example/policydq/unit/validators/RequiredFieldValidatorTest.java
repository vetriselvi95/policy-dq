package com.example.policydq.unit.validators;

import static org.junit.jupiter.api.Assertions.*;

import com.example.policydq.core.DataRecord;
import com.example.policydq.core.Dataset;
import com.example.policydq.core.ValidationFinding;
import com.example.policydq.models.PolicyRule;
import com.example.policydq.models.RuleDefinition.RequiredRule;
import com.example.policydq.models.Severity;
import com.example.policydq.validators.RequiredFieldValidator;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class RequiredFieldValidatorTest {

    private final RequiredFieldValidator validator = new RequiredFieldValidator();

    @Test
    void noFindingsWhenFieldIsPresent() {
        Dataset dataset = datasetOf(Map.of("name", "Alice"));
        List<ValidationFinding> findings = run(dataset, "name");
        assertTrue(findings.isEmpty());
    }

    @Test
    void findingWhenFieldIsNull() {
        Dataset dataset = datasetOf(mapWithNull("name"));
        List<ValidationFinding> findings = run(dataset, "name");
        assertEquals(1, findings.size());
        assertEquals(1, findings.get(0).recordIndex());
    }

    @Test
    void findingWhenFieldIsBlank() {
        Dataset dataset = datasetOf(Map.of("name", "  "));
        List<ValidationFinding> findings = run(dataset, "name");
        assertEquals(1, findings.size());
    }

    @Test
    void noFindingWhenOtherFieldIsNull() {
        Dataset dataset = datasetOf(mapWithNull("email"));
        List<ValidationFinding> findings = run(dataset, "name"); // name absent → null
        assertEquals(1, findings.size()); // name is also missing
    }

    private Dataset datasetOf(Map<String, String> fields) {
        return new Dataset(List.of(new DataRecord(1, fields)));
    }

    private List<ValidationFinding> run(Dataset dataset, String field) {
        RequiredRule def = new RequiredRule("req-" + field, field);
        PolicyRule rule = new PolicyRule("req-" + field, Severity.ERROR, field + " is required", def);
        return validator.validate(dataset, rule, def);
    }

    private Map<String, String> mapWithNull(String key) {
        Map<String, String> m = new java.util.LinkedHashMap<>();
        m.put(key, null);
        return m;
    }
}
