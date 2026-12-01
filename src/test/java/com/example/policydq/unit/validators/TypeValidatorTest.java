package com.example.policydq.unit.validators;

import static org.junit.jupiter.api.Assertions.*;

import com.example.policydq.core.DataRecord;
import com.example.policydq.core.Dataset;
import com.example.policydq.core.ValidationFinding;
import com.example.policydq.models.FieldType;
import com.example.policydq.models.PolicyRule;
import com.example.policydq.models.RuleDefinition.TypeRule;
import com.example.policydq.models.Severity;
import com.example.policydq.validators.TypeValidator;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class TypeValidatorTest {

    private final TypeValidator validator = new TypeValidator();

    @Test
    void integerPassesForNumericString() {
        assertTrue(run("42", FieldType.INTEGER).isEmpty());
    }

    @Test
    void integerFailsForAlpha() {
        assertEquals(1, run("abc", FieldType.INTEGER).size());
    }

    @Test
    void decimalPassesForDouble() {
        assertTrue(run("3.14", FieldType.DECIMAL).isEmpty());
    }

    @Test
    void booleanPassesForTrue() {
        assertTrue(run("true", FieldType.BOOLEAN).isEmpty());
        assertTrue(run("false", FieldType.BOOLEAN).isEmpty());
    }

    @Test
    void booleanFailsForOne() {
        assertEquals(1, run("1", FieldType.BOOLEAN).size());
    }

    @Test
    void datePassesForIsoDate() {
        assertTrue(run("2024-01-15", FieldType.DATE).isEmpty());
    }

    @Test
    void dateFailsForBadFormat() {
        assertEquals(1, run("15-01-2024", FieldType.DATE).size());
    }

    @Test
    void nullFieldIsSkipped() {
        Map<String, String> fields = new java.util.LinkedHashMap<>();
        fields.put("age", null);
        Dataset dataset = new Dataset(List.of(new DataRecord(1, fields)));
        TypeRule def = new TypeRule("type-age", "age", FieldType.INTEGER);
        PolicyRule rule = new PolicyRule("type-age", Severity.ERROR, "Age must be integer", def);
        assertTrue(validator.validate(dataset, rule, def).isEmpty());
    }

    private List<ValidationFinding> run(String value, FieldType fieldType) {
        Dataset dataset = new Dataset(List.of(new DataRecord(1, Map.of("field", value))));
        TypeRule def = new TypeRule("type-rule", "field", fieldType);
        PolicyRule rule = new PolicyRule("type-rule", Severity.ERROR, "Type check failed", def);
        return validator.validate(dataset, rule, def);
    }
}
