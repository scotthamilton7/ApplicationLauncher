package io.github.scotthamilton7.applicationlauncher.ui;

import io.github.scotthamilton7.applicationlauncher.info.SystemDetails;
import io.github.scotthamilton7.applicationlauncher.io.AppConfig;
import io.github.scotthamilton7.applicationlauncher.structures.Category;
import io.github.scotthamilton7.applicationlauncher.ui.styles.Colors;
import io.github.scotthamilton7.applicationlauncher.ui.pages.CategoryPage;
import io.github.scotthamilton7.applicationlauncher.ui.pages.ContentPage;
import io.github.scotthamilton7.applicationlauncher.ui.pages.SettingsPage;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.List;

/**
 * Subclass of {@link JFrame} to create a window with sidebar and content panel
 */
public class AppWindow extends JFrame {

    /**
     * The {@link JPanel} to display the current {@link ContentPage}
     */
    private JPanel pnlContentContainer;

    /**
     * The categories to be shown in the sidebar
     */
    private List<Category> categories;

    /**
     * The menubar associated with this AppWindow
     */
    private AppMenuBar appMenuBar;

    /**
     * Constructs an {@link AppWindow} and adds a sidebar and content panel
     */
    public AppWindow() {
        configureWindow();
        reloadCategories();

        add(createSidebar(), BorderLayout.WEST);
        add(createContentPanel(), BorderLayout.CENTER);
        if (!categories.isEmpty()) setContent(new CategoryPage(categories.getFirst()));

        if (SystemDetails.isMac()) {
            this.appMenuBar = new AppMenuBar(this);
            setJMenuBar(appMenuBar);
        }

        setVisible(true);
    }

    public void reloadCategories() {
        try {
            this.categories = AppConfig.loadCategories();
        } catch (IOException e) {
            System.err.println("Failed to load apps.csv:");
            e.printStackTrace();
        }
    }

    /**
     * Configure the window's title, size, close operation, location, and background
     */
    private void configureWindow() {
        setTitle("");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setBackground(Colors.BACKGROUND_SECONDARY);
    }

    /**
     * Create a new sidebar
     * @return the new sidebar
     */
    private JPanel createSidebar() {
        return new Sidebar(this, categories.toArray(new Category[0]));
    }

    public void refreshAfterConfigChange(Category categoryToShow) {
        // Reload categories and apps from apps.csv
        reloadCategories();

        // Reload sidebar
        BorderLayout layout = (BorderLayout) getContentPane().getLayout();
        Component oldSidebar = layout.getLayoutComponent(BorderLayout.WEST);
        if (oldSidebar != null) {
            remove(oldSidebar);
        }
        add(createSidebar(), BorderLayout.WEST);

        // Find refreshed category by its name
        Category cat = null;
        if (categoryToShow != null) {
            cat = categories.stream()
                    .filter(c -> c.getName().equalsIgnoreCase(categoryToShow.getName()))
                    .findFirst()
                    .orElse(categories.isEmpty() ? null : categories.getFirst());
        }

        if (cat != null) {
            setContent(new CategoryPage(cat));
        } else {
            setContent(new SettingsPage());
        }

        revalidate();
        repaint();
    }

    public void reloadUI() {
        BorderLayout layout = (BorderLayout) getContentPane().getLayout();
        Component oldSidebar = layout.getLayoutComponent(BorderLayout.WEST);
        if (oldSidebar != null) {
            remove(oldSidebar);
        }
        add(createSidebar(), BorderLayout.WEST);

        setContent(new SettingsPage());

        // Reload menu bar if one exists
        if (appMenuBar != null) {
            appMenuBar = new  AppMenuBar(this);
            setJMenuBar(appMenuBar);
        }

        revalidate();
        repaint();
    }

    /**
     * Creates a {@link JPanel} to display the current in view {@link ContentPage}.
     * The layout is set to {@link BorderLayout} and the background is set to {@code BACKGROUND_SECONDARY}
     * @return the new {@link JPanel}
     */
    private JPanel createContentPanel() {
        pnlContentContainer = new JPanel();
        pnlContentContainer.setLayout(new BorderLayout());
        pnlContentContainer.setBackground(Colors.BACKGROUND_SECONDARY);
        return pnlContentContainer;
    }

    /**
     * Replace the page currently in view with a specified {@link ContentPage}
     * @param page the {@link ContentPage} to display
     */
    public void setContent(ContentPage page) {
        pnlContentContainer.removeAll();
        pnlContentContainer.add(page, BorderLayout.CENTER);

        pnlContentContainer.revalidate();
        pnlContentContainer.repaint();

        if (appMenuBar != null) {
            Category active = (page instanceof CategoryPage cat) ? cat.getCategory() : null;
            appMenuBar.rebuildCategoriesMenu(active);
        }
    }

    public List<Category> getCategories() {
        return categories;
    }
}
