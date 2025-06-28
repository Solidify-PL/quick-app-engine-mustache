package com.rhizomind.quickapp.mustache;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.HashSet;


class ManifestTest {

    @Test
    void testDeserialization() throws IOException {
        Manifest manifest = new ObjectMapper(new YAMLFactory())
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .readValue(getClass().getResource("./manifest01.yaml"), Manifest.class);

        Assertions.assertEquals(
                newHashSet(".*jar"),
                manifest.getExcludeFromProcessingRegexps()
        );
    }

    private static <T> HashSet<T> newHashSet(T...elements) {
        HashSet<T> result = new HashSet<>();
        for (T t : elements) {
            result.add(t);
        }
        return result;
    }
}
