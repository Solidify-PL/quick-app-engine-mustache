package com.quickapp.engine.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;

import static com.google.common.base.Preconditions.checkArgument;

@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DirectoryUtils {

    private static final String REFER_TO_README = "Please, refer to the README 'How to use' section.";

    public static File createDirectoryIfNotExists(String directory) {
        return createDirectoryIfNotExists(new File(directory));
    }

    public static File createDirectoryIfNotExists(File directory) {
        String path = directory.getAbsolutePath();
        log.info("Creating directory '{}'...", path);

        if (directory.exists()) {
            checkArgument(directory.isDirectory(),
                    "Path '%s' must point to the empty directory. %s", path, REFER_TO_README);
            String[] filesInTargetDirectory = directory.list();
            checkArgument(filesInTargetDirectory != null && filesInTargetDirectory.length == 0,
                    "Directory '%s' must be empty. %s", path, REFER_TO_README);
        } else {
            checkArgument(directory.mkdir(),
                    "Directory '%s' creation failed. Maybe system lacks elevation? %s", path, REFER_TO_README);
        }

        log.debug("Directory created: '{}'", path);
        return directory;
    }

    public static void removeDir(File directory) {
        String path = directory.getAbsolutePath();
        log.info("Removing directory '{}'...", path);

        if (directory.exists()) {
            try {
                FileUtils.deleteDirectory(directory);
            } catch (IOException ex) {
                log.error("Could not delete directory '{}'. Cause: {}", path, ex.getMessage(), ex);
                throw new IllegalStateException("Could not delete directory '" + path +
                        "'. Cause: " + ex.getMessage(), ex);
            }

            log.debug("Directory '{}' removed", path);
        } else {
            log.debug("Directory '{}' already removed or it did not exist", path);
        }
    }

    public static void createParentDirectories(File newFile) {
        try {
            FileUtils.createParentDirectories(newFile);
        } catch (IOException ex) {
            log.error("Could not create parent directories for file '{}'. Cause: {}", newFile.getAbsolutePath(), ex.getMessage(), ex);
            throw new IllegalStateException("Could not create parent directories for file '" + newFile.getAbsolutePath() +
                    "'. Cause: " + ex.getMessage(), ex);
        }
    }
}
