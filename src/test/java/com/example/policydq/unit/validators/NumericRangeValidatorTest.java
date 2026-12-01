package com.example.policydq.unit.validators;

import static org.junit.jupiter.api.Assertions.*;

import com.example.policydq.core.DataRecord;
import com.example.policydq.core.Dataset;
import com.example.policydq.core.ValidationFinding;
import com.example.policydq.models.PolicyRule;
import com.example.policydq.models.RuleDefinition.NumericRangeRule;
import com.example.policydq.models.Severity;
import com.example.policydq.validators.NumericRangeValidator;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class NumericRangeValidatorTest {

    private final NumericRangeValidator validator = new NumericRangeValidator();

    @Test
    void valueInRangeProducesNoFindings() {
        assertTrue(run("50", 0.0, 100.0).isEmpty());
    }

    @Test
    void valueBelowMinProducesOneFinding() {
        assertEquals(1, run("-1", 0.0, 100.0).size());
    }

    @Test
    void valueAboveMaxProducesOneFinding() {
        assertEquals(1, run("101", 0.0, 100.0).size());
    }

    @Test
    void boundaryValuesAreInclusive() {
        assertTrue(run("0", 0.0, 100.0).isEmpty());
        assertTrue(run("100", 0.0, 100.0).isEmpty());
    }

    @Test
    void noMinAllowsNegative() {
        assertTrue(run("-999", null, 100.0).isEmpty());
    }

    @Test
    void noMaxAllowsLarge() {
        assertTrue(run("999999", 0.0, null).isEmpty());
    }

    @Test
    void nonNumericValueProducesOneFinding() {
        assertEquals(1, run("not-a-number", 0.0, 100.0).size());
    }

    @Test
    void nullFieldIsSkipped() {
        Map<String, String> fields = new java.util.LinkedHashMap<>();
        fields.put("score", null);
        Dataset dataset = new Dataset(List.of(new DataRecord(1, fields)));
        NumericRangeRule def = new NumericRangeRule("range", "score", 0.0, 100.0);
        PolicyRule rule = new PolicyRule("range", Severity.ERROR, "Out of range", def);
        assertTrue(validator.validate(dataset, rule, def).isEmpty());
    }

    private List<ValidationFinding> run(String value, Double min, Double max) {
        Dataset dataset = new Dataset(List.of(new DataRecord(1, Map.of("score", value))));
        NumericRangeRule def = new NumericRangeRule("range-rule", "score", min, max);
        PolicyRule rule = new PolicyRule("range-rule", Severity.ERROR, "Score out of range", def);
        return validator.validate(dataset, rule, def);
    }
}
