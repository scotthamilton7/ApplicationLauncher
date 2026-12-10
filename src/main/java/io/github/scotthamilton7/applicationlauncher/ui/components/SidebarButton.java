package io.github.scotthamilton7.applicationlauncher.ui.components;

import io.github.scotthamilton7.applicationlauncher.ui.Sidebar;
import io.github.scotthamilton7.applicationlauncher.ui.styles.Colors;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Subclass of {@link JButton} styled and configured for use on a {@link Sidebar}
 */
public class SidebarButton extends JButton {

    /**
     * Represents the spacing to be used between the icon and the text
     */
    private static final String ICON_TEXT_SPACING = "  ";

    /**
     * Constructs a text-only {@link SidebarButton} and configures the styling
     * @param text The text to be displayed
     */
    public SidebarButton(String text) {
        super(text);
        configure();
    }

    /**
     * Constructs a {@link SidebarButton} with an icon and configures the styling
     * @param text The text to be displayed
     * @param imagePath The path to the image to be used as the icon
     * @param imageWidth The desired width of the icon
     * @param imageHeight The desired height of the icon
     */
    public SidebarButton(String text, String imagePath, int imageWidth, int imageHeight) {
        this(ICON_TEXT_SPACING + text);
        setIcon(new SharpImageIcon(imagePath, imageWidth, imageHeight));
    }

    /**
     * Configure this {@link SidebarButton}'s colors, sizing, border, and alignment
     */
    private void configure() {
        setForeground(Colors.TEXT_PRIMARY);
        setBackground(Colors.BACKGROUND_TERTIARY);

        setPreferredSize(new Dimension(196, 42));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        putClientProperty("FlatLaf.style",
                "arc: 12; " +
                "borderWidth: 0;"
        );

        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                putClientProperty("FlatLaf.style", "arc: 12; borderWidth: 1;");
            }
            public void mouseExited(MouseEvent e) {
                putClientProperty("FlatLaf.style", "arc: 12; borderWidth: 0;");
            }
        });

        setAlignmentX(Component.LEFT_ALIGNMENT);
        setHorizontalAlignment(SwingConstants.LEFT);

        setFocusPainted(false);
    }

}
