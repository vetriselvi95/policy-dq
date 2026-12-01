package com.example.policydq.validators;

import com.example.policydq.core.Dataset;
import com.example.policydq.core.ValidationFinding;
import com.example.policydq.models.PolicyRule;
import com.example.policydq.models.RuleDefinition.NumericRangeRule;
import java.util.ArrayList;
import java.util.List;

/** Fails when a numeric field's value falls outside the configured [min, max] range. */
public class NumericRangeValidator implements Validator<NumericRangeRule> {

    @Override
    public List<ValidationFinding> validate(Dataset dataset, PolicyRule rule, NumericRangeRule definition) {
        List<ValidationFinding> findings = new ArrayList<>();

        for (var record : dataset.records()) {
            String raw = record.field(definition.field());
            if (raw == null) {
                continue;
            }

            double value;
            try {
                value = Double.parseDouble(raw.trim());
            } catch (NumberFormatException e) {
                findings.add(new ValidationFinding(
                        record.index(),
                        rule.id(),
                        definition.field(),
                        rule.severity(),
                        rule.message() + " (value '" + raw + "' is not numeric)"));
                continue;
            }

            boolean belowMin = definition.min() != null && value < definition.min();
            boolean aboveMax = definition.max() != null && value > definition.max();

            if (belowMin || aboveMax) {
                String rangeDesc = rangeDescription(definition);
                findings.add(new ValidationFinding(
                        record.index(),
                        rule.id(),
                        definition.field(),
                        rule.severity(),
                        rule.message() + " (value " + value + " is outside range " + rangeDesc + ")"));
            }
        }

        return findings;
    }

    private String rangeDescription(NumericRangeRule def) {
        String min = def.min() != null ? String.valueOf(def.min()) : "-∞";
        String max = def.max() != null ? String.valueOf(def.max()) : "+∞";
        return "[" + min + ", " + max + "]";
    }
}
