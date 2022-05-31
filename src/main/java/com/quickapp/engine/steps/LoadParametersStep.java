package com.quickapp.engine.steps;

import com.quickapp.engine.context.ExecutionContext;
import com.quickapp.engine.utils.FileReader;
import com.quickapp.engine.utils.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.util.Map;

@Slf4j
@RequiredArgsConstructor
public class LoadParametersStep implements Step {

    private final FileReader fileReader;
    private final String parametersFilePath;

    @Override
    @SuppressWarnings("unchecked")
    public void execute(ExecutionContext context) {
        log.info("Loading Quickapp parameters...");

        if (parametersFilePath.startsWith("classpath:")) {
            Resource parametersResource = new Resource(parametersFilePath.substring("classpath:".length()));
            Map<String, String> parameters = fileReader.readObjectFromJson(parametersResource.getFile(), Map.class);
            context.setParameters(parameters);
        } else {
            Map<String, String> parameters = fileReader.readObjectFromJson(new File(parametersFilePath), Map.class);
            context.setParameters(parameters);
        }

        log.debug("Quickapp parameters loaded into context. Parameters:\n{}", fileReader
                .parseObjectToYaml(context.getParameters()));
    }
}
