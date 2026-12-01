package com.example.policydq.reporters;

import com.example.policydq.core.ValidationFinding;
import com.example.policydq.core.ValidationResult;
import java.io.IOException;
import java.io.Writer;

/** Writes a Markdown table of all findings. */
public class MarkdownReportWriter implements ReportWriter {

    @Override
    public void write(ValidationResult result, Writer out) throws IOException {
        out.write("# policy-dq Validation Report\n\n");
        out.write(String.format("**Records checked:** %d  %n", result.recordCount()));
        out.write(String.format("**Total findings:** %d  %n", result.findings().size()));
        out.write(String.format(
                "**Worst severity:** %s  %n%n",
                result.worstSeverity().map(Enum::name).orElse("NONE")));

        if (!result.hasFindings()) {
            out.write("✓ No violations found.\n");
            out.flush();
            return;
        }

        out.write("| Row | Severity | Rule | Field | Message |\n");
        out.write("|----:|---------:|------|-------|----------|\n");
        for (ValidationFinding f : result.findings()) {
            out.write(String.format(
                    "| %d | %s | %s | %s | %s |%n",
                    f.recordIndex(), f.severity(), escape(f.ruleId()), escape(f.field()), escape(f.message())));
        }
        out.flush();
    }

    private String escape(String value) {
        return value.replace("|", "\\|");
    }
}
