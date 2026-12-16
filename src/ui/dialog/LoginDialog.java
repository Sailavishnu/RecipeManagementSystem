package ui.dialog;

import model.UserSession;
import service.AuthenticationService;
import ui.component.RoundedPanel;
import main.RecipeApp;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

public class LoginDialog extends JDialog {

    private static final Color LIGHT_GRAY_BG = new Color(230, 230, 230);
    private static final Color DARK_GRAY_BG = new Color(85, 85, 85);
    private static final Color COMBO_BOX_BG = new Color(130, 130, 130);
    private static final int CORNER_RADIUS = 25;

    private static final String WELCOME_IMAGE_PATH = "images/bg_image.png";

    private final RecipeApp app;
    private final AuthenticationService authService = new AuthenticationService();
    private JComboBox<String> roleComboBox;
    private JTextField userIdField;
    private JPasswordField passwordField;
    private JTextField mobileNoField;
    private RoundedPanel loginBoxPanel;

    class RoundedButton extends JButton {
        private int radius;
        private Color borderColor = Color.BLACK;

        public RoundedButton(String text, int radius) {
            super(text);
            this.radius = radius;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(LIGHT_GRAY_BG);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));

            super.paintComponent(g);
            g2.dispose();
        }

        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(borderColor);
            g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));

            g2.dispose();
        }
    }

    private Image loadScaledImage(String imagePath, int width, int height) {
        try {
            File localFile = new File(imagePath);
            if (localFile.isFile()) {
                BufferedImage originalImage = ImageIO.read(localFile);
                if (originalImage != null) {
                    return originalImage.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                }
            }
            try (InputStream is = getClass().getClassLoader().getResourceAsStream(imagePath)) {
                if (is != null) {
                    BufferedImage originalImage = ImageIO.read(is);
                    if (originalImage != null) {
                        return originalImage.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                    }
                }
            }
        } catch (IOException e) {
            util.Logger.error("Failed to load login image: " + imagePath, e);
        }
        return null;
    }

    public LoginDialog(RecipeApp app) {
        super(app, "Advanced Login Interface", true);
        this.app = app;
        setUndecorated(true);

        JPanel mainContent = new JPanel(new BorderLayout(5, 5));
        mainContent.setBackground(LIGHT_GRAY_BG);
        mainContent.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        RoundedPanel leftPanel = new RoundedPanel(50);
        leftPanel.setBackground(DARK_GRAY_BG);
        leftPanel.setLayout(new BorderLayout());
        leftPanel.setPreferredSize(new Dimension(450, 600));

        JLabel imageContainer = new JLabel();
        imageContainer.setHorizontalAlignment(SwingConstants.CENTER);
        imageContainer.setVerticalAlignment(SwingConstants.CENTER);

        leftPanel.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent evt) {
                if (imageContainer.getIcon() == null && leftPanel.getWidth() > 0 && leftPanel.getHeight() > 0) {
                    Image welcomeImage = loadScaledImage(WELCOME_IMAGE_PATH, leftPanel.getWidth(),
                            leftPanel.getHeight());

                    if (welcomeImage != null) {
                        imageContainer.setIcon(new ImageIcon(welcomeImage));
                        imageContainer.setText(null);
                    } else {
                        imageContainer.setText("Welcome Image not found. Check path: " + WELCOME_IMAGE_PATH);
                        imageContainer.setForeground(Color.WHITE);
                        imageContainer.setFont(new Font("Arial", Font.BOLD, 20));
                    }
                    leftPanel.revalidate();
                    leftPanel.repaint();
                }
            }
        });

        leftPanel.add(imageContainer, BorderLayout.CENTER);

        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(LIGHT_GRAY_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.NONE;

        JLabel welcomeLabel = new JLabel("Welcome");
        welcomeLabel.setFont(new Font("Arial", Font.PLAIN, 32));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(30, 0, 60, 0);
        gbc.anchor = GridBagConstraints.CENTER;
        rightPanel.add(welcomeLabel, gbc);

        String[] roles = { "Select your role", "ADMIN", "HEALTH_ADVISOR", "NORMAL_USER", "GUEST" };
        roleComboBox = new JComboBox<>(roles);
        roleComboBox.setPreferredSize(new Dimension(350, 50));
        roleComboBox.setBackground(COMBO_BOX_BG);
        roleComboBox.setForeground(Color.BLACK);
        roleComboBox.setFont(new Font("Arial", Font.PLAIN, 18));

        roleComboBox.addActionListener(e -> {
            String selectedRole = (String) roleComboBox.getSelectedItem();
            boolean isGuest = "GUEST".equals(selectedRole);

            if (loginBoxPanel != null) {
                loginBoxPanel.setVisible(!isGuest);
                rightPanel.revalidate();
                rightPanel.repaint();
            }
        });

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 40, 0);
        rightPanel.add(roleComboBox, gbc);

        loginBoxPanel = new RoundedPanel(CORNER_RADIUS);
        loginBoxPanel.setBackground(DARK_GRAY_BG);
        loginBoxPanel.setLayout(new GridBagLayout());
        loginBoxPanel.setPreferredSize(new Dimension(400, 250));

        GridBagConstraints gbcInner = new GridBagConstraints();
        gbcInner.insets = new Insets(10, 20, 10, 20);
        gbcInner.fill = GridBagConstraints.HORIZONTAL;
        gbcInner.anchor = GridBagConstraints.WEST;

        userIdField = new JTextField(15);
        passwordField = new JPasswordField(15);
        mobileNoField = new JTextField(15);

        String[] labels = { "User ID:", "Password:", "Mobile No:" };
        javax.swing.text.JTextComponent[] fields = { userIdField, passwordField, mobileNoField };

        for (int i = 0; i < labels.length; i++) {
            JLabel label = createInnerLabel(labels[i]);

            fields[i].setBackground(DARK_GRAY_BG.brighter());
            fields[i].setBorder(new EmptyBorder(8, 5, 8, 5));
            fields[i].setForeground(Color.WHITE);
            fields[i].setCaretColor(Color.WHITE);
            fields[i].setFont(new Font("Arial", Font.PLAIN, 18));
            fields[i].setMaximumSize(new Dimension(200, 40));

            gbcInner.gridx = 0;
            gbcInner.gridy = i;
            gbcInner.weightx = 0.0;
            loginBoxPanel.add(label, gbcInner);

            gbcInner.gridx = 1;
            gbcInner.gridy = i;
            gbcInner.weightx = 1.0;
            loginBoxPanel.add(fields[i], gbcInner);
        }

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 40, 0);
        rightPanel.add(loginBoxPanel, gbc);

        RoundedButton loginButton = new RoundedButton("Login", CORNER_RADIUS);
        loginButton.setPreferredSize(new Dimension(150, 45));
        loginButton.setFont(new Font("Arial", Font.PLAIN, 20));
        loginButton.addActionListener(e -> attemptLogin());

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 30, 0);
        rightPanel.add(loginButton, gbc);

        mainContent.add(leftPanel, BorderLayout.WEST);
        mainContent.add(rightPanel, BorderLayout.CENTER);

        setContentPane(mainContent);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private JLabel createInnerLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.PLAIN, 18));
        return label;
    }

    private void attemptLogin() {
        String selectedRoleStr = (String) roleComboBox.getSelectedItem();
        String userId = userIdField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String mobileNo = mobileNoField.getText().trim();

        UserSession.Role requestedRole = null;
        String errorMessage = null;

        if (selectedRoleStr.equals("Select your role")) {
            errorMessage = "Please select a role.";
            JOptionPane.showMessageDialog(this, errorMessage, "Login Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            requestedRole = UserSession.Role.valueOf(selectedRoleStr);
        } catch (IllegalArgumentException e) {
            errorMessage = "Invalid role selected.";
            JOptionPane.showMessageDialog(this, errorMessage, "Login Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (requestedRole == UserSession.Role.GUEST) {
            app.getUserSession().login(requestedRole, "guest", "N/A");
            dispose();
            return;
        }

        if (userId.isEmpty()) {
            errorMessage = "User ID cannot be empty.";
            JOptionPane.showMessageDialog(this, errorMessage, "Login Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (requestedRole == UserSession.Role.ADMIN) {
            if (authService.isValidAdminCredentials(userId, password)) {
                app.getUserSession().login(requestedRole, userId, mobileNo.isEmpty() ? "111" : mobileNo);
                dispose();
                return;
            } else {
                errorMessage = "Invalid User ID or Password for Admin.";
                JOptionPane.showMessageDialog(this, errorMessage, "Login Failed", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        String authError = authService.authenticateOrRegister(userId, password, requestedRole);
        if (authError != null) {
            JOptionPane.showMessageDialog(this, authError, "Login Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        app.getUserSession().login(requestedRole, userId, mobileNo.isEmpty() ? "N/A" : mobileNo);
        dispose();
    }
}
