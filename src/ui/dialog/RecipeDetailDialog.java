package ui.dialog;

import model.Recipe;
import main.RecipeApp;
import util.ThemeManager;
import ui.component.RoundedPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

public class RecipeDetailDialog extends JDialog implements ThemeManager.ThemeListener {
    private final Recipe recipe;
    private final RecipeApp app;
    private JLabel dishNameLabel;
    private JTextArea ingredientsArea;
    private JTextArea stepsArea;
    private JLabel prepTimeLabel;
    private JLabel cookTimeLabel;
    private JLabel servingsLabel;
    private JLabel nutritionalInfoLabel;
    private JButton downloadTextButton;

    public RecipeDetailDialog(RecipeApp app, Recipe recipe) {
        super(app, true);
        this.app = app;
        this.recipe = recipe;
        app.getThemeManager().addListener(this);

        setUndecorated(true);

        int width = (int) (app.getWidth() * 0.55);
        int height = (int) (app.getHeight() * 0.90);
        setSize(width, height);
        setLocationRelativeTo(app);

        RoundedPanel mainPanel = new RoundedPanel(30);
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);
        add(scrollPane);

        downloadTextButton = new JButton("Download ⬇");
        downloadTextButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        downloadTextButton.setFocusPainted(false);
        downloadTextButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        downloadTextButton.addActionListener(e -> downloadRecipe(recipe, "TEXT"));

        JButton closeButton = new JButton("✖");
        closeButton.setFont(new Font("SansSerif", Font.BOLD, 24));
        closeButton.setPreferredSize(new Dimension(50, 50));
        closeButton.setFocusPainted(false);
        closeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeButton.setContentAreaFilled(true);
        closeButton.setOpaque(true);
        closeButton.addActionListener(e -> dispose());

        JPanel topButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        topButtonPanel.setOpaque(false);
        topButtonPanel.add(downloadTextButton);
        topButtonPanel.add(closeButton);
        topButtonPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        mainPanel.add(topButtonPanel, BorderLayout.NORTH);

        JPanel verticalContent = new JPanel();
        verticalContent.setOpaque(false);
        verticalContent.setLayout(new BoxLayout(verticalContent, BoxLayout.Y_AXIS));
        verticalContent.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        dishNameLabel = new JLabel(recipe.name, SwingConstants.LEFT);
        dishNameLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        dishNameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        verticalContent.add(dishNameLabel);
        verticalContent.add(Box.createVerticalStrut(20));

        prepTimeLabel = new JLabel(
                "<html><b style='font-size: 14px;'>PREPARATION TIME</b><br>" + recipe.preparationTime + "</html>");
        cookTimeLabel = new JLabel(
                "<html><b style='font-size: 14px;'>COOKING TIME</b><br>" + recipe.cookingTime + "</html>");
        servingsLabel = new JLabel("<html><b style='font-size: 14px;'>SERVINGS</b><br>" + recipe.servings + "</html>");

        nutritionalInfoLabel = new JLabel(
                "<html>"
                        + "<b style='font-size: 14px;'>NUTRITION (per serving)</b><br>"
                        + String.format("Calories: %d | Protein: %dg | Carbs: %dg<br>", recipe.calories, recipe.protein,
                                recipe.carbs)
                        + String.format("Fiber: %dg | Fat: %dg", recipe.fiber, recipe.fat)
                        + "</html>");

