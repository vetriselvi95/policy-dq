package com.example.policydq.unit.validators;

import static org.junit.jupiter.api.Assertions.*;

import com.example.policydq.core.DataRecord;
import com.example.policydq.core.Dataset;
import com.example.policydq.core.ValidationFinding;
import com.example.policydq.models.PolicyRule;
import com.example.policydq.models.RuleDefinition.CrossFieldRule;
import com.example.policydq.models.Severity;
import com.example.policydq.validators.CrossFieldValidator;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CrossFieldValidatorTest {

    private final CrossFieldValidator validator = new CrossFieldValidator();

    @Test
    void greaterThanPassesWhenLeftHigher() {
        Dataset dataset = datasetOf("10", "5");
        assertTrue(run(dataset, "left > right").isEmpty());
    }

    @Test
    void greaterThanFailsWhenLeftLower() {
        Dataset dataset = datasetOf("3", "5");
        assertEquals(1, run(dataset, "left > right").size());
    }

    @Test
    void equalityPassesWhenSame() {
        Dataset dataset = datasetOf("42", "42");
        assertTrue(run(dataset, "left == right").isEmpty());
    }

    @Test
    void inequalityFailsWhenSame() {
        Dataset dataset = datasetOf("42", "42");
        assertEquals(1, run(dataset, "left != right").size());
    }

    @Test
    void nullLeftFieldIsSkipped() {
        Map<String, String> fields = new java.util.LinkedHashMap<>();
        fields.put("left", null);
        fields.put("right", "5");
        Dataset dataset = new Dataset(List.of(new DataRecord(1, fields)));
        assertTrue(run(dataset, "left > right").isEmpty());
    }

    @Test
    void unsupportedOperatorThrowsIllegalArgument() {
        Dataset dataset = datasetOf("1", "2");
        assertThrows(IllegalArgumentException.class, () -> run(dataset, "left LIKE right"));
    }

    private Dataset datasetOf(String left, String right) {
        return new Dataset(List.of(new DataRecord(1, Map.of("left", left, "right", right))));
    }

    private List<ValidationFinding> run(Dataset dataset, String expression) {
        CrossFieldRule def = new CrossFieldRule("cross-rule", expression);
        PolicyRule rule = new PolicyRule("cross-rule", Severity.ERROR, "Cross-field check failed", def);
        return validator.validate(dataset, rule, def);
    }
}
