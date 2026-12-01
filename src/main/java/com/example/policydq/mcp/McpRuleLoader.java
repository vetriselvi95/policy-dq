package com.example.policydq.mcp;

import com.example.policydq.models.PolicyRule;
import com.example.policydq.rules.RuleLoadException;
import com.example.policydq.rules.RuleLoader;
import com.example.policydq.rules.RuleParser;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Loads rules from an MCP server.
 *
 * <p>Source format: {@code mcp:<identifier>}
 * The base URL is resolved from the {@code POLICY_DQ_MCP_URL} environment variable
 * (default: {@code http://localhost:3000}).
 */
public class McpRuleLoader implements RuleLoader {

    private static final Logger log = LoggerFactory.getLogger(McpRuleLoader.class);
    private static final String ENV_MCP_URL = "POLICY_DQ_MCP_URL";
    private static final String DEFAULT_MCP_URL = "http://localhost:3000";

    private final McpClient client;
    private final RuleParser parser;

    public McpRuleLoader() {
        this.client = new McpClient();
        this.parser = new RuleParser();
    }

    /** Package-private constructor for testing with a mock client. */
    McpRuleLoader(McpClient client, RuleParser parser) {
        this.client = client;
        this.parser = parser;
    }

    @Override
    public List<PolicyRule> load(String source) throws RuleLoadException {
        // source is "mcp:<identifier>"
        String identifier = source.startsWith("mcp:") ? source.substring(4) : source;

        String baseUrl = System.getenv(ENV_MCP_URL);
        if (baseUrl == null || baseUrl.isBlank()) {
            baseUrl = DEFAULT_MCP_URL;
        }

        McpRuleSource ruleSource = new McpRuleSource(baseUrl, identifier);
        String url = ruleSource.rulesUrl();
        log.debug("Loading MCP rules: {}", url);

        McpRuleResponse response = client.fetchRules(url);

        if (response.getRules() == null) {
            throw new RuleLoadException(source, "MCP response missing 'rules' array from: " + url);
        }

        return parser.parse(response.getRules(), source);
    }
}
