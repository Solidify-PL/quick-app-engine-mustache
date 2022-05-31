package com.quickapp.engine;

import com.github.mustachejava.DefaultMustacheFactory;
import com.github.mustachejava.MustacheFactory;
import com.google.common.collect.Lists;
import com.quickapp.engine.context.ExecutionContext;
import com.quickapp.engine.steps.*;
import com.quickapp.engine.utils.FileReader;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.cli.*;

import java.util.List;

@Slf4j
public class QuickappEngineApplication {

    public static void main(String[] args) {
        Options options = new Options();

        Option properties = new Option("pr", "properties", true, "properties in yml");
        properties.setRequired(true);
        options.addOption(properties);

        Option parameters = new Option("pa", "parameters", true, "parameters in json");
        parameters.setRequired(true);
        options.addOption(parameters);

        CommandLineParser parser = new DefaultParser();
        HelpFormatter formatter = new HelpFormatter();

        try {
            CommandLine cmd = parser.parse(options, args);
            new QuickappEngineApplication()
                    .execute(
                            cmd.getOptionValue("properties"),
                            cmd.getOptionValue("parameters"));
        } catch (ParseException e) {
            log.error("Error during parsing. Cause: {}", e.getMessage(), e);
            formatter.printHelp("utility-name", options);
            System.exit(1);
        }
    }

    public void execute(String propertiesFilePath, String parametersFilePath) {
        log.info("Starting QuickappEngine...");

        FileReader fileReader = new FileReader();
        MustacheFactory mustacheFactory = new DefaultMustacheFactory();

        List<Step> steps = Lists.newArrayList(
                new LoadPropertiesStep(fileReader, propertiesFilePath),
                new LoadParametersStep(fileReader, parametersFilePath),
                new CloneGitRepoStep(),
                new ReadManifestStep(fileReader),
                new CopyFilesStep(mustacheFactory),
                new ZipStep(),
                new CleanupStep()
        );

        ExecutionContext context = new ExecutionContext();

        try {
            steps.forEach(step -> step.execute(context));
        } catch (Exception ex) {
            log.error("Processing aborted. Cause: {}", ex.getMessage(), ex);
            throw ex;
        }

        log.info("QuickappEngine finished execution");
    }
}
