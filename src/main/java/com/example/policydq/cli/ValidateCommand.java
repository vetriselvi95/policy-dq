package com.example.policydq.cli;

import com.example.policydq.core.Dataset;
import com.example.policydq.core.ValidationEngine;
import com.example.policydq.core.ValidationResult;
import com.example.policydq.mcp.McpRuleLoader;
import com.example.policydq.models.PolicyRule;
import com.example.policydq.models.Severity;
import com.example.policydq.parsers.CsvDatasetParser;
import com.example.policydq.parsers.DatasetParseException;
import com.example.policydq.parsers.DatasetParser;
import com.example.policydq.parsers.JsonDatasetParser;
import com.example.policydq.reporters.ConsoleReporter;
import com.example.policydq.reporters.JsonReportWriter;
import com.example.policydq.reporters.MarkdownReportWriter;
import com.example.policydq.rules.LocalRuleLoader;
import com.example.policydq.rules.RuleLoadException;
import com.example.policydq.rules.RuleLoader;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Spec;

/**
 * The {@code validate} subcommand. Loads data + rules, runs the engine,
 * writes reports, and returns an exit code reflecting the worst finding.
 */
@Command(name = "validate", description = "Validate a data file against a rules file.", mixinStandardHelpOptions = true, exitCodeOnInvalidInput = 3)
public class ValidateCommand implements Callable<Integer> {

    private static final Logger log = LoggerFactory.getLogger(ValidateCommand.class);

    @Spec
    CommandSpec spec;

    @Option(
            names = {"--data", "-d"},
            required = true,
            description = "Path to the CSV or JSON data file.")
    private Path dataFile;

    @Option(
            names = {"--rules", "-r"},
            required = true,
            description = "Path to rules file, or mcp:<id>.")
    private String rulesSource;

    @Option(
            names = {"--fail-on", "-f"},
            defaultValue = "ERROR",
            description = "Minimum severity that triggers a non-zero exit (default: ERROR).")
    private Severity failOn;

    @Option(
            names = {"--output-dir", "-o"},
            description = "Directory to write JSON and Markdown reports (default: current dir).")
    private Path outputDir;

    @Override
    public Integer call() {
        PrintWriter err = spec.commandLine().getErr();

        // ---- parse dataset ------------------------------------------------
        Dataset dataset;
        try {
            DatasetParser parser = resolveParser(dataFile);
            dataset = parser.parse(dataFile);
        } catch (DatasetParseException e) {
            err.println("ERROR: " + e.getMessage());
            return ExitCodes.IO_FAILURE;
        }

        // ---- load rules ---------------------------------------------------
        List<PolicyRule> rules;
        try {
            RuleLoader loader = resolveRuleLoader(rulesSource);
            rules = loader.load(rulesSource);
        } catch (RuleLoadException e) {
            err.println("ERROR: " + e.getMessage());
            return ExitCodes.IO_FAILURE;
        } catch (IllegalArgumentException e) {
            err.println("ERROR: " + e.getMessage());
            return ExitCodes.BAD_ARGS;
        }

        // ---- validate -----------------------------------------------------
        ValidationEngine engine = ValidationEngine.builder().build();
        ValidationResult result = engine.validate(dataset, rules);

        // ---- write reports ------------------------------------------------
        try {
            writeReports(result, err);
        } catch (IOException e) {
            err.println("ERROR writing report: " + e.getMessage());
            return ExitCodes.IO_FAILURE;
        }

        // ---- exit code ----------------------------------------------------
        return ExitCodes.fromResult(result, failOn);
    }

    private DatasetParser resolveParser(Path path) {
        String name = path.getFileName().toString().toLowerCase();
        if (name.endsWith(".csv")) return new CsvDatasetParser();
        if (name.endsWith(".json")) return new JsonDatasetParser();
        throw new IllegalArgumentException("Cannot determine parser for file: " + path + " (expected .csv or .json)");
    }

    private RuleLoader resolveRuleLoader(String source) {
        if (source.startsWith("mcp:")) return new McpRuleLoader();
        return new LocalRuleLoader();
    }

    private void writeReports(ValidationResult result, PrintWriter err) throws IOException {
        // Always write to console
        try (var writer = new OutputStreamWriter(System.out, StandardCharsets.UTF_8)) {
            new ConsoleReporter().write(result, writer);
        }

        // JSON + Markdown to outputDir (or cwd)
        Path dir = outputDir != null ? outputDir : Path.of(".");
        Files.createDirectories(dir);

        Path jsonPath = dir.resolve("validation-report.json");
        try (var writer = Files.newBufferedWriter(jsonPath, StandardCharsets.UTF_8)) {
            new JsonReportWriter().write(result, writer);
        }
        log.info("JSON report written to: {}", jsonPath);

        Path mdPath = dir.resolve("validation-report.md");
        try (var writer = Files.newBufferedWriter(mdPath, StandardCharsets.UTF_8)) {
            new MarkdownReportWriter().write(result, writer);
        }
        log.info("Markdown report written to: {}", mdPath);
    }
}
