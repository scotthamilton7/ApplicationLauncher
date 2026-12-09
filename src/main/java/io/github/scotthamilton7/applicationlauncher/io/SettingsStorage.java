package io.github.scotthamilton7.applicationlauncher.io;

import io.github.scotthamilton7.applicationlauncher.info.AppSettings;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Saved application-wide settings to persistent storage.
 */
public class SettingsStorage {

    private static final String SETTINGS_FILE = "settings.properties";

    private SettingsStorage() {}

    public static void save() throws IOException {
        Properties properties = new Properties();

        properties.setProperty("locale", String.valueOf(AppSettings.getLocaleAsString()));

        try (Writer writer = Files.newBufferedWriter(getSettingsPath(), StandardCharsets.UTF_8)) {
            properties.store(writer, "Application Settings");
        }
    }

    public static void load() throws IOException {
        if (!Files.exists(getSettingsPath())) {
            return;
        }

        Properties properties = new Properties();

        try (Reader reader = Files.newBufferedReader(getSettingsPath(), StandardCharsets.UTF_8)) {
            properties.load(reader);
        }

        AppSettings.setLocale(String.valueOf(properties.getProperty("locale", "en")));
    }

    private static Path getSettingsPath() {
        return AppPaths.getConfigDirectory().resolve(SETTINGS_FILE);
    }

}
