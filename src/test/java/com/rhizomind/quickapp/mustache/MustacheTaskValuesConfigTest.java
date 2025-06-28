package com.rhizomind.quickapp.mustache;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

class MustacheTaskValuesConfigTest {

    @Test
    void shouldAcceptParamtersGivenInputExistsAndOutputIsEmptyDir() throws IOException {
        File input = Files.createTempDirectory("mustache-test-input-").toFile();
        File output = Files.createTempDirectory("mustache-test-input-").toFile();
        ;
        new MustacheTaskParameters(
                input, false, output, new HashMap<>()
        );
    }

    @Test
    void shouldRejectParamtersGivenInputExistsAndOutputIsNotEmptyDir() throws IOException {
        File input = Files.createTempDirectory("mustache-test-input-").toFile();
        File output = Files.createTempDirectory("mustache-test-input-").toFile();
        Path tempFile = Files.createTempFile(output.toPath(), "prefix", "suffix");

        try {
            new MustacheTaskParameters(
                    input, false, output, new HashMap<>()
            );
            fail("should have rejected non-empty output");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    void shouldAcceptParamtersGivenInputExistsAndOutputIsNotEmptyDirAndRewrite() throws IOException {
        File input = Files.createTempDirectory("mustache-test-input-").toFile();
        File output = Files.createTempDirectory("mustache-test-input-").toFile();
        Path tempFile = Files.createTempFile(output.toPath(), "prefix", "suffix");

        new MustacheTaskParameters(
                input, true, output, new HashMap<>()
        );
    }
}
