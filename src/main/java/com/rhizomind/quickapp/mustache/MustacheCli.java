package com.rhizomind.quickapp.mustache;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

@Command(
        name = "mustache-cli",
        mixinStandardHelpOptions = true,
        version = "mustache-cli 4.0",
        description = "generate repository from a template"
)
public class MustacheCli implements Callable<Integer> {

    @Parameters(index = "0", description = "Location of the template (directory where 'files' dir & 'manifest.yaml' file exist)")
    private File templateDir;

    @Option(names = {"-o",
            "--output"}, description = "Output directory (Workdir by default) ", required = true)
    private File output;

    @Option(names = {"-v", "--values"}, description = "Values yaml ")
    private File valuesFile;

    @Option(names = {"-f", "--force"}, description = "Rewrite output", defaultValue = "false")
    private boolean forceRewrite;

    @Option(names = {"--value"},
            description = "Parametry nadpisujace wartosci z pliku values --value <nazwa>=<wartość>",
            paramLabel = "<nazwa>=<wartość>")
    private Map<String, String> extraArgs = new HashMap<>();

    @Override
    public Integer call() throws Exception {
        File templateManifestFile = new File(templateDir, "manifest.yaml");
        File templatedFilesDirectory = new File(templateDir, "files");

        Manifest manifest = loadManifest(new FileInputStream(templateManifestFile));
        MustacheTaskParameters parameters = new MustacheTaskParameters(
                templatedFilesDirectory,
                forceRewrite,
                output,
                merge(
                        extraArgs,
                        merge(
                                loadMapParameters(this.valuesFile),
                                loadMapParameters(
                                        new File(templateDir, manifest.getValues().getDefaults()))
                        )
                )
        );
        new TemplateProcessor(manifest)
                .execute(
                        parameters.getInput().toPath(),
                        parameters.getOutput().toPath(),
                        parameters.getValues()
                );
        return 0;
    }

    private Map<String, String> merge(Map<String, String> values, Map<String, String> defaults) {
        HashMap<String, String> result = new HashMap<>();
        result.putAll(defaults);
        result.putAll(values);
        return result;
    }

    private Manifest loadManifest(InputStream inputStream) throws IOException {
        return new ObjectMapper(new YAMLFactory()).readValue(inputStream, Manifest.class);
    }

    private Map<String, String> loadMapParameters(File parameters) throws IOException {
        if (parameters == null) {
            return new HashMap<>();
        }
        return new ObjectMapper(new YAMLFactory()).readValue(parameters,
                new TypeReference<Map<String, String>>() {
                });
    }

    public static void main(String... args) {
        System.exit(
                new CommandLine(new MustacheCli()).execute(args)
        );
    }
}
