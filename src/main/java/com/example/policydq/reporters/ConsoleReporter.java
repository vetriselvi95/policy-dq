package com.example.policydq.reporters;

import com.example.policydq.core.ValidationFinding;
import com.example.policydq.core.ValidationResult;
import java.io.IOException;
import java.io.Writer;

/** Prints a human-readable summary table to the given writer (normally stdout). */
public class ConsoleReporter implements ReportWriter {

    private static final String SEP = "──────────────────────────────────────────────────────────────";

    @Override
    public void write(ValidationResult result, Writer out) throws IOException {
        out.write(SEP + "\n");
        out.write(String.format("policy-dq validation report — %d record(s)%n", result.recordCount()));
        out.write(SEP + "\n");

        if (!result.hasFindings()) {
            out.write("✓ No violations found.\n");
        } else {
            out.write(String.format("%-6s %-8s %-20s %-10s %s%n", "Row", "Severity", "Rule", "Field", "Message"));
            out.write(SEP + "\n");
            for (ValidationFinding f : result.findings()) {
                out.write(String.format(
                        "%-6d %-8s %-20s %-10s %s%n",
                        f.recordIndex(), f.severity(), f.ruleId(), f.field(), f.message()));
            }
        }

        out.write(SEP + "\n");
        result.worstSeverity().ifPresent(s -> {
            try {
                out.write("Worst severity: " + s + "\n");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
        out.write(String.format("Total findings: %d%n", result.findings().size()));
        out.flush();
    }
}
