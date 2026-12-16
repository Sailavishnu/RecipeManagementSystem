package ui.panel;

import main.RecipeApp;
import util.ThemeManager;

import javax.swing.*;
import java.awt.*;

public class UserProfilePanel extends JPanel implements ThemeManager.ThemeListener {
    private final RecipeApp app;
    private JLabel nameLabel;
    private JLabel infoLabel;
    private JButton logoutButton;

    public UserProfilePanel(RecipeApp app) {
        this.app = app;
        app.getThemeManager().addListener(this);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(30, 50, 50, 50));
        setOpaque(false);

        String roleText = formatRoleName(app.getUserSession().getCurrentRole().toString());
        nameLabel = new JLabel(roleText + " User");
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        infoLabel = new JLabel();
        infoLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        infoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        logoutButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutButton.setFocusPainted(false);
        logoutButton.addActionListener(e -> app.logout());

        add(nameLabel);
        add(Box.createVerticalStrut(20));
        add(infoLabel);
        add(Box.createVerticalStrut(30));

        if (app.getUserSession().isLoggedIn()) {
            add(logoutButton);
        }

        add(Box.createVerticalGlue());

        updateInfoLabel();
        onThemeChange(app.getThemeManager().getCurrentTheme());
    }

    public void updateInfoLabel() {
        int totalRecipes = app.getRecipeService().getAllRecipes().size();
        int favRecipes = app.getRecipeService().getFavoriteRecipes().size();

        String roleText = formatRoleName(app.getUserSession().getCurrentRole().toString());
        String userId = app.getUserSession().getUserId() != null ? app.getUserSession().getUserId() : "N/A";
        String mobileNo = app.getUserSession().getMobileNo() != null ? app.getUserSession().getMobileNo() : "N/A";

        infoLabel.setText(String.format(
                "<html>User ID: %s<br>Mobile No: %s<br>Account Type: %s<br>Total Recipes: %d<br>Favorite Recipes: %d<br>Status: Logged In</html>",
                escapeHtml(userId), escapeHtml(mobileNo), escapeHtml(roleText), totalRecipes, favRecipes));
    }

    private String formatRoleName(String rawRole) {
        String[] words = rawRole.toLowerCase().split("_");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            if (words[i].isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(Character.toUpperCase(words[i].charAt(0))).append(words[i].substring(1));
        }
        return sb.toString();
    }

    private String escapeHtml(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    @Override
    public void onThemeChange(ThemeManager.Theme theme) {
        Color contentColor = ThemeManager.getContentColor(theme);
        Color textColor = ThemeManager.getTextColor(theme);
        Color accentColor = ThemeManager.getAccentColor(theme);

        setBackground(contentColor);
        nameLabel.setForeground(textColor);
        infoLabel.setForeground(textColor);

        if (logoutButton != null) {
            logoutButton.setBackground(accentColor);
            logoutButton.setForeground(Color.BLACK);
        }

        updateInfoLabel();

        revalidate();
        repaint();
    }
}
