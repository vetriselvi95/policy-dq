package com.example.policydq;

import com.example.policydq.cli.CliRunner;
import picocli.CommandLine;

public class PolicyDqApplication {

    public static void main(String[] args) {
        int exitCode = new CommandLine(new CliRunner()).execute(args);
        System.exit(exitCode);
    }
}
