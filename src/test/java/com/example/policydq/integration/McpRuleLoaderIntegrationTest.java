package com.example.policydq.integration;

import static org.junit.jupiter.api.Assertions.*;

import com.example.policydq.core.Dataset;
import com.example.policydq.core.ValidationEngine;
import com.example.policydq.core.ValidationResult;
import com.example.policydq.mcp.McpClient;
import com.example.policydq.mcp.McpRuleLoader;
import com.example.policydq.mcp.McpRuleResponse;
import com.example.policydq.models.PolicyRule;
import com.example.policydq.parsers.CsvDatasetParser;
import com.example.policydq.rules.RuleLoadException;
import com.example.policydq.rules.RuleParser;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Paths;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Integration test for the MCP-backed rule loading flow.
 *
 * <p>Uses a hand-written stub {@link McpClient} so no live server or Mockito
 * byte-buddy instrumentation is required. The fixture
 * {@code src/test/resources/mcp-rules-response.json} stands in for the
 * response body an MCP server would return.
 */
class McpRuleLoaderIntegrationTest {

    // -------------------------------------------------------------------------
    // Stubs
    // -------------------------------------------------------------------------

    /** Returns the canned fixture response for any URL. */
    private static class SuccessStubClient extends McpClient {
        private final McpRuleResponse response;

        SuccessStubClient(McpRuleResponse response) {
            this.response = response;
        }

        @Override
        public McpRuleResponse fetchRules(String url) {
            return response;
        }
    }

    /** Always throws RuleLoadException to simulate a server error. */
    private static class FailingStubClient extends McpClient {
        @Override
        public McpRuleResponse fetchRules(String url) throws RuleLoadException {
            throw new RuleLoadException(url, "HTTP 503");
        }
    }

    /** Returns a response with a null rules array. */
    private static class NullRulesStubClient extends McpClient {
        @Override
        public McpRuleResponse fetchRules(String url) {
            return new McpRuleResponse(); // rules field is null by default
        }
    }

    // -------------------------------------------------------------------------
    // Setup
    // -------------------------------------------------------------------------

    private McpRuleResponse fixture;

    @BeforeEach
    void setUp() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        fixture = mapper.readValue(
                Paths.get("src/test/resources/mcp-rules-response.json").toFile(),
                McpRuleResponse.class);
    }

    // -------------------------------------------------------------------------
    // Rule loading
    // -------------------------------------------------------------------------

    @Test
    void loadsRulesFromMockedMcpResponse() throws Exception {
        McpRuleLoader loader = new McpRuleLoader(new SuccessStubClient(fixture), new RuleParser());

        List<PolicyRule> rules = loader.load("mcp:customer-rules");

        // The fixture defines 3 rules: required-id, required-name, unique-id
        assertEquals(3, rules.size());
    }

    @Test
    void ruleIdsMatchFixture() throws Exception {
        McpRuleLoader loader = new McpRuleLoader(new SuccessStubClient(fixture), new RuleParser());

        List<PolicyRule> rules = loader.load("mcp:customer-rules");

        List<String> ids = rules.stream().map(PolicyRule::id).toList();
        assertTrue(ids.contains("required-id"), "expected rule 'required-id'");
        assertTrue(ids.contains("required-name"), "expected rule 'required-name'");
        assertTrue(ids.contains("unique-id"), "expected rule 'unique-id'");
    }

    @Test
    void throwsRuleLoadExceptionWhenClientFails() {
        McpRuleLoader loader = new McpRuleLoader(new FailingStubClient(), new RuleParser());

        assertThrows(RuleLoadException.class, () -> loader.load("mcp:bad-source"));
    }

    @Test
    void throwsRuleLoadExceptionWhenResponseHasNullRules() {
        McpRuleLoader loader = new McpRuleLoader(new NullRulesStubClient(), new RuleParser());

        assertThrows(RuleLoadException.class, () -> loader.load("mcp:customer-rules"));
    }

    // -------------------------------------------------------------------------
    // End-to-end: MCP rules → engine → result
    // -------------------------------------------------------------------------

    @Test
    void validDatasetProducesNoFindingsWithMcpRules() throws Exception {
        McpRuleLoader loader = new McpRuleLoader(new SuccessStubClient(fixture), new RuleParser());

        List<PolicyRule> rules = loader.load("mcp:customer-rules");
        Dataset dataset =
                new CsvDatasetParser().parse(Paths.get("src/test/resources/customers-valid.csv"));

        ValidationResult result = ValidationEngine.builder().build().validate(dataset, rules);

        assertFalse(result.hasFindings(), "valid dataset should produce no findings");
        assertEquals(3, result.recordCount());
    }

    @Test
    void duplicateIdProducesFindingWithMcpRules() throws Exception {
        McpRuleLoader loader = new McpRuleLoader(new SuccessStubClient(fixture), new RuleParser());

        List<PolicyRule> rules = loader.load("mcp:customer-rules");
        // The invalid CSV contains a duplicate id — the uniqueness rule must fire
        Dataset dataset =
                new CsvDatasetParser().parse(Paths.get("src/test/resources/customers-invalid.csv"));

        ValidationResult result = ValidationEngine.builder().build().validate(dataset, rules);

        assertTrue(result.hasFindings(), "invalid dataset should produce at least one finding");
    }
}
