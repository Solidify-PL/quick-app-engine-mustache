package com.quickapp.engine.steps;

import com.quickapp.engine.context.ExecutionContext;
import com.quickapp.engine.context.QuickappProperties;
import lombok.extern.slf4j.Slf4j;
import net.lingala.zip4j.ZipFile;
import net.lingala.zip4j.exception.ZipException;
import net.lingala.zip4j.model.ZipParameters;

import java.io.File;

@Slf4j
public class ZipStep implements Step {

    @Override
    public void execute(ExecutionContext context) {
        log.info("Zipping...");

        QuickappProperties properties = context.getProperties();

        File destinationFile = new File(properties.getTarget().getDestination() + File.separator +
                properties.getTarget().getName() + ".zip");

        ZipParameters zipParameters = new ZipParameters();
        zipParameters.setIncludeRootFolder(false);
        ZipFile zipFile = new ZipFile(destinationFile);

        try {
            zipFile.addFolder(context.getTargetDirectory().getFile(), zipParameters);
        } catch (ZipException ex) {
            log.error("Failed to create ZIP file '{}'. Cause: {}", zipFile.getFile().getAbsolutePath(), ex.getMessage(), ex);
            throw new IllegalStateException("Failed to create ZIP file '" + zipFile.getFile().getAbsolutePath() +
                    "'. Cause: " + ex.getMessage(), ex);
        }

        log.debug("Finished zipping '{}'", zipFile.getFile().getAbsolutePath());
    }
}
