package com.quickapp.engine.steps;

import com.github.mustachejava.Mustache;
import com.github.mustachejava.MustacheFactory;
import com.quickapp.engine.context.ExecutionContext;
import com.quickapp.engine.context.Manifest;
import com.quickapp.engine.utils.FileBrowser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.nio.channels.FileChannel;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
public class CopyFilesStep implements Step {

    private static final String FILE_SEPARATOR = Matcher.quoteReplacement(File.separator);

    private final MustacheFactory mustacheFactory;

    @Override
    public void execute(ExecutionContext context) {
        log.info("Copying files from temporary directory to target directory with filled placeholders...");
        Manifest manifest = context.getManifest();
        Map<String, String> parameters = context.getParameters();

        FileBrowser sourceDirectory = context.getSourceDirectory();
        FileBrowser targetDirectory = context.getTargetDirectory();
        Map<String, String> variables = getVariables(manifest, parameters);
        List<Manifest.PathsOverrides> pathsOverrides = manifest.getPathsOverrides();

        sourceDirectory
                .listFiles().stream()
                .filter(this::skipManifestFile)
                .forEach(sourceFile -> {

                    boolean processWithMustache = manifest.getJustCopy().stream()
                            .noneMatch(justCopy -> sourceFile.getPath().contains(justCopy));

                    File targetFile = createTargetFile(
                            sourceDirectory,
                            targetDirectory,
                            variables,
                            pathsOverrides,
                            sourceFile);
                    replacePlaceholders(sourceFile.getFile(), targetFile, variables, processWithMustache);
                    log.trace("\n\t(source) - {}\n\t(target) - {}", sourceFile, targetFile);
                });

        log.debug("All files copied from temporary directory to target directory");
    }

    private Map<String, String> getVariables(Manifest manifest, Map<String, String> parameters) {
        return manifest.getVariables().stream()
                .collect(Collectors.toMap(Manifest.Variable::getId, variable -> parameters.get(variable.getId())));
    }

    private File createTargetFile(
            FileBrowser sourceDirectory,
            FileBrowser targetDirectory,
            Map<String, String> variables,
            List<Manifest.PathsOverrides> pathsOverrides,
            FileBrowser sourceFile) {

        String targetPath = resolvePlaceholdersInPath(sourceFile.getPath(), pathsOverrides, variables)
                .substring(sourceDirectory.getPath().length());
        return targetDirectory.create(targetPath).getFile();
    }

    private boolean skipManifestFile(FileBrowser file) {
        return !file.getPath().endsWith(Manifest.MANIFEST_FILE_NAME);
    }

    private void replacePlaceholders(File sourceFile, File targetFile, Map<String, String> variables, boolean processWithMustache) {
        if (processWithMustache) {
            processWithMustache(sourceFile, targetFile, variables);
        } else {
            justCopy(sourceFile, targetFile);
        }
    }

    private void justCopy(File sourceFile, File targetFile) {
        try (FileChannel source = new FileInputStream(sourceFile).getChannel()) {
            try (FileChannel destination = new FileOutputStream(targetFile).getChannel()) {
                destination.transferFrom(source, 0, source.size());
            }
        } catch (IOException ex) {
            log.error("Error happened during copying: \n\t(source) - {}\n\t(target) - {}. Cause: {}",
                    sourceFile, targetFile, ex.getMessage(), ex);
            throw new IllegalStateException("Could not copy files. Cause: " + ex.getMessage(), ex);
        }
    }

    public void processWithMustache(File sourceFile, File targetFile, Map<String, String> variables) {
        try (Writer writer = new FileWriter(targetFile)) {
            Reader sourceReader = new FileReader(sourceFile);
            Mustache mustache = mustacheFactory.compile(sourceReader, "generator");
            mustache.execute(writer, variables);
            writer.flush();
        } catch (IOException ex) {
            log.error("Error happened during processing: \n\t(source) - {}\n\t(target) - {}\n\tvariables - {}. Cause: {}",
                    sourceFile, targetFile, variables, ex.getMessage(), ex);
            throw new IllegalStateException("Could not replace placeholders. Cause: " + ex.getMessage(), ex);
        }
    }

    private String resolvePlaceholdersInPath(
            String path,
            List<Manifest.PathsOverrides> pathsOverrides,
            Map<String, String> variables) {

        return pathsOverrides.stream()
                .filter(pathsOverride -> path.contains(pathsOverride.getFromVariable()))
                .reduce(
                        path,
                        (currentPath, pathsOverride) -> resolvePlaceholderInPath(currentPath, pathsOverride, variables),
                        (currentPath, accumulator) -> currentPath);
    }

    private String resolvePlaceholderInPath(
            String path,
            Manifest.PathsOverrides pathsOverride,
            Map<String, String> variables) {

        String variable = pathsOverride.getFromVariable();
        String directoriesSeparator = pathsOverride.getDirectoriesSeparator();

        String replacement = variables.get(variable).replace(directoriesSeparator, FILE_SEPARATOR);
        return path.replace(variable, replacement);
    }
}
