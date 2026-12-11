package gui.components;

import enums.Role;
import gui.theme.AppTheme;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Reusable role-aware left navigation sidebar for the escape-room platform.
 */
public class SidebarNavPanel extends JPanel {
    public enum NavItem {
        DASHBOARD("Dashboard", "\u25A3", false),
        ROOMS("Escape Rooms", "\u2302", false),
        PUZZLES("Puzzle Management", "\u2726", true),
        PLAYERS("Players", "\u263A", true),
        TEAMS("Teams", "\u2694", false),
        SESSIONS("Game Sessions", "\u23F1", false),
        ACTIVE_GAME("Active Game", "\u25B6", false),
        LEADERBOARD("Leaderboard", "\u2605", false),
        REPORTS("Reports", "\u2261", true),
        PROFILE("Profile", "\u2609", false),
        SETTINGS("Settings", "\u2699", false);

        private final String label;
        private final String icon;
        private final boolean adminOrStaffOnly;

        NavItem(String label, String icon, boolean adminOrStaffOnly) {
            this.label = label;
            this.icon = icon;
            this.adminOrStaffOnly = adminOrStaffOnly;
        }

        public String getLabel() {
            return label;
        }

        public String getIcon() {
            return icon;
        }

        public boolean isVisibleFor(Role role) {
            if (!adminOrStaffOnly) {
                return true;
            }
            return role == Role.ADMIN || role == Role.STAFF;
        }
    }

    private final Map<NavItem, NavButton> buttons = new LinkedHashMap<>();
    private final JPanel navListPanel;
    private final JLabel userNameLabel;
    private final BadgeLabel userRoleBadge;
    private NavItem activeItem = NavItem.DASHBOARD;

    public SidebarNavPanel(Consumer<NavItem> onNavigate, Runnable onLogout) {
        setLayout(new BorderLayout());
        setBackground(AppTheme.BG_SECONDARY);
        setPreferredSize(new Dimension(240, 0));
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, AppTheme.BORDER_SUBTLE));

        // Brand Header
        JPanel brandPanel = new JPanel();
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));
        brandPanel.setOpaque(false);
        brandPanel.setBorder(BorderFactory.createEmptyBorder(22, 20, 18, 20));

        JLabel title = AppTheme.label("CHRONOS", AppTheme.FONT_TITLE, AppTheme.TEXT_PRIMARY);
        JLabel subtitle = AppTheme.label("ESCAPE ROOM PLATFORM", AppTheme.FONT_BADGE, AppTheme.ACCENT_CYAN);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        brandPanel.add(title);
        brandPanel.add(Box.createVerticalStrut(2));
        brandPanel.add(subtitle);
        add(brandPanel, BorderLayout.NORTH);

        // Navigation Items
        navListPanel = new JPanel();
        navListPanel.setLayout(new BoxLayout(navListPanel, BoxLayout.Y_AXIS));
        navListPanel.setOpaque(false);
        navListPanel.setBorder(BorderFactory.createEmptyBorder(4, 12, 12, 12));

        for (NavItem item : NavItem.values()) {
            NavButton btn = new NavButton(item);
            btn.addActionListener(e -> {
                setActiveItem(item);
                if (onNavigate != null) {
                    onNavigate.accept(item);
                }
            });
            buttons.put(item, btn);
            navListPanel.add(btn);
            navListPanel.add(Box.createVerticalStrut(4));
        }

        JScrollPane navScroll = AppTheme.wrapTransparentScroll(navListPanel);
        navScroll.getViewport().setBackground(AppTheme.BG_SECONDARY);
        add(navScroll, BorderLayout.CENTER);

        // Footer User Card + Logout
        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(14, 14, 16, 14)
        ));

        RoundedPanel userCard = new RoundedPanel(12, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
        userCard.setLayout(new BorderLayout(8, 6));
        userCard.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        userCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        userCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        userNameLabel = AppTheme.label("Signed Out", AppTheme.FONT_BODY_BOLD, AppTheme.TEXT_PRIMARY);
        userRoleBadge = new BadgeLabel("GUEST", AppTheme.ACCENT_PURPLE);

        userCard.add(userNameLabel, BorderLayout.NORTH);
        userCard.add(userRoleBadge, BorderLayout.WEST);

        RoundedButton logoutBtn = new RoundedButton("Log Out", RoundedButton.Style.DANGER);
        logoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        logoutBtn.addActionListener(e -> {
            if (onLogout != null) {
                onLogout.run();
            }
        });

        footer.add(userCard);
        footer.add(Box.createVerticalStrut(10));
        footer.add(logoutBtn);
        add(footer, BorderLayout.SOUTH);
    }

    public void configureForUser(User user) {
        if (user == null) {
            return;
        }
        Role role = user.getRole();
        userNameLabel.setText(user.getFullName());
        userRoleBadge.setBadge(role.name(), AppTheme.roleColor(role));

        for (Map.Entry<NavItem, NavButton> entry : buttons.entrySet()) {
            entry.getValue().setVisible(entry.getKey().isVisibleFor(role));
        }
        navListPanel.revalidate();
        navListPanel.repaint();
    }

    public void setActiveItem(NavItem item) {
        this.activeItem = item;
        for (Map.Entry<NavItem, NavButton> entry : buttons.entrySet()) {
            entry.getValue().setActive(entry.getKey() == item);
        }
        repaint();
    }

    public NavItem getActiveItem() {
        return activeItem;
    }

    private static final class NavButton extends JButton {
        private boolean active;
        private boolean hovered;

        private NavButton(NavItem item) {
            super("  " + item.getIcon() + "   " + item.getLabel());
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(AppTheme.FONT_BODY_BOLD);
            setForeground(AppTheme.TEXT_SECONDARY);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setPreferredSize(new Dimension(212, 40));
            setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        private void setActive(boolean active) {
            this.active = active;
            setForeground(active ? AppTheme.TEXT_PRIMARY : AppTheme.TEXT_SECONDARY);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (active) {
                g2.setColor(AppTheme.withAlpha(AppTheme.ACCENT_PURPLE, 48));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1f, getHeight() - 1f, 10, 10));
                g2.setColor(AppTheme.ACCENT_PURPLE);
                g2.fill(new RoundRectangle2D.Float(0, 6, 4, getHeight() - 12f, 4, 4));
            } else if (hovered) {
                g2.setColor(AppTheme.withAlpha(AppTheme.TEXT_PRIMARY, 16));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1f, getHeight() - 1f, 10, 10));
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }
}
