package com.rhizomind.quickapp.mustache;

import picocli.CommandLine;

import java.io.File;
import java.util.concurrent.Callable;

@CommandLine.Command(
        name = "checksum",
        mixinStandardHelpOptions = true,
        version = "checksum 4.0",
        description = "Prints the checksum (SHA-256 by default) of a file to STDOUT."
)
public class MustacheCli implements Callable<Integer> {

    @CommandLine.Parameters(index = "0", description = "location of the template")
    private File input;

    @CommandLine.Option(names = {"-o", "--output"}, description = "Output directory (Workdir by default) ")
    private File output;

    @CommandLine.Option(names = {"-p", "--parameters"}, description = "Parameters yaml ")
    private File parameters;

    @Override
    public Integer call() throws Exception {
        return 0;
    }

    // this example implements Callable, so parsing, error handling and handling user
    // requests for usage help or version help can be done with one line of code.
    public static void main(String... args) {
        int exitCode = new CommandLine(new MustacheCli()).execute(args);
        System.exit(exitCode);
    }
}
