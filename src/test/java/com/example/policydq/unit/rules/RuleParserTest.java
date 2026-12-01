package com.example.policydq.unit.rules;

import static org.junit.jupiter.api.Assertions.*;

import com.example.policydq.models.FieldType;
import com.example.policydq.models.PolicyRule;
import com.example.policydq.models.RuleDefinition;
import com.example.policydq.models.Severity;
import com.example.policydq.rules.RuleLoadException;
import com.example.policydq.rules.RuleParser;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class RuleParserTest {

    private final RuleParser parser = new RuleParser();

    @Test
    void parsesRequiredRule() throws Exception {
        List<PolicyRule> rules = parse(Map.of("id", "req-name", "type", "REQUIRED", "field", "name"));
        assertEquals(1, rules.size());
        assertInstanceOf(RuleDefinition.RequiredRule.class, rules.get(0).definition());
    }

    @Test
    void parsesTypeRule() throws Exception {
        List<PolicyRule> rules =
                parse(Map.of("id", "type-age", "type", "TYPE", "field", "age", "expectedType", "INTEGER"));
        RuleDefinition.TypeRule def = (RuleDefinition.TypeRule) rules.get(0).definition();
        assertEquals(FieldType.INTEGER, def.expectedType());
    }

    @Test
    void parsesRegexRule() throws Exception {
        List<PolicyRule> rules =
                parse(Map.of("id", "regex-email", "type", "REGEX", "field", "email", "pattern", ".*@.*"));
        assertInstanceOf(RuleDefinition.RegexRule.class, rules.get(0).definition());
    }

    @Test
    void parsesNumericRangeRule() throws Exception {
        List<PolicyRule> rules =
                parse(Map.of("id", "range-score", "type", "NUMERIC_RANGE", "field", "score", "min", 0, "max", 100));
        RuleDefinition.NumericRangeRule def =
                (RuleDefinition.NumericRangeRule) rules.get(0).definition();
        assertEquals(0.0, def.min());
        assertEquals(100.0, def.max());
    }

    @Test
    void parsesUniquenessRule() throws Exception {
        List<PolicyRule> rules = parse(Map.of("id", "uniq-id", "type", "UNIQUENESS", "field", "id"));
        assertInstanceOf(RuleDefinition.UniquenessRule.class, rules.get(0).definition());
    }

    @Test
    void parsesCrossFieldRule() throws Exception {
        List<PolicyRule> rules = parse(Map.of("id", "cf-rule", "type", "CROSS_FIELD", "expression", "minAge > maxAge"));
        assertInstanceOf(RuleDefinition.CrossFieldRule.class, rules.get(0).definition());
    }

    @Test
    void defaultSeverityIsError() throws Exception {
        List<PolicyRule> rules = parse(Map.of("id", "req-name", "type", "REQUIRED", "field", "name"));
        assertEquals(Severity.ERROR, rules.get(0).severity());
    }

    @Test
    void missingIdThrowsRuleLoadException() {
        Map<String, Object> raw = Map.of("type", "REQUIRED", "field", "name");
        assertThrows(RuleLoadException.class, () -> parser.parse(List.of(raw), "test"));
    }

    @Test
    void unknownTypeThrowsRuleLoadException() {
        Map<String, Object> raw = Map.of("id", "r1", "type", "UNKNOWN_TYPE", "field", "name");
        assertThrows(RuleLoadException.class, () -> parser.parse(List.of(raw), "test"));
    }

    @SuppressWarnings("unchecked")
    private List<PolicyRule> parse(Map<String, Object> rawRule) throws Exception {
        return parser.parse(List.of(rawRule), "test-source");
    }
}
