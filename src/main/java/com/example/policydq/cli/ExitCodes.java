package com.example.policydq.cli;

import com.example.policydq.core.ValidationResult;
import com.example.policydq.models.Severity;

/**
 * Maps a {@link ValidationResult} and a {@code --fail-on} threshold to an exit code.
 *
 * <table>
 *   <tr><th>Code</th><th>Meaning</th></tr>
 *   <tr><td>0</td><td>Success, or all violations below threshold</td></tr>
 *   <tr><td>1</td><td>At least one ERROR violation at or above threshold</td></tr>
 *   <tr><td>2</td><td>At least one FATAL violation</td></tr>
 *   <tr><td>3</td><td>Invalid arguments or configuration</td></tr>
 *   <tr><td>4</td><td>IO or parse failure</td></tr>
 * </table>
 */
public final class ExitCodes {

    public static final int SUCCESS = 0;
    public static final int ERROR_VIOLATIONS = 1;
    public static final int FATAL_VIOLATIONS = 2;
    public static final int BAD_ARGS = 3;
    public static final int IO_FAILURE = 4;

    private ExitCodes() {}

    /**
     * Derives the exit code from the worst finding severity relative to the threshold.
     * Returns {@code SUCCESS} when no findings exceed the threshold.
     */
    public static int fromResult(ValidationResult result, Severity failOn) {
        return result.worstSeverity()
                .filter(worst -> worst.isAtLeast(failOn))
                .map(worst -> worst == Severity.FATAL ? FATAL_VIOLATIONS : ERROR_VIOLATIONS)
                .orElse(SUCCESS);
    }
}
