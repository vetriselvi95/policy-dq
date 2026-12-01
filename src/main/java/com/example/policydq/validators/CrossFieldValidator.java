package com.example.policydq.validators;

import com.example.policydq.core.DataRecord;
import com.example.policydq.core.Dataset;
import com.example.policydq.core.ValidationFinding;
import com.example.policydq.models.PolicyRule;
import com.example.policydq.models.RuleDefinition.CrossFieldRule;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Evaluates a cross-field expression against each record.
 *
 * <p>Supported expression syntax:
 * <pre>
 *   field1 &gt;= field2    numeric greater-than-or-equal
 *   field1 &lt;= field2    numeric less-than-or-equal
 *   field1 != field2    string inequality
 *   field1 == field2    string equality
 *   field1 &gt;  field2    numeric greater-than
 *   field1 &lt;  field2    numeric less-than
 * </pre>
 *
 * <p>Both operands are field names. A null value in either operand causes the
 * record to be skipped (not flagged).
 */
public class CrossFieldValidator implements Validator<CrossFieldRule> {

    private static final Logger log = LoggerFactory.getLogger(CrossFieldValidator.class);

    // Order matters: check two-char operators before one-char ones.
    private static final String[] OPERATORS = {">=", "<=", "!=", "==", ">", "<"};

    @Override
    public List<ValidationFinding> validate(Dataset dataset, PolicyRule rule, CrossFieldRule definition) {
        String expression = definition.expression().trim();
        String operator = findOperator(expression);
        if (operator == null) {
            throw new IllegalArgumentException(
                    "Unsupported cross-field expression in rule '" + definition.id() + "': " + expression);
        }

        String[] parts = expression.split(java.util.regex.Pattern.quote(operator), 2);
        String leftField = parts[0].trim();
        String rightField = parts[1].trim();

        List<ValidationFinding> findings = new ArrayList<>();

        for (var record : dataset.records()) {
            String leftRaw = record.field(leftField);
            String rightRaw = record.field(rightField);

            if (leftRaw == null || rightRaw == null) {
                continue;
            }

            if (!evaluate(leftRaw, operator, rightRaw, record, definition.id())) {
                findings.add(new ValidationFinding(
                        record.index(),
                        rule.id(),
                        leftField,
                        rule.severity(),
                        rule.message() + " (expression '" + expression + "' failed: "
                                + leftField + "='" + leftRaw + "', "
                                + rightField + "='" + rightRaw + "')"));
            }
        }

        return findings;
    }

    private String findOperator(String expression) {
        for (String op : OPERATORS) {
            if (expression.contains(op)) {
                return op;
            }
        }
        return null;
    }

    private boolean evaluate(String left, String operator, String right, DataRecord record, String ruleId) {
        return switch (operator) {
            case "==" -> left.equals(right);
            case "!=" -> !left.equals(right);
            default -> {
                try {
                    double l = Double.parseDouble(left.trim());
                    double r = Double.parseDouble(right.trim());
                    yield switch (operator) {
                        case ">" -> l > r;
                        case ">=" -> l >= r;
                        case "<" -> l < r;
                        case "<=" -> l <= r;
                        default -> throw new IllegalStateException("Unexpected operator: " + operator);
                    };
                } catch (NumberFormatException e) {
                    log.warn(
                            "CrossFieldValidator rule '{}' record {}: non-numeric operands for '{}' — skipping",
                            ruleId,
                            record.index(),
                            operator);
                    yield true;
                }
            }
        };
    }
}
