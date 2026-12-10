package io.github.scotthamilton7.applicationlauncher.ui.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Subclass of {@link JLabel} which adds more spacing to the border
 */
public class InfoLabel extends JLabel {

    /**
     * The border to be added to the {@link InfoLabel}
     */
    protected final EmptyBorder defaultBorder = new EmptyBorder(10, 10, 10, 10);

    /**
     * Constructs a new {@link InfoLabel} with no text
     */
    public InfoLabel() {
        this(null);
    }

    /**
     * Constructs a new {@link InfoLabel} with specified text
     * @param text the text to be displayed in the label
     */
    public InfoLabel(String text) {
        super(text);

        setBorder(defaultBorder);
        ToolTipManager.sharedInstance().registerComponent(this);
    }

    @Override
    public String getToolTipText() {
        return isTruncated(this) ? getText() : null;
    }

    /**
     * Check if a JLabel has been truncated (i.e. text cut off and ends with ...)
     * @param label The JLabel to check
     * @return Whether the label has been truncated
     */
    public static boolean isTruncated(JLabel label) {
        String text = label.getText();
        if (text == null || text.isEmpty() || label.getWidth() <= 0) {
            return false;
        }

        FontMetrics fm = label.getFontMetrics(label.getFont());
        Insets insets = label.getInsets();
        int availableWidth = label.getWidth() - insets.left - insets.right;

        if (label.getIcon() != null) {
            availableWidth -= label.getIcon().getIconWidth() + label.getIconTextGap();
        }

        return fm.stringWidth(text) > availableWidth;
    }

}