        JLabel suggestionLabel = new JLabel(
                "<html><b style='font-size: 14px;'>HEALTH SUGGESTION</b><br>" + recipe.healthSuggestion + "</html>");

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);
        infoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        infoPanel.add(prepTimeLabel);
        infoPanel.add(Box.createVerticalStrut(10));
        infoPanel.add(cookTimeLabel);
        infoPanel.add(Box.createVerticalStrut(10));
        infoPanel.add(servingsLabel);
        infoPanel.add(Box.createVerticalStrut(10));
        infoPanel.add(nutritionalInfoLabel);
        infoPanel.add(Box.createVerticalStrut(10));
        infoPanel.add(suggestionLabel);

        verticalContent.add(createSectionLabel("Key Information"));
        verticalContent.add(Box.createVerticalStrut(10));
        verticalContent.add(infoPanel);
        verticalContent.add(Box.createVerticalStrut(30));

        verticalContent.add(createSectionLabel("Ingredients"));
        verticalContent.add(Box.createVerticalStrut(10));
        ingredientsArea = createReadOnlyTextArea(recipe.ingredients);

        JScrollPane ingredientsScrollPane = new JScrollPane(ingredientsArea, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        ingredientsScrollPane.setPreferredSize(new Dimension(0, 150));
        ingredientsScrollPane.setMaximumSize(new Dimension(Short.MAX_VALUE, 150));
        ingredientsScrollPane.setOpaque(false);
        ingredientsScrollPane.getViewport().setOpaque(false);
        ingredientsScrollPane.setBorder(BorderFactory.createEmptyBorder());
        ingredientsScrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);

        verticalContent.add(ingredientsScrollPane);
        verticalContent.add(Box.createVerticalStrut(20));

        verticalContent.add(createSectionLabel("Steps"));
        verticalContent.add(Box.createVerticalStrut(10));

        stepsArea = createReadOnlyTextArea(recipe.steps);

        JScrollPane stepsScrollPane = new JScrollPane(stepsArea, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        stepsScrollPane.setOpaque(false);
        stepsScrollPane.getViewport().setOpaque(false);
        stepsScrollPane.setBorder(BorderFactory.createEmptyBorder());
        stepsScrollPane.setPreferredSize(new Dimension(0, 200));
        stepsScrollPane.setMaximumSize(new Dimension(Short.MAX_VALUE, 200));
        stepsScrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);

        verticalContent.add(stepsScrollPane);
        verticalContent.add(Box.createVerticalGlue());

        mainPanel.add(verticalContent, BorderLayout.CENTER);

        onThemeChange(app.getThemeManager().getCurrentTheme());
    }

    private JLabel createSectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 20));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JTextArea createReadOnlyTextArea(String text) {
        JTextArea textArea = new JTextArea(text);
        textArea.setEditable(false);
        textArea.setOpaque(false);
        textArea.setBorder(BorderFactory.createEmptyBorder());
        textArea.setFont(new Font("SansSerif", Font.PLAIN, 16));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        return textArea;
    }

    private void downloadRecipe(Recipe recipe, String format) {
        String content = recipe.toTextFormat();

        String safeBaseName = (recipe.name == null || recipe.name.trim().isEmpty())
                ? "recipe"
                : recipe.name.trim().replaceAll("[^a-zA-Z0-9_-]", "_");
        String fileName = safeBaseName + ".txt";

        File downloadsDir = new File(System.getProperty("user.home"), "Downloads");
        File targetFile;
        if (downloadsDir.exists() || downloadsDir.mkdirs()) {
            targetFile = new File(downloadsDir, fileName);
        } else {
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File(fileName));
            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            targetFile = chooser.getSelectedFile();
        }

        try {
            try (BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(new FileOutputStream(targetFile), StandardCharsets.UTF_8))) {
                writer.write(content);
            }
            JOptionPane.showMessageDialog(this, "Text file saved successfully:\n" + targetFile.getAbsolutePath(),
                    "Download Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (IOException ex) {
            util.Logger.error("Failed to download recipe as " + format, ex);
            JOptionPane.showMessageDialog(this, "Failed to download recipe as " + format + ": " + ex.getMessage(),
                    "Download Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void onThemeChange(ThemeManager.Theme theme) {
        Color detailBg = ThemeManager.getRecipeDetailBgColor(theme);
        Color textColor = ThemeManager.getTextColor(theme);
        Color accentColor = ThemeManager.getAccentColor(theme);
        Color subLabelColor = ThemeManager.getDetailSubLabelColor(theme);

        Component mainPanel = ((JScrollPane) getContentPane().getComponent(0)).getViewport().getView();
        if (mainPanel instanceof RoundedPanel) {
            ((RoundedPanel) mainPanel).setBackground(detailBg);
        }

        dishNameLabel.setForeground(textColor);

        ingredientsArea.setForeground(textColor);
        ingredientsArea.setBackground(detailBg);
        stepsArea.setForeground(textColor);
        stepsArea.setBackground(detailBg);

        JPanel verticalContent = (JPanel) ((BorderLayout) ((RoundedPanel) mainPanel).getLayout())
                .getLayoutComponent(BorderLayout.CENTER);

        for (Component comp : verticalContent.getComponents()) {
            if (comp instanceof JLabel) {
                JLabel label = (JLabel) comp;
                if (label.getFont().getStyle() == Font.BOLD && label.getFont().getSize() == 20) {
                    label.setForeground(textColor);
                }
            } else if (comp instanceof JPanel) {
                if (((Container) comp).getLayout() instanceof BoxLayout) {
                    for (Component infoComp : ((JPanel) comp).getComponents()) {
                        if (infoComp instanceof JLabel) {
                            infoComp.setForeground(subLabelColor);
                        }
                    }
                }
            }
        }

        Component topButtonPanel = ((BorderLayout) ((RoundedPanel) mainPanel).getLayout())
                .getLayoutComponent(BorderLayout.NORTH);

        JButton closeButton = (JButton) ((JPanel) topButtonPanel).getComponent(1);
        Color closeBg = accentColor;
        Color closeFg = Color.BLACK;

        closeButton.setBackground(closeBg);
        closeButton.setForeground(closeFg);
        closeButton.setBorder(BorderFactory.createLineBorder(closeFg, 1));

        downloadTextButton.setBackground(accentColor.darker());
        downloadTextButton.setForeground(Color.BLACK);

        revalidate();
        repaint();
    }

    @Override
    public void dispose() {
        app.getThemeManager().removeListener(this);
        super.dispose();
    }
}
