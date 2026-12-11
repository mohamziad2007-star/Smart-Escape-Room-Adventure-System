package gui.panels;

import enums.Role;
import enums.SessionStatus;
import gui.components.RoundedButton;
import gui.components.RoundedPanel;
import gui.components.SimpleBarChartPanel;
import gui.components.StatCard;
import gui.state.EscapeRoomContext;
import gui.state.EscapeRoomContext.SessionRecord;
import gui.theme.AppTheme;
import model.Player;
import model.Room;
import model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Role-adaptive Dashboard screen showing live KPIs, charts, recent sessions, and activity.
 */
public class DashboardPanel extends JPanel {
    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("MMM dd, HH:mm");

    private final EscapeRoomContext context;
    private final Consumer<SessionRecord> onLaunchSession;

    private final StatCard roomsCard = new StatCard("ESCAPE ROOMS", "0", "Configured chambers", "RM", AppTheme.ACCENT_PURPLE);
    private final StatCard playersCard = new StatCard("REGISTERED PLAYERS", "0", "Active player accounts", "PL", AppTheme.ACCENT_CYAN);
    private final StatCard totalSessionsCard = new StatCard("TOTAL SESSIONS", "0", "All scheduled & played", "GS", AppTheme.ACCENT_PURPLE);
    private final StatCard activeSessionsCard = new StatCard("ACTIVE SESSIONS", "0", "Currently in progress", "LV", AppTheme.ACCENT_CYAN);
    private final StatCard completedSessionsCard = new StatCard("COMPLETED SESSIONS", "0", "Escaped / finished runs", "CP", AppTheme.COLOR_SUCCESS);
    private final StatCard successRateCard = new StatCard("SUCCESS RATE", "0%", "Escaped vs finished", "SR", AppTheme.COLOR_WARNING);

    private final SimpleBarChartPanel popularRoomsChart = new SimpleBarChartPanel("Popular Escape Rooms (Sessions)");
    private final SimpleBarChartPanel statusChart = new SimpleBarChartPanel("Session Outcomes Breakdown");

    private final DefaultTableModel recentSessionsModel;
    private final JTable recentSessionsTable;
    private final DefaultListModel<String> activityListModel = new DefaultListModel<>();
    private final JPanel playerQuickLaunchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
    private final RoundedPanel playerBannerCard = new RoundedPanel(14, AppTheme.BG_CARD, AppTheme.ACCENT_CYAN);

