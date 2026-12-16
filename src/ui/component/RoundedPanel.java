package ui.component;

import java.awt.*;
import javax.swing.*;

public class RoundedPanel extends JPanel {
    private final int arc;
    private Color borderColor;

    public RoundedPanel(int arc) {
        this.arc = arc;
        setOpaque(false);
        setLayout(new BorderLayout());
    }

    public void setBorderColor(Color color) {
        this.borderColor = color;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);

        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
