package com.rhizomind.quickapp.mustache;

import com.github.mustachejava.DefaultMustacheFactory;
import com.github.mustachejava.Mustache;
import com.github.mustachejava.reflect.ReflectionObjectHandler;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;

public class TemplateProcessor {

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

    public  void execute(Path srcBasePath, Path dstBasePath, Map<String, String> parameters, Set<String> excludeFromProcessingRegExs) throws IOException {
        Files.walk(srcBasePath)
                .filter(item -> !item.equals(srcBasePath))
                .forEach(srcPath -> {
                    Path destPath = calculateDstPath(srcBasePath, dstBasePath, parameters, srcPath);
                    if (matchesAnyOfPatterns(dstBasePath.relativize(destPath).toString(), excludeFromProcessingRegExs)) {
                        copyFile(srcPath, destPath);
                    } else {
                        processFile(srcPath, destPath, parameters);
                    }
                });
    }

    private boolean matchesAnyOfPatterns(String value, Set<String> patterns) {
        if (patterns.isEmpty())
            return false;

        Boolean aBoolean = patterns.stream()
                .map(pattern -> Pattern.compile(pattern).matcher(value).matches())
                .filter(a -> a)
                .findFirst()
                .orElse(false);
        return aBoolean;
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

    private void copyFile(Path source, Path dest) {
        try {
            if (source.toFile().isDirectory()) {
                return;
            }
            File dstFile = dest.toFile();
            dstFile.getParentFile().mkdirs();
            dstFile.createNewFile();
            Files.copy(source, dest, REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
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

}
