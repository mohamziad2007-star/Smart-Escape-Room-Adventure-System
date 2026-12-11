package gui.components;

import gui.theme.AppTheme;

import javax.swing.*;
import java.awt.*;

/**
 * Reusable KPI metric card with colored top accent, title, big value, and subtitle.
 */
public class StatCard extends RoundedPanel {
    private final JLabel titleLabel;
    private final JLabel valueLabel;
    private final JLabel subtitleLabel;
    private final JLabel iconLabel;

    public StatCard(String title, String value, String subtitle, String iconGlyph, Color accent) {
        super(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
        setTopAccentColor(accent);
        setLayout(new BorderLayout(10, 6));
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        titleLabel = AppTheme.label(title, AppTheme.FONT_SMALL_BOLD, AppTheme.TEXT_MUTED);

        iconLabel = new JLabel(iconGlyph, SwingConstants.CENTER);
        iconLabel.setFont(AppTheme.FONT_BODY_BOLD);
        iconLabel.setForeground(accent);
        iconLabel.setOpaque(true);
        iconLabel.setBackground(AppTheme.withAlpha(accent, 34));
        iconLabel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        topRow.add(titleLabel, BorderLayout.WEST);
        topRow.add(iconLabel, BorderLayout.EAST);

        valueLabel = AppTheme.label(value, AppTheme.FONT_HERO, AppTheme.TEXT_PRIMARY);
        subtitleLabel = AppTheme.label(subtitle, AppTheme.FONT_SMALL, AppTheme.TEXT_SECONDARY);

        add(topRow, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
        add(subtitleLabel, BorderLayout.SOUTH);
    }

    public void setMetric(String value, String subtitle) {
        valueLabel.setText(value);
        subtitleLabel.setText(subtitle);
    }
}
