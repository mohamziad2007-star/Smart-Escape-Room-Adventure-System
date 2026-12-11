package gui;

import enums.Difficulty;
import enums.Role;
import gui.panels.ActiveGamePanel;
import gui.panels.DashboardPanel;
import gui.panels.LeaderboardPanel;
import gui.panels.PlayersPanel;
import gui.panels.ProfilePanel;
import gui.panels.PuzzlesPanel;
import gui.panels.ReportsPanel;
import gui.panels.RoomsPanel;
import gui.panels.SessionsPanel;
import gui.panels.SettingsPanel;
import gui.panels.TeamsPanel;
import gui.state.EscapeRoomContext;
import gui.state.EscapeRoomContext.SessionRecord;
import gui.theme.AppTheme;
import model.Room;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Main application window: sidebar navigation + one card per screen.
 * Wires every panel together (booking from Rooms, launching games from Sessions/Dashboard, etc.).
 */
public class MainFrame extends JFrame {

    private enum Page {
        DASHBOARD("Dashboard", EnumSet.allOf(Role.class)),
        ROOMS("Escape Rooms", EnumSet.allOf(Role.class)),
        QUICK("Quick Play", EnumSet.allOf(Role.class)),
        STORY("Story Mode", EnumSet.allOf(Role.class)),
        PUZZLES("Puzzles", EnumSet.of(Role.ADMIN, Role.STAFF)),
        SESSIONS("Game Sessions", EnumSet.allOf(Role.class)),
        ACTIVE("Active Game", EnumSet.allOf(Role.class)),
        TEAMS("Teams", EnumSet.allOf(Role.class)),
        PLAYERS("Players", EnumSet.of(Role.ADMIN, Role.STAFF)),
        LEADERBOARD("Leaderboard", EnumSet.allOf(Role.class)),
        REPORTS("Reports", EnumSet.of(Role.ADMIN, Role.STAFF)),
        PROFILE("My Profile", EnumSet.allOf(Role.class)),
        SETTINGS("Settings", EnumSet.of(Role.ADMIN));

        final String title;
        final Set<Role> roles;

        Page(String title, Set<Role> roles) {
            this.title = title;
            this.roles = roles;
        }
    }

    private final EscapeRoomContext context;
    private final Runnable onLogout;

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<Page, JButton> navButtons = new EnumMap<>(Page.class);
    private final JLabel userLabel = AppTheme.label("-", AppTheme.FONT_BODY_BOLD, AppTheme.TEXT_PRIMARY);
    private final JLabel roleLabel = AppTheme.label("-", AppTheme.FONT_SMALL_BOLD, AppTheme.ACCENT_CYAN);
    private Page currentPage = Page.DASHBOARD;

    private final RoomsPanel roomsPanel;
    private final SessionsPanel sessionsPanel;
    private final ActiveGamePanel activeGamePanel;
    private final ProfilePanel profilePanel;

