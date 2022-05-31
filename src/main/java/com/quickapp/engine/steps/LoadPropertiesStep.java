package com.quickapp.engine.steps;

import com.quickapp.engine.context.ExecutionContext;
import com.quickapp.engine.context.QuickappProperties;
import com.quickapp.engine.utils.FileReader;
import com.quickapp.engine.utils.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.File;

@Slf4j
@RequiredArgsConstructor
public class LoadPropertiesStep implements Step {

    private final FileReader fileReader;
    private final String propertiesFileName;

    @Override
    public void execute(ExecutionContext context) {
        log.info("Loading Quickapp properties...");

        if (propertiesFileName.startsWith("classpath:")) {
            Resource propertiesResource = new Resource(propertiesFileName.substring("classpath:".length()));
            QuickappProperties properties = fileReader
                    .readObjectFromYaml(propertiesResource.getFile(), QuickappProperties.class);
            context.setProperties(properties);
        } else {
            QuickappProperties properties = fileReader
                    .readObjectFromYaml(new File(propertiesFileName), QuickappProperties.class);
            context.setProperties(properties);
        }

        log.debug("Quickapp properties loaded into context. Properties:\n{}", fileReader
                .parseObjectToYaml(context.getProperties()));
    }
}
