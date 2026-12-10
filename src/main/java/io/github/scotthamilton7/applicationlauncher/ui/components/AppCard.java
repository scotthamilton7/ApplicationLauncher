package io.github.scotthamilton7.applicationlauncher.ui.components;

import io.github.scotthamilton7.applicationlauncher.info.AppSettings;
import io.github.scotthamilton7.applicationlauncher.io.TextManager;
import io.github.scotthamilton7.applicationlauncher.launcher.Launcher;
import io.github.scotthamilton7.applicationlauncher.structures.App;
import io.github.scotthamilton7.applicationlauncher.ui.AppWindow;
import io.github.scotthamilton7.applicationlauncher.ui.dialogs.AppConfigDialog;
import io.github.scotthamilton7.applicationlauncher.ui.styles.Colors;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;

/**
 * Subclass of {@link JPanel} displaying a specified application's
 * details, and a launch button.
 */
public class AppCard extends JPanel {

    /**
     * The size of the application icon
     */
    public static final int APP_CARD_IMAGE_SIZE = 48;

    /**
     * The standard/fallback application icon
     */
    public static final String APP_CARD_DEFAULT_IMAGE = "/icons/imgPlay.png";

    /**
     * The application this {@code AppCard} represents
     */
    private final App app;

    /**
     * Constructs an {@link AppCard} for a specified application
     * @param app the application to create the {@link AppCard} for
     */
    public AppCard(App app) {
        this.app = app;

        configureCard();

        add(createLogo());
        add(createTitle());
        add(createDescription());

        add(Box.createVerticalGlue());
        add(createButtonRow());
    }

    /**
     * Configure the {@link AppCard}'s background, layout, border, alignment,
     * and dimensions
     */
    private void configureCard() {
        setBackground(Colors.BACKGROUND_PRIMARY);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(10, 12, 10, 12));
        setAlignmentX(Component.LEFT_ALIGNMENT);

        // Round corners and add border
        putClientProperty("FlatLaf.style", "arc: 20; " +
                "border: 10,12,10,12, #d8dde3, 1, 20"
        );

        Dimension cardSize = new Dimension(300, 180);
        setPreferredSize(cardSize);
        setMinimumSize(cardSize);
        setMaximumSize(cardSize);
    }

    /**
     * Create a JLabel with the application's logo, or the default Play icon if no icon has been set
     * @return a {@link JLabel} containing the application's logo
     */
    private JLabel createLogo() {
        SharpImageIcon icon = app.getAppIcon();

        if (icon == null) {
            return new JLabel(
                new SharpImageIcon(
                        APP_CARD_DEFAULT_IMAGE,
                        APP_CARD_IMAGE_SIZE,
                        APP_CARD_IMAGE_SIZE
                )
            );
        }

        Image scaledImage = icon.getImage().getScaledInstance(
                APP_CARD_IMAGE_SIZE, APP_CARD_IMAGE_SIZE,
                Image.SCALE_SMOOTH
        );
        SharpImageIcon scaledIcon = new SharpImageIcon(new ImageIcon(scaledImage));
        return new  JLabel(scaledIcon);
    }

    /**
     * Create a title label with the application's name
     * @return the application name label
     */
    private JLabel createTitle() {
        return new TitleLabel(app.getName());
    }

    /**
     * Create a subtitle label with the application's description
     * @return the application description label
     */
    private JLabel createDescription() {
        return new SubTitle(app.getDescription(), new EmptyBorder(0, 10, 8, 10));
    }

    private JPanel createButtonRow() {
        JPanel row = new JPanel(new BorderLayout(6, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        row.setPreferredSize(new Dimension(Integer.MAX_VALUE, 32));

        row.add(createLaunchButton(), BorderLayout.CENTER);
        if (AppSettings.isAllowEdit()) row.add(createConfigButton(), BorderLayout.EAST);

        return row;
    }

    /**
     * Create a {@link JButton} which launches the application
     * @return the application launch button
     */
    private JButton createLaunchButton() {
        JButton btnLaunch = new JButton(TextManager.get("launcher.launch"));
        btnLaunch.setToolTipText(TextManager.get("launcher.launch_app", app.getName()));

        // Center text and set cursor
        btnLaunch.setHorizontalAlignment(SwingConstants.CENTER);
        btnLaunch.setFocusPainted(false);
        btnLaunch.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // FlatLaf styling: rounded corners, outline border, and custom padding
        btnLaunch.putClientProperty("FlatLaf.style", "arc: 12; " +
                "borderWidth: 1; " +
                "background: #eff6ff; " +
                "foreground: #1d4ed8;" +
                "borderColor: #bfdbfe;" +
                "hoverBackground: #dbeafe; " +
                "margin: 4,8,4,8"
        );

        btnLaunch.addActionListener(e -> {
            try {
                Launcher.launch(app.getCommand(), app.getArguments());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(null, ex.toString());
            }
        });

        return btnLaunch;
    }

    private JButton createConfigButton() {
        JButton btnConfig = new JButton("⋮");
        btnConfig.setToolTipText(TextManager.get("launcher.edit_app", app.getName()));

        // Fixed 32x32 square to match the Launch button's height
        Dimension size = new Dimension(32, 32);
        btnConfig.setPreferredSize(size);
        btnConfig.setMinimumSize(size);
        btnConfig.setMaximumSize(size);

        btnConfig.setFocusPainted(false);
        btnConfig.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Match the Launch button's FlatLaf style with zero horizontal padding so the icon centers cleanly
        btnConfig.putClientProperty("FlatLaf.style", "arc: 12; " +
                "borderWidth: 1; " +
                "borderColor: #d8dde3; " +
                "background: #ffffff; " +
                "hoverBackground: #f0f2f5; " +
                "margin: 0,0,0,0"
        );

        btnConfig.addActionListener(e -> {
            AppWindow window = (AppWindow) SwingUtilities.getWindowAncestor(this);
            new AppConfigDialog(window, window.getCategories(), app);
        });

        return btnConfig;
    }

}
