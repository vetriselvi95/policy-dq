package com.example.policydq.validators;

import com.example.policydq.core.Dataset;
import com.example.policydq.core.ValidationFinding;
import com.example.policydq.models.PolicyRule;
import com.example.policydq.models.RuleDefinition.TypeRule;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Fails when a field value cannot be parsed as the expected {@link com.example.policydq.models.FieldType}. */
public class TypeValidator implements Validator<TypeRule> {

    @Override
    public List<ValidationFinding> validate(Dataset dataset, PolicyRule rule, TypeRule definition) {
        List<ValidationFinding> findings = new ArrayList<>();

        for (var record : dataset.records()) {
            String value = record.field(definition.field());
            if (value == null) {
                continue; // null handled by RequiredFieldValidator
            }
            if (!matchesType(value, definition)) {
                findings.add(new ValidationFinding(
                        record.index(),
                        rule.id(),
                        definition.field(),
                        rule.severity(),
                        rule.message() + " (expected " + definition.expectedType() + ", got '" + value + "')"));
            }
        }

        return findings;
    }

    private boolean matchesType(String value, TypeRule definition) {
        return switch (definition.expectedType()) {
            case STRING -> true;
            case INTEGER -> {
                try {
                    Long.parseLong(value.trim());
                    yield true;
                } catch (NumberFormatException e) {
                    yield false;
                }
            }
            case DECIMAL -> {
                try {
                    Double.parseDouble(value.trim());
                    yield true;
                } catch (NumberFormatException e) {
                    yield false;
                }
            }
            case BOOLEAN ->
                value.trim().equalsIgnoreCase("true") || value.trim().equalsIgnoreCase("false");
            case DATE -> {
                try {
                    LocalDate.parse(value.trim());
                    yield true;
                } catch (Exception e) {
                    yield false;
                }
            }
            case DATETIME -> {
                try {
                    LocalDateTime.parse(value.trim());
                    yield true;
                } catch (Exception e) {
                    yield false;
                }
            }
        };
    }
}
