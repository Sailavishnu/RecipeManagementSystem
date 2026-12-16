package ui.panel;

import model.Recipe;
import main.RecipeApp;
import service.RecipeService;
import util.ThemeManager;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class RecipeListPanel extends JPanel implements ThemeManager.ThemeListener {
    private final RecipeApp app;
    private final JPanel recipeCardContainer;

    public RecipeListPanel(RecipeApp app, List<Recipe> initialRecipes) {
        this.app = app;
        app.getThemeManager().addListener(this);

        setLayout(new BorderLayout());
        setOpaque(false);

        recipeCardContainer = new JPanel();
        recipeCardContainer.setOpaque(false);
        recipeCardContainer.setLayout(new GridLayout(0, 3, 30, 30));

        JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.setOpaque(false);
        contentWrapper.add(recipeCardContainer, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(contentWrapper);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);

        add(scrollPane, BorderLayout.CENTER);

        showRecipeList(initialRecipes);
        onThemeChange(app.getThemeManager().getCurrentTheme());
    }

    public void showRecipeList(List<Recipe> recipes) {
        recipeCardContainer.removeAll();

        int count = recipes.size();

        if (count == 0) {
            JLabel noResults = new JLabel("No recipes found.", SwingConstants.CENTER);
            noResults.setFont(new Font("SansSerif", Font.PLAIN, 18));
            JPanel tempPanel = new JPanel(new GridBagLayout());
            tempPanel.setOpaque(false);
            tempPanel.add(noResults);

            recipeCardContainer.setLayout(new BorderLayout());
            recipeCardContainer.add(tempPanel, BorderLayout.CENTER);
            noResults.setForeground(app.getThemeManager().getTextColor(app.getThemeManager().getCurrentTheme()));

            recipeCardContainer.setPreferredSize(new Dimension(0, 0));
            recipeCardContainer.setMinimumSize(new Dimension(0, 0));

            app.contentPanel.setSubHeader("0 recipes found.");
        } else {
            int columns = 3;
            recipeCardContainer.setLayout(new GridLayout(0, columns, 30, 30));

            recipes.forEach(recipe -> recipeCardContainer.add(new ui.component.RecipeCard(recipe, app)));

            recipeCardContainer.setPreferredSize(null);
            recipeCardContainer.setMinimumSize(null);

            app.contentPanel.setSubHeader(count + " recipes found.");
        }

        recipeCardContainer.revalidate();
        recipeCardContainer.repaint();
    }

    @Override
    public void onThemeChange(ThemeManager.Theme theme) {
        Color contentColor = ThemeManager.getContentColor(theme);
        Color textColor = ThemeManager.getTextColor(theme);
        setBackground(contentColor);
        recipeCardContainer.setBackground(contentColor);

        JScrollPane scrollPane = (JScrollPane) getComponent(0);
        JPanel contentWrapper = (JPanel) scrollPane.getViewport().getView();
        contentWrapper.setBackground(contentColor);

        Component[] components = recipeCardContainer.getComponents();
        if (components.length == 1 && components[0] instanceof JPanel) {
            JPanel tempPanel = (JPanel) components[0];
            Component[] tempComponents = tempPanel.getComponents();
            if (tempComponents.length == 1 && tempComponents[0] instanceof JLabel) {
                tempComponents[0].setForeground(textColor);
            }
        }

        revalidate();
        repaint();
    }
}
