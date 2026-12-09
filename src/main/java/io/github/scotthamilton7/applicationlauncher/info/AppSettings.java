package io.github.scotthamilton7.applicationlauncher.info;

import io.github.scotthamilton7.applicationlauncher.io.TextManager;

import java.util.Locale;

/**
 * Stores application-wide settings.
 */
public final class AppSettings {

    private AppSettings() {}

    private static boolean allowEdit = true;
    public static boolean isAllowEdit() {
        return allowEdit;
    }
    public static void setAllowEdit(boolean val) {
        allowEdit = val;
    }

    private static String locale = "en";
    public static Locale getLocale() {
        return Locale.forLanguageTag(locale);
    }
    public static String getLocaleAsString() {
        return locale;
    }
    public static void setLocale(String val) {
        locale = (val != null && !val.isBlank()) ? val : "en";
        TextManager.reload();
    }

}
