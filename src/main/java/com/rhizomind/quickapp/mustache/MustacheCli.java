package com.rhizomind.quickapp.mustache;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.Callable;

@Command(
        name = "checksum",
        mixinStandardHelpOptions = true,
        version = "checksum 4.0",
        description = "Prints the checksum (SHA-256 by default) of a file to STDOUT."
)
public class MustacheCli implements Callable<Integer> {

    @Parameters(index = "0", description = "Location of the template (directory where 'files' dir & 'manifest.yaml' file exist)")
    private File inputDir;

    @Option(names = {"-o", "--output"}, description = "Output directory (Workdir by default) ")
    private File output;

    @Option(names = {"-p", "--parameters"}, description = "Parameters yaml ")
    private File parametersFile;

    @Option(names = {"-f", "--force"}, description = "Rewrite output", defaultValue = "false")
    private boolean rewrite;

    @Override
    public Integer call() throws Exception {
        Map<String, String> stringStringMap = loadMapParameters(this.parametersFile);
        File templateManifestFile = new File(inputDir, "manifest.yaml");
        File templatedFilesDirectory = new File(inputDir, "files");

        Manifest manifest = loadManifest(new FileInputStream(templateManifestFile));
        MustacheTaskParameters parameters = new MustacheTaskParameters(
                templatedFilesDirectory,
                rewrite,
                output,
                stringStringMap
        );
        new TemplateProcessor(manifest).execute(
                parameters.getInput().toPath(),
                parameters.getOutput().toPath(),
                parameters.getParameters()
        );
        return 0;
    }

    private Manifest loadManifest(InputStream inputStream) throws IOException {
        return new ObjectMapper(new YAMLFactory()).readValue(inputStream, Manifest.class);
    }

    private Map<String, String> loadMapParameters(File parameters) throws IOException {
        return new ObjectMapper(new YAMLFactory()).readValue(parameters, new TypeReference<Map<String, String>>() {
        });
    }

    public static void main(String... args) {
        int exitCode = new CommandLine(new MustacheCli()).execute(args);
        System.exit(exitCode);
    }
}
