package gui.components;

import gui.theme.AppTheme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Custom Java2D horizontal bar chart panel for Dashboard and Reports screens.
 */
public class SimpleBarChartPanel extends RoundedPanel {
    public static final class BarItem {
        private final String label;
        private final double value;
        private final String valueText;
        private final Color color;

        public BarItem(String label, double value, String valueText, Color color) {
            this.label = label;
            this.value = value;
            this.valueText = valueText;
            this.color = color;
        }
    }

    private final String title;
    private final List<BarItem> items = new ArrayList<>();

    public SimpleBarChartPanel(String title) {
        super(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
        this.title = title;
        setPreferredSize(new Dimension(360, 230));
        setMinimumSize(new Dimension(260, 190));
    }

    public void setItems(List<BarItem> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int padX = 18;
        int padY = 16;
        g2.setFont(AppTheme.FONT_SECTION);
        g2.setColor(AppTheme.TEXT_PRIMARY);
        g2.drawString(title, padX, padY + 14);

        if (items.isEmpty()) {
            g2.setFont(AppTheme.FONT_BODY);
            g2.setColor(AppTheme.TEXT_MUTED);
            g2.drawString("No data available yet.", padX, padY + 52);
            g2.dispose();
            return;
        }

        double max = 1.0;
        for (BarItem item : items) {
            if (item.value > max) {
                max = item.value;
            }
        }

        int startY = padY + 34;
        int availH = getHeight() - startY - 14;
        int count = items.size();
        int rowHeight = Math.max(26, Math.min(38, availH / Math.max(1, count)));

        int labelColWidth = 140;
        int valueColWidth = 72;
        int barAreaWidth = Math.max(60, getWidth() - padX * 2 - labelColWidth - valueColWidth - 16);

        for (int i = 0; i < count; i++) {
            BarItem item = items.get(i);
            int y = startY + i * rowHeight;
            if (y + rowHeight > getHeight() - 6) {
                break;
            }

            g2.setFont(AppTheme.FONT_SMALL);
            g2.setColor(AppTheme.TEXT_SECONDARY);
            String label = ellipsize(item.label, g2.getFontMetrics(), labelColWidth - 8);
            g2.drawString(label, padX, y + 16);

            int barX = padX + labelColWidth;
            int barY = y + 6;
            int barH = 12;

            g2.setColor(AppTheme.BG_INPUT);
            g2.fill(new RoundRectangle2D.Float(barX, barY, barAreaWidth, barH, 8, 8));

            int filledW = (int) Math.round((item.value / max) * barAreaWidth);
            if (item.value > 0 && filledW < 8) {
                filledW = 8;
            }
            if (filledW > 0) {
                Color barColor = item.color != null ? item.color : AppTheme.ACCENT_PURPLE;
                GradientPaint paint = new GradientPaint(
                        barX, barY, barColor,
                        barX + filledW, barY, AppTheme.ACCENT_CYAN
                );
                g2.setPaint(paint);
                g2.fill(new RoundRectangle2D.Float(barX, barY, filledW, barH, 8, 8));
            }

            g2.setFont(AppTheme.FONT_SMALL_BOLD);
            g2.setColor(AppTheme.TEXT_PRIMARY);
            g2.drawString(item.valueText, barX + barAreaWidth + 10, y + 16);
        }

        g2.dispose();
    }

    private static String ellipsize(String text, FontMetrics fm, int maxWidth) {
        if (text == null) {
            return "";
        }
        if (fm.stringWidth(text) <= maxWidth) {
            return text;
        }
        String suffix = "...";
        int len = text.length();
        while (len > 0 && fm.stringWidth(text.substring(0, len) + suffix) > maxWidth) {
            len--;
        }
        return text.substring(0, len) + suffix;
    }
}
