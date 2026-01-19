package com.aiknowledgebase.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class EnvFileLoader {
  private static final Logger log = LoggerFactory.getLogger(EnvFileLoader.class);
  private static final String[] CANDIDATE_PATHS = { ".env", "../.env" };

  private EnvFileLoader() {
  }

  public static void loadIfPresent() {
    for (String candidate : CANDIDATE_PATHS) {
      Path path = Path.of(candidate).normalize().toAbsolutePath();
      if (Files.exists(path)) {
        loadFrom(path);
        return;
      }
    }
    log.debug("No .env file found in default locations");
  }

  private static void loadFrom(Path path) {
    try {
      List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
      for (String rawLine : lines) {
        String line = rawLine.trim();
        if (line.isEmpty() || line.startsWith("#")) {
          continue;
        }
        if (line.startsWith("export ")) {
          line = line.substring("export ".length()).trim();
        }
        int idx = line.indexOf('=');
        if (idx <= 0) {
          continue;
        }
        String key = line.substring(0, idx).trim();
        String value = line.substring(idx + 1).trim();
        if (value.length() >= 2) {
          if ((value.startsWith("\"") && value.endsWith("\""))
              || (value.startsWith("'") && value.endsWith("'"))) {
            value = value.substring(1, value.length() - 1);
          }
        }
        if (key.isEmpty()) {
          continue;
        }
        if (System.getenv(key) != null || System.getProperty(key) != null) {
          continue;
        }
        System.setProperty(key, value);
      }
      log.info("Loaded environment overrides from {}", path);
    } catch (IOException ex) {
      log.warn("Failed to read .env file from {}", path, ex);
    }
  }
}
