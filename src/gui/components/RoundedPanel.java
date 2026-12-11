package gui.components;

import gui.theme.AppTheme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Anti-aliased rounded container panel with subtle border and optional top accent bar.
 */
public class RoundedPanel extends JPanel {
    private int cornerRadius;
    private Color borderColor;
    private Color topAccentColor;
    private int borderThickness = 1;

    public RoundedPanel() {
        this(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
    }

    public RoundedPanel(int cornerRadius, Color background, Color borderColor) {
        this.cornerRadius = cornerRadius;
        this.borderColor = borderColor;
        setOpaque(false);
        setBackground(background);
    }

    public void setCornerRadius(int cornerRadius) {
        this.cornerRadius = cornerRadius;
        repaint();
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    public void setBorderThickness(int borderThickness) {
        this.borderThickness = borderThickness;
        repaint();
    }

    public void setTopAccentColor(Color topAccentColor) {
        this.topAccentColor = topAccentColor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        RoundRectangle2D shape = new RoundRectangle2D.Float(0, 0, w - 1f, h - 1f, cornerRadius, cornerRadius);

        // Soft subtle shadow layer
        g2.setColor(new Color(0, 0, 0, 45));
        g2.fillRoundRect(1, 2, w - 2, h - 2, cornerRadius, cornerRadius);

        g2.setColor(getBackground());
        g2.fill(shape);

        if (topAccentColor != null) {
            Shape prevClip = g2.getClip();
            g2.setClip(shape);
            g2.setColor(topAccentColor);
            g2.fillRect(0, 0, w, 3);
            g2.setClip(prevClip);
        }

        if (borderColor != null && borderThickness > 0) {
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(borderThickness));
            g2.draw(shape);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
