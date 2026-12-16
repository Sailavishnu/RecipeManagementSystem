package ui.panel;

import main.RecipeApp;
import util.ThemeManager;
import ui.component.RoundedPanel;

import javax.swing.*;
import java.awt.*;

public class MainContentPanel extends JPanel implements ThemeManager.ThemeListener {
    private final RecipeApp app;

    private JPanel headerPanel;
    private JLabel titleLabel;
    private JLabel subTitleLabel;
    private JPanel searchAreaPanel;
    private JTextField searchField;
    private JLabel searchIconLabel;

    public MainContentPanel(RecipeApp app) {
        this.app = app;
        app.getThemeManager().addListener(this);

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        titleLabel = new JLabel("", SwingConstants.LEFT);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 36));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerPanel.add(titleLabel);

        subTitleLabel = new JLabel("", SwingConstants.LEFT);
        subTitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        subTitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerPanel.add(subTitleLabel);

        headerPanel.add(Box.createVerticalStrut(20));

        searchAreaPanel = new JPanel();
        searchAreaPanel.setOpaque(false);
        searchAreaPanel.setLayout(new BoxLayout(searchAreaPanel, BoxLayout.Y_AXIS));

        JPanel searchBarOuterPanel = new JPanel(new BorderLayout());
        searchBarOuterPanel.setOpaque(false);
        searchBarOuterPanel.setMaximumSize(new Dimension(800, 50));

        RoundedPanel searchFieldWrapper = new RoundedPanel(15);
        searchFieldWrapper.setLayout(new BorderLayout());
        searchFieldWrapper.setOpaque(true);
        searchFieldWrapper.setBorder(BorderFactory.createEmptyBorder());

        searchField = new JTextField();
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 18));
        searchField.setBorder(new javax.swing.border.EmptyBorder(10, 15, 10, 15));
        searchField.setOpaque(false);
        searchField.addActionListener(e -> app.performSearch(searchField.getText()));

        searchIconLabel = new JLabel(" 🔎 Search ", SwingConstants.RIGHT);
        searchIconLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        searchIconLabel.setBorder(new javax.swing.border.EmptyBorder(0, 0, 0, 10));
        searchIconLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        searchIconLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                app.performSearch(searchField.getText());
            }
        });

        searchFieldWrapper.add(searchField, BorderLayout.CENTER);
        searchFieldWrapper.add(searchIconLabel, BorderLayout.EAST);

        searchBarOuterPanel.add(searchFieldWrapper, BorderLayout.CENTER);

        searchAreaPanel.add(searchBarOuterPanel);

        headerPanel.add(searchAreaPanel);
        headerPanel.add(Box.createVerticalStrut(30));

        add(headerPanel, BorderLayout.NORTH);

        onThemeChange(app.getThemeManager().getCurrentTheme());
    }

    public void setSubHeader(String text) {
        subTitleLabel.setText(text);
        subTitleLabel.setVisible(text != null && !text.isEmpty());
    }

    public void setHeader(String title, boolean showSearch) {
        titleLabel.setText(title);
        if (!title.contains("Search Results") && !title.contains("Filtered Results")) {
            setSubHeader("");
        }
        searchAreaPanel.setVisible(showSearch);
        revalidate();
        repaint();
    }

    public Component getContent() {
        LayoutManager lm = getLayout();
        if (lm instanceof BorderLayout) {
            return ((BorderLayout) lm).getLayoutComponent(BorderLayout.CENTER);
        }
        return null;
    }

    public String getTitle() {
        return titleLabel.getText();
    }

    public JTextField getSearchField() {
        return searchField;
    }

    @Override
    public void onThemeChange(ThemeManager.Theme theme) {
        Color contentColor = ThemeManager.getContentColor(theme);
        Color textColor = ThemeManager.getTextColor(theme);
        Color cardColor = ThemeManager.getCardColor(theme);
        Color accentColor = ThemeManager.getAccentColor(theme);

        setBackground(contentColor);

        headerPanel.setBackground(contentColor);
        titleLabel.setForeground(textColor);
        subTitleLabel.setForeground(textColor.darker());

        Component wrapper = ((JPanel) searchAreaPanel.getComponent(0)).getComponent(0);
        if (wrapper instanceof RoundedPanel) {
            ((RoundedPanel) wrapper).setBackground(cardColor);
            ((RoundedPanel) wrapper).setBorderColor(cardColor.darker());
        }

        searchField.setForeground(textColor);
        searchField.setCaretColor(textColor);

        searchIconLabel.setForeground(accentColor.darker());

        revalidate();
        repaint();
    }
}
