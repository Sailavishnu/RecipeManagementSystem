package ui.panel;

import main.RecipeApp;
import util.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public class SidebarPanel extends ui.component.RoundedPanel implements ThemeManager.ThemeListener {
    private final RecipeApp app;
    private final Map<ThemeManager.SidebarIcon, JButton> buttons = new HashMap<>();
    private final Map<ThemeManager.SidebarIcon, String> iconLabels = buildIconLabels();

    private static Map<ThemeManager.SidebarIcon, String> buildIconLabels() {
        Map<ThemeManager.SidebarIcon, String> labels = new EnumMap<>(ThemeManager.SidebarIcon.class);
        labels.put(ThemeManager.SidebarIcon.HOME, "Home");
        labels.put(ThemeManager.SidebarIcon.SEARCH, "Search");
        labels.put(ThemeManager.SidebarIcon.FILTER, "Filter");
        labels.put(ThemeManager.SidebarIcon.FAVORITE, "Favorites");
        labels.put(ThemeManager.SidebarIcon.EDIT, "Manage");
        labels.put(ThemeManager.SidebarIcon.THEME, "Theme");
        labels.put(ThemeManager.SidebarIcon.PROFILE, "Profile");
        return Collections.unmodifiableMap(labels);
    }

    private JButton activeButton = null;

    public SidebarPanel(RecipeApp app) {
        super(0);
        this.app = app;
        app.getThemeManager().addListener(this);

        setPreferredSize(new Dimension(180, getHeight()));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JLabel appTitleLabel = new JLabel("Chef's Book");
        appTitleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        appTitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        appTitleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        add(appTitleLabel);

        add(Box.createVerticalStrut(20));

        for (ThemeManager.SidebarIcon icon : ThemeManager.SidebarIcon.values()) {
            addButton(icon);
        }

        add(Box.createVerticalGlue());

        activeButton = buttons.get(ThemeManager.SidebarIcon.HOME);
        onThemeChange(app.getThemeManager().getCurrentTheme());
    }

    private void addButton(ThemeManager.SidebarIcon icon) {
        JButton button = new JButton(iconLabels.get(icon));

        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        button.setIcon(new ImageIcon(createIconImage(icon.iconString, button.getFont().getSize() + 8, Color.BLACK)));
        button.setVerticalTextPosition(SwingConstants.BOTTOM);
        button.setHorizontalTextPosition(SwingConstants.CENTER);

        button.setMinimumSize(new Dimension(160, 70));
        button.setMaximumSize(new Dimension(180, 70));

        button.addActionListener(e -> {
            if (icon != ThemeManager.SidebarIcon.THEME) {
                activeButton = button;
            }
            handleAction(icon);
            onThemeChange(app.getThemeManager().getCurrentTheme());
        });

        buttons.put(icon, button);
        add(button);
        add(Box.createVerticalStrut(5));
    }

    public void updatePermissions() {
        boolean canManage = app.getUserSession().canManageRecipes();
        boolean canProfile = app.getUserSession().canAccessProfile();

        buttons.get(ThemeManager.SidebarIcon.EDIT).setVisible(canManage);
        buttons.get(ThemeManager.SidebarIcon.PROFILE).setVisible(canProfile);

        revalidate();
        repaint();
    }

    private Image createIconImage(String iconString, int size, Color color) {
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(size, size,
                java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setFont(new Font("SansSerif", Font.BOLD, size - 2));
        g2.setColor(color);

        FontMetrics fm = g2.getFontMetrics();
        int x = (size - fm.stringWidth(iconString)) / 2;
        g2.drawString(iconString, x, size - 2);

        g2.dispose();
        return image;
    }

    private void handleAction(ThemeManager.SidebarIcon icon) {
        switch (icon) {
            case HOME:
            case SEARCH:
                app.showHomeView();
                break;
            case FILTER:
                app.switchContent(new FilterPanel(app), "Filter Recipes", false);
                break;
            case FAVORITE:
                app.switchContent(new RecipeListPanel(app, app.getRecipeService().getFavoriteRecipes()), "My Favorites",
                        false);
                break;
            case EDIT:
                if (app.getUserSession().canManageRecipes()) {
                    app.switchContent(new EditRecipePanel(app), "Manage Recipes", false);
                }
                break;
            case THEME:
                ThemeManager.Theme current = app.getThemeManager().getCurrentTheme();
                ThemeManager.Theme newTheme = (current == ThemeManager.Theme.DARK) ? ThemeManager.Theme.LIGHT
                        : ThemeManager.Theme.DARK;
                app.getThemeManager().setTheme(newTheme);
                break;
            case PROFILE:
                if (app.getUserSession().canAccessProfile()) {
                    app.switchContent(new UserProfilePanel(app), "User Profile", false);
                }
                break;
        }
    }

    @Override
    public void onThemeChange(ThemeManager.Theme theme) {
        Color sidebarColor = ThemeManager.getSidebarColor(theme);
        Color accentColor = ThemeManager.getAccentColor(theme);
        Color textColor = ThemeManager.getTextColor(theme);

        setBackground(sidebarColor);

        for (Component c : getComponents()) {
            if (c instanceof JLabel) {
                ((JLabel) c).setForeground(textColor);
            }
        }

        Color activeBg = accentColor;
        Color activeFg = Color.BLACK;

        for (Map.Entry<ThemeManager.SidebarIcon, JButton> entry : buttons.entrySet()) {
            JButton button = entry.getValue();
            ThemeManager.SidebarIcon iconKey = entry.getKey();

            for (java.awt.event.MouseListener listener : button.getMouseListeners()) {
                button.removeMouseListener(listener);
            }

            boolean isActive = (button == activeButton);

            Color currentBg = isActive ? activeBg : sidebarColor;
            Color currentFg = isActive ? activeFg : textColor;

            button.setBackground(currentBg);
            button.setForeground(currentFg);
            button.setOpaque(true);

            String iconString = (iconKey == ThemeManager.SidebarIcon.THEME)
                    ? (theme == ThemeManager.Theme.DARK ? "☀" : "🌙")
                    : iconKey.iconString;

            button.setIcon(new ImageIcon(createIconImage(iconString, button.getFont().getSize() + 8, currentFg)));
        }

        revalidate();
        repaint();
    }
}
