package io.github.scotthamilton7.applicationlauncher.io;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;

public final class TextManager {

    private static final String BUNDLE_NAME = "i18n.messages";

    private TextManager() {}

    public static String get(String key, Locale locale, Object... args) {
        ResourceBundle bundle = ResourceBundle.getBundle(BUNDLE_NAME, locale);
        String pattern = bundle.getString(key);
        return args.length > 0 ? MessageFormat.format(pattern, args) : pattern;
    }

}
