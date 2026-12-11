package gui.panels;

import enums.SessionStatus;
import gui.components.RoundedPanel;
import gui.components.SimpleBarChartPanel;
import gui.components.StatCard;
import gui.state.EscapeRoomContext;
import gui.state.EscapeRoomContext.SessionRecord;
import gui.theme.AppTheme;
import model.Room;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reporting Dashboard displaying completed session KPIs, popular rooms chart,
 * best-performing teams chart, and filterable session history table.
 */
public class ReportsPanel extends JPanel {
    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final EscapeRoomContext context;
    private final StatCard completedCard = new StatCard("COMPLETED SESSIONS", "0", "Escaped / finished", "CP", AppTheme.COLOR_SUCCESS);
    private final StatCard avgTimeCard = new StatCard("AVG COMPLETION TIME", "00:00", "Across escaped runs", "TM", AppTheme.ACCENT_CYAN);
    private final StatCard successRateCard = new StatCard("SUCCESS RATE", "0%", "Escaped / finished", "SR", AppTheme.ACCENT_PURPLE);
    private final StatCard topRoomCard = new StatCard("MOST POPULAR ROOM", "-", "Highest session count", "PR", AppTheme.COLOR_WARNING);

    private final SimpleBarChartPanel popularRoomsChart = new SimpleBarChartPanel("Most Popular Escape Rooms");
    private final SimpleBarChartPanel bestTeamsChart = new SimpleBarChartPanel("Best-Performing Teams (Top Scores)");

    private final JComboBox<String> statusFilter = new JComboBox<>(new String[]{
            "All Statuses", "ESCAPED", "TIMED_OUT", "ABANDONED", "ACTIVE", "BOOKED"
    });
    private final DefaultTableModel historyModel;

    public ReportsPanel(EscapeRoomContext context) {
        this.context = context;

        setLayout(new BorderLayout(0, 16));
        setBackground(AppTheme.BG_PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        historyModel = new DefaultTableModel(
                new Object[]{"Session ID", "Room", "Team", "Scheduled", "Duration", "Hints", "Score", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable historyTable = new JTable(historyModel);
        AppTheme.styleTable(historyTable);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiRow.setOpaque(false);
        kpiRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 125));
        kpiRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        kpiRow.add(completedCard);
        kpiRow.add(avgTimeCard);
        kpiRow.add(successRateCard);
        kpiRow.add(topRoomCard);

        JPanel chartsRow = new JPanel(new GridLayout(1, 2, 14, 0));
        chartsRow.setOpaque(false);
        chartsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        chartsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        chartsRow.add(popularRoomsChart);
        chartsRow.add(bestTeamsChart);

        RoundedPanel tableCard = new RoundedPanel(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        tableCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        tableCard.setPreferredSize(new Dimension(900, 300));

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);
        tableHeader.add(AppTheme.label("Complete Session History", AppTheme.FONT_SECTION, AppTheme.TEXT_PRIMARY), BorderLayout.WEST);

        AppTheme.styleComboBox(statusFilter);
        statusFilter.setPreferredSize(new Dimension(160, 34));
        statusFilter.addActionListener(e -> refreshHistoryTable());
        tableHeader.add(statusFilter, BorderLayout.EAST);

        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(AppTheme.wrapScroll(historyTable), BorderLayout.CENTER);

        content.add(kpiRow);
        content.add(Box.createVerticalStrut(16));
        content.add(chartsRow);
        content.add(Box.createVerticalStrut(16));
        content.add(tableCard);

        add(AppTheme.wrapTransparentScroll(content), BorderLayout.CENTER);

        context.addChangeListener(this::refreshAll);
        refreshAll();
    }

    public void refreshAll() {
        int completed = context.countCompletedSessions();
        long avgSec = context.getAverageCompletionSeconds();
        double successRate = context.getSuccessRatePercent();

        completedCard.setMetric(String.valueOf(completed), context.countSessionsWithStatus(SessionStatus.ESCAPED) + " escaped");
        avgTimeCard.setMetric(formatSeconds(avgSec), "Average escape duration");
        successRateCard.setMetric(String.format("%.1f%%", successRate), "Escape success rate");

        Map<Room, Integer> roomCounts = context.getSessionCountsByRoom();
        Room topRoom = null;
        int maxCount = -1;
        List<SimpleBarChartPanel.BarItem> roomBars = new ArrayList<>();
        for (Map.Entry<Room, Integer> entry : roomCounts.entrySet()) {
            Room r = entry.getKey();
            int c = entry.getValue();
            if (c > maxCount) {
                maxCount = c;
                topRoom = r;
            }
            roomBars.add(new SimpleBarChartPanel.BarItem(
                    r.getName(), c, c + " sessions", AppTheme.difficultyColor(r.getDifficulty())));
        }
        topRoomCard.setMetric(topRoom != null ? topRoom.getRoomId() : "-",
                topRoom != null ? topRoom.getName() + " (" + maxCount + ")" : "No sessions");
        popularRoomsChart.setItems(roomBars);

        // Best-performing teams chart (max score per team)
        Map<String, Integer> bestByTeam = new LinkedHashMap<>();
        for (SessionRecord sr : context.getSessions()) {
            String teamName = sr.getTeam().getTeamName();
            int score = sr.getSession().getScore();
            bestByTeam.merge(teamName, score, Math::max);
        }
        List<SimpleBarChartPanel.BarItem> teamBars = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : bestByTeam.entrySet()) {
            teamBars.add(new SimpleBarChartPanel.BarItem(
                    entry.getKey(), entry.getValue(), entry.getValue() + " pts", AppTheme.ACCENT_PURPLE));
        }
        bestTeamsChart.setItems(teamBars);

        refreshHistoryTable();
    }

    private void refreshHistoryTable() {
        String filter = (String) statusFilter.getSelectedItem();
        historyModel.setRowCount(0);

        List<SessionRecord> all = context.getSessions();
        for (int i = all.size() - 1; i >= 0; i--) {
            SessionRecord sr = all.get(i);
            SessionStatus st = sr.getSession().getStatus();
            if (filter != null && !"All Statuses".equals(filter) && !st.name().equals(filter)) {
                continue;
            }
            String when = sr.getBooking() != null
                    ? sr.getBooking().getStartTime().format(DATE_TIME_FMT)
                    : "-";
            historyModel.addRow(new Object[]{
                    sr.getSession().getSession_id(),
                    sr.getRoom().getName(),
                    sr.getTeam().getTeamName(),
                    when,
                    formatSeconds(sr.getCompletionSeconds()),
                    sr.getSession().getHintsUsed(),
                    sr.getSession().getScore() + " pts",
                    st.name()
            });
        }
    }

    private static String formatSeconds(long totalSeconds) {
        long mins = totalSeconds / 60;
        long secs = totalSeconds % 60;
        return String.format("%02d:%02d", mins, secs);
    }
}
