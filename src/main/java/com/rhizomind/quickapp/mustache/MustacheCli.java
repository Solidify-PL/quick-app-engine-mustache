package com.rhizomind.quickapp.mustache;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;

@Command(
        name = "checksum",
        mixinStandardHelpOptions = true,
        version = "checksum 4.0",
        description = "Prints the checksum (SHA-256 by default) of a file to STDOUT."
)
public class MustacheCli implements Callable<Integer> {

    @Parameters(index = "0", description = "location of the template")
    private File input;

    @Option(names = {"-o", "--output"}, description = "Output directory (Workdir by default) ")
    private File output;

    @Option(names = {"-p", "--parameters"}, description = "Parameters yaml ")
    private File parameters;

    @Option(names = {"-f", "--force"}, description = "Rewrite output", defaultValue = "false")
    private boolean rewrite;

    @Override
    public Integer call() throws Exception {
        MustacheTaskParameters parameters = new MustacheTaskParameters(
                input,
                rewrite,
                output,
                loadMapParameters(this.parameters)
        );
        return 0;
    }

    private Map<String, String> loadMapParameters(File parameters) {
        return new HashMap<>();
    }

    // this example implements Callable, so parsing, error handling and handling user
    // requests for usage help or version help can be done with one line of code.
    public static void main(String... args) {
        int exitCode = new CommandLine(new MustacheCli()).execute(args);
        System.exit(exitCode);
    }
}
