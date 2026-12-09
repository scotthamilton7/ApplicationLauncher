package io.github.scotthamilton7.applicationlauncher.io;

import io.github.scotthamilton7.applicationlauncher.info.AppSettings;

import java.text.MessageFormat;
import java.util.ResourceBundle;

public final class TextManager {
    private static final String BUNDLE_NAME = "i18n.messages";
    private static ResourceBundle bundle = ResourceBundle.getBundle(BUNDLE_NAME, AppSettings.getLocale());

    private TextManager() {}

    public static void reload() {
        bundle = ResourceBundle.getBundle(BUNDLE_NAME, AppSettings.getLocale());
    }

    public static String get(String key, Object... args) {
        String pattern = bundle.getString(key);
        return args.length > 0 ? MessageFormat.format(pattern, args) : pattern;
    }
}
