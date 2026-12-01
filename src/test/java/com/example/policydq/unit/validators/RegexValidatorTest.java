package com.example.policydq.unit.validators;

import static org.junit.jupiter.api.Assertions.*;

import com.example.policydq.core.DataRecord;
import com.example.policydq.core.Dataset;
import com.example.policydq.core.ValidationFinding;
import com.example.policydq.models.PolicyRule;
import com.example.policydq.models.RuleDefinition.RegexRule;
import com.example.policydq.models.Severity;
import com.example.policydq.validators.RegexValidator;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class RegexValidatorTest {

    private final RegexValidator validator = new RegexValidator();
    private static final String EMAIL_PATTERN = "^[\\w.+-]+@[\\w-]+\\.[\\w.]+$";

    @Test
    void matchingValueProducesNoFindings() {
        assertTrue(run("user@example.com", EMAIL_PATTERN).isEmpty());
    }

    @Test
    void nonMatchingValueProducesOneFinding() {
        List<ValidationFinding> findings = run("not-an-email", EMAIL_PATTERN);
        assertEquals(1, findings.size());
        assertTrue(findings.get(0).message().contains("not-an-email"));
    }

    @Test
    void nullFieldIsSkipped() {
        Map<String, String> fields = new java.util.LinkedHashMap<>();
        fields.put("email", null);
        Dataset dataset = new Dataset(List.of(new DataRecord(1, fields)));
        RegexRule def = new RegexRule("regex-email", "email", EMAIL_PATTERN);
        PolicyRule rule = new PolicyRule("regex-email", Severity.ERROR, "Invalid email", def);
        assertTrue(validator.validate(dataset, rule, def).isEmpty());
    }

    @Test
    void invalidPatternThrowsIllegalArgument() {
        Dataset dataset = new Dataset(List.of(new DataRecord(1, Map.of("field", "value"))));
        RegexRule def = new RegexRule("bad-regex", "field", "[unclosed");
        PolicyRule rule = new PolicyRule("bad-regex", Severity.ERROR, "fail", def);
        assertThrows(IllegalArgumentException.class, () -> validator.validate(dataset, rule, def));
    }

    private List<ValidationFinding> run(String value, String pattern) {
        Dataset dataset = new Dataset(List.of(new DataRecord(1, Map.of("email", value))));
        RegexRule def = new RegexRule("regex-rule", "email", pattern);
        PolicyRule rule = new PolicyRule("regex-rule", Severity.ERROR, "Regex check failed", def);
        return validator.validate(dataset, rule, def);
    }
}
