package io.github.scotthamilton7.applicationlauncher.info;

import java.util.Locale;

public final class SystemDetails {

    private static final OperatingSystem CURRENT_OS = detectOS();

    private SystemDetails() {}

    private static OperatingSystem detectOS() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (os.contains("linux")) {
            return OperatingSystem.LINUX;
        } else if (os.contains("win")) {
            return OperatingSystem.WINDOWS;
        } else if (os.contains("mac")) {
            return OperatingSystem.MAC;
        } else {
            return OperatingSystem.OTHER;
        }
    }

    public static OperatingSystem getOS() {
        return CURRENT_OS;
    }

    public static boolean isLinux() {
        return CURRENT_OS == OperatingSystem.LINUX;
    }

    public static boolean isWindows() {
        return CURRENT_OS == OperatingSystem.WINDOWS;
    }

    public static boolean isMac() {
        return CURRENT_OS == OperatingSystem.MAC;
    }
}