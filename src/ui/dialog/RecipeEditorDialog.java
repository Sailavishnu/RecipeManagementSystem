package ui.dialog;

import model.Recipe;
import model.UserSession;
import main.RecipeApp;
import util.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.JTextComponent;
import java.awt.*;

public class RecipeEditorDialog extends JDialog implements ThemeManager.ThemeListener {
    private final RecipeApp app;
    private final Recipe originalRecipe;

    private final JTextField nameField = new JTextField(30);
    private final JTextField typeField = new JTextField(30);
    private final JTextField categoryField = new JTextField(30);
    private final JTextField tasteField = new JTextField(30);
    private final JTextField ageField = new JTextField(30);
    private final JTextArea ingredientsArea = new JTextArea(5, 30);
    private final JTextArea stepsArea = new JTextArea(5, 30);
    private final JTextField prepTimeField = new JTextField(10);
    private final JTextField cookingTimeField = new JTextField(10);
    private final JTextField servingsField = new JTextField(10);
    private final JTextField caloriesField = new JTextField(10);
    private final JTextField proteinField = new JTextField(10);
    private final JTextField carbsField = new JTextField(10);
    private final JTextField fiberField = new JTextField(10);
    private final JTextField fatField = new JTextField(10);
    private final JTextField healthSuggestionField = new JTextField(30);
    private final JSpinner ratingSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 5, 1));

    public RecipeEditorDialog(RecipeApp app, Recipe recipe) {
        super(app, true);
        this.app = app;
        this.originalRecipe = recipe;
        app.getThemeManager().addListener(this);

        if (!app.getUserSession().canManageRecipes()) {
            JOptionPane.showMessageDialog(app, "You do not have permission to edit recipes.", "Access Denied",
                    JOptionPane.ERROR_MESSAGE);
            dispose();
            return;
        }

        setTitle(recipe == null ? "Add New Recipe" : "Edit Recipe: " + recipe.name);
        setSize(800, 800);
        setLocationRelativeTo(app);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 10, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addFormField(formPanel, gbc, "Name:", nameField, 0);
        addFormField(formPanel, gbc, "Type (e.g., Dinner):", typeField, 1);
        addFormField(formPanel, gbc, "Category (e.g., South Indian):", categoryField, 2);
        addFormField(formPanel, gbc, "Taste (e.g., Spicy):", tasteField, 3);
        addFormField(formPanel, gbc, "Age Suitability (e.g., Kids/Aged):", ageField, 4);

        ingredientsArea.setLineWrap(true);
        ingredientsArea.setWrapStyleWord(true);
        stepsArea.setLineWrap(true);
        stepsArea.setWrapStyleWord(true);
        addTextAreaField(formPanel, gbc, "Ingredients:", ingredientsArea, 5);
        addTextAreaField(formPanel, gbc, "Steps:", stepsArea, 6);

        addFormField(formPanel, gbc, "Prep Time:", prepTimeField, 7);
        addFormField(formPanel, gbc, "Cooking Time:", cookingTimeField, 8);
        addFormField(formPanel, gbc, "Servings:", servingsField, 9);

        addFormField(formPanel, gbc, "Calories (Cal):", caloriesField, 10);
        addFormField(formPanel, gbc, "Protein (g):", proteinField, 11);
        addFormField(formPanel, gbc, "Carbs (g):", carbsField, 12);
        addFormField(formPanel, gbc, "Fiber (g):", fiberField, 13);
        addFormField(formPanel, gbc, "Fat (g):", fatField, 14);

        addFormField(formPanel, gbc, "Health Suggestion:", healthSuggestionField, 15);

        gbc.gridx = 0;
        gbc.gridy = 16;
        gbc.weightx = 0.0;
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(new JLabel("Rating (1-5):"), gbc);
        gbc.gridx = 1;
        gbc.gridy = 16;
        gbc.weightx = 1.0;
        ratingSpinner.setMaximumSize(new Dimension(100, 30));
        JComponent spinnerEditor = ratingSpinner.getEditor();
        if (spinnerEditor instanceof JSpinner.DefaultEditor) {
            ((JSpinner.DefaultEditor) spinnerEditor).getTextField().setEditable(true);
        }
        formPanel.add(ratingSpinner, gbc);

        if (recipe != null) {
            loadRecipeData(recipe);
        } else {
            categoryField.setText("South Indian");
            typeField.setText("Dinner");
            tasteField.setText("Neutral");
            ageField.setText("Aged");
            prepTimeField.setText("10 mins");
            cookingTimeField.setText("20 mins");
            servingsField.setText("4");
            caloriesField.setText("0");
            proteinField.setText("0");
            carbsField.setText("0");
            fiberField.setText("0");
            fatField.setText("0");
            healthSuggestionField.setText("General recommendation.");
        }

        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JButton saveButton = new JButton(recipe == null ? "Save New Recipe" : "Save Changes");
        saveButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        saveButton.setFocusPainted(false);
        saveButton.addActionListener(e -> saveRecipe());

        JButton cancelButton = new JButton("Cancel");
        cancelButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        cancelButton.setFocusPainted(false);
        cancelButton.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setOpaque(false);
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
        onThemeChange(app.getThemeManager().getCurrentTheme());
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, String label, JTextComponent field, int y) {
        gbc.gridx = 0;
        gbc.gridy = y;
        gbc.weightx = 0.0;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.gridy = y;
        gbc.weightx = 1.0;
        field.setBorder(new EmptyBorder(8, 10, 8, 10));
        panel.add(field, gbc);
    }

    private void addTextAreaField(JPanel panel, GridBagConstraints gbc, String label, JTextArea area, int y) {
        gbc.gridx = 0;
        gbc.gridy = y;
        gbc.weightx = 0.0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.gridy = y;
        gbc.weightx = 1.0;
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(300, 100));
        area.setBorder(new EmptyBorder(5, 5, 5, 5));
        panel.add(scroll, gbc);
    }

    private void loadRecipeData(Recipe recipe) {
        nameField.setText(recipe.name);
        typeField.setText(recipe.type);
        categoryField.setText(recipe.category);
        tasteField.setText(recipe.taste);
        ageField.setText(recipe.ageSuitability);
        ingredientsArea.setText(recipe.ingredients);
        stepsArea.setText(recipe.steps);
        prepTimeField.setText(recipe.preparationTime);
        cookingTimeField.setText(recipe.cookingTime);
        servingsField.setText(recipe.servings);
        caloriesField.setText(String.valueOf(recipe.calories));
        proteinField.setText(String.valueOf(recipe.protein));
        carbsField.setText(String.valueOf(recipe.carbs));
        fiberField.setText(String.valueOf(recipe.fiber));
        fatField.setText(String.valueOf(recipe.fat));
        healthSuggestionField.setText(recipe.healthSuggestion);
        ratingSpinner.setValue(recipe.rating);
    }

    private void saveRecipe() {
        String name = nameField.getText().trim();
        String type = typeField.getText().trim();
        String category = categoryField.getText().trim();
        String taste = tasteField.getText().trim();
        String ageSuitability = ageField.getText().trim();
        String ingredients = ingredientsArea.getText().trim();
        String steps = stepsArea.getText().trim();

        if (name.isEmpty() || type.isEmpty() || category.isEmpty() || taste.isEmpty()
                || ageSuitability.isEmpty() || ingredients.isEmpty() || steps.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Name, Type, Category, Taste, Age Suitability, Ingredients, and Steps are required.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Recipe recipe = originalRecipe != null ? new Recipe(originalRecipe)
                : new Recipe(
                        null, null, null, null, null, null, null, null, null, null, null, null, null, null, 0, 0, 0, 0,
                        0, 0, null);

        try {
            recipe.name = name;
            recipe.type = type;
            recipe.category = category;
            recipe.taste = taste;
            recipe.ageSuitability = ageSuitability;
            recipe.ingredients = ingredients;
            recipe.steps = steps;
            recipe.preparationTime = prepTimeField.getText().trim();
            recipe.cookingTime = cookingTimeField.getText().trim();
            recipe.servings = servingsField.getText().trim().isEmpty() ? "1" : servingsField.getText().trim();
            recipe.calories = parseNonNegativeInt(caloriesField.getText(), "Calories");
            recipe.protein = parseNonNegativeInt(proteinField.getText(), "Protein");
            recipe.carbs = parseNonNegativeInt(carbsField.getText(), "Carbs");
            recipe.fiber = parseNonNegativeInt(fiberField.getText(), "Fiber");
            recipe.fat = parseNonNegativeInt(fatField.getText(), "Fat");
            recipe.healthSuggestion = healthSuggestionField.getText().trim();
            int ratingValue = ((Number) ratingSpinner.getValue()).intValue();
            recipe.rating = Math.max(1, Math.min(5, ratingValue));

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String initial = recipe.name.substring(0, 1).toUpperCase();
        recipe.imageUrl = originalRecipe != null ? originalRecipe.imageUrl : initial;
        recipe.detailImageUrl1 = originalRecipe != null ? originalRecipe.detailImageUrl1 : initial + "a";
        recipe.detailImageUrl2 = originalRecipe != null ? originalRecipe.detailImageUrl2 : initial + "b";

        if (originalRecipe == null) {
            if (!app.getRecipeService().addNewRecipe(recipe)) {
                JOptionPane.showMessageDialog(this, app.getRecipeService().getLastError(),
                        "Save Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(this, "Recipe '" + recipe.name + "' added successfully!", "Success",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            if (!app.getRecipeService().updateRecipe(recipe)) {
                JOptionPane.showMessageDialog(this, app.getRecipeService().getLastError(),
                        "Update Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(this, "Recipe '" + recipe.name + "' updated successfully!", "Success",
                    JOptionPane.INFORMATION_MESSAGE);
        }

        app.getThemeManager().notifyDataListeners();
        dispose();
    }

    private int parseNonNegativeInt(String rawValue, String fieldLabel) {
        String trimmed = rawValue == null ? "" : rawValue.trim();
        if (trimmed.isEmpty()) {
            return 0;
        }
        try {
            int parsed = Integer.parseInt(trimmed);
            if (parsed < 0) {
                throw new IllegalArgumentException(fieldLabel + " cannot be negative.");
            }
            return parsed;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldLabel + " must be a valid whole number.");
        }
    }

    @Override
    public void onThemeChange(ThemeManager.Theme theme) {
        Color bgColor = ThemeManager.getBackgroundColor(theme);
        Color textColor = ThemeManager.getTextColor(theme);
        Color cardColor = ThemeManager.getCardColor(theme);
        Color accentColor = ThemeManager.getAccentColor(theme);

        getContentPane().setBackground(bgColor);

        JScrollPane scrollPane = (JScrollPane) ((Container) getContentPane().getComponent(0)).getComponent(0);
        JPanel formPanel = (JPanel) scrollPane.getViewport().getView();

        for (Component c : formPanel.getComponents()) {
            if (c instanceof JLabel) {
                c.setForeground(textColor);
            } else if (c instanceof JTextComponent || c instanceof JSpinner) {
                c.setBackground(cardColor);
                c.setForeground(textColor);
                if (c instanceof JTextComponent) {
                    ((JTextComponent) c).setCaretColor(textColor);
                }
            } else if (c instanceof JScrollPane) {
                JScrollPane scr = (JScrollPane) c;
                scr.getViewport().setBackground(cardColor);
                if (scr.getViewport().getView() instanceof JTextArea) {
                    JTextArea area = (JTextArea) scr.getViewport().getView();
                    area.setBackground(cardColor);
                    area.setForeground(textColor);
                    area.setCaretColor(textColor);
                }
            }
        }

        JPanel buttonPanel = (JPanel) ((BorderLayout) ((Container) getContentPane().getComponent(0)).getLayout())
                .getLayoutComponent(BorderLayout.SOUTH);

        for (Component c : buttonPanel.getComponents()) {
            if (c instanceof JButton) {
                JButton button = (JButton) c;
                if (button.getText().contains("Save")) {
                    button.setBackground(accentColor);
                    button.setForeground(Color.BLACK);
                } else {
                    button.setBackground(cardColor.darker());
                    button.setForeground(textColor);
                }
            }
        }
        revalidate();
        repaint();
    }

    @Override
    public void dispose() {
        app.getThemeManager().removeListener(this);
        super.dispose();
    }
}
