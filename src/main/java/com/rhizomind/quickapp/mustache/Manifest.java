package com.rhizomind.quickapp.mustache;

import lombok.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
public class Manifest {

    private String name;
    private String engine;
    private String description;
    @Singular
    private List<String> tags;
    @Singular
    private Set<String> excludeFromProcessingRegexps;
    @Singular
    private List<ManifestVariable> variables;

    public Manifest() {
        tags = new ArrayList<>();
        excludeFromProcessingRegexps = new HashSet<>();
        variables = new ArrayList<>();
    }
}
