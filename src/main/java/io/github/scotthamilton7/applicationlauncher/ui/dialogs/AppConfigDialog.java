package io.github.scotthamilton7.applicationlauncher.ui.dialogs;

import io.github.scotthamilton7.applicationlauncher.info.AppSettings;
import io.github.scotthamilton7.applicationlauncher.io.AppConfig;
import io.github.scotthamilton7.applicationlauncher.io.AppPaths;
import io.github.scotthamilton7.applicationlauncher.io.TextManager;
import io.github.scotthamilton7.applicationlauncher.structures.App;
import io.github.scotthamilton7.applicationlauncher.structures.Category;
import io.github.scotthamilton7.applicationlauncher.ui.*;
import io.github.scotthamilton7.applicationlauncher.ui.components.*;
import io.github.scotthamilton7.applicationlauncher.ui.styles.Colors;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Modal {@link JDialog} for creating, editing, and deleting {@link App} entries.
 * <p>
 * Handles form validation, live icon previews, importing custom icons into the
 * application's icon cache directory, and persisting category updates back to
 * {@code apps.csv}.
 */
public class AppConfigDialog extends JDialog {

    /**
     * Parent window refreshed when changes are saved or deleted
     */
    private final AppWindow parent;

    /**
     * Mutable list of all available categories in the launcher
     */
    private final List<Category> categories;

    /**
     * The application being edited, or {@code null} when creating a new entry
     */
    private final App existingApp;

    private JLabel lblIconPreview;
    private JTextField txtName;
    private JComboBox<String> cmbCategory;
    private JTextField txtDescription;
    private JTextField txtCommand;
    private JTextField txtArguments;
    private JTextField txtIcon;

    /**
     * Constructs a modal dialog for creating a new {@link App} entry.
     *
     * @param parent     the parent {@link AppWindow} to center over and refresh on save
     * @param categories the mutable list of existing {@link Category} objects
     */
    public AppConfigDialog(AppWindow parent, List<Category> categories) {
        this(parent, categories, null);
    }

    /**
     * Constructs a modal dialog for editing an existing {@link App}, or creating
     * a new one if {@code existingApp} is {@code null}.
     *
     * @param parent      the parent {@link AppWindow} to center over and refresh on save
     * @param categories  the mutable list of existing {@link Category} objects
     * @param existingApp the {@link App} to edit, or {@code null} to create a new entry
     */
    public AppConfigDialog(AppWindow parent, List<Category> categories, App existingApp) {
        super(parent, existingApp == null
                ? TextManager.get("configure.title.new")
                : TextManager.get("launcher.edit_app", existingApp.getName()),
                true);
        this.parent = parent;
        this.categories = categories;
        this.existingApp = existingApp;

        configureWindow();
        initComponents();
        populateFields();
        registerEscapeKey();

        setVisible(true);
    }

    /**
     * Configures the dialog's dimensions, resize behavior, position relative to
     * {@link #parent}, root layout, and background color.
     */
    private void configureWindow() {
        setSize(520, 560);
        setResizable(false);
        setLocationRelativeTo(parent);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().setBackground(Colors.BACKGROUND_SECONDARY);
    }

    /**
     * Builds and adds the header, form body, and action footer panels to the dialog.
     */
    private void initComponents() {
        add(createHeader(), BorderLayout.NORTH);
        add(createFormBody(), BorderLayout.CENTER);
        add(createFooter(), BorderLayout.SOUTH);
    }

