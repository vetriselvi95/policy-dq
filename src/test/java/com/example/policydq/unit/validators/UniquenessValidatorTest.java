package com.example.policydq.unit.validators;

import static org.junit.jupiter.api.Assertions.*;

import com.example.policydq.core.DataRecord;
import com.example.policydq.core.Dataset;
import com.example.policydq.core.ValidationFinding;
import com.example.policydq.models.PolicyRule;
import com.example.policydq.models.RuleDefinition.UniquenessRule;
import com.example.policydq.models.Severity;
import com.example.policydq.validators.UniquenessValidator;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class UniquenessValidatorTest {

    private final UniquenessValidator validator = new UniquenessValidator();

    @Test
    void allUniqueProducesNoFindings() {
        Dataset dataset = datasetOf("1", "2", "3");
        assertTrue(run(dataset).isEmpty());
    }

    @Test
    void duplicateProducesOneFinding() {
        Dataset dataset = datasetOf("1", "2", "1");
        List<ValidationFinding> findings = run(dataset);
        assertEquals(1, findings.size());
        assertEquals(3, findings.get(0).recordIndex());
    }

    @Test
    void multipleDuplicatesEachProduceFinding() {
        Dataset dataset = datasetOf("1", "1", "1");
        List<ValidationFinding> findings = run(dataset);
        assertEquals(2, findings.size()); // records 2 and 3 duplicate record 1
    }

    @Test
    void nullFieldIsSkipped() {
        List<DataRecord> records = List.of(new DataRecord(1, mapWithNull("id")), new DataRecord(2, mapWithNull("id")));
        Dataset dataset = new Dataset(records);
        assertTrue(run(dataset).isEmpty());
    }

    private Dataset datasetOf(String... ids) {
        List<DataRecord> records = new java.util.ArrayList<>();
        for (int i = 0; i < ids.length; i++) {
            records.add(new DataRecord(i + 1, Map.of("id", ids[i])));
        }
        return new Dataset(records);
    }

    private List<ValidationFinding> run(Dataset dataset) {
        UniquenessRule def = new UniquenessRule("unique-id", "id");
        PolicyRule rule = new PolicyRule("unique-id", Severity.ERROR, "Id must be unique", def);
        return validator.validate(dataset, rule, def);
    }

    private Map<String, String> mapWithNull(String key) {
        Map<String, String> m = new java.util.LinkedHashMap<>();
        m.put(key, null);
        return m;
    }
}
