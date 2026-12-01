package com.example.policydq.mcp;

import java.util.List;
import java.util.Map;

/**
 * Jackson-deserialised response from an MCP rules endpoint.
 * The response must contain a top-level {@code rules} array.
 */
public class McpRuleResponse {

    private List<Map<String, Object>> rules;

    public McpRuleResponse() {}

    public List<Map<String, Object>> getRules() {
        return rules;
    }

    public void setRules(List<Map<String, Object>> rules) {
        this.rules = rules;
    }
}
