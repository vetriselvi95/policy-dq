package com.example.policydq.validators;

import com.example.policydq.core.Dataset;
import com.example.policydq.core.ValidationFinding;
import com.example.policydq.models.PolicyRule;
import com.example.policydq.models.RuleDefinition.RegexRule;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/** Fails when a field value does not match the configured regular expression. */
public class RegexValidator implements Validator<RegexRule> {

    @Override
    public List<ValidationFinding> validate(Dataset dataset, PolicyRule rule, RegexRule definition) {
        Pattern pattern;
        try {
            pattern = Pattern.compile(definition.pattern());
        } catch (PatternSyntaxException e) {
            throw new IllegalArgumentException(
                    "Invalid regex pattern in rule '" + definition.id() + "': " + e.getMessage(), e);
        }

        List<ValidationFinding> findings = new ArrayList<>();

        for (var record : dataset.records()) {
            String value = record.field(definition.field());
            if (value == null) {
                continue;
            }
            if (!pattern.matcher(value).matches()) {
                findings.add(new ValidationFinding(
                        record.index(),
                        rule.id(),
                        definition.field(),
                        rule.severity(),
                        rule.message() + " (value '" + value + "' does not match /" + definition.pattern() + "/)"));
            }
        }

        return findings;
    }
}
