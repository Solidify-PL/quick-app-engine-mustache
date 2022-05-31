package com.quickapp.engine.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;

@Slf4j
public class FileReader {

    private static final ObjectMapper yamlObjectMapper = new ObjectMapper(new YAMLFactory());
    private static final ObjectMapper jsonObjectMapper = new ObjectMapper();

    public <T> T readObjectFromYaml(File file, Class<T> clazz) {
        return readObject(file, clazz, yamlObjectMapper);
    }

    public <T> T readObjectFromJson(File file, Class<T> clazz) {
        return readObject(file, clazz, jsonObjectMapper);
    }

    public <T> String parseObjectToYaml(T object) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            yamlObjectMapper.writeValue(out, object);
        } catch (IOException ex) {
            log.error("Could not write object to YAML. Cause: {}", ex.getMessage(), ex);
            throw new IllegalStateException("Could not write object to YAML. Cause: " + ex.getMessage(), ex);
        }
        return new String(out.toByteArray());
    }

    private <T> T readObject(File file, Class<T> clazz, ObjectMapper objectMapper) {
        log.info("Loading {} object from '{}'", clazz.getName(), file);

        try {
            return objectMapper.readValue(file, clazz);
        } catch (IOException ex) {
            log.error("Could not load {} object from '{}'. Cause: {}", clazz.getName(), file, ex.getMessage(), ex);
            throw new IllegalStateException("Could not load object. Cause: " + ex.getMessage(), ex);
        }
    }
}
