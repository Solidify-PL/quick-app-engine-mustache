package com.rhizomind.quickapp.mustache;

import java.io.File;
import java.util.Map;
import lombok.Value;

@Value
public class MustacheTaskParameters {

    File input;
    boolean forceRewrite;
    File output;
    Map<String, String> values;

    public MustacheTaskParameters(File input, boolean forceRewrite, File output,
            Map<String, String> values) {
        validateInput(input);
        validateOutput(output, forceRewrite);

        this.input = input;
        this.values = values;
        this.forceRewrite = forceRewrite;
        this.output = output;
    }

    private void validateOutput(File output, boolean rewrite) {
        if (!output.exists()) {
            throw new IllegalArgumentException("output does not exist");
        }
        if (!output.isDirectory()) {
            throw new IllegalArgumentException("output is not a directory");
        }
        if (output.list().length > 0 && !rewrite) {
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
