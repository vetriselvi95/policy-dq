package com.example.policydq.validators;

import com.example.policydq.core.Dataset;
import com.example.policydq.core.ValidationFinding;
import com.example.policydq.models.PolicyRule;
import com.example.policydq.models.RuleDefinition.RequiredRule;
import java.util.ArrayList;
import java.util.List;

/** Fails when a field is null or blank in any record. */
public class RequiredFieldValidator implements Validator<RequiredRule> {

    @Override
    public List<ValidationFinding> validate(Dataset dataset, PolicyRule rule, RequiredRule definition) {
        List<ValidationFinding> findings = new ArrayList<>();

        for (var record : dataset.records()) {
            String value = record.field(definition.field());
            if (value == null || value.isBlank()) {
                findings.add(new ValidationFinding(
                        record.index(), rule.id(), definition.field(), rule.severity(), rule.message()));
            }
        }

        return findings;
    }
}
