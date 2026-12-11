package gui.components;

import gui.theme.AppTheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Custom-painted rounded Swing button with hover/press states and style variants.
 */
public class RoundedButton extends JButton {
    public enum Style {
        PRIMARY,
        SECONDARY,
        CYAN,
        SUCCESS,
        DANGER,
        GHOST
    }

    private Color normalBg;
    private Color hoverBg;
    private Color pressedBg;
    private Color outlineColor;
    private int cornerRadius = 10;
    private boolean hovered;
    private boolean pressed;

    public RoundedButton(String text) {
        this(text, Style.PRIMARY);
    }

    public RoundedButton(String text, Style style) {
        super(text);
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(AppTheme.FONT_BODY_BOLD);
        setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        applyStyle(style);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                pressed = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    pressed = true;
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressed = false;
                repaint();
            }
        });
    }

    public final void applyStyle(Style style) {
        switch (style) {
            case PRIMARY:
                normalBg = AppTheme.ACCENT_PURPLE;
                hoverBg = AppTheme.ACCENT_PURPLE_HOVER;
                pressedBg = AppTheme.ACCENT_PURPLE.darker();
                outlineColor = null;
                setForeground(AppTheme.TEXT_PRIMARY);
                break;
            case CYAN:
                normalBg = AppTheme.ACCENT_CYAN;
                hoverBg = new Color(0x4E, 0xDF, 0xF5);
                pressedBg = AppTheme.ACCENT_CYAN.darker();
                outlineColor = null;
                setForeground(AppTheme.BG_PRIMARY);
                break;
            case SUCCESS:
                normalBg = AppTheme.COLOR_SUCCESS;
                hoverBg = new Color(0x3B, 0xD6, 0x73);
                pressedBg = AppTheme.COLOR_SUCCESS.darker();
                outlineColor = null;
                setForeground(AppTheme.BG_PRIMARY);
                break;
            case DANGER:
                normalBg = AppTheme.withAlpha(AppTheme.COLOR_ERROR, 38);
                hoverBg = AppTheme.COLOR_ERROR;
                pressedBg = AppTheme.COLOR_ERROR.darker();
                outlineColor = AppTheme.COLOR_ERROR;
                setForeground(AppTheme.TEXT_PRIMARY);
                break;
            case GHOST:
                normalBg = new Color(0, 0, 0, 0);
                hoverBg = AppTheme.withAlpha(AppTheme.TEXT_PRIMARY, 20);
                pressedBg = AppTheme.withAlpha(AppTheme.TEXT_PRIMARY, 35);
                outlineColor = AppTheme.BORDER_SUBTLE;
                setForeground(AppTheme.TEXT_SECONDARY);
                break;
            case SECONDARY:
            default:
                normalBg = AppTheme.BG_CARD_ALT;
                hoverBg = new Color(0x33, 0x38, 0x4B);
                pressedBg = AppTheme.BG_SECONDARY;
                outlineColor = AppTheme.BORDER_SUBTLE;
                setForeground(AppTheme.TEXT_PRIMARY);
                break;
        }
        repaint();
    }

    public void setCornerRadius(int cornerRadius) {
        this.cornerRadius = cornerRadius;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        RoundRectangle2D shape = new RoundRectangle2D.Float(0, 0, w - 1f, h - 1f, cornerRadius, cornerRadius);

        Color fill = normalBg;
        if (!isEnabled()) {
            fill = AppTheme.withAlpha(AppTheme.BORDER_SUBTLE, 90);
        } else if (pressed) {
            fill = pressedBg;
        } else if (hovered) {
            fill = hoverBg;
        }

        if (fill.getAlpha() > 0) {
            g2.setColor(fill);
            g2.fill(shape);
        }

        if (outlineColor != null) {
            g2.setColor(isEnabled() ? outlineColor : AppTheme.BORDER_SUBTLE);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(shape);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