    public MainFrame(EscapeRoomContext context, Runnable onLogout) {
        super("Smart Escape Room");
        this.context = context;
        this.onLogout = onLogout;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 720));
        setSize(1320, 820);
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                activeGamePanel.stopTimer();
            }
        });

        content.setBackground(AppTheme.BG_PRIMARY);

        roomsPanel = new RoomsPanel(context, this::bookRoom);
        sessionsPanel = new SessionsPanel(context, this::startGame);
        activeGamePanel = new ActiveGamePanel(context,
                () -> showPage(Page.DASHBOARD),
                () -> showPage(Page.LEADERBOARD));
        profilePanel = new ProfilePanel(context, this::logout);

        content.add(new DashboardPanel(context, this::startGame), Page.DASHBOARD.name());
        content.add(roomsPanel, Page.ROOMS.name());
        content.add(new DifficultyPanel(context, this::quickPlay), Page.QUICK.name());
        content.add(new ScenarioPanel(() -> showPage(Page.DASHBOARD)), Page.STORY.name());
        content.add(new PuzzlesPanel(context), Page.PUZZLES.name());
        content.add(sessionsPanel, Page.SESSIONS.name());
        content.add(activeGamePanel, Page.ACTIVE.name());
        content.add(new TeamsPanel(context), Page.TEAMS.name());
        content.add(new PlayersPanel(context), Page.PLAYERS.name());
        content.add(new LeaderboardPanel(context), Page.LEADERBOARD.name());
        content.add(new ReportsPanel(context), Page.REPORTS.name());
        content.add(profilePanel, Page.PROFILE.name());
        content.add(new SettingsPanel(context), Page.SETTINGS.name());

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(AppTheme.BG_PRIMARY);
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);
    }

    // ------------------------------------------------------------------ sidebar

    private JPanel buildSidebar() {
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(AppTheme.BG_SECONDARY);
        side.setPreferredSize(new Dimension(230, 0));
        side.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, AppTheme.BORDER_SUBTLE));

        JPanel brand = new JPanel();
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setOpaque(false);
        brand.setBorder(BorderFactory.createEmptyBorder(22, 20, 16, 20));
        JLabel small = AppTheme.label("SMART", AppTheme.FONT_SMALL_BOLD, AppTheme.ACCENT_CYAN);
        JLabel big = AppTheme.label("Escape Room", AppTheme.FONT_TITLE, AppTheme.TEXT_PRIMARY);
        small.setAlignmentX(Component.LEFT_ALIGNMENT);
        big.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.add(small);
        brand.add(big);

        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setOpaque(false);
        nav.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        for (Page page : Page.values()) {
            JButton btn = createNavButton(page);
            navButtons.put(page, btn);
            nav.add(btn);
            nav.add(Box.createVerticalStrut(3));
        }
        JScrollPane navScroll = AppTheme.wrapTransparentScroll(nav);
        navScroll.getViewport().setBackground(AppTheme.BG_SECONDARY);
        navScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(12, 20, 18, 20));
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        roleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton logoutBtn = styledButton("Log Out", AppTheme.COLOR_ERROR);
        logoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        logoutBtn.addActionListener(e -> logout());
        footer.add(userLabel);
        footer.add(roleLabel);
        footer.add(Box.createVerticalStrut(10));
        footer.add(logoutBtn);

        side.add(brand, BorderLayout.NORTH);
        side.add(navScroll, BorderLayout.CENTER);
        side.add(footer, BorderLayout.SOUTH);
        return side;
    }

    private JButton createNavButton(Page page) {
        JButton btn = new JButton(page.title);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(AppTheme.FONT_BODY_BOLD);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.addActionListener(e -> showPage(page));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (page != currentPage) {
                    btn.setBackground(AppTheme.BG_CARD);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                styleNav(page);
            }
        });
        styleNav(page, btn);
        return btn;
    }

    private JButton styledButton(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(AppTheme.FONT_BODY_BOLD);
        b.setBackground(AppTheme.withAlpha(color, 255));
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void styleNav(Page page) {
        styleNav(page, navButtons.get(page));
    }

    private void styleNav(Page page, JButton btn) {
        if (btn == null) {
            return;
        }
        boolean selected = page == currentPage;
        btn.setBackground(selected ? AppTheme.BG_CARD_ALT : AppTheme.BG_SECONDARY);
        btn.setForeground(selected ? AppTheme.ACCENT_CYAN : AppTheme.TEXT_SECONDARY);
    }

    // --------------------------------------------------------------- navigation

    private void showPage(Page page) {
        currentPage = page;
        cards.show(content, page.name());
        for (Page p : Page.values()) {
            styleNav(p);
        }
        if (page == Page.ACTIVE) {
            activeGamePanel.refreshView();
        }
    }

    /** Called by the login screen every time somebody signs in. */
    public void onUserSignedIn() {
        User user = context.getAuthService().getCurrentUser();
        Role role = user != null ? user.getRole() : Role.PLAYER;

        for (Page page : Page.values()) {
            navButtons.get(page).setVisible(page.roles.contains(role));
        }
        userLabel.setText(user != null ? user.getFullName() : "-");
        roleLabel.setText(role.name());

        roomsPanel.refreshRooms();
        profilePanel.refreshProfile();
        context.notifyChanged();
        showPage(Page.DASHBOARD);
    }

    private void logout() {
        activeGamePanel.stopTimer();
        if (onLogout != null) {
            onLogout.run();
        }
    }

    // ---------------------------------------------------------- cross-panel flow

    private void bookRoom(Room room) {
        showPage(Page.SESSIONS);
        sessionsPanel.openCreateSessionForRoom(room);
    }

    private void startGame(SessionRecord record) {
        showPage(Page.ACTIVE);
        activeGamePanel.openSession(record);
    }

    private void quickPlay(Difficulty difficulty) {
        for (Room room : context.getRooms()) {
            if (room.getDifficulty() == difficulty && context.isRoomAvailable(room)) {
                bookRoom(room);
                return;
            }
        }
        AppTheme.showError(this, "No available " + difficulty.name() + " room right now.");
    }
}
