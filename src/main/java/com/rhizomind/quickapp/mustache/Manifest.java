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
    private String version;
    private String description;
    @Singular
    private List<String> tags;
    private String engine;
    private ValuesConfig values;
    @Singular
    private Set<String> excludeFromProcessingRegexps;


    public Manifest() {
        tags = new ArrayList<>();
        excludeFromProcessingRegexps = new HashSet<>();
        values = new ValuesConfig();
    }
}
