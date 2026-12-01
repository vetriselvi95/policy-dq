package com.example.policydq.integration;

import static org.junit.jupiter.api.Assertions.*;

import com.example.policydq.cli.CliRunner;
import com.example.policydq.cli.ExitCodes;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

/**
 * End-to-end integration tests for the {@code validate} subcommand.
 * These tests use the Picocli test harness (no forked process).
 */
class ValidateCommandIntegrationTest {

    @TempDir
    Path outputDir;

    private static final Path RESOURCES = Paths.get("src/test/resources");

    // -------------------------------------------------------------------------
    // Exit code tests
    // -------------------------------------------------------------------------

    @Test
    void validCsvExitsZero() {
        int code = run(
                "validate",
                "--data",
                RESOURCES.resolve("customers-valid.csv").toString(),
                "--rules",
                RESOURCES.resolve("customer-rules.yaml").toString(),
                "--output-dir",
                outputDir.toString());

        assertEquals(ExitCodes.SUCCESS, code);
    }

    @Test
    void invalidCsvExitsOne() {
        int code = run(
                "validate",
                "--data",
                RESOURCES.resolve("customers-invalid.csv").toString(),
                "--rules",
                RESOURCES.resolve("customer-rules.yaml").toString(),
                "--output-dir",
                outputDir.toString());

        assertEquals(ExitCodes.ERROR_VIOLATIONS, code);
    }

    @Test
    void missingDataFileExitsFour() {
        int code = run(
                "validate",
                "--data",
                "does-not-exist.csv",
                "--rules",
                RESOURCES.resolve("customer-rules.yaml").toString(),
                "--output-dir",
                outputDir.toString());

        assertEquals(ExitCodes.IO_FAILURE, code);
    }

    @Test
    void missingRulesFileExitsFour() {
        int code = run(
                "validate",
                "--data",
                RESOURCES.resolve("customers-valid.csv").toString(),
                "--rules",
                "does-not-exist.yaml",
                "--output-dir",
                outputDir.toString());

        assertEquals(ExitCodes.IO_FAILURE, code);
    }

    @Test
    void missingRequiredOptionExitsThree() {
        int code = run(
                "validate", "--rules", RESOURCES.resolve("customer-rules.yaml").toString());
        assertEquals(ExitCodes.BAD_ARGS, code);
    }

    // -------------------------------------------------------------------------
    // Report content tests
    // -------------------------------------------------------------------------

    @Test
    void jsonReportIsWrittenWithExpectedKeys() throws Exception {
        run(
                "validate",
                "--data",
                RESOURCES.resolve("customers-invalid.csv").toString(),
                "--rules",
                RESOURCES.resolve("customer-rules.yaml").toString(),
                "--output-dir",
                outputDir.toString());

        Path jsonReport = outputDir.resolve("validation-report.json");
        assertTrue(Files.exists(jsonReport), "JSON report must be created");

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(jsonReport.toFile());

        assertTrue(root.has("recordCount"), "JSON must have recordCount");
        assertTrue(root.has("totalFindings"), "JSON must have totalFindings");
        assertTrue(root.has("worstSeverity"), "JSON must have worstSeverity");
        assertTrue(root.has("findings"), "JSON must have findings");
        assertTrue(root.get("totalFindings").asInt() > 0, "Should have at least one finding");
    }

    @Test
    void markdownReportIsWrittenWithTableHeader() throws Exception {
        run(
                "validate",
                "--data",
                RESOURCES.resolve("customers-invalid.csv").toString(),
                "--rules",
                RESOURCES.resolve("customer-rules.yaml").toString(),
                "--output-dir",
                outputDir.toString());

        Path mdReport = outputDir.resolve("validation-report.md");
        assertTrue(Files.exists(mdReport), "Markdown report must be created");

        String content = Files.readString(mdReport);
        assertTrue(content.contains("# policy-dq Validation Report"));
        assertTrue(content.contains("| Row |"));
    }

    @Test
    void localRuleFileLoadingEndToEnd() {
        // Uses YAML rule file — exercises LocalRuleLoader + RuleParser fully
        int code = run(
                "validate",
                "--data",
                RESOURCES.resolve("customers-valid.csv").toString(),
                "--rules",
                RESOURCES.resolve("customer-rules.yaml").toString(),
                "--output-dir",
                outputDir.toString());

        assertEquals(ExitCodes.SUCCESS, code);
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private int run(String... args) {
        StringWriter out = new StringWriter();
        StringWriter err = new StringWriter();
        CommandLine cmd = new CommandLine(new CliRunner());
        cmd.setOut(new PrintWriter(out));
        cmd.setErr(new PrintWriter(err));
        return cmd.execute(args);
    }
}
