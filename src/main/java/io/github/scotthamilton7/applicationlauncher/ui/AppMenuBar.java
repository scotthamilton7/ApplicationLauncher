package io.github.scotthamilton7.applicationlauncher.ui;

import io.github.scotthamilton7.applicationlauncher.info.AppSettings;
import io.github.scotthamilton7.applicationlauncher.io.AppPaths;
import io.github.scotthamilton7.applicationlauncher.io.TextManager;
import io.github.scotthamilton7.applicationlauncher.structures.Category;
import io.github.scotthamilton7.applicationlauncher.ui.dialogs.AppConfigDialog;
import io.github.scotthamilton7.applicationlauncher.ui.pages.AboutPage;
import io.github.scotthamilton7.applicationlauncher.ui.pages.CategoryPage;
import io.github.scotthamilton7.applicationlauncher.ui.pages.LicensePage;
import io.github.scotthamilton7.applicationlauncher.ui.pages.SettingsPage;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.util.ArrayList;

public class AppMenuBar extends JMenuBar {

    private final AppWindow window;
    private final JMenu categoriesMenu;

    public AppMenuBar(AppWindow window) {
        super();
        this.window = window;

        setHandlers();
        add(createFileMenu());
        add(createViewMenu());

        this.categoriesMenu = new JMenu(TextManager.get("menubar.categories.title"));
        this.categoriesMenu.setMnemonic(KeyEvent.VK_C);
        ArrayList<Category> categories = new ArrayList<>(window.getCategories());
        rebuildCategoriesMenu(categories.isEmpty() ? null : categories.getFirst());
        add(categoriesMenu);
    }

    private void setHandlers() {
        // macOS app menu handlers: About, Settings, Quit
        if (Desktop.isDesktopSupported()) {
            Desktop desktop = Desktop.getDesktop();
            if (desktop.isSupported(Desktop.Action.APP_ABOUT)) {
                desktop.setAboutHandler(e -> window.setContent(new AboutPage(window)));
            }
            if (desktop.isSupported(Desktop.Action.APP_PREFERENCES)) {
                desktop.setPreferencesHandler(e -> window.setContent(new SettingsPage()));
            }
            if (desktop.isSupported(Desktop.Action.APP_QUIT_HANDLER)) {
                desktop.setQuitHandler((e, response) -> response.performQuit());
            }
        }
    }

    private JMenu createFileMenu() {
        int shortcutMask = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        JMenu fileMenu = new JMenu(TextManager.get("menubar.file.title"));
        fileMenu.setMnemonic(KeyEvent.VK_F);

        // New App
        JMenuItem newAppMenuItem = new JMenuItem(TextManager.get("menubar.file.new_app") + "...");
        newAppMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, shortcutMask));
        newAppMenuItem.setEnabled(AppSettings.isAllowEdit());
        newAppMenuItem.addActionListener(e -> new AppConfigDialog(window, window.getCategories()));
        fileMenu.add(newAppMenuItem);

        // Reload Config
        JMenuItem reloadMenuItem = new JMenuItem(TextManager.get("menubar.file.reload"));
        reloadMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_R, shortcutMask));
        reloadMenuItem.addActionListener(e -> window.refreshAfterConfigChange(
                    window.getCategories().isEmpty() ? null : window.getCategories().getFirst()
        ));
        fileMenu.add(reloadMenuItem);

        fileMenu.addSeparator();

        // Open Config Folder
        JMenuItem openConfigMenuItem = new JMenuItem(TextManager.get("menubar.file.open_config"));
        openConfigMenuItem.setEnabled(AppSettings.isAllowEdit());
        openConfigMenuItem.addActionListener(e -> {
            try {
                Desktop.getDesktop().open(AppPaths.getConfigDirectory().toFile());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(window, "Could not open folder:\n" + ex.getMessage());
            }
        });
        fileMenu.add(openConfigMenuItem);

        return fileMenu;
    }

    private JMenu createViewMenu() {
        int shortcutMask = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        JMenu viewMenu = new JMenu(TextManager.get("menubar.view.title"));
        viewMenu.setMnemonic(KeyEvent.VK_V);

        // Third-Party Licenses
        JMenuItem viewLicencesMenuItem = new JMenuItem(TextManager.get("menubar.view.licences"));
        viewLicencesMenuItem.addActionListener(e -> window.setContent(new LicensePage()));
        viewMenu.add(viewLicencesMenuItem);

        return viewMenu;
    }

    /**
     * Rebuilds the Categories menu items from {@link AppWindow#getCategories()} and
     * marks {@code activeCategory} as selected.
     */
    public void rebuildCategoriesMenu(Category activeCategory) {
        categoriesMenu.removeAll();
        ButtonGroup group = new ButtonGroup();
        int shortcutMask = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        ArrayList<Category> categories = new ArrayList<>(window.getCategories());

        for (int i = 0; i < categories.size(); i++) {
            Category category = categories.get(i);
            JRadioButtonMenuItem item = new JRadioButtonMenuItem(category.getName());

            if (activeCategory != null && activeCategory.getName().equalsIgnoreCase(category.getName())) {
                item.setSelected(true);
            }

            if (i < 9) {
                item.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, shortcutMask));
            }

            item.addActionListener(e -> window.setContent(new CategoryPage(category)));
            group.add(item);
            categoriesMenu.add(item);
        }

        categoriesMenu.setEnabled(!categories.isEmpty());
    }

}
