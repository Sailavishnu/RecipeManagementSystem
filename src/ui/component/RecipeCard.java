package ui.component;

import model.Recipe;
import main.RecipeApp;
import util.ThemeManager;
import ui.dialog.RecipeDetailDialog;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.image.BufferedImage;

public class RecipeCard extends RoundedPanel implements ThemeManager.ThemeListener {
    private final Recipe recipe;
    private final RecipeApp app;
    private JLabel nameLabel;
    private JLabel typeLabel;
    private JLayeredPane imageLayer;
    private JLabel imageLabel;
    private JLabel ratingOverlay;
    private JButton favoriteButton;

    public RecipeCard(Recipe recipe, RecipeApp app) {
        super(20);
        this.recipe = recipe;
        this.app = app;
        app.getThemeManager().addListener(this);

        setLayout(new BorderLayout());
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        imageLayer = new JLayeredPane();
        imageLayer.setPreferredSize(new Dimension(200, 150));

        imageLabel = new JLabel("", SwingConstants.CENTER);
        imageLabel.setOpaque(false);
        imageLabel.setVerticalTextPosition(SwingConstants.CENTER);
        imageLabel.setHorizontalTextPosition(SwingConstants.CENTER);

        String ratingText = String.format("⭐ %d", recipe.rating);
        ratingOverlay = new JLabel(ratingText, SwingConstants.CENTER);
        ratingOverlay.setFont(new Font("SansSerif", Font.BOLD, 14));
        ratingOverlay.setOpaque(true);
        ratingOverlay.setBackground(Color.WHITE);
        ratingOverlay.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        favoriteButton = new JButton();
        favoriteButton.setFont(new Font("SansSerif", Font.BOLD, 24));
        favoriteButton.setFocusPainted(false);
        favoriteButton.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        favoriteButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        favoriteButton.setOpaque(false);
        favoriteButton.setContentAreaFilled(false);

        favoriteButton.addActionListener(e -> {
            if (app.getRecipeService().toggleFavorite(recipe.id)) {
                updateFavoriteIcon();
                app.getThemeManager().notifyDataListeners();
            } else {
                JOptionPane.showMessageDialog(app, app.getRecipeService().getLastError(),
                        "Favorite Update Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        updateFavoriteIcon();

        imageLayer.add(imageLabel, Integer.valueOf(0));
        imageLayer.add(ratingOverlay, Integer.valueOf(1));
        imageLayer.add(favoriteButton, Integer.valueOf(2));

        imageLayer.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent evt) {
                int w = imageLayer.getWidth();
                int h = imageLayer.getHeight();

                imageLabel.setBounds(0, 0, w, h);
                updateImage(app.getThemeManager().getCurrentTheme());

                Dimension ratingSize = ratingOverlay.getPreferredSize();
                int ratingX = 15;
                int ratingY = h - ratingSize.height - 15;
                ratingOverlay.setBounds(ratingX, ratingY, ratingSize.width, ratingSize.height);

                Dimension favSize = favoriteButton.getPreferredSize();
                int favX = w - favSize.width - 5;
                int favY = 5;
                favoriteButton.setBounds(favX, favY, favSize.width, favSize.height);
            }
        });

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        nameLabel = new JLabel(recipe.name, SwingConstants.LEFT);
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        typeLabel = new JLabel(recipe.type + " | " + recipe.category, SwingConstants.LEFT);
        typeLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        typeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        textPanel.add(nameLabel);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(typeLabel);
        textPanel.add(Box.createVerticalGlue());

        add(imageLayer, BorderLayout.NORTH);
        add(textPanel, BorderLayout.CENTER);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBorderColor(app.getThemeManager().getAccentColor(app.getThemeManager().getCurrentTheme()));
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setBorderColor(getBackground().darker());
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getSource() != favoriteButton
                        && !SwingUtilities.isDescendingFrom((Component) e.getSource(), favoriteButton)) {
                    new RecipeDetailDialog(app, recipe).setVisible(true);
                }
            }
        });

        onThemeChange(app.getThemeManager().getCurrentTheme());
    }

    private void updateImage(ThemeManager.Theme theme) {
        int w = imageLayer.getWidth() > 0 ? imageLayer.getWidth() : 200;
        int h = imageLayer.getHeight() > 0 ? imageLayer.getHeight() : 150;

        Image image = app.loadImage(recipe.imageUrl, w, h);

        if (image != null) {
            imageLabel.setIcon(new ImageIcon(image));
            imageLabel.setText(null);
            imageLabel.setBackground(null);
        } else {
            String placeholderText = recipe.name.substring(0, 1).toUpperCase() + recipe.id.substring(1);

            BufferedImage placeholderImage = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = placeholderImage.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(ThemeManager.getCardColor(theme).brighter());
            g2.fillRect(0, 0, w, h);

            int circleDiameter = Math.min(w, h) - 60;
            if (circleDiameter < 0)
                circleDiameter = 0;

            g2.setColor(Color.BLACK);
            g2.fillOval((w - circleDiameter) / 2, (h - circleDiameter) / 2, circleDiameter, circleDiameter);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 36));
            FontMetrics fm = g2.getFontMetrics();
            int x = (w - fm.stringWidth(placeholderText)) / 2;
            int y = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(placeholderText, x, y);

            g2.dispose();

            imageLabel.setIcon(new ImageIcon(placeholderImage));
            imageLabel.setText(null);
            imageLabel.setBackground(null);
        }
        imageLabel.revalidate();
        imageLabel.repaint();
    }

    private void updateFavoriteIcon() {
        Recipe currentRecipe = app.getRecipeService().getRecipeById(recipe.id);
        if (currentRecipe != null && currentRecipe.isFavorite) {
            favoriteButton.setText("❤️");
        } else {
            favoriteButton.setText("🤍");
        }
        favoriteButton.setForeground(Color.RED);
    }

    @Override
    public void onThemeChange(ThemeManager.Theme theme) {
        Color cardColor = ThemeManager.getCardColor(theme);
        Color textColor = ThemeManager.getTextColor(theme);

        setBackground(cardColor);
        setBorderColor(cardColor.darker());

        nameLabel.setForeground(textColor);
        typeLabel.setForeground(textColor.darker());

        updateImage(theme);

        ratingOverlay.setForeground(ThemeManager.getAccentColor(theme).darker());

        updateFavoriteIcon();

        revalidate();
        repaint();
    }
}
