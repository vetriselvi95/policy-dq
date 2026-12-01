package com.example.policydq.validators;

import com.example.policydq.core.Dataset;
import com.example.policydq.core.ValidationFinding;
import com.example.policydq.models.PolicyRule;
import com.example.policydq.models.RuleDefinition.UniquenessRule;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Fails for every record (after the first) whose field value duplicates an earlier record. */
public class UniquenessValidator implements Validator<UniquenessRule> {

    @Override
    public List<ValidationFinding> validate(Dataset dataset, PolicyRule rule, UniquenessRule definition) {
        List<ValidationFinding> findings = new ArrayList<>();
        Map<String, Integer> seen = new HashMap<>();

        for (var record : dataset.records()) {
            String value = record.field(definition.field());
            if (value == null) {
                continue;
            }
            if (seen.containsKey(value)) {
                findings.add(new ValidationFinding(
                        record.index(),
                        rule.id(),
                        definition.field(),
                        rule.severity(),
                        rule.message() + " (value '" + value + "' duplicates record " + seen.get(value) + ")"));
            } else {
                seen.put(value, record.index());
            }
        }

        return findings;
    }
}
