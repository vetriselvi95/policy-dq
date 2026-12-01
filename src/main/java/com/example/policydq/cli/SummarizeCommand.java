package com.example.policydq.cli;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Spec;

/**
 * The {@code summarize} subcommand. Reads an existing JSON report and prints a
 * one-line summary to stdout.
 */
@Command(
        name = "summarize",
        description = "Print a one-line summary from an existing JSON report.",
        mixinStandardHelpOptions = true)
public class SummarizeCommand implements Callable<Integer> {

    @Spec
    CommandSpec spec;

    @Option(
            names = {"--report", "-r"},
            required = true,
            description = "Path to the JSON report file produced by 'validate'.")
    private Path reportFile;

    @Override
    public Integer call() {
        PrintWriter err = spec.commandLine().getErr();

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(reportFile.toFile());

            int recordCount = root.path("recordCount").asInt();
            int totalFindings = root.path("totalFindings").asInt();
            String worstSeverity = root.path("worstSeverity").asText("NONE");

            spec.commandLine()
                    .getOut()
                    .printf("Records: %d  Findings: %d  Worst: %s%n", recordCount, totalFindings, worstSeverity);

        } catch (Exception e) {
            err.println("ERROR reading report: " + e.getMessage());
            return ExitCodes.IO_FAILURE;
        }

        return ExitCodes.SUCCESS;
    }
}
