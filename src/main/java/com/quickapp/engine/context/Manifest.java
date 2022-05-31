package com.quickapp.engine.context;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.List;

import static com.google.common.base.Preconditions.checkNotNull;

@Getter
public class Manifest {

    public static final String MANIFEST_FILE_NAME = "quick-app-manifest.json";

    private static final String REFER_TO_README = "Please, refer to the README 'Manifest' section.";

    private final String name;
    private final String description;
    private final List<String> tags;
    private final List<Variable> variables;
    private final List<PathsOverrides> pathsOverrides;
    private final List<String> justCopy;

    @JsonCreator
    public Manifest(
            @JsonProperty("name") String name,
            @JsonProperty("description") String description,
            @JsonProperty("tags") List<String> tags,
            @JsonProperty("variables") List<Variable> variables,
            @JsonProperty("pathsOverrides") List<PathsOverrides> pathsOverrides,
            @JsonProperty("justCopy") List<String> justCopy) {

        this.name = checkNotNull(name, "Property 'name' cannot be null. %s", REFER_TO_README);
        this.description = checkNotNull(description, "Property 'description' cannot be null. %s", REFER_TO_README);
        this.tags = tags;
        this.variables = variables;
        this.pathsOverrides = pathsOverrides;
        this.justCopy = justCopy;
    }

    @Getter
    public static class Variable {
        private final String id;
        private final String name;
        private final String description;
        private final String defaultValue;

        @JsonCreator
        private Variable(
                @JsonProperty("id") String id,
                @JsonProperty("name") String name,
                @JsonProperty("description") String description,
                @JsonProperty("defaultValue") String defaultValue) {

            this.id = checkNotNull(id, "Property 'id' cannot be null. %s", REFER_TO_README);
            this.name = checkNotNull(name, "Property 'name' cannot be null. %s", REFER_TO_README);
            this.description = checkNotNull(description, "Property 'description' cannot be null. %s", REFER_TO_README);
            this.defaultValue = defaultValue;
        }
    }

    @Getter
    public static class PathsOverrides {
        private final String fromVariable;
        private final String directoriesSeparator;

        @JsonCreator
        private PathsOverrides(
                @JsonProperty("fromVariable") String fromVariable,
                @JsonProperty("directoriesSeparator") String directoriesSeparator) {

            this.fromVariable = checkNotNull(fromVariable, "Property 'fromVariable' cannot be null. %s",
                    REFER_TO_README);
            this.directoriesSeparator = checkNotNull(directoriesSeparator, "Property 'directoriesSeparator' " +
                    "cannot be null. %s", REFER_TO_README);
        }
    }
}