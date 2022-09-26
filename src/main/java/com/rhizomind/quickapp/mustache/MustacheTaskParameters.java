package com.rhizomind.quickapp.mustache;

import lombok.Value;

import java.io.File;
import java.util.Map;

@Value
public class MustacheTaskParameters {
    private final File input;
    private final boolean rewrite;
    private final File output;
    private final Map<String, String> parameters;

    public MustacheTaskParameters(File input, boolean rewrite, File output, Map<String, String> parameters) {
        validateInput(input);
        validateOutput(output, rewrite);

        this.input = input;
        this.rewrite = rewrite;
        this.output = output;
        this.parameters = parameters;
    }

    private void validateOutput(File output, boolean rewrite) {
        if (!output.exists()) {
            throw new IllegalArgumentException("output does not exist");
        }
        if (!output.isDirectory()) {
            throw new IllegalArgumentException("output is not a directory");
        }
        if (output.list().length>0 && !rewrite) {
            throw new IllegalArgumentException("output directory is not empty");
        }
    }

    private void validateInput(File input1) {
        if (!input1.exists()) {
            throw new IllegalArgumentException("input does not exist");
        }
        if (!input1.isDirectory()) {
            throw new IllegalArgumentException("input is not a directory");
        }
    }

}
