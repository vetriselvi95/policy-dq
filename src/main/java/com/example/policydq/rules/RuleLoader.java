package com.example.policydq.rules;

import com.example.policydq.models.PolicyRule;
import java.util.List;

/**
 * Loads an ordered list of {@link PolicyRule}s from some source (local file, MCP, etc.).
 */
public interface RuleLoader {

    /**
     * Loads rules from the given source identifier.
     *
     * @param source file path, URL, or MCP identifier
     * @return non-null, possibly empty, ordered list of policy rules
     * @throws RuleLoadException on IO or parse failure
     */
    List<PolicyRule> load(String source) throws RuleLoadException;
}
