package ui.panel;

import model.Recipe;
import model.UserSession;
import main.RecipeApp;
import service.BackupService;
import ui.dialog.RecipeEditorDialog;
import util.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.*;

public class EditRecipePanel extends JPanel implements ThemeManager.ThemeListener {
    private final RecipeApp app;
    private JPanel listPanel;
    private JScrollPane scrollPane;

    public EditRecipePanel(RecipeApp app) {
        this.app = app;
        app.getThemeManager().addListener(this);

        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(30, 50, 50, 50));
        setOpaque(false);

        if (!app.getUserSession().canManageRecipes()) {
            displayAccessDenied();
            return;
        }

        JButton addButton = new JButton("➕ Add New Recipe");
        addButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        addButton.setFocusPainted(false);
        addButton.addActionListener(e -> new RecipeEditorDialog(app, null).setVisible(true));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        topPanel.setOpaque(false);
        topPanel.add(addButton);

        if (app.getUserSession().getCurrentRole() == UserSession.Role.ADMIN) {
            JButton exportButton = new JButton("Export Backup");
            exportButton.setFont(new Font("SansSerif", Font.BOLD, 14));
            exportButton.setFocusPainted(false);
            exportButton.addActionListener(e -> handleExportBackup());

            JButton importButton = new JButton("Import Backup");
            importButton.setFont(new Font("SansSerif", Font.BOLD, 14));
            importButton.setFocusPainted(false);
            importButton.addActionListener(e -> handleImportBackup());

            topPanel.add(exportButton);
            topPanel.add(importButton);
        }

        add(topPanel, BorderLayout.NORTH);

        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);

        scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);

        add(scrollPane, BorderLayout.CENTER);

        refreshRecipeList();
        onThemeChange(app.getThemeManager().getCurrentTheme());
    }

    private void displayAccessDenied() {
        removeAll();
        JLabel denied = new JLabel("ACCESS DENIED: Only Admin and Health Advisor can manage recipes.",
                SwingConstants.CENTER);
        denied.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(denied, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    public void refreshRecipeList() {
        if (!app.getUserSession().canManageRecipes())
            return;

        listPanel.removeAll();
        ThemeManager.Theme theme = app.getThemeManager().getCurrentTheme();
        Color textColor = ThemeManager.getTextColor(theme);

        Color editBg = ThemeManager.getAccentColor(theme);
        Color editFg = Color.BLACK;
        Color deleteBg = new Color(200, 50, 50);
        Color deleteFg = Color.WHITE;

        for (Recipe recipe : app.getRecipeService().getAllRecipes()) {
            JPanel itemPanel = new JPanel(new BorderLayout(20, 0));
            itemPanel.setOpaque(false);
            itemPanel.setBorder(new EmptyBorder(5, 0, 5, 0));
            itemPanel.setMaximumSize(new Dimension(Short.MAX_VALUE, 50));

            JLabel nameLabel = new JLabel(recipe.name);
            nameLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
            nameLabel.setForeground(textColor);

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            buttonPanel.setOpaque(false);

            JButton editButton = new JButton("Edit");
            editButton.setFocusPainted(false);
            editButton.setBackground(editBg);
            editButton.setForeground(editFg);
            editButton.addActionListener(e -> new RecipeEditorDialog(app, recipe).setVisible(true));

            JButton deleteButton = new JButton("Delete");
            deleteButton.setFocusPainted(false);
            deleteButton.setBackground(deleteBg);
            deleteButton.setForeground(deleteFg);
            deleteButton.addActionListener(e -> deleteRecipe(recipe.id, recipe.name));

            buttonPanel.add(editButton);
            if (app.getUserSession().getCurrentRole() == UserSession.Role.ADMIN) {
                buttonPanel.add(deleteButton);
            }

            itemPanel.add(nameLabel, BorderLayout.CENTER);
            itemPanel.add(buttonPanel, BorderLayout.EAST);

            listPanel.add(itemPanel);

            JSeparator separator = new JSeparator(SwingConstants.HORIZONTAL);
            separator.setForeground(textColor.darker().darker());
            listPanel.add(separator);
        }

        listPanel.revalidate();
        listPanel.repaint();
    }

    private void deleteRecipe(String id, String name) {
        if (app.getUserSession().getCurrentRole() != UserSession.Role.ADMIN) {
            JOptionPane.showMessageDialog(app, "Only Admin can delete recipes.", "Access Denied",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                app,
                "Are you sure you want to delete '" + name + "'?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (app.getRecipeService().deleteRecipe(id)) {
                app.getThemeManager().notifyDataListeners();
                JOptionPane.showMessageDialog(app, "'" + name + "' deleted successfully.", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(app, app.getRecipeService().getLastError(),
                        "Delete Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleExportBackup() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("recipes_backup.txt"));
        if (chooser.showSaveDialog(app) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        BackupService backupService = new BackupService();
        if (backupService.exportRecipes(app.getRecipeService().getAllRecipes(), chooser.getSelectedFile())) {
            JOptionPane.showMessageDialog(app, "Backup exported successfully.", "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(app, "Failed to export backup.", "Export Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleImportBackup() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(app) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                app,
                "Importing a backup replaces the current recipe list. Continue?",
                "Confirm Import",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        BackupService backupService = new BackupService();
        try {
            int count = backupService.importAndSaveBackup(chooser.getSelectedFile());
            if (count == 0) {
                JOptionPane.showMessageDialog(app, "No valid recipes found in the selected backup file.",
                        "Import Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            app.getThemeManager().notifyDataListeners();
            JOptionPane.showMessageDialog(app, "Imported " + count + " recipes successfully.",
                    "Import Complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(app, "Failed to import backup: " + ex.getMessage(),
                    "Import Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void onThemeChange(ThemeManager.Theme theme) {
        Color contentColor = ThemeManager.getContentColor(theme);
        Color accentColor = ThemeManager.getAccentColor(theme);

        setBackground(contentColor);

        if (app.getUserSession().canManageRecipes()) {
            JPanel topPanel = (JPanel) getComponent(0);
            for (Component c : topPanel.getComponents()) {
                if (c instanceof JButton) {
                    ((JButton) c).setBackground(accentColor);
                    ((JButton) c).setForeground(Color.BLACK);
                }
            }
            refreshRecipeList();
        }
    }
}
