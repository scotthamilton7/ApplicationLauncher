package io.github.scotthamilton7.applicationlauncher;

import io.github.scotthamilton7.applicationlauncher.info.AppSettings;
import io.github.scotthamilton7.applicationlauncher.info.SystemDetails;
import io.github.scotthamilton7.applicationlauncher.io.SettingsStorage;
import io.github.scotthamilton7.applicationlauncher.ui.AppWindow;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.Arrays;

/**
 * Entry point for the Application Launcher
 * Setups the FlatLaf theme and creates the main window
 */
public class Main {

    /**
     * Initializes FlatLaf and creates application window
     */
    public static void main(String[] args) {
        // Check if any valid arguments were passed
        AppSettings.setAllowEdit(Arrays.stream(args).noneMatch("--no-edit"::equals));

        // Load settings
        try {
            SettingsStorage.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        // If running on macOS, use native menubar
        if (SystemDetails.isMac()) {
            System.setProperty("apple.laf.useScreenMenuBar", "true");
            System.setProperty("apple.awt.application.name", "Application Launcher");
        }

        FlatLightLaf.setup();

        Font base = UIManager.getFont("defaultFont");
        if (base != null) {
            UIManager.put("defaultFont", base.deriveFont(14f));
        }

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(new FlatLightLaf());
            } catch (Exception ex) {
                System.err.println("Failed to initialise FlatLaf");
            }

            new AppWindow();
        });
    }

}