    public DashboardPanel(EscapeRoomContext context, Consumer<SessionRecord> onLaunchSession) {
        this.context = context;
        this.onLaunchSession = onLaunchSession;

        setLayout(new BorderLayout(0, 16));
        setBackground(AppTheme.BG_PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        recentSessionsModel = new DefaultTableModel(
                new Object[]{"Session ID", "Room", "Team", "Scheduled", "Status", "Score"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        recentSessionsTable = new JTable(recentSessionsModel);
        AppTheme.styleTable(recentSessionsTable);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        // Player quick-launch banner (shown when logged in as PLAYER)
        playerBannerCard.setLayout(new BorderLayout(12, 8));
        playerBannerCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        playerBannerCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        playerBannerCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel quickTitle = AppTheme.label("Ready to Play? Launch a Booked or Active Session", AppTheme.FONT_SECTION, AppTheme.ACCENT_CYAN);
        playerQuickLaunchPanel.setOpaque(false);
        playerBannerCard.add(quickTitle, BorderLayout.NORTH);
        playerBannerCard.add(playerQuickLaunchPanel, BorderLayout.CENTER);
        content.add(playerBannerCard);
        content.add(Box.createVerticalStrut(14));

        // KPI Grid (3x2)
        JPanel kpiGrid = new JPanel(new GridLayout(2, 3, 14, 14));
        kpiGrid.setOpaque(false);
        kpiGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        kpiGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        kpiGrid.add(roomsCard);
        kpiGrid.add(playersCard);
        kpiGrid.add(totalSessionsCard);
        kpiGrid.add(activeSessionsCard);
        kpiGrid.add(completedSessionsCard);
        kpiGrid.add(successRateCard);
        content.add(kpiGrid);
        content.add(Box.createVerticalStrut(16));

        // Charts Row
        JPanel chartsRow = new JPanel(new GridLayout(1, 2, 14, 0));
        chartsRow.setOpaque(false);
        chartsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        chartsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        chartsRow.add(popularRoomsChart);
        chartsRow.add(statusChart);
        content.add(chartsRow);
        content.add(Box.createVerticalStrut(16));

        // Bottom Row: Recent Sessions Table + Recent Activity Feed
        JPanel bottomRow = new JPanel(new GridLayout(1, 2, 14, 0));
        bottomRow.setOpaque(false);
        bottomRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottomRow.setPreferredSize(new Dimension(900, 250));

        RoundedPanel sessionsCard = new RoundedPanel(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
        sessionsCard.setLayout(new BorderLayout(0, 10));
        sessionsCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        sessionsCard.add(AppTheme.label("Recent Game Sessions", AppTheme.FONT_SECTION, AppTheme.TEXT_PRIMARY), BorderLayout.NORTH);
        sessionsCard.add(AppTheme.wrapScroll(recentSessionsTable), BorderLayout.CENTER);

        RoundedPanel activityCard = new RoundedPanel(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
        activityCard.setLayout(new BorderLayout(0, 10));
        activityCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        activityCard.add(AppTheme.label("Recent Player & System Activity", AppTheme.FONT_SECTION, AppTheme.TEXT_PRIMARY), BorderLayout.NORTH);

        JList<String> activityList = new JList<>(activityListModel);
        activityList.setBackground(AppTheme.BG_INPUT);
        activityList.setForeground(AppTheme.TEXT_SECONDARY);
        activityList.setFont(AppTheme.FONT_BODY);
        activityList.setFixedCellHeight(30);
        activityList.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        activityCard.add(AppTheme.wrapScroll(activityList), BorderLayout.CENTER);

        bottomRow.add(sessionsCard);
        bottomRow.add(activityCard);
        content.add(bottomRow);

        add(AppTheme.wrapTransparentScroll(content), BorderLayout.CENTER);

        context.addChangeListener(this::refreshData);
        refreshData();
    }

    public void refreshData() {
        User user = context.getAuthService().getCurrentUser();
        boolean isPlayer = user != null && user.getRole() == Role.PLAYER;
        playerBannerCard.setVisible(isPlayer);

        int roomCount = context.getRooms().size();
        int playerCount = context.getAuthService().getAllPlayers().size();
        int totalSessions = context.getSessions().size();
        int activeSessions = context.countSessionsWithStatus(SessionStatus.ACTIVE);
        int completedSessions = context.countCompletedSessions();
        double successRate = context.getSuccessRatePercent();

        if (isPlayer && user instanceof Player) {
            Player player = (Player) user;
            roomsCard.setMetric(String.valueOf(roomCount), "Escape rooms open");
            playersCard.setMetric(String.valueOf(player.getSessionHistory().size()), "Your recorded sessions");
            totalSessionsCard.setMetric(String.valueOf(totalSessions), "Total platform runs");
            activeSessionsCard.setMetric(String.valueOf(activeSessions), "Live rooms running");
            completedSessionsCard.setMetric(String.valueOf(context.countSessionsWithStatus(SessionStatus.ESCAPED)), "Escapes achieved");
            successRateCard.setMetric(String.format("%.0f%%", successRate), "Platform escape rate");
            rebuildPlayerQuickLaunch();
        } else {
            roomsCard.setMetric(String.valueOf(roomCount), "Configured chambers");
            playersCard.setMetric(String.valueOf(playerCount), "Registered players");
            totalSessionsCard.setMetric(String.valueOf(totalSessions), "Total game sessions");
            activeSessionsCard.setMetric(String.valueOf(activeSessions), "Active right now");
            completedSessionsCard.setMetric(String.valueOf(completedSessions), "Finished sessions");
            successRateCard.setMetric(String.format("%.1f%%", successRate), "Overall escape rate");
        }

        // Popular rooms chart
        List<SimpleBarChartPanel.BarItem> roomBars = new ArrayList<>();
        for (Map.Entry<Room, Integer> entry : context.getSessionCountsByRoom().entrySet()) {
            Room r = entry.getKey();
            int count = entry.getValue();
            roomBars.add(new SimpleBarChartPanel.BarItem(
                    r.getName(), count, count + " runs", AppTheme.difficultyColor(r.getDifficulty())));
        }
        popularRoomsChart.setItems(roomBars);

        // Session outcomes chart
        List<SimpleBarChartPanel.BarItem> statusBars = new ArrayList<>();
        for (SessionStatus status : SessionStatus.values()) {
            int count = context.countSessionsWithStatus(status);
            statusBars.add(new SimpleBarChartPanel.BarItem(
                    status.name(), count, String.valueOf(count), AppTheme.sessionStatusColor(status)));
        }
        statusChart.setItems(statusBars);

        // Recent sessions table (newest first)
        recentSessionsModel.setRowCount(0);
        List<SessionRecord> all = context.getSessions();
        for (int i = all.size() - 1; i >= 0; i--) {
            SessionRecord sr = all.get(i);
            String when = sr.getBooking() != null
                    ? sr.getBooking().getStartTime().format(DATE_TIME_FMT)
                    : "-";
            recentSessionsModel.addRow(new Object[]{
                    sr.getSession().getSession_id(),
                    sr.getRoom().getName(),
                    sr.getTeam().getTeamName(),
                    when,
                    sr.getSession().getStatus().name(),
                    sr.getSession().getScore() + " pts"
            });
        }

        // Activity log
        activityListModel.clear();
        for (String entry : context.getActivityLog()) {
            activityListModel.addElement("  \u2022  " + entry);
        }
    }

    private void rebuildPlayerQuickLaunch() {
        playerQuickLaunchPanel.removeAll();
        int added = 0;
        for (SessionRecord sr : context.getSessions()) {
            SessionStatus st = sr.getSession().getStatus();
            if (st == SessionStatus.BOOKED || st == SessionStatus.ACTIVE) {
                String label = (st == SessionStatus.ACTIVE ? "Resume " : "Play ")
                        + sr.getRoom().getName() + " (" + sr.getSession().getSession_id() + ")";
                RoundedButton btn = new RoundedButton(label,
                        st == SessionStatus.ACTIVE ? RoundedButton.Style.CYAN : RoundedButton.Style.PRIMARY);
                btn.addActionListener(e -> {
                    if (onLaunchSession != null) {
                        onLaunchSession.accept(sr);
                    }
                });
                playerQuickLaunchPanel.add(btn);
                added++;
            }
        }
        if (added == 0) {
            playerQuickLaunchPanel.add(AppTheme.label(
                    "No booked or active sessions found. Visit Escape Rooms or Game Sessions to book one!",
                    AppTheme.FONT_BODY, AppTheme.TEXT_MUTED));
        }
        playerQuickLaunchPanel.revalidate();
        playerQuickLaunchPanel.repaint();
    }
}
