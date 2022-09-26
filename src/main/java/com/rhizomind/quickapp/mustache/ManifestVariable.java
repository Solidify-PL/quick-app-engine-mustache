package com.rhizomind.quickapp.mustache;

import lombok.Data;

import java.util.List;

@Data
public class ManifestVariable {

    private String name;
    private String description;
    private String defaultValue;
    private String type;

    private List<ManifestVariableValue> values;

}
