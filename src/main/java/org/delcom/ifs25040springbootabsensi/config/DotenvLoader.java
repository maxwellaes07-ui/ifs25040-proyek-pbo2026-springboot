package org.delcom.ifs25040springbootabsensi.config;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class DotenvLoader {
    private DotenvLoader() {}

    public static void loadIfPresent(Path envPath) {
        if (envPath == null || !Files.exists(envPath)) {
            return;
        }
        try {
            List<String> lines = Files.readAllLines(envPath);
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#") || !trimmed.contains("=")) {
                    continue;
                }
                int idx = trimmed.indexOf('=');
                String key = trimmed.substring(0, idx).trim();
                String val = trimmed.substring(idx + 1).trim();
                if ((val.startsWith("\"") && val.endsWith("\"")) || (val.startsWith("'") && val.endsWith("'"))) {
                    val = val.substring(1, val.length() - 1);
                }
                if (!val.isBlank() && System.getProperty(key) == null && System.getenv(key) == null) {
                    System.setProperty(key, val);
                }
            }
        } catch (IOException ex) {
            throw new UncheckedIOException("Could not read environment file: " + envPath, ex);
        }
    }
}
