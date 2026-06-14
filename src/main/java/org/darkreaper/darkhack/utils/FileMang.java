package org.darkreaper.darkhack.utils;

import net.minecraft.client.MinecraftClient;
import org.darkreaper.darkhack.DarkHack;

import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class FileMang {

    private static Path dir;

    public static void init() {
        dir = Paths.get(MinecraftClient.getInstance().runDirectory.getPath(), "meteor-client/mcstorm/");
        if (!dir.toFile().exists()) {
            dir.toFile().mkdirs();
        }
    }

    public static Path getDir() {
        return dir;
    }

    public static String readFile(String path) {
        try {
            return Files.readString(getDir().resolve(path));
        } catch (NoSuchFileException ignore) {

        } catch (Exception e) {
            McStorm.LOG.error("Error reading file: " + path, e);
        }

        return "";
    }

    public static List<String> readFileLines(String path) {
        try {
            return Files.readAllLines(getDir().resolve(path));
        } catch (NoSuchFileException ignore) {

        } catch (Exception e) {
            McStorm.LOG.error("Error reading file: " + path, e);
        }

        return new ArrayList<>();
    }

    public static void createFile(String path) {
        try {
            if (!fileExists(path)) {
                getDir().resolve(path).getParent().toFile().mkdirs();
                Files.createFile(getDir().resolve(path));
            }
        } catch (Exception e) {
            McStorm.LOG.error("Error creating file: " + path, e);
        }
    }

    public static void createEmptyFile(String path) {
        try {
            createFile(path);

            FileWriter writer = new FileWriter(getDir().resolve(path).toFile());
            writer.write("");
            writer.close();
        } catch (Exception e) {
            McStorm.LOG.error("Error clearing/creating file: " + path, e);
        }
    }

    public static void appendFile(String path, String content) {
        try {
            String fileContent = new String(Files.readAllBytes(getDir().resolve(path)));
            FileWriter writer = new FileWriter(getDir().resolve(path).toFile(), true);
            writer.write(
                (fileContent.endsWith("\n") || !fileContent.contains("\n") ? "" : "\n")
                    + content
                    + (content.endsWith("\n") ? "" : "\n"));
            writer.close();
        } catch (Exception e) {
            McStorm.LOG.error("Error appending file: " + path, e);
        }
    }

    public static boolean fileExists(String path) {
        try {
            return getDir().resolve(path).toFile().exists();
        } catch (Exception e) {
            return false;
        }
    }

    public static void deleteFile(String path) {
        try {
            Files.deleteIfExists(getDir().resolve(path));
        } catch (Exception e) {
            McStorm.LOG.error("Error deleting file: " + path, e);
        }
    }
}
