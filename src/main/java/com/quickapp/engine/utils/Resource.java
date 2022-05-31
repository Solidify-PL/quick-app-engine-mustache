package com.quickapp.engine.utils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.File;

@Slf4j
@RequiredArgsConstructor
public class Resource {

    private final String fileName;

    public static boolean exists(String filePath) {
        return null != Thread.currentThread()
                .getContextClassLoader()
                .getResource(filePath);
    }

    public File getFile() {
        log.info("Getting file {} from classpath...", fileName);

        String fileNameNoWhiteSigns = Thread.currentThread().getContextClassLoader()
                .getResource(this.fileName)
                .getFile()
                .replace("%20", " ");

        return new File(fileNameNoWhiteSigns);
    }
}
