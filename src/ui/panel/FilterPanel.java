package ui.panel;

import model.Recipe;
import main.RecipeApp;
import util.ThemeManager;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class FilterPanel extends JPanel implements ThemeManager.ThemeListener {
    private final RecipeApp app;
    private final List<JToggleButton> typeChecks = new ArrayList<>();
    private final List<JToggleButton> tasteChecks = new ArrayList<>();
    private final List<JToggleButton> ageChecks = new ArrayList<>();
    private final List<JToggleButton> categoryChecks = new ArrayList<>();
    private final List<JLabel> sectionLabels = new ArrayList<>();

    private final JComboBox<String> sortComboBox;
    private final JComboBox<String> ratingFilterComboBox;
    private final JButton applyButton;
    private final JButton clearButton;

    public FilterPanel(RecipeApp app) {
        this.app = app;
        app.getThemeManager().addListener(this);

        setLayout(new BorderLayout(50, 0));
        setBorder(BorderFactory.createEmptyBorder(30, 50, 50, 50));
        setOpaque(false);

        JPanel filterOptionsPanel = new JPanel();
        filterOptionsPanel.setOpaque(false);
        filterOptionsPanel.setLayout(new BoxLayout(filterOptionsPanel, BoxLayout.Y_AXIS));

        filterOptionsPanel.add(createSectionLabel("Filter by Time / Meal:"));
        JPanel typePanel = createFilterPanel(typeChecks, "Breakfast", "Lunch", "Dinner", "Snack");
        filterOptionsPanel.add(typePanel);
        filterOptionsPanel.add(Box.createVerticalStrut(20));

        filterOptionsPanel.add(createSectionLabel("Filter by Taste:"));
        JPanel tastePanel = createFilterPanel(tasteChecks, "Sweet", "Spicy", "Neutral");
        filterOptionsPanel.add(tastePanel);
        filterOptionsPanel.add(Box.createVerticalStrut(20));

        filterOptionsPanel.add(createSectionLabel("Filter by Age Suitability:"));
        JPanel agePanel = createFilterPanel(ageChecks, "Kids", "Aged");
        filterOptionsPanel.add(agePanel);
        filterOptionsPanel.add(Box.createVerticalStrut(20));

        filterOptionsPanel.add(createSectionLabel("Filter by Category:"));
        JPanel categoryPanel = createFilterPanel(categoryChecks, "South Indian", "North Indian", "Other");
        filterOptionsPanel.add(categoryPanel);
        filterOptionsPanel.add(Box.createVerticalGlue());

        JPanel sortOptionsPanel = new JPanel();
        sortOptionsPanel.setOpaque(false);
        sortOptionsPanel.setLayout(new BoxLayout(sortOptionsPanel, BoxLayout.Y_AXIS));

        sortOptionsPanel.add(createSectionLabel("Sort By:"));
        sortOptionsPanel.add(Box.createVerticalStrut(10));

        String[] sortOptions = {
                "Default (Name)",
                "Rating (High to Low)",
                "Calories (Low to High)",
                "Protein (High to Low)",
                "Carbs (Low to High)",
                "Fiber (High to Low)"
        };
        sortComboBox = new JComboBox<>(sortOptions);
        sortComboBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
        sortComboBox.setMaximumSize(new Dimension(300, 30));
        sortComboBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        sortOptionsPanel.add(sortComboBox);

        sortOptionsPanel.add(Box.createVerticalStrut(30));

        sortOptionsPanel.add(createSectionLabel("Filter by Minimum Rating:"));
        sortOptionsPanel.add(Box.createVerticalStrut(10));
        String[] ratingOptions = { "All Ratings", "5 Stars", "4 Stars", "3 Stars", "2 Stars", "1 Star" };
        ratingFilterComboBox = new JComboBox<>(ratingOptions);
        ratingFilterComboBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
        ratingFilterComboBox.setMaximumSize(new Dimension(300, 30));
        ratingFilterComboBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        sortOptionsPanel.add(ratingFilterComboBox);

        sortOptionsPanel.add(Box.createVerticalGlue());

        JPanel wrapperPanel = new JPanel(new GridLayout(1, 2, 50, 0));
        wrapperPanel.setOpaque(false);
        wrapperPanel.add(filterOptionsPanel);
        wrapperPanel.add(sortOptionsPanel);

        add(wrapperPanel, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        footerPanel.setOpaque(false);

        applyButton = new JButton("Apply Filters & Sort");
        applyButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        applyButton.setFocusPainted(false);
        applyButton.setPreferredSize(new Dimension(250, 40));
        applyButton.addActionListener(e -> applyFilterAndSort());

        clearButton = new JButton("Clear Filters");
        clearButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        clearButton.setFocusPainted(false);
        clearButton.setPreferredSize(new Dimension(180, 40));
        clearButton.addActionListener(e -> clearFilters());

        footerPanel.add(applyButton);
        footerPanel.add(clearButton);
        add(footerPanel, BorderLayout.SOUTH);

        onThemeChange(app.getThemeManager().getCurrentTheme());
    }

    private JLabel createSectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 18));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        sectionLabels.add(label);
        return label;
    }

    private JPanel createFilterPanel(List<JToggleButton> checkList, String... options) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        panel.setOpaque(false);
        for (String option : options) {
            JToggleButton toggle = new JToggleButton(option);
            toggle.setFont(new Font("SansSerif", Font.BOLD, 14));
            toggle.setFocusPainted(false);
            toggle.setContentAreaFilled(true);
            toggle.setOpaque(true);
            toggle.setBorder(new RoundedBorder(10, 2, Color.LIGHT_GRAY));
            toggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            toggle.addActionListener(e -> updateToggleStyles(app.getThemeManager().getCurrentTheme()));
            checkList.add(toggle);
            panel.add(toggle);
        }
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return panel;
    }

    private void clearFilters() {
        for (JToggleButton toggle : getAllToggles()) {
            toggle.setSelected(false);
        }
        sortComboBox.setSelectedIndex(0);
        ratingFilterComboBox.setSelectedIndex(0);
        updateToggleStyles(app.getThemeManager().getCurrentTheme());
    }

    private List<JToggleButton> getAllToggles() {
        List<JToggleButton> all = new ArrayList<>();
        all.addAll(typeChecks);
        all.addAll(tasteChecks);
        all.addAll(ageChecks);
        all.addAll(categoryChecks);
        return all;
    }

    private void updateToggleStyles(ThemeManager.Theme theme) {
        Color textColor = ThemeManager.getTextColor(theme);
        Color accentColor = ThemeManager.getAccentColor(theme);
        Color unselectedBg = ThemeManager.getCardColor(theme);

        for (JToggleButton toggle : getAllToggles()) {
            boolean selected = toggle.isSelected();
            toggle.setBackground(selected ? accentColor : unselectedBg);
            toggle.setForeground(selected ? Color.BLACK : textColor);
            if (toggle.getBorder() instanceof RoundedBorder) {
                ((RoundedBorder) toggle.getBorder()).setLineColor(selected ? accentColor.darker() : unselectedBg.darker());
            }
        }
        repaint();
    }

    private void applyFilterAndSort() {
        List<String> selectedTypes = typeChecks.stream().filter(AbstractButton::isSelected).map(AbstractButton::getText)
                .collect(Collectors.toList());
        List<String> selectedTastes = tasteChecks.stream().filter(AbstractButton::isSelected)
                .map(AbstractButton::getText).collect(Collectors.toList());
        List<String> selectedAges = ageChecks.stream().filter(AbstractButton::isSelected).map(AbstractButton::getText)
                .collect(Collectors.toList());
        List<String> selectedCategories = categoryChecks.stream().filter(AbstractButton::isSelected)
                .map(AbstractButton::getText).collect(Collectors.toList());

        List<String> selectedRatings = new ArrayList<>();
        String ratingSelection = (String) ratingFilterComboBox.getSelectedItem();
        if (ratingSelection != null && !ratingSelection.equals("All Ratings")) {
            selectedRatings.add(ratingSelection.split(" ")[0]);
        }

        String sortBy = (String) sortComboBox.getSelectedItem();

        List<Recipe> filteredRecipes = app.getRecipeService().filterAndSortRecipes(selectedTypes, selectedTastes,
                selectedAges, selectedCategories, selectedRatings, sortBy);

        String title = "Filtered Results";
        if (selectedTypes.isEmpty() && selectedTastes.isEmpty() && selectedAges.isEmpty()
                && selectedCategories.isEmpty() && selectedRatings.isEmpty()) {
            title = "All Recipes";
        }

        RecipeListPanel filteredListPanel = new RecipeListPanel(app, filteredRecipes);
        app.switchContent(filteredListPanel, title, true);
    }

    @Override
    public void onThemeChange(ThemeManager.Theme theme) {
        Color contentColor = ThemeManager.getContentColor(theme);
        Color textColor = ThemeManager.getTextColor(theme);
        Color accentColor = ThemeManager.getAccentColor(theme);
        Color toggleUnselectedBg = ThemeManager.getCardColor(theme);

        setBackground(contentColor);

        for (JLabel label : sectionLabels) {
            label.setForeground(textColor);
        }

        sortComboBox.setBackground(toggleUnselectedBg);
        sortComboBox.setForeground(textColor);
        ratingFilterComboBox.setBackground(toggleUnselectedBg);
        ratingFilterComboBox.setForeground(textColor);
        applyButton.setBackground(accentColor);
        applyButton.setForeground(Color.BLACK);
        clearButton.setBackground(toggleUnselectedBg);
        clearButton.setForeground(textColor);

        updateToggleStyles(theme);

        revalidate();
        repaint();
    }

    class RoundedBorder extends AbstractBorder {
        private final int radius;
        private final int thickness;
        private Color lineColor;

        public RoundedBorder(int radius, int thickness, Color lineColor) {
            this.radius = radius;
            this.thickness = thickness;
            this.lineColor = lineColor;
        }

        public void setLineColor(Color color) {
            this.lineColor = color;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(lineColor);
            g2.setStroke(new BasicStroke(thickness));
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(8 + thickness, 15 + thickness, 8 + thickness, 15 + thickness);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.left = insets.right = 15 + thickness;
            insets.top = insets.bottom = 8 + thickness;
            return insets;
        }
    }
}
