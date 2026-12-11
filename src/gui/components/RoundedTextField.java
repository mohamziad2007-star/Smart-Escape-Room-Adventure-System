package gui.components;

import gui.theme.AppTheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Custom-painted dark rounded text field with subtle focus glow.
 */
public class RoundedTextField extends JTextField {
    private boolean focused;
    private String placeholder;

    public RoundedTextField() {
        this("");
    }

    public RoundedTextField(String placeholder) {
        this.placeholder = placeholder;
        setOpaque(false);
        setBackground(AppTheme.BG_INPUT);
        setForeground(AppTheme.TEXT_PRIMARY);
        setCaretColor(AppTheme.ACCENT_CYAN);
        setFont(AppTheme.FONT_BODY);
        setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        setPreferredSize(new Dimension(220, 38));

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                focused = true;
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                focused = false;
                repaint();
            }
        });
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        RoundRectangle2D shape = new RoundRectangle2D.Float(0, 0, getWidth() - 1f, getHeight() - 1f, 10, 10);
        g2.setColor(isEnabled() ? AppTheme.BG_INPUT : AppTheme.BG_SECONDARY);
        g2.fill(shape);
        g2.dispose();

        super.paintComponent(g);

        if (placeholder != null && !placeholder.isEmpty() && getText().isEmpty() && !focused) {
            Graphics2D gp = (Graphics2D) g.create();
            gp.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            gp.setColor(AppTheme.TEXT_MUTED);
            gp.setFont(getFont());
            FontMetrics fm = gp.getFontMetrics();
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            gp.drawString(placeholder, 12, y);
            gp.dispose();
        }
    }

    @Override
    protected void paintBorder(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(focused ? AppTheme.ACCENT_PURPLE : AppTheme.BORDER_SUBTLE);
        g2.setStroke(new BasicStroke(focused ? 1.5f : 1f));
        g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2f, getHeight() - 2f, 10, 10));
        g2.dispose();
    }
}
