package org.darkreaper.darkhack.utils;

import meteordevelopment.meteorclient.utils.player.ChatUtils;
import org.apache.commons.io.FileUtils;
import org.darkreaper.darkhack.DarkHack;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class DownloadUtils {

    public static void downloadIWads(boolean log) {
        try {
            FileUtils.copyURLToFile(
                OnlineMang.getResourceUrl().resolve("doom/iwads/iwads.zip").toURL(),
                FileMang.getDir().resolve("doom/iwads/wads.zip").toFile());
            ZipFile zip = new ZipFile(FileMang.getDir().resolve("doom/iwads/wads.zip").toFile());
            Enumeration<? extends ZipEntry> files = zip.entries();
            int count = 0;
            while (files.hasMoreElements()) {
                count++;
                ZipEntry file = files.nextElement();
                Path outFile = FileMang.getDir().resolve("doom/iwads").resolve(file.getName());
                if (file.isDirectory()) {
                    outFile.toFile().mkdirs();
                } else {
                    outFile.toFile().getParentFile().mkdirs();

                    try (InputStream zipStream = zip.getInputStream(file)){
                        Files.copy(zipStream, outFile);
                    }
                }
            }

            zip.close();
            Files.deleteIfExists(FileMang.getDir().resolve("doom/iwads").resolve("wads.zip"));

            if (log)
                ChatUtils.info("Downloaded " + count + " iwads!");
        } catch (Exception e) {
            if (log)
                McStorm.LOG.warn("Files either exist or failed to download: " + e);
            e.printStackTrace();
        }
    }

    public static void downloadSongs(boolean log) {
        try {
            FileUtils.copyURLToFile(
                OnlineMang.getResourceUrl().resolve("notebot/songs.zip").toURL(),
                FileMang.getDir().resolve("../notebot/songs.zip").toFile());
            ZipFile zip = new ZipFile(FileMang.getDir().resolve("../notebot/songs.zip").toFile());
            Enumeration<? extends ZipEntry> files = zip.entries();
            int count = 0;
            while (files.hasMoreElements()) {
                count++;
                ZipEntry file = files.nextElement();
                Path outFile = FileMang.getDir().resolve("../notebot").resolve(file.getName());
                if (file.isDirectory()) {
                    outFile.toFile().mkdirs();
                } else {
                    outFile.toFile().getParentFile().mkdirs();

                    try (InputStream zipStream = zip.getInputStream(file)){
                        Files.copy(zipStream, outFile);
                    }
                }
            }

            zip.close();
            Files.deleteIfExists(FileMang.getDir().resolve("../notebot").resolve("songs.zip"));

            if (log)
                ChatUtils.info("Downloaded " + count + " songs!");
        } catch (Exception e) {
            if (log)
                McStorm.LOG.warn("Error downloading songs: " + e);
            e.printStackTrace();
        }
    }
}
