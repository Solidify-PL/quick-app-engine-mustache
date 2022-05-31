package com.quickapp.engine.utils;

import net.lingala.zip4j.ZipFile;
import net.lingala.zip4j.exception.ZipException;

import java.io.*;
import java.nio.file.Path;
import java.util.LinkedList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class Archive {

    public static void unzip(File archive) {
        ZipFile zipFile = new ZipFile(archive);
        try {
            zipFile.extractAll(archive.getAbsolutePath().replaceAll("\\.zip", ""));
        } catch (ZipException e) {
            throw new IllegalStateException(e);
        }
    }

    public static List<String> listFiles(File archive) {
        List<String> fileList = new LinkedList<>();
        FileInputStream fileInputStream;
        ZipInputStream zipInputStream;
        ZipEntry entry;
        try {
            fileInputStream = new FileInputStream(archive);
            zipInputStream = new ZipInputStream(new BufferedInputStream(fileInputStream));
            while ((entry = zipInputStream.getNextEntry()) != null) {
                if (!entry.isDirectory()) {
                    fileList.add(entry.getName());
                }
            }
            zipInputStream.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return fileList;
    }

    public static Path zipSlipProtect(ZipEntry zipEntry, Path targetDir) throws IOException {
        Path targetDirResolved = targetDir.resolve(zipEntry.getName());
        Path normalizePath = targetDirResolved.normalize();
        if (!normalizePath.startsWith(targetDir)) {
            throw new IOException("Bad zip entry: " + zipEntry.getName());
        }
        return normalizePath;
    }
}
