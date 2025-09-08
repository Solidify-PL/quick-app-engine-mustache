package com.rhizomind.quickapp.mustache;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;

@Command(
        name = "mustache-cli",
        mixinStandardHelpOptions = true,
        version = "mustache-cli 4.0",
        description = "generate repository from a template"
)
public class MustacheCli implements Callable<Integer> {

    @Option(names = {"-i",
            "--input"}, description = "Input directory (template files)", required = true)
    private File inputDir;

    @Option(names = {"-o",
            "--output"}, description = "Output directory (Workdir by default) ", required = true)
    private File outputDir;

    @Option(names = {"-v", "--values"}, description = "Values yaml ")
    private File valuesFile;

    @Option(names = {"-e", "--exclude"}, description = "Exclude from processing RegExps")
    private Set<String> excludeFromProcessingRegexps;

    @Option(names = {"-f", "--force"}, description = "Rewrite output", defaultValue = "false")
    private boolean forceRewrite;

    @Option(names = {"--value"},
            description = "Parametry nadpisujace wartosci z pliku values --value <nazwa>=<wartość>",
            paramLabel = "<nazwa>=<wartość>")
    private Map<String, String> extraArgs = new HashMap<>();

    @Override
    public Integer call() throws Exception {
        if (outputDir.exists()) {
            if (!outputDir.isDirectory()) {
                throw new IllegalArgumentException(
                        "Output directory '" + outputDir.getAbsolutePath()
                                + "' is not a directory");
            }
        } else {
            outputDir.mkdirs();
        }
        if (valuesFile.exists()) {
            if (!valuesFile.isFile()) {
                throw new IllegalArgumentException(
                        "values file '" + valuesFile.getAbsolutePath()
                                + "' is not a file");
            }
        } else {
            throw new IllegalArgumentException(
                    "values file '" + valuesFile.getAbsolutePath()
                            + "' does not exist");
        }

        var values = merge(extraArgs, loadMapParameters(this.valuesFile));
        MustacheTaskParameters parameters = new MustacheTaskParameters(
                inputDir,
                forceRewrite,
                outputDir,
                values
        );
        new TemplateProcessor()
                .execute(
                        parameters.getInput().toPath(),
                        parameters.getOutput().toPath(),
                        parameters.getValues(),
                        excludeFromProcessingRegexps == null ? Collections.emptySet()
                                : excludeFromProcessingRegexps
                );
        return 0;
    }

    private Map<String, String> merge(Map<String, String> values, Map<String, String> defaults) {
        HashMap<String, String> result = new HashMap<>();
        result.putAll(defaults);
        result.putAll(values);
        return result;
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
