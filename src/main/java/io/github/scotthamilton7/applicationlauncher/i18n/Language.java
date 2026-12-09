package io.github.scotthamilton7.applicationlauncher.i18n;

import java.util.Locale;

public enum Language {
    ENGLISH("en", "English"),
    GERMAN("de", "Deutsch"),
    SPANISH("es", "Español"),
    FRENCH("fr", "Français"),
    ITALIAN("it", "Italiano"),
    DUTCH("nl", "Nederlands");

    private final String tag;
    private final String displayName;

    Language(String tag, String displayName) {
        this.tag = tag;
        this.displayName = displayName;
    }

    public Locale toLocale() {
        return Locale.forLanguageTag(tag);
    }

    public String getTag() {
        return tag;
    }

    public static Language fromTag(String tag) {
        for (Language lang : values()) {
            if (lang.tag.equalsIgnoreCase(tag)) {
                return lang;
            }
        }
        return ENGLISH; // Default fallback
    }

    @Override
    public String toString() {
        return displayName; // JComboBox uses toString() for display text
    }
}