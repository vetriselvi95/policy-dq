package com.example.policydq.mcp;

/**
 * Configuration for an MCP rule source.
 * The {@code identifier} is the part after the {@code mcp:} prefix on the CLI.
 */
public record McpRuleSource(String baseUrl, String identifier) {

    /**
     * Builds the full URL to fetch rules for the given identifier.
     */
    public String rulesUrl() {
        return baseUrl.stripTrailing() + "/rules/" + identifier;
    }
}
