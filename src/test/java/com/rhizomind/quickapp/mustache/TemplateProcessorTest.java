package com.rhizomind.quickapp.mustache;

import com.github.mustachejava.*;
import com.github.mustachejava.reflect.ReflectionObjectHandler;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import static java.nio.file.Files.createTempDirectory;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TemplateProcessorTest {

    private Path inputDirectory;
    private Path outputDirectory;
    private Path firstLevelFile;
    private Path firstLevelDir;
    private Path secondLevelFile;
    private Path secondLevelFile2;
    private Map<String, String> parameters;
    private Path firstLevelDir2;

    private TemplateProcessor templateProcessor;

    @BeforeEach
    void setUp() throws IOException {
        inputDirectory = createTempDirectory("mustache-input");

        firstLevelDir = new File(inputDirectory.toFile(), "level1-directory").toPath();
        firstLevelDir2 = new File(inputDirectory.toFile(), "{{parameter}}").toPath();
        firstLevelDir.toFile().mkdirs();
        firstLevelDir2.toFile().mkdirs();


        firstLevelFile = createFile(inputDirectory.toFile(), "1st-level-file", null);
        secondLevelFile2 = createFile(firstLevelDir2.toFile(), "test.txt", "123-{{parameter}}-456".getBytes());
        secondLevelFile = createFile(firstLevelDir.toFile(), "2nd-level-file", null);

        parameters = new HashMap<>();
        parameters.put("parameter", "com.rhizomind.qa");

        outputDirectory = createTempDirectory("mustache-output");

        templateProcessor = new TemplateProcessor();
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

    @AfterEach
    public void afterAll(){
        deleteDirectory(inputDirectory.toFile());
        deleteDirectory(outputDirectory.toFile());
    }

    @Test
    public void shouldCopyLevel1Files() throws IOException {
        var outputDirectory = createTempDirectory("mustache-output");

        templateProcessor.execute(inputDirectory, outputDirectory, parameters);

        assertTrue(new File(outputDirectory.toFile(), firstLevelFile.toFile().getName()).exists());
    }

    @Test
    public void shouldCopyLevel2Files() throws IOException {
        templateProcessor.execute(inputDirectory, outputDirectory, parameters);

        assertTrue(new File(firstLevelDir.toFile(), secondLevelFile.toFile().getName()).exists());
    }

    @Test
    public void shouldCopyParameterizedPath() throws IOException {
        templateProcessor.execute(inputDirectory, outputDirectory, parameters);

        File file = new File(outputDirectory.toFile() + "/com/rhizomind/qa/test.txt");

        assertTrue(file.exists());
        assertTrue(file.isFile());
    }

    @Test
    public void shouldProcessTemplatedFiles() throws IOException {
        templateProcessor.execute(inputDirectory, outputDirectory, parameters);

        assertEquals(
                "123-com.rhizomind.qa-456",
                Files.readString(new File(outputDirectory.toFile() + "/com/rhizomind/qa/test.txt").toPath())
        );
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