    /**
     * Creates the top header panel containing a live 48x48 icon preview alongside
     * the dialog title and subtitle.
     *
     * @return the configured header {@link JPanel}
     */
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(14, 0));
        header.setBackground(Colors.BACKGROUND_PRIMARY);
        header.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, Color.decode("#d8dde3")),
                new EmptyBorder(16, 20, 16, 20)
        ));

        lblIconPreview = new JLabel();
        lblIconPreview.setPreferredSize(new Dimension(48, 48));
        updateIconPreview("");

        JPanel textStack = new JPanel();
        textStack.setOpaque(false);
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));

        JLabel title = new TitleLabel(existingApp == null
                ? TextManager.get("configure.title.new")
                : TextManager.get("configure.title.edit")
        );
        JLabel subtitle = new SubTitle(
                TextManager.get("configure.description"),
                new EmptyBorder(2, 10, 0, 0)
        );

        textStack.add(title);
        textStack.add(subtitle);

        header.add(lblIconPreview, BorderLayout.WEST);
        header.add(textStack, BorderLayout.CENTER);
        return header;
    }

    /**
     * Creates the main form body containing fields for application name, category,
     * description, command, arguments, and icon path.
     *
     * @return the configured form {@link JPanel}
     */
    private JPanel createFormBody() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(16, 20, 16, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        // Row 0 & 1: Name (left) + Category (right)
        txtName = createTextField(TextManager.get("configure.placeholders.name"));
        txtName.setToolTipText((String) txtName.getClientProperty("JTextField.placeholderText"));
        cmbCategory = new JComboBox<>();
        cmbCategory.setEditable(true);
        cmbCategory.setPreferredSize(new Dimension(180, 32));
        cmbCategory.putClientProperty("FlatLaf.style", "arc: 10;");
        for (Category cat : categories) {
            cmbCategory.addItem(cat.getName());
        }

        gbc.gridy = 0;
        gbc.gridx = 0;
        gbc.weightx = 0.6;
        gbc.insets = new Insets(0, 0, 4, 10);
        form.add(createFieldLabel(TextManager.get("configure.labels.name") + " *"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.4;
        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(createFieldLabel(TextManager.get("configure.labels.category") + " *"), gbc);

        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.weightx = 0.6;
        gbc.insets = new Insets(0, 0, 12, 10);
        form.add(txtName, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.4;
        gbc.insets = new Insets(0, 0, 12, 0);
        form.add(cmbCategory, gbc);

        // Row 2 & 3: Description (full width)
        txtDescription = createTextField(TextManager.get("configure.placeholders.description"));
        txtDescription.setToolTipText((String) txtDescription.getClientProperty("JTextField.placeholderText"));
        addFullWidthRow(form, gbc, 2, TextManager.get("configure.labels.description"), txtDescription);

        // Row 4 & 5: Command + Browse
        txtCommand = createTextField(TextManager.get("configure.placeholders.command"));
        txtCommand.setToolTipText((String) txtCommand.getClientProperty("JTextField.placeholderText"));
        JPanel commandRow = createBrowseRow(txtCommand, this::browseForCommand);
        addFullWidthRow(form, gbc, 4, TextManager.get("configure.labels.command") + " *", commandRow);

        // Row 6 & 7: Arguments
        txtArguments = createTextField(TextManager.get("configure.placeholders.arguments"));
        txtArguments.setToolTipText((String) txtArguments.getClientProperty("JTextField.placeholderText"));
        addFullWidthRow(form, gbc, 6, TextManager.get("configure.labels.arguments"), txtArguments);

        // Row 8 & 9: Icon + Browse + live preview listener
        txtIcon = createTextField(TextManager.get("configure.placeholders.icon"));
        txtIcon.setToolTipText((String) txtIcon.getClientProperty("JTextField.placeholderText"));
        txtIcon.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updateIconPreview(txtIcon.getText()); }
            @Override public void removeUpdate(DocumentEvent e) { updateIconPreview(txtIcon.getText()); }
            @Override public void changedUpdate(DocumentEvent e) { updateIconPreview(txtIcon.getText()); }
        });
        JPanel iconRow = createBrowseRow(txtIcon, this::browseForIcon);
        addFullWidthRow(form, gbc, 8, TextManager.get("configure.labels.icon"), iconRow);

        // Push fields cleanly to the top
        gbc.gridy = 10;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.weighty = 1.0;
        form.add(Box.createVerticalGlue(), gbc);

        return form;
    }

    /**
     * Adds a two-column-spanning label and input component pair to the form grid.
     *
     * @param form      the target {@link JPanel} using {@link GridBagLayout}
     * @param gbc       shared {@link GridBagConstraints} instance
     * @param labelRow  the grid row index for the label; the field is placed at {@code labelRow + 1}
     * @param labelText the display text for the field label
     * @param field     the input component to place beneath the label
     */
    private void addFullWidthRow(JPanel form, GridBagConstraints gbc, int labelRow, String labelText, JComponent field) {
        gbc.gridy = labelRow;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(createFieldLabel(labelText), gbc);

        gbc.gridy = labelRow + 1;
        gbc.insets = new Insets(0, 0, 12, 0);
        form.add(field, gbc);
    }

    /**
     * Wraps a {@link JTextField} alongside a right-aligned {@code Browse...} button.
     *
     * @param field    the text field to display on the left
     * @param onBrowse callback invoked when the {@code Browse...} button is clicked
     * @return a {@link JPanel} containing the text field and browse button
     */
    private JPanel createBrowseRow(JTextField field, Runnable onBrowse) {
        JPanel row = new JPanel(new BorderLayout(6, 0));
        row.setOpaque(false);

        JButton btnBrowse = new JButton(TextManager.get("configure.buttons.browse",  AppSettings.getLocale()) + "...");
        btnBrowse.setFocusPainted(false);
        btnBrowse.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnBrowse.putClientProperty("FlatLaf.style",
                "arc: 10; borderWidth: 1; borderColor: #d8dde3; background: #ffffff; margin: 6, 14, 6, 14");
        btnBrowse.addActionListener(e -> onBrowse.run());

        row.add(field, BorderLayout.CENTER);
        row.add(btnBrowse, BorderLayout.EAST);
        return row;
    }

    /**
     * Creates the bottom action footer containing Cancel and Save buttons on the right,
     * and a Delete button on the left when editing an existing application.
     *
     * @return the configured footer {@link JPanel}
     */
    private JPanel createFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Colors.BACKGROUND_PRIMARY);
        footer.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 0, 0, 0, Color.decode("#d8dde3")),
                new EmptyBorder(12, 20, 12, 20)
        ));

        // Left side: Delete button (only when editing)
        if (existingApp != null) {
            JButton btnDelete = new JButton(TextManager.get("configure.buttons.delete"));
            btnDelete.setFocusPainted(false);
            btnDelete.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btnDelete.putClientProperty("FlatLaf.style",
                    "arc: 10; " +
                    "borderWidth: 1; " +
                    "borderColor: #fecaca; " +
                    "background: #fef2f2; " +
                    "foreground: #dc2626; " +
                    "hoverBackground: #fee2e2; " +
                    "margin: 6, 14, 6, 14"
            );
            btnDelete.addActionListener(e -> handleDelete());
            footer.add(btnDelete, BorderLayout.WEST);
        }

        // Right side: Cancel + Save
        JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightButtons.setOpaque(false);

        JButton btnCancel = new JButton(TextManager.get("configure.buttons.cancel"));
        btnCancel.setFocusPainted(false);
        btnCancel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnCancel.putClientProperty("FlatLaf.style",
                "arc: 10; " +
                "borderWidth: 1; " +
                "borderColor: #d8dde3; " +
                "background: #ffffff; " +
                "hoverBackground: #f0f2f5; " +
                "margin: 6, 14, 6, 14"
        );
        btnCancel.addActionListener(e -> dispose());

        JButton btnSave = new JButton(TextManager.get("configure.buttons.save"));
        btnSave.setFont(btnSave.getFont().deriveFont(Font.BOLD));
        btnSave.setFocusPainted(false);
        btnSave.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSave.putClientProperty("FlatLaf.style",
                "arc: 10; " +
                "borderWidth: 0; " +
                "background: #2563eb; " +
                "foreground: #ffffff; " +
                "hoverBackground: #1d4ed8; " +
                "pressedBackground: #1e40af; " +
                "default.background: #2563eb; " +
                "default.foreground: #ffffff; " +
                "default.hoverBackground: #1d4ed8; " +
                "default.pressedBackground: #1e40af; " +
                "default.borderWidth: 0;" +
                "margin: 6, 14, 6, 14"

        );
        btnSave.addActionListener(e -> {
            try {
                handleSave();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error saving app: " + ex.getMessage());
            }
        });

        getRootPane().setDefaultButton(btnSave);

        rightButtons.add(btnCancel);
        rightButtons.add(btnSave);
        footer.add(rightButtons, BorderLayout.EAST);

        return footer;
    }

    /**
     * Creates a styled bold label for a form field.
     *
     * @param text the label text
     * @return the configured {@link JLabel}
     */
    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 12f));
        return label;
    }

    /**
     * Creates a rounded {@link JTextField} with FlatLaf placeholder text.
     *
     * @param placeholder the hint text displayed when the field is empty
     * @return the configured {@link JTextField}
     */
    private JTextField createTextField(String placeholder) {
        JTextField field = new JTextField();
        field.setPreferredSize(new Dimension(200, 32));
        field.putClientProperty("JTextField.placeholderText", placeholder);
        field.putClientProperty("FlatLaf.style", "arc: 10");
        return field;
    }

    /**
     * Pre-fills form inputs when editing an existing {@link App}, or selects a default
     * category when creating a new entry.
     */
    private void populateFields() {
        if (existingApp == null) {
            if (cmbCategory.getItemCount() == 0) {
                cmbCategory.setSelectedItem("General");
            }
            return;
        }

        txtName.setText(existingApp.getName());
        txtDescription.setText(existingApp.getDescription());
        txtCommand.setText(existingApp.getCommand());

        if (existingApp.getArguments() != null && !existingApp.getArguments().isEmpty()) {
            txtArguments.setText(String.join(AppConfig.ARGUMENT_DELIMITER, existingApp.getArguments()));
        }

        String iconPath = existingApp.getRawIconPath() != null ? existingApp.getRawIconPath() : "";
        txtIcon.setText(iconPath);
        updateIconPreview(iconPath);

        // Select the category that currently owns this app
        for (Category cat : categories) {
            if (cat.getApps().contains(existingApp)) {
                cmbCategory.setSelectedItem(cat.getName());
                break;
            }
        }
    }

    /**
     * Updates the header's 48x48 icon preview by resolving {@code rawIcon} against the
     * cached icon directory first, then as a direct file path, falling back to
     * {@link AppCard#APP_CARD_DEFAULT_IMAGE} if unresolved.
     *
     * @param rawIcon a cached icon filename or filesystem path
     */
    private void updateIconPreview(String rawIcon) {
        String trimmed = rawIcon == null ? "" : rawIcon.trim();
        File resolved = null;

        if (!trimmed.isEmpty()) {
            Path cached = AppPaths.getIconDirectory().resolve(trimmed);
            if (cached.toFile().exists()) {
                resolved = cached.toFile();
            } else {
                File direct = new File(trimmed);
                if (direct.exists()) {
                    resolved = direct;
                }
            }
        }

        if (resolved != null) {
            Image scaled = new ImageIcon(resolved.getAbsolutePath()).getImage()
                    .getScaledInstance(48, 48, Image.SCALE_SMOOTH);
            lblIconPreview.setIcon(new SharpImageIcon(new ImageIcon(scaled)));
        } else {
            lblIconPreview.setIcon(new SharpImageIcon(AppCard.APP_CARD_DEFAULT_IMAGE, 48, 48));
        }
    }

    /**
     * Opens a {@link JFileChooser} to select an executable binary or script for the command field.
     */
    private void browseForCommand() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Application or Script");
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            txtCommand.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    /**
     * Opens a {@link JFileChooser} filtered to PNG and JPEG images, storing a relative
     * filename if chosen from {@link AppPaths#getIconDirectory()} or an absolute path otherwise.
     */
    private void browseForIcon() {
        JFileChooser chooser = new JFileChooser(AppPaths.getIconDirectory().toFile());
        chooser.setDialogTitle("Select Application Icon");
        chooser.setFileFilter(new FileNameExtensionFilter("Image Files (*.png, *.jpg, *.jpeg)", "png", "jpg", "jpeg"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File selected = chooser.getSelectedFile();
            Path iconDir = AppPaths.getIconDirectory().toAbsolutePath().normalize();
            Path chosenPath = selected.toPath().toAbsolutePath().normalize();
            if (chosenPath.startsWith(iconDir)) {
                txtIcon.setText(iconDir.relativize(chosenPath).toString());
            } else {
                txtIcon.setText(selected.getAbsolutePath());
            }
        }
    }

    /**
     * Copies an external icon file into {@link AppPaths#getIconDirectory()} named after
     * {@code appId} (preserving the original file extension), or returns the existing
     * relative filename if the icon is already inside the cache directory.
     *
     * @param rawIconPath the user-entered filename or path from the icon field
     * @param appId       the unique application ID used as the cached target filename
     * @return the cached icon filename relative to {@link AppPaths#getIconDirectory()},
     *         or an empty string if no icon was provided
     * @throws IOException if creating the icon directory or copying the file fails
     */
    private String importIconToCache(String rawIconPath, String appId) throws IOException {
        if (rawIconPath == null || rawIconPath.isBlank()) {
            return "";
        }

        Path iconDir = AppPaths.getIconDirectory().toAbsolutePath().normalize();
        Files.createDirectories(iconDir);

        // 1. Already a relative filename inside the icon directory
        Path candidateInCache = iconDir.resolve(rawIconPath).normalize();
        if (candidateInCache.startsWith(iconDir) && Files.exists(candidateInCache)) {
            return iconDir.relativize(candidateInCache).toString();
        }

        // 2. External file path -> copy into iconDir as "<appId>.<ext>"
        Path source = Path.of(rawIconPath).toAbsolutePath().normalize();
        if (!Files.exists(source)) {
            return rawIconPath;
        }

        if (source.startsWith(iconDir)) {
            return iconDir.relativize(source).toString();
        }

        String fileName = source.getFileName().toString();
        int dotIndex = fileName.lastIndexOf('.');
        String ext = (dotIndex != -1) ? fileName.substring(dotIndex).toLowerCase() : ".png";

        String targetFileName = appId + ext;
        Path target = iconDir.resolve(targetFileName);
        Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);

        return targetFileName;
    }

    /**
     * Validates required form inputs, imports any external icon into the cache,
     * updates {@link #categories} (cleaning up empty categories or orphaned icons),
     * and persists the changes to disk.
     *
     * @throws IOException if copying the icon file into the cache fails
     */
    private void handleSave() throws IOException {
        String name = txtName.getText().trim();
        String command = txtCommand.getText().trim();
        Object rawCat = cmbCategory.getEditor().getItem();
        String categoryName = rawCat == null ? "" : rawCat.toString().trim();

        // Reset FlatLaf error outlines
        txtName.putClientProperty("JComponent.outline", null);
        txtCommand.putClientProperty("JComponent.outline", null);
        cmbCategory.putClientProperty("JComponent.outline", null);

        boolean valid = true;
        if (name.isEmpty()) {
            txtName.putClientProperty("JComponent.outline", "error");
            valid = false;
        }
        if (command.isEmpty()) {
            txtCommand.putClientProperty("JComponent.outline", "error");
            valid = false;
        }
        if (categoryName.isEmpty()) {
            cmbCategory.putClientProperty("JComponent.outline", "error");
            valid = false;
        }
        if (!valid) return;

        String description = txtDescription.getText().trim();
        String rawArgs = txtArguments.getText().trim();
        ArrayList<String> args = new ArrayList<>();
        if (!rawArgs.isEmpty()) {
            args.addAll(List.of(rawArgs.split(AppConfig.ARGUMENT_DELIMITER)));
        }

        // Remove existing app from its previous category if editing
        if (existingApp != null) {
            for (Category cat : categories) {
                cat.removeApp(existingApp);
            }
            categories.removeIf(cat -> cat.getApps().isEmpty());
        }

        String previousIcon = (existingApp != null) ? existingApp.getRawIconPath() : null;

        String id = (existingApp != null) ? existingApp.getId() : generateUniqueId(name);
        String cachedIconName = importIconToCache(txtIcon.getText().trim(), id);

        App savedApp = new App(id, name, description, command, args);
        savedApp.setRawIconPath(cachedIconName);

        if (!cachedIconName.isEmpty()) {
            Path cached = AppPaths.getIconDirectory().resolve(cachedIconName);
            File iconFile = cached.toFile().exists() ? cached.toFile() : new File(cachedIconName);
            if (iconFile.exists()) {
                savedApp.setAppIcon(new ImageIcon(iconFile.getAbsolutePath()));
            }
        }

        if (previousIcon != null && !previousIcon.equals(cachedIconName)) {
            deleteCachedIconIfUnused(previousIcon);
        }

        // Find or create target category
        Category targetCategory = categories.stream()
                .filter(c -> c.getName().equalsIgnoreCase(categoryName))
                .findFirst()
                .orElseGet(() -> {
                    Category newCat = new Category(categoryName);
                    categories.add(newCat);
                    return newCat;
                });

        targetCategory.addApp(savedApp);
        categories.sort(Comparator.comparing(Category::getName));

        persistAndClose(targetCategory);
    }

    /**
     * Deletes a cached icon file from {@link AppPaths#getIconDirectory()} if it resides
     * inside the cache directory and is no longer referenced by any {@link App}.
     *
     * @param rawIconPath the icon filename or path to clean up
     */
    private void deleteCachedIconIfUnused(String rawIconPath) {
        if (rawIconPath == null || rawIconPath.isBlank()) {
            return;
        }

        // 1. Check if any remaining app in any category still uses this icon
        for (Category cat : categories) {
            for (App app : cat.getApps()) {
                if (rawIconPath.equals(app.getRawIconPath())) {
                    return;
                }
            }
        }

        // 2. Only delete if the file resides strictly inside the managed icon cache directory
        Path iconDir = AppPaths.getIconDirectory().toAbsolutePath().normalize();
        Path target = iconDir.resolve(rawIconPath).normalize();

        if (target.startsWith(iconDir) && !target.equals(iconDir)) {
            try {
                Files.deleteIfExists(target);
            } catch (IOException e) {
                System.err.println("Warning: could not delete cached icon " + target + ": " + e.getMessage());
            }
        }
    }

    /**
     * Prompts the user for confirmation, removes {@link #existingApp} from its category,
     * cleans up its cached icon if unused, and saves the updated configuration.
     */
    private void handleDelete() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete \"" + existingApp.getName() + "\" from your launcher?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) return;

        String oldIcon = existingApp.getRawIconPath();

        Category fallbackCategory = null;
        for (Category cat : categories) {
            if (cat.removeApp(existingApp)) {
                fallbackCategory = cat;
            }
        }
        categories.removeIf(cat -> cat.getApps().isEmpty());

        if (fallbackCategory == null || fallbackCategory.getApps().isEmpty()) {
            fallbackCategory = categories.isEmpty() ? null : categories.getFirst();
        }

        deleteCachedIconIfUnused(oldIcon);
        persistAndClose(fallbackCategory);
    }

    /**
     * Writes the current {@link #categories} list to {@code apps.csv}, notifies
     * {@link #parent} to refresh its UI, and disposes the dialog.
     *
     * @param categoryToShow the {@link Category} to display after refreshing, or {@code null} if none remain
     */
    private void persistAndClose(Category categoryToShow) {
        try {
            AppConfig.saveCategories(categories);
            if (parent != null) {
                parent.refreshAfterConfigChange(categoryToShow);
            }
            dispose();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to save apps.csv:\n" + ex.getMessage(),
                    "Save Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Generates a lowercase, hyphen-separated identifier from {@code name}, appending
     * a numeric suffix (e.g., {@code -2}) if the ID is already in use.
     *
     * @param name the display name of the application
     * @return a unique, filesystem-safe ID string
     */
    private String generateUniqueId(String name) {
        String base = name.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
        if (base.isEmpty()) base = "app";

        String candidate = base;
        int counter = 2;
        while (idExists(candidate)) {
            candidate = base + "-" + counter++;
        }
        return candidate;
    }

    /**
     * Checks whether any {@link App} across all {@link #categories} already has the given ID.
     *
     * @param id the candidate ID to test (case-insensitive)
     * @return {@code true} if an app with {@code id} exists; {@code false} otherwise
     */
    private boolean idExists(String id) {
        for (Category cat : categories) {
            for (App app : cat.getApps()) {
                if (id.equalsIgnoreCase(app.getId())) return true;
            }
        }
        return false;
    }

    /**
     * Binds the {@code Escape} key to dispose the dialog from any focused component.
     */
    private void registerEscapeKey() {
        getRootPane().registerKeyboardAction(
                e -> dispose(),
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }
}