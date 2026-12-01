package com.example.policydq.rules;

import com.example.policydq.models.FieldType;
import com.example.policydq.models.PolicyRule;
import com.example.policydq.models.RuleDefinition;
import com.example.policydq.models.Severity;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Converts a list of raw rule maps (as parsed from YAML/JSON) into typed
 * {@link PolicyRule} instances.
 */
public class RuleParser {

    private static final Logger log = LoggerFactory.getLogger(RuleParser.class);

    /**
     * Parses a list of raw rule maps into policy rules.
     *
     * @param rawRules list of string-keyed maps from the YAML/JSON rules file
     * @param source   original source path, used in error messages
     * @throws RuleLoadException if a rule map is missing required fields or has an unknown type
     */
    @SuppressWarnings("unchecked")
    public List<PolicyRule> parse(List<Map<String, Object>> rawRules, String source) throws RuleLoadException {

        Objects.requireNonNull(rawRules, "rawRules must not be null");
        List<PolicyRule> result = new ArrayList<>();

        for (int i = 0; i < rawRules.size(); i++) {
            Map<String, Object> raw = rawRules.get(i);
            String context = source + " rule[" + i + "]";

            String id = requireString(raw, "id", context);
            String typeStr = requireString(raw, "type", context);
            String severityStr = (String) raw.getOrDefault("severity", "ERROR");
            String message = (String) raw.getOrDefault("message", "Rule " + id + " violated");

            Severity severity;
            try {
                severity = Severity.valueOf(severityStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new RuleLoadException(source, context + ": unknown severity '" + severityStr + "'");
            }

            RuleDefinition definition = parseDefinition(typeStr, id, raw, context, source);
            result.add(new PolicyRule(id, severity, message, definition));
            log.debug("Parsed rule: {}", id);
        }

        return result;
    }

    private RuleDefinition parseDefinition(
            String typeStr, String id, Map<String, Object> raw, String context, String source)
            throws RuleLoadException {

        return switch (typeStr.toUpperCase()) {
            case "REQUIRED" -> new RuleDefinition.RequiredRule(id, requireString(raw, "field", context));
            case "TYPE" -> {
                String field = requireString(raw, "field", context);
                String expectedTypeStr = requireString(raw, "expectedType", context);
                FieldType fieldType;
                try {
                    fieldType = FieldType.valueOf(expectedTypeStr.toUpperCase());
                } catch (IllegalArgumentException e) {
                    throw new RuleLoadException(source, context + ": unknown fieldType '" + expectedTypeStr + "'");
                }
                yield new RuleDefinition.TypeRule(id, field, fieldType);
            }
            case "REGEX" -> {
                String field = requireString(raw, "field", context);
                String pattern = requireString(raw, "pattern", context);
                yield new RuleDefinition.RegexRule(id, field, pattern);
            }
            case "NUMERIC_RANGE" -> {
                String field = requireString(raw, "field", context);
                Double min = raw.containsKey("min") ? toDouble(raw.get("min"), context + ".min") : null;
                Double max = raw.containsKey("max") ? toDouble(raw.get("max"), context + ".max") : null;
                yield new RuleDefinition.NumericRangeRule(id, field, min, max);
            }
            case "UNIQUENESS" -> new RuleDefinition.UniquenessRule(id, requireString(raw, "field", context));
            case "CROSS_FIELD" -> new RuleDefinition.CrossFieldRule(id, requireString(raw, "expression", context));
            default -> throw new RuleLoadException(source, context + ": unknown rule type '" + typeStr + "'");
        };
    }

    private String requireString(Map<String, Object> map, String key, String context) throws RuleLoadException {
        Object value = map.get(key);
        if (value == null) {
            throw new RuleLoadException(context, context + ": missing required field '" + key + "'");
        }
        return value.toString();
    }

    private double toDouble(Object value, String context) throws RuleLoadException {
        if (value instanceof Number n) {
            return n.doubleValue();
        }
        try {
            return Double.parseDouble(value.toString());
        } catch (NumberFormatException e) {
            throw new RuleLoadException(context, context + ": expected a number, got '" + value + "'");
        }
    }
}
