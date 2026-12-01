package com.example.policydq.cli;

import picocli.CommandLine.Command;

/**
 * Top-level Picocli command. Registers subcommands and provides {@code --help}.
 */
@Command(
        name = "policy-dq",
        description = "Validate structured data files against configurable rules.",
        mixinStandardHelpOptions = true,
        version = "policy-dq 1.0.0",
        exitCodeOnInvalidInput = 3,
        subcommands = {ValidateCommand.class, SummarizeCommand.class})
public class CliRunner {}
