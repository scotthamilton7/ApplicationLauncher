package io.github.scotthamilton7.applicationlauncher.ui.pages;

import io.github.scotthamilton7.applicationlauncher.i18n.Language;
import io.github.scotthamilton7.applicationlauncher.info.AppSettings;
import io.github.scotthamilton7.applicationlauncher.io.SettingsStorage;
import io.github.scotthamilton7.applicationlauncher.io.TextManager;
import io.github.scotthamilton7.applicationlauncher.ui.*;
import io.github.scotthamilton7.applicationlauncher.ui.components.InfoCard;
import io.github.scotthamilton7.applicationlauncher.ui.components.SmoothScrollPane;
import io.github.scotthamilton7.applicationlauncher.ui.components.SubTitle;
import io.github.scotthamilton7.applicationlauncher.ui.components.TitleLabel;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

/**
 * Subclass of {@link ContentPage} for displaying changeable settings
 */
public class SettingsPage extends ContentPage {

    /**
     * Pre-defined section spacing
     */
    private static final int SECTION_SPACING = 20;

    /**
     * Container JPanel for info cards
     */
    private final JPanel content;


    /**
     * Constructs a new {@link SettingsPage}
     */
    public SettingsPage() {
        // Set layout
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        // Create page title
        TitleLabel title = new TitleLabel(TextManager.get("title.settings"));
        add(title, BorderLayout.NORTH);

        // Add spacing between title and info cards
        add(Box.createVerticalStrut(20));

        content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Create info cards

        createLanguageCard();
        addCardSpacing();

        SmoothScrollPane scrollPane = new SmoothScrollPane(content);
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(scrollPane);
    }

    /**
     * Creates a new info card with section heading
     * @param title the section heading to display on the card
     * @return the newly created info card
     */
    private InfoCard createCard(String title) {
        InfoCard card = new InfoCard();

        card.add(new SubTitle(title));
        card.add(Box.createVerticalStrut(SECTION_SPACING));

        return card;
    }

    /**
     * Adds a specified info card to the container JPanel
     * @param card the info card to add to the container
     */
    private void addCard(InfoCard card) {
        card.setMaximumSize(new Dimension(
                Integer.MAX_VALUE,
                card.getPreferredSize().height
        ));

        content.add(card);
    }

    /**
     * Add a spacer of pre-defined size (defined as {@code SECTION_SPACING})
     */
    private void addCardSpacing() {
        content.add(Box.createVerticalStrut(SECTION_SPACING));
    }

    private void createLanguageCard() {
        InfoCard card = createCard(TextManager.get("settings.language"));

        JComboBox<Language> languageDropdown = new JComboBox<>(Language.values());
        languageDropdown.setSelectedItem(Language.fromTag(AppSettings.getLocaleAsString()));
        languageDropdown.setAlignmentX(Component.LEFT_ALIGNMENT);
        languageDropdown.putClientProperty("FlatLaf.style", "arc: 10; padding: 5, 10, 5, 10;");

        languageDropdown.addActionListener(e -> {
            Language selected = (Language) languageDropdown.getSelectedItem();
            if (selected != null && !selected.getTag().equals(AppSettings.getLocaleAsString())) {
                AppSettings.setLocale(selected.getTag());
                try {
                    SettingsStorage.save();
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
                AppWindow parent = (AppWindow) SwingUtilities.getWindowAncestor(this);
                parent.reloadUI();
            }
        });

        card.add(languageDropdown);

        addCard(card);
    }

}
