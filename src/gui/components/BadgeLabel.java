package gui.components;

import gui.theme.AppTheme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Pill-shaped badge label for difficulty, session status, and role indicators.
 */
public class BadgeLabel extends JLabel {
    private Color accentColor;

    public BadgeLabel(String text, Color accentColor) {
        super(text, SwingConstants.CENTER);
        this.accentColor = accentColor;
        setOpaque(false);
        setFont(AppTheme.FONT_BADGE);
        setForeground(accentColor);
        setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
    }

    public void setBadge(String text, Color accentColor) {
        setText(text);
        this.accentColor = accentColor;
        setForeground(accentColor);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        RoundRectangle2D pill = new RoundRectangle2D.Float(0, 0, getWidth() - 1f, getHeight() - 1f, 14, 14);
        g2.setColor(AppTheme.withAlpha(accentColor, 34));
        g2.fill(pill);
        g2.setColor(AppTheme.withAlpha(accentColor, 140));
        g2.setStroke(new BasicStroke(1f));
        g2.draw(pill);

        g2.dispose();
        super.paintComponent(g);
    }
}
