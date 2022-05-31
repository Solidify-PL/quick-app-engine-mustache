package com.quickapp.engine.utils;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

@Slf4j
@Getter
public class FileBrowser {

    private final File file;

    public FileBrowser(File file) {
        checkNotNull(file, "File is is null. Cannot browse that.", file.getAbsolutePath());
        checkArgument(file.exists(), "File %s does not exist. Cannot browse that.", file.getAbsolutePath());
        this.file = file;
    }

    public FileBrowser(String filePath) {
        this(resolveFile(filePath));
    }

    private static File resolveFile(String filePath) {
        checkNotNull(filePath, "FilePath is is null. Cannot create file from that.", filePath);
        if (Resource.exists(filePath)) {
            return new Resource(filePath).getFile();
        }
        return new File(filePath);
    }

    public FileBrowser cd(String directory) {
        return new FileBrowser(buildRelativePath(directory));
    }

    public File getFile(String file) {
        return new File(buildRelativePath(file));
    }

    public List<FileBrowser> listFiles() {
        if (this.file.isDirectory()) {
            return Arrays.stream(Objects.requireNonNull(this.file.list()))
                    .map(filePath -> new FileBrowser(buildRelativePath(filePath)))
                    .flatMap(fileBrowser -> fileBrowser.listFiles().stream())
                    .collect(Collectors.toList());
        } else {
            return Collections.singletonList(this);
        }
    }

    @Override
    public String toString() {
        return getPath();
    }

    public String getPath() {
        return file.getAbsolutePath();
    }

    private String buildRelativePath(String file) {
        return getPath() + (file.startsWith(File.separator)
                            ? file
                            : File.separator + file);
    }

    public FileBrowser create(String relativePath) {
        File newFile = new File(buildRelativePath(relativePath));

        DirectoryUtils.createParentDirectories(newFile);

        try {
            if (!newFile.exists() && !newFile.createNewFile()) {
                log.error("Could not create file '{}'.", getPath());
                throw new IllegalStateException("Could not create file '" + getPath() + "'");
            }
        } catch (IOException ex) {
            log.error("Could not create file '{}'. Cause: {}", getPath(), ex.getMessage(), ex);
            throw new IllegalStateException("Could not create file '" + getPath() + "'. Cause: " + ex.getMessage(), ex);
        }

        return new FileBrowser(newFile);
    }
}
