package io.github.scotthamilton7.applicationlauncher.launcher;

import io.github.scotthamilton7.applicationlauncher.info.SystemDetails;

import javax.swing.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class Launcher {

    private Launcher() {}

    public static void launch(String command, List<String> args) throws IOException {
        List<String> cmd;
        String os = System.getProperty("os.name").toLowerCase();

        if (SystemDetails.isLinux()) {
            cmd = getLinuxCommand(command, args);
        } else if (SystemDetails.isMac()) {
            cmd = getMacCommand(command, args);
        } else {
            JOptionPane.showMessageDialog(null, "Unsupported operating system: " + os);
            throw new UnsupportedOperationException("Unsupported operating system: " + os);
        }

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.start();
    }

    private static List<String> getLinuxCommand(String command, List<String> args) {
        List<String> cmd = new ArrayList<>();
        cmd.add(command);
        if (args != null) {
            cmd.addAll(args);
        }
        return cmd;
    }

    private static List<String> getMacCommand(String command, List<String> args) {
        List<String> cmd = new ArrayList<>();
        File target = new File(command);

        // Case 1: Path to a .app bundle (e.g., "/Applications/Firefox.app")
        // or a bare app name without slashes that isn't a direct file (e.g., "Firefox" or "Safari")
        boolean isAppBundle = command.endsWith(".app") || command.endsWith(".app/");
        boolean isBareAppName = !command.contains("/") && !target.exists();

        if (isAppBundle || isBareAppName) {
            cmd.add("open");
            cmd.add("-a");
            cmd.add(command);

            if (args != null && !args.isEmpty()) {
                cmd.add("--args");
                cmd.addAll(args);
            }
        } else {
            // Case 2: Standard CLI binary or shell script (e.g., "/usr/local/bin/htop" or "./script.sh")
            cmd.add(command);
            if (args != null) {
                cmd.addAll(args);
            }
        }

        return cmd;
    }
}