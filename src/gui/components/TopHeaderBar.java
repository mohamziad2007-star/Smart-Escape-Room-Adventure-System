package gui.components;

import gui.theme.AppTheme;
import model.User;

import javax.swing.*;
import java.awt.*;

/**
 * Top application header bar showing current screen title, active-game quick jump, and profile badge.
 */
public class TopHeaderBar extends JPanel {
    private final JLabel pageTitleLabel;
    private final JLabel pageSubtitleLabel;
    private final RoundedButton activeGamePillButton;
    private final BadgeLabel userBadge;

    public TopHeaderBar(Runnable onOpenActiveGame, Runnable onOpenProfile) {
        setLayout(new BorderLayout(16, 0));
        setBackground(AppTheme.BG_SECONDARY);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, AppTheme.BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(14, 24, 14, 24)
        ));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);

        pageTitleLabel = AppTheme.label("Dashboard", AppTheme.FONT_TITLE, AppTheme.TEXT_PRIMARY);
        pageSubtitleLabel = AppTheme.label("Welcome back to Chronos Escape", AppTheme.FONT_SMALL, AppTheme.TEXT_MUTED);
        pageTitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        pageSubtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        left.add(pageTitleLabel);
        left.add(Box.createVerticalStrut(2));
        left.add(pageSubtitleLabel);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        right.setOpaque(false);

        activeGamePillButton = new RoundedButton("Active Game Live", RoundedButton.Style.CYAN);
        activeGamePillButton.setVisible(false);
        activeGamePillButton.addActionListener(e -> {
            if (onOpenActiveGame != null) {
                onOpenActiveGame.run();
            }
        });

        userBadge = new BadgeLabel("USER", AppTheme.ACCENT_PURPLE);
        userBadge.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        userBadge.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (onOpenProfile != null) {
                    onOpenProfile.run();
                }
            }
        });

        right.add(activeGamePillButton);
        right.add(userBadge);

        add(left, BorderLayout.CENTER);
        add(right, BorderLayout.EAST);
    }

    public void setHeader(String title, String subtitle) {
        pageTitleLabel.setText(title);
        pageSubtitleLabel.setText(subtitle);
    }

    public void setUser(User user) {
        if (user == null) {
            return;
        }
        userBadge.setBadge(user.getUsername() + "  |  " + user.getRole().name(), AppTheme.roleColor(user.getRole()));
    }

    public void setActiveSessionNotice(String text) {
        if (text == null || text.isBlank()) {
            activeGamePillButton.setVisible(false);
        } else {
            activeGamePillButton.setText(text);
            activeGamePillButton.setVisible(true);
        }
    }
}
