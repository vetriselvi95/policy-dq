package com.example.policydq.unit.core;

import static org.junit.jupiter.api.Assertions.*;

import com.example.policydq.core.DataRecord;
import com.example.policydq.core.Dataset;
import com.example.policydq.core.ValidationEngine;
import com.example.policydq.core.ValidationResult;
import com.example.policydq.models.PolicyRule;
import com.example.policydq.models.RuleDefinition.RequiredRule;
import com.example.policydq.models.RuleDefinition.UniquenessRule;
import com.example.policydq.models.Severity;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ValidationEngineTest {

    private final ValidationEngine engine = ValidationEngine.builder().build();

    @Test
    void emptyDatasetProducesNoFindings() {
        ValidationResult result = engine.validate(new Dataset(List.of()), List.of());
        assertTrue(result.findings().isEmpty());
        assertEquals(0, result.recordCount());
    }

    @Test
    void requiredRuleFlagsNullField() {
        Dataset dataset = new Dataset(List.of(new DataRecord(1, mapWithNull("name"))));

        PolicyRule rule =
                new PolicyRule("req-name", Severity.ERROR, "Name required", new RequiredRule("req-name", "name"));

        ValidationResult result = engine.validate(dataset, List.of(rule));
        assertEquals(1, result.findings().size());
    }

    @Test
    void findingsAreSortedByRecordIndexThenRuleId() {
        Dataset dataset = new Dataset(List.of(
                new DataRecord(1, mapWithNull("name")),
                new DataRecord(2, mapWithNull("name")),
                new DataRecord(3, Map.of("name", ""))));

        PolicyRule req =
                new PolicyRule("aaa-req", Severity.ERROR, "Name required", new RequiredRule("aaa-req", "name"));
        PolicyRule uniq =
                new PolicyRule("bbb-uniq", Severity.ERROR, "Id unique", new UniquenessRule("bbb-uniq", "name"));

        ValidationResult result = engine.validate(dataset, List.of(uniq, req));

        // Findings from both rules; sorted by (recordIndex, ruleId)
        for (int i = 1; i < result.findings().size(); i++) {
            var prev = result.findings().get(i - 1);
            var curr = result.findings().get(i);
            int cmp = Integer.compare(prev.recordIndex(), curr.recordIndex());
            if (cmp == 0) {
                assertTrue(
                        prev.ruleId().compareTo(curr.ruleId()) <= 0,
                        "Within same record, findings must be sorted by ruleId");
            } else {
                assertTrue(cmp < 0, "Findings must be sorted by recordIndex");
            }
        }
    }

    @Test
    void recordCountMatchesDatasetSize() {
        Dataset dataset = new Dataset(List.of(
                new DataRecord(1, Map.of("id", "1")),
                new DataRecord(2, Map.of("id", "2")),
                new DataRecord(3, Map.of("id", "3"))));

        ValidationResult result = engine.validate(dataset, List.of());
        assertEquals(3, result.recordCount());
    }

    private Map<String, String> mapWithNull(String key) {
        Map<String, String> m = new java.util.LinkedHashMap<>();
        m.put(key, null);
        return m;
    }
}
