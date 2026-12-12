package com.mygdx.game.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DataHandling {
    private static final Path SAVE_DIRECTORY = Paths.get(System.getProperty("user.home"), ".dotc");
    private static final Path HIGHSCORE_PATH = SAVE_DIRECTORY.resolve("dataHighscore.txt");
    private static final Path UPGRADE_PATH = SAVE_DIRECTORY.resolve("dataUpgrade.txt");

    static {
        migrateLegacySaveFiles();
    }

    private static final String[] DEFAULT_UPGRADE_DATA = {
            "1000", "500", "500", "500", "10",
            "20", "20", "20", "20", "20", "20",
            "5", "5", "5", "50", "1.0", "100", "30", "30", "120"
    };

    public static void writeFile(ArrayList<String> data, int type) {
        Path path = pathFor(type);
        if (Files.exists(path)) {
            List<String> existing = readLines(path, type);
            if (existing.size() != data.size()) {
                writeLines(path, new ArrayList<>(existing.subList(0, Math.min(data.size(), existing.size()))));
            }
            return;
        }
        writeLines(path, data);
    }

    public static void readFile(ArrayList<String> destination, int type) {
        destination.addAll(readLines(pathFor(type), type));
    }

    public static String getData(int line) {
        List<String> lines = readLines(UPGRADE_PATH, 2);
        if (line >= 0 && line < lines.size()) {
            return lines.get(line);
        }
        if (line >= 0 && line < DEFAULT_UPGRADE_DATA.length) {
            return DEFAULT_UPGRADE_DATA[line];
        }
        return "0";
    }

    public static void editFile(ArrayList<String> data, int line, int value, int type) {
        editFile(data, line, String.valueOf(value), type);
    }

    public static void editFile(ArrayList<String> data, int line, float value, int type) {
        editFile(data, line, String.valueOf(value), type);
    }

    private static void editFile(ArrayList<String> data, int line, String value, int type) {
        if (line < 0) {
            return;
        }
        while (data.size() <= line) {
            data.add(defaultValue(type, data.size()));
        }
        data.set(line, value);
        writeLines(pathFor(type), data);
    }


    private static void migrateLegacySaveFiles() {
        Path legacyDirectory = Paths.get("data_save");
        copyLegacySave(legacyDirectory.resolve("dataHighscore.txt"), HIGHSCORE_PATH);
        copyLegacySave(legacyDirectory.resolve("dataUpgrade.txt"), UPGRADE_PATH);
    }

    private static void copyLegacySave(Path source, Path destination) {
        try {
            if (Files.exists(source) && !Files.exists(destination)) {
                Files.createDirectories(destination.getParent());
                Files.copy(source, destination);
            }
        } catch (IOException e) {
            System.err.println("Unable to migrate save data: " + e.getMessage());
        }
    }

    private static Path pathFor(int type) {
        return type == 1 ? HIGHSCORE_PATH : UPGRADE_PATH;
    }

    private static List<String> readLines(Path path, int type) {
        List<String> lines = new ArrayList<>();
        try {
            if (Files.exists(path)) {
                for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                    if (!line.trim().isEmpty()) {
                        lines.add(line.trim());
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Unable to read save data: " + e.getMessage());
        }

        int minimumSize = type == 1 ? 8 : DEFAULT_UPGRADE_DATA.length;
        while (lines.size() < minimumSize) {
            lines.add(defaultValue(type, lines.size()));
        }
        return lines;
    }

    private static String defaultValue(int type, int line) {
        if (type == 1) {
            return "0";
        }
        if (line >= 0 && line < DEFAULT_UPGRADE_DATA.length) {
            return DEFAULT_UPGRADE_DATA[line];
        }
        return "0";
    }

    private static void writeLines(Path path, List<String> lines) {
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Path temporary = path.resolveSibling(path.getFileName() + ".tmp");
            Files.write(temporary, lines, StandardCharsets.UTF_8);
            Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("Unable to write save data: " + e.getMessage());
        }
    }

    public static List<String> defaultUpgradeData() {
        List<String> result = new ArrayList<>();
        Collections.addAll(result, DEFAULT_UPGRADE_DATA);
        return result;
    }
}
