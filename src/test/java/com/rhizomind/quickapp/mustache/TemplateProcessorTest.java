package com.rhizomind.quickapp.mustache;

import com.github.mustachejava.*;
import com.github.mustachejava.reflect.ReflectionObjectHandler;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import static java.nio.file.Files.createTempDirectory;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;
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

    @BeforeEach
    void setUp() throws IOException {
        inputDirectory = createTempDirectory("mustache-input");

        firstLevelDir = new File(inputDirectory.toFile(), "level1-directory").toPath();
        firstLevelDir2 = new File(inputDirectory.toFile(), "{{parameter}}").toPath();

        firstLevelFile = new File(inputDirectory.toFile(), "1st-level-file").toPath();
        secondLevelFile2 = new File(firstLevelDir2.toFile(), "test.txt").toPath();
        secondLevelFile = new File(
                firstLevelDir.toFile(),
                "2nd-level-file"
        ).toPath();

        firstLevelDir.toFile().mkdirs();
        firstLevelDir2.toFile().mkdirs();

        Files.createFile(firstLevelFile);
        Files.createFile(secondLevelFile2);
        Files.createFile(secondLevelFile);

        parameters = new HashMap<>();
        parameters.put("parameter", "com.rhizomind.qa");

        outputDirectory = createTempDirectory("mustache-output");
    }

    @AfterEach
    public void afterAll(){
        deleteDirectory(inputDirectory.toFile());
        deleteDirectory(outputDirectory.toFile());
    }

    @Test
    public void shouldCopyLevel1Files() throws IOException {
        var outputDirectory = createTempDirectory("mustache-output");

        execute(inputDirectory, outputDirectory, parameters);

        assertTrue(new File(outputDirectory.toFile(), firstLevelFile.toFile().getName()).exists());
    }

    @Test
    public void shouldCopyLevel2Files() throws IOException {
        execute(inputDirectory, outputDirectory, parameters);

        assertTrue(new File(firstLevelDir.toFile(), secondLevelFile.toFile().getName()).exists());
    }

    @Test
    public void shouldCopyParameterizedPath() throws IOException {
        execute(inputDirectory, outputDirectory, parameters);

        File file = new File(outputDirectory.toFile() + "/com/rhizomind/qa/test.txt");

        assertTrue(file.exists());
        assertTrue(file.isFile());
    }

    private DefaultMustacheFactory mf = new DefaultMustacheFactory();
    {
        mf.setObjectHandler(new ReflectionObjectHandler() {

            @Override
            public String stringify(Object object) {
                return super.stringify(object)
                        .replace(".", File.separator);
            }
        });
    }

    public  void execute(Path srcBasePath, Path dstBasePath, Map<String, String> parameters) throws IOException {
        Files.walk(srcBasePath)
                .filter(item -> !item.equals(srcBasePath))
                .forEach(srcPath -> copy(
                        srcPath,
                        calculateDstPath(srcBasePath, dstBasePath, parameters, srcPath)
                ));
    }

    private Path calculateDstPath(Path srcBasePath, Path dstBasePath, Map<String, String> parameters, Path srcPath) {
        return dstBasePath.resolve(
                executeMustache(srcBasePath.relativize(srcPath).toString(), parameters)
        );
    }

    private String executeMustache(String value, Map<String, String> parameters) {
        var outBaos = new ByteArrayOutputStream();
        var writer = new OutputStreamWriter(outBaos);
        Mustache mustache = mf.compile(new StringReader(value), "example");
        Code[] codes = mustache.getCodes();
        mustache.execute(writer, parameters);
        try {
            writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return new String(outBaos.toByteArray());
    }

    private void copy(Path source, Path dest) {
        try {
            dest.toFile().mkdirs();
            Files.copy(source, dest, REPLACE_EXISTING);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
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
