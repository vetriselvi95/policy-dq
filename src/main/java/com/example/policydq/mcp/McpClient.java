package com.example.policydq.mcp;

import com.example.policydq.rules.RuleLoadException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Fetches rules JSON from an MCP endpoint using the JDK {@link HttpClient}.
 */
public class McpClient {

    private static final Logger log = LoggerFactory.getLogger(McpClient.class);
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final HttpClient http;
    private final ObjectMapper mapper;

    public McpClient() {
        this.http = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
        this.mapper = new ObjectMapper();
    }

    /**
     * Fetches and deserialises the rules response from {@code url}.
     *
     * @throws RuleLoadException on HTTP error or JSON parse failure
     */
    public McpRuleResponse fetchRules(String url) throws RuleLoadException {
        log.debug("Fetching MCP rules from: {}", url);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(TIMEOUT)
                .header("Accept", "application/json")
                .GET()
                .build();

        try {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new RuleLoadException(url, "MCP server returned HTTP " + response.statusCode() + " for: " + url);
            }
            return mapper.readValue(response.body(), McpRuleResponse.class);
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuleLoadException(url, "Failed to fetch MCP rules from " + url + ": " + e.getMessage(), e);
        }
    }
}
