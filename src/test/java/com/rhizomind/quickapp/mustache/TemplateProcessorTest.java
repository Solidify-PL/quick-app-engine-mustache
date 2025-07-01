package com.rhizomind.quickapp.mustache;

import static java.nio.file.Files.createTempDirectory;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TemplateProcessorTest {

    private Path inputDirectory;
    private Path outputDirectory;
    private Path firstLevelFile;
    private Path firstLevelFile2;
    private Path firstLevelDir;
    private Path firstLevelDir2;
    private Path secondLevelFile;
    private Path secondLevelFile2;

    private TemplateProcessor templateProcessor;
    private Map<String, String> parameters;

    @BeforeEach
    void setUp() throws IOException {
        inputDirectory = createTempDirectory("mustache-input");

        firstLevelDir = new File(inputDirectory.toFile(), "level1-directory").toPath();
        firstLevelDir2 = new File(inputDirectory.toFile(), "{{parameter}}").toPath();
        firstLevelDir.toFile().mkdirs();
        firstLevelDir2.toFile().mkdirs();

        firstLevelFile = createFile(inputDirectory.toFile(), "1st-level-file", null);
        firstLevelFile2 = createFile(inputDirectory.toFile(), "test2-unprocessed.txt",
                "123-{{parameter}}-456".getBytes());
        secondLevelFile = createFile(firstLevelDir.toFile(), "2nd-level-file", null);
        secondLevelFile2 = createFile(firstLevelDir2.toFile(), "test.txt",
                "123-{{parameter}}-456".getBytes());

        parameters = new HashMap<>();
        parameters.put("parameter", "com.rhizomind.qa");

        outputDirectory = createTempDirectory("mustache-output");

        templateProcessor = new TemplateProcessor();
    }

    @AfterEach
    public void afterAll() {
        deleteDirectory(inputDirectory.toFile());
        deleteDirectory(outputDirectory.toFile());
    }

    @Test
    public void shouldCopyLevel1Files() throws IOException {
        var outputDirectory = createTempDirectory("mustache-output");

        templateProcessor.execute(inputDirectory, outputDirectory, parameters,
                Set.of(".*unprocessed.*"));

        assertTrue(new File(outputDirectory.toFile(), firstLevelFile.toFile().getName()).exists());
    }

    @Test
    public void shouldCopyLevel2Files() throws IOException {
        templateProcessor.execute(inputDirectory, outputDirectory, parameters,
                Set.of(".*unprocessed.*"));

        assertTrue(new File(firstLevelDir.toFile(), secondLevelFile.toFile().getName()).exists());
    }

    @Test
    public void shouldCopyParameterizedPath() throws IOException {
        templateProcessor.execute(inputDirectory, outputDirectory, parameters,
                Set.of(".*unprocessed.*"));

        File file = new File(outputDirectory.toFile() + "/com/rhizomind/qa/test.txt");

        assertTrue(file.exists());
        assertTrue(file.isFile());
    }

    @Test
    public void shouldProcessTemplatedFiles() throws IOException {
        templateProcessor.execute(inputDirectory, outputDirectory, parameters,
                Set.of(".*unprocessed.*"));

        assertEquals(
                "123-com.rhizomind.qa-456",
                Files.readString(
                        new File(outputDirectory.toFile() + "/com/rhizomind/qa/test.txt").toPath())
        );
    }

    @Test
    void shouldExcludeFileFromProcessingBasedOnRegex() throws IOException {
        HashSet<String> result = new HashSet<>();
        result.add("test2-unprocessed\\.txt");
        templateProcessor.execute(inputDirectory, outputDirectory, parameters,
                Set.of(".*unprocessed.*"));

        assertEquals(
                "123-{{parameter}}-456",
                Files.readString(
                        new File(outputDirectory.toFile() + "/test2-unprocessed.txt").toPath())
        );
    }

    private Path createFile(File parent, String name, byte[] content) throws IOException {
        var result = new File(parent, name).toPath();
        Files.createFile(result);

        if (content != null) {
            FileOutputStream fileOutputStream = new FileOutputStream(result.toFile());
            fileOutputStream.write(content);
            fileOutputStream.close();
        }

        return result;
    }

    boolean deleteDirectory(File directoryToBeDeleted) {
        File[] allContents = directoryToBeDeleted.listFiles();
        if (allContents != null) {
            for (File file : allContents) {
                deleteDirectory(file);
            }
        }
        return directoryToBeDeleted.delete();
    }
}
