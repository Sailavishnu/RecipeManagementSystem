package main;

import model.Recipe;
import model.UserSession;
import service.RecipeService;
import util.ThemeManager;
import ui.panel.*;
import ui.dialog.LoginDialog;

import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public class RecipeApp extends JFrame implements ThemeManager.ThemeListener, ThemeManager.RecipeDataListener {
    private final ThemeManager themeManager = new ThemeManager();
    private final RecipeService recipeService;
    private final UserSession userSession = new UserSession();

    private JPanel mainPanel;
    private SidebarPanel sidebar;
    public MainContentPanel contentPanel;

    private JTextField searchField;

    public RecipeApp() {
        this.recipeService = new RecipeService();

        setTitle("South Indian Kitchen - Recipe App");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setExtendedState(JFrame.MAXIMIZED_BOTH);

        mainPanel = new JPanel(new BorderLayout());

        themeManager.addListener(this);
        themeManager.addDataListener(this);
        themeManager.setTheme(ThemeManager.Theme.LIGHT);

        sidebar = new SidebarPanel(this);
        contentPanel = new MainContentPanel(this);

        this.searchField = contentPanel.getSearchField();

        add(mainPanel);

        onThemeChange(themeManager.getCurrentTheme());

        new LoginDialog(this).setVisible(true);

        if (userSession.isLoggedIn()) {
            mainPanel.add(sidebar, BorderLayout.WEST);
            mainPanel.add(contentPanel, BorderLayout.CENTER);
            showHomeView();
            sidebar.updatePermissions();
            setVisible(true);
        } else {
            System.exit(0);
        }
    }

    public void logout() {
        userSession.logout();
        setVisible(false);

        mainPanel.removeAll();
        mainPanel.revalidate();
        mainPanel.repaint();

        new LoginDialog(this).setVisible(true);

        if (userSession.isLoggedIn()) {
            mainPanel.add(sidebar, BorderLayout.WEST);
            mainPanel.add(contentPanel, BorderLayout.CENTER);
            mainPanel.revalidate();
            mainPanel.repaint();

            showHomeView();
            sidebar.updatePermissions();
            setVisible(true);
        } else {
            System.exit(0);
        }
    }

    public UserSession getUserSession() {
        return userSession;
    }

    public ThemeManager getThemeManager() {
        return themeManager;
    }

    public RecipeService getRecipeService() {
        return recipeService;
    }

    public void switchContent(JPanel panel, String title, boolean showSearch) {
        Component currentCenter = contentPanel.getContent();
        if (currentCenter != null) {
            contentPanel.remove(currentCenter);
        }

        contentPanel.add(panel, BorderLayout.CENTER);
        contentPanel.setHeader(title, showSearch);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    public void showHomeView() {
        if (searchField != null)
            searchField.setText("");
        switchContent(new RecipeListPanel(this, recipeService.getAllRecipes()), "Explore South Indian Kitchen", true);
    }

    public void performSearch(String query) {
        List<Recipe> results = recipeService.searchRecipes(query);

        RecipeListPanel newListPanel = new RecipeListPanel(this, results);
        switchContent(newListPanel, "Search Results", true);
    }

    @Override
    public void onThemeChange(ThemeManager.Theme theme) {
        Color bgColor = ThemeManager.getBackgroundColor(theme);
        if (mainPanel != null) {
            mainPanel.setBackground(bgColor);
            getContentPane().setBackground(bgColor);
        }
    }

    @Override
    public void onRecipeDataChange() {
        recipeService.loadInitialData();

        Component currentView = contentPanel.getContent();
        String currentTitle = contentPanel.getTitle();

        if (currentView instanceof RecipeListPanel) {
            RecipeListPanel listPanel = (RecipeListPanel) currentView;

            if (currentTitle.equals("Explore South Indian Kitchen") || currentTitle.equals("Search Results")) {
                listPanel.showRecipeList(recipeService.getAllRecipes());
            } else if (currentTitle.equals("My Favorites")) {
                listPanel.showRecipeList(recipeService.getFavoriteRecipes());
            } else if (currentTitle.equals("Filtered Results") || currentTitle.equals("All Recipes")) {
                showHomeView();
            }
        } else if (currentView instanceof EditRecipePanel) {
            ((EditRecipePanel) currentView).refreshRecipeList();
        } else if (currentView instanceof UserProfilePanel) {
            ((UserProfilePanel) currentView).updateInfoLabel();
        }
    }

    public Image loadImage(String imagePath, int width, int height) {
        if (imagePath == null || imagePath.trim().isEmpty()) {
            return null;
        }

        String[] candidates = imagePath.contains(".")
                ? new String[] { imagePath }
                : new String[] { imagePath, imagePath + ".png", imagePath + ".jpg", imagePath + ".jpeg", imagePath + ".gif" };

        for (String candidate : candidates) {
            File localFile = new File("images", candidate);
            if (localFile.isFile()) {
                try {
                    BufferedImage originalImage = ImageIO.read(localFile);
                    if (originalImage != null) {
                        return originalImage.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                    }
                } catch (IOException e) {
                    util.Logger.error("Failed to read image file: " + localFile.getPath(), e);
                }
            }

            String fullpath = "images/" + candidate;
            try (InputStream is = getClass().getClassLoader().getResourceAsStream(fullpath)) {
                if (is != null) {
                    BufferedImage originalImage = ImageIO.read(is);
                    if (originalImage != null) {
                        return originalImage.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                    }
                }
            } catch (IOException e) {
                util.Logger.error("Failed to read image resource: " + fullpath, e);
            }
        }
        return null;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(RecipeApp::new);
    }
}
