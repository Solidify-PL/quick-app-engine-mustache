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

    @Test
    public void shouldProcessTemplatedFiles() throws IOException {
        execute(inputDirectory, outputDirectory, parameters);

        assertEquals(
                "123-com.rhizomind.qa-456",
                Files.readString(new File(outputDirectory.toFile() + "/com/rhizomind/qa/test.txt").toPath())
        );
    }

    private DefaultMustacheFactory mf4Paths = new DefaultMustacheFactory();
    {
        mf4Paths.setObjectHandler(new ReflectionObjectHandler() {

            @Override
            public String stringify(Object object) {
                return super.stringify(object)
                        .replace(".", File.separator);
            }
        });
    }
    private DefaultMustacheFactory mf4Files = new DefaultMustacheFactory();

    public  void execute(Path srcBasePath, Path dstBasePath, Map<String, String> parameters) throws IOException {
        Files.walk(srcBasePath)
                .filter(item -> !item.equals(srcBasePath))
                .forEach(srcPath -> {
                    Path destPath = calculateDstPath(srcBasePath, dstBasePath, parameters, srcPath);
                    processFile(srcPath, destPath, parameters);
                });
    }

    private Path calculateDstPath(Path srcBasePath, Path dstBasePath, Map<String, String> parameters, Path srcPath) {
        return dstBasePath.resolve(
                executeMustache(srcBasePath.relativize(srcPath).toString(), parameters)
        );
    }

    private String executeMustache(String value, Map<String, String> parameters) {
        var outBaos = new ByteArrayOutputStream();
        var writer = new OutputStreamWriter(outBaos);
        Mustache mustache = mf4Paths.compile(new StringReader(value), "example");
        mustache.execute(writer, parameters);
        try {
            writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return new String(outBaos.toByteArray());
    }

    private void processFile(Path source, Path dest, Map<String, String> parameters) {
        try {
            if (source.toFile().isDirectory()) {
                return;
            }
            File dstFile = dest.toFile();
            dstFile.getParentFile().mkdirs();
            dstFile.createNewFile();

            try (FileReader reader = new FileReader(source.toFile()); FileWriter writer = new FileWriter(dstFile)) {
                Mustache mustache = mf4Files.compile(reader, "example");
                mustache.execute(writer, parameters);
            }
        } catch (Exception e) {
            e.printStackTrace();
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
