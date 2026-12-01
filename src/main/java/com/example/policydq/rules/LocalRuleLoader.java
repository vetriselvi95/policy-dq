package com.example.policydq.rules;

import com.example.policydq.models.PolicyRule;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Loads rules from a local YAML or JSON file.
 * The file must contain a top-level key {@code rules} whose value is a list of rule objects.
 */
public class LocalRuleLoader implements RuleLoader {

    private static final Logger log = LoggerFactory.getLogger(LocalRuleLoader.class);

    private final RuleParser ruleParser;

    public LocalRuleLoader() {
        this.ruleParser = new RuleParser();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<PolicyRule> load(String source) throws RuleLoadException {
        log.debug("Loading rules from: {}", source);

        File file = new File(source);
        if (!file.exists()) {
            throw new RuleLoadException(source, "Rules file not found: " + source);
        }

        ObjectMapper mapper = isYaml(source) ? new ObjectMapper(new YAMLFactory()) : new ObjectMapper();

        try {
            Map<String, Object> root = mapper.readValue(file, Map.class);
            Object rawRules = root.get("rules");
            if (rawRules == null) {
                throw new RuleLoadException(source, "Rules file missing 'rules' key: " + source);
            }
            if (!(rawRules instanceof List)) {
                throw new RuleLoadException(source, "'rules' must be a list in: " + source);
            }
            return ruleParser.parse((List<Map<String, Object>>) rawRules, source);
        } catch (IOException e) {
            throw new RuleLoadException(source, "Cannot read rules file " + source + ": " + e.getMessage(), e);
        }
    }

    private boolean isYaml(String source) {
        String lower = source.toLowerCase();
        return lower.endsWith(".yaml") || lower.endsWith(".yml");
    }
}
