package com.quickapp.engine.steps;

import com.quickapp.engine.context.ExecutionContext;
import com.quickapp.engine.context.Manifest;
import com.quickapp.engine.utils.FileReader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.File;

@Slf4j
@RequiredArgsConstructor
public class ReadManifestStep implements Step {

    private final FileReader fileReader;

    @Override
    public void execute(ExecutionContext context) {
        log.info("Reading manifest...");
        File manifestFile = context.getSourceDirectory()
                .getFile(Manifest.MANIFEST_FILE_NAME);

        Manifest manifest = fileReader.readObjectFromJson(manifestFile, Manifest.class);
        context.setManifest(manifest);

        log.debug("Manifest read: {}", fileReader.parseObjectToYaml(manifest));
    }
}
