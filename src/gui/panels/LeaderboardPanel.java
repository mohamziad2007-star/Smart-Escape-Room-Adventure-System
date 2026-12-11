package gui.panels;

import gui.components.BadgeLabel;
import gui.components.RoundedPanel;
import gui.state.EscapeRoomContext;
import gui.state.EscapeRoomContext.SessionRecord;
import gui.theme.AppTheme;
import model.Room;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Leaderboard screen highlighting top-3 escaped teams and full ranked results.
 */
public class LeaderboardPanel extends JPanel {
    private final EscapeRoomContext context;
    private final JComboBox<String> roomFilter = new JComboBox<>();
    private final JPanel podiumRow = new JPanel(new GridLayout(1, 3, 14, 0));
    private final DefaultTableModel tableModel;
    private boolean suppressingFilter;

    public LeaderboardPanel(EscapeRoomContext context) {
        this.context = context;

        setLayout(new BorderLayout(0, 16));
        setBackground(AppTheme.BG_PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        tableModel = new DefaultTableModel(
                new Object[]{"Rank", "Team Name", "Room", "Difficulty", "Score", "Completion Time", "Hints Used"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        AppTheme.styleTable(table);

        add(buildToolbar(), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);

        podiumRow.setOpaque(false);
        podiumRow.setPreferredSize(new Dimension(0, 165));

        RoundedPanel tableCard = new RoundedPanel(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        tableCard.add(AppTheme.label("Full Escape Rankings", AppTheme.FONT_SECTION, AppTheme.TEXT_PRIMARY), BorderLayout.NORTH);
        tableCard.add(AppTheme.wrapScroll(table), BorderLayout.CENTER);

        center.add(podiumRow, BorderLayout.NORTH);
        center.add(tableCard, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        context.addChangeListener(this::refreshAll);
        refreshAll();
    }

    private JPanel buildToolbar() {
        RoundedPanel bar = new RoundedPanel(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
        bar.setLayout(new BorderLayout(12, 0));
        bar.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        bar.add(AppTheme.label("Hall of Fame — Fastest & Highest Scoring Escapes",
                AppTheme.FONT_SECTION, AppTheme.TEXT_PRIMARY), BorderLayout.WEST);

        AppTheme.styleComboBox(roomFilter);
        roomFilter.setPreferredSize(new Dimension(230, 36));
        roomFilter.addActionListener(e -> {
            if (!suppressingFilter) {
                refreshRankings();
            }
        });
        bar.add(roomFilter, BorderLayout.EAST);
        return bar;
    }

    public void refreshAll() {
        suppressingFilter = true;
        String current = (String) roomFilter.getSelectedItem();
        roomFilter.removeAllItems();
        roomFilter.addItem("All Rooms");
        for (Room r : context.getRooms()) {
            roomFilter.addItem(r.getRoomId() + " - " + r.getName());
        }
        if (current != null) {
            roomFilter.setSelectedItem(current);
        }
        suppressingFilter = false;
        refreshRankings();
    }

    private void refreshRankings() {
        String filter = (String) roomFilter.getSelectedItem();
        List<SessionRecord> ranked = new ArrayList<>();
        for (SessionRecord sr : context.getLeaderboardEntries()) {
            if (filter != null && !"All Rooms".equals(filter)
                    && !filter.startsWith(sr.getRoom().getRoomId() + " ")) {
                continue;
            }
            ranked.add(sr);
        }

        // Rebuild Top 3 Podium
        podiumRow.removeAll();
        Color[] podiumColors = {AppTheme.GOLD, AppTheme.SILVER, AppTheme.BRONZE};
        String[] titles = {"#1 CHAMPION", "#2 RUNNER-UP", "#3 THIRD PLACE"};
        for (int i = 0; i < 3; i++) {
            if (i < ranked.size()) {
                podiumRow.add(createPodiumCard(titles[i], ranked.get(i), podiumColors[i]));
            } else {
                podiumRow.add(createEmptyPodiumCard(titles[i], podiumColors[i]));
            }
        }
        podiumRow.revalidate();
        podiumRow.repaint();

        tableModel.setRowCount(0);
        for (int i = 0; i < ranked.size(); i++) {
            SessionRecord sr = ranked.get(i);
            tableModel.addRow(new Object[]{
                    "#" + (i + 1),
                    sr.getTeam().getTeamName(),
                    sr.getRoom().getName(),
                    sr.getRoom().getDifficulty().name(),
                    sr.getSession().getScore() + " pts",
                    formatSeconds(sr.getCompletionSeconds()),
                    sr.getSession().getHintsUsed()
            });
        }
    }

    private JPanel createPodiumCard(String rankTitle, SessionRecord sr, Color accent) {
        RoundedPanel card = new RoundedPanel(16, AppTheme.BG_CARD, accent);
        card.setTopAccentColor(accent);
        card.setBorderThickness(2);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        BadgeLabel badge = new BadgeLabel(rankTitle, accent);
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel teamLbl = AppTheme.label(sr.getTeam().getTeamName(), AppTheme.FONT_TITLE, AppTheme.TEXT_PRIMARY);
        teamLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel roomLbl = AppTheme.label(sr.getRoom().getName(), AppTheme.FONT_SMALL_BOLD, AppTheme.ACCENT_CYAN);
        roomLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel scoreLbl = AppTheme.label(
                sr.getSession().getScore() + " pts  |  " + formatSeconds(sr.getCompletionSeconds())
                        + "  |  " + sr.getSession().getHintsUsed() + " hints",
                AppTheme.FONT_BODY_BOLD, accent);
        scoreLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(badge);
        card.add(Box.createVerticalStrut(10));
        card.add(teamLbl);
        card.add(Box.createVerticalStrut(3));
        card.add(roomLbl);
        card.add(Box.createVerticalGlue());
        card.add(scoreLbl);
        return card;
    }

    private JPanel createEmptyPodiumCard(String rankTitle, Color accent) {
        RoundedPanel card = new RoundedPanel(16, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        BadgeLabel badge = new BadgeLabel(rankTitle, accent);
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel empty = AppTheme.label("No qualifying escape yet", AppTheme.FONT_BODY, AppTheme.TEXT_MUTED);
        empty.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(badge);
        card.add(Box.createVerticalStrut(16));
        card.add(empty);
        return card;
    }

    private static String formatSeconds(long totalSeconds) {
        long mins = totalSeconds / 60;
        long secs = totalSeconds % 60;
        return String.format("%02d:%02d", mins, secs);
    }
}
