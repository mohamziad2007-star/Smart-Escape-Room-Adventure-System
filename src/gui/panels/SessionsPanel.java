package gui.panels;

import enums.SessionStatus;
import exceptions.InvalidUserDataException;
import gui.components.RoundedButton;
import gui.components.RoundedPanel;
import gui.components.RoundedTextField;
import gui.state.EscapeRoomContext;
import gui.state.EscapeRoomContext.SessionRecord;
import gui.theme.AppTheme;
import model.Booking;
import model.GameSession;
import model.PuzzleProgress;
import model.Room;
import model.Team;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Game Session Management screen: create/edit/cancel sessions, inspect booking
 * schedules &amp; overlap conflicts, search/filter sessions, and launch Active Game.
 */
public class SessionsPanel extends JPanel {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter INPUT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final EscapeRoomContext context;
    private final Consumer<SessionRecord> onStartGame;

    private final RoundedTextField searchField = new RoundedTextField("Search sessions by ID, room, or team...");
    private final JComboBox<String> statusFilter = new JComboBox<>(new String[]{
            "All Statuses", "BOOKED", "ACTIVE", "ESCAPED", "TIMED_OUT", "ABANDONED"
    });
    private final DefaultTableModel tableModel;
    private final JTable sessionTable;
    private final List<SessionRecord> visibleRecords = new ArrayList<>();

    public SessionsPanel(EscapeRoomContext context, Consumer<SessionRecord> onStartGame) {
        this.context = context;
        this.onStartGame = onStartGame;

        setLayout(new BorderLayout(0, 16));
        setBackground(AppTheme.BG_PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        tableModel = new DefaultTableModel(
                new Object[]{"Session ID", "Room", "Team", "Scheduled Date", "Start Time", "End Time", "Status", "Score"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        sessionTable = new JTable(tableModel);
        AppTheme.styleTable(sessionTable);
        sessionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(buildToolbar(), BorderLayout.NORTH);

        RoundedPanel tableCard = new RoundedPanel(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
        tableCard.setLayout(new BorderLayout(0, 12));
        tableCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        tableCard.add(AppTheme.label("Scheduled & Historical Game Sessions", AppTheme.FONT_SECTION, AppTheme.TEXT_PRIMARY), BorderLayout.NORTH);
        tableCard.add(AppTheme.wrapScroll(sessionTable), BorderLayout.CENTER);
        tableCard.add(buildActionRow(), BorderLayout.SOUTH);

        add(tableCard, BorderLayout.CENTER);

        context.addChangeListener(this::refreshTable);
        refreshTable();
    }

    private JPanel buildToolbar() {
        RoundedPanel bar = new RoundedPanel(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
        bar.setLayout(new BorderLayout(12, 0));
        bar.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);

        searchField.setPreferredSize(new Dimension(280, 38));
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { refreshTable(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { refreshTable(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refreshTable(); }
        });

        AppTheme.styleComboBox(statusFilter);
        statusFilter.setPreferredSize(new Dimension(160, 38));
        statusFilter.addActionListener(e -> refreshTable());

        left.add(searchField);
        left.add(statusFilter);

        RoundedButton createBtn = new RoundedButton("+ Create Session", RoundedButton.Style.PRIMARY);
        createBtn.addActionListener(e -> openSessionDialog(null, null));

        bar.add(left, BorderLayout.CENTER);
        bar.add(createBtn, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildActionRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        row.setOpaque(false);

        RoundedButton detailsBtn = new RoundedButton("View Details", RoundedButton.Style.SECONDARY);
        detailsBtn.addActionListener(e -> openDetailsDialog());

        RoundedButton editBtn = new RoundedButton("Edit Session", RoundedButton.Style.PRIMARY);
        editBtn.addActionListener(e -> {
            SessionRecord selected = getSelectedRecord();
            if (selected == null) {
                AppTheme.showError(this, "Please select a session from the table.");
                return;
            }
            if (selected.getSession().getStatus() != SessionStatus.BOOKED) {
                AppTheme.showError(this, "Only BOOKED sessions can be edited or rescheduled.");
                return;
            }
            openSessionDialog(selected, null);
        });

        RoundedButton cancelBtn = new RoundedButton("Cancel Session", RoundedButton.Style.DANGER);
        cancelBtn.addActionListener(e -> {
            SessionRecord selected = getSelectedRecord();
            if (selected == null) {
                AppTheme.showError(this, "Please select a session to cancel.");
                return;
            }
            if (AppTheme.confirm(this, "Cancel Session",
                    "Cancel session " + selected.getSession().getSession_id() + " for " + selected.getTeam().getTeamName() + "?")) {
                try {
                    context.cancelSession(selected);
                } catch (InvalidUserDataException ex) {
                    AppTheme.showError(this, ex.getMessage());
                }
            }
        });

        RoundedButton playBtn = new RoundedButton("Enter Active Game", RoundedButton.Style.CYAN);
        playBtn.addActionListener(e -> {
            SessionRecord selected = getSelectedRecord();
            if (selected == null) {
                AppTheme.showError(this, "Select a BOOKED or ACTIVE session to play.");
                return;
            }
            try {
                context.startSession(selected);
                if (onStartGame != null) {
                    onStartGame.accept(selected);
                }
            } catch (InvalidUserDataException ex) {
                AppTheme.showError(this, ex.getMessage());
            }
        });

        row.add(detailsBtn);
        row.add(editBtn);
        row.add(cancelBtn);
        row.add(playBtn);
        return row;
    }

    public void refreshTable() {
        String q = searchField.getText().trim().toLowerCase();
        String stFilter = (String) statusFilter.getSelectedItem();

        visibleRecords.clear();
        tableModel.setRowCount(0);

        for (SessionRecord sr : context.getSessions()) {
            GameSession gs = sr.getSession();
            if (stFilter != null && !"All Statuses".equals(stFilter) && !gs.getStatus().name().equals(stFilter)) {
                continue;
            }
            if (!q.isEmpty()) {
                boolean matches = gs.getSession_id().toLowerCase().contains(q)
                        || sr.getRoom().getName().toLowerCase().contains(q)
                        || sr.getTeam().getTeamName().toLowerCase().contains(q);
                if (!matches) {
                    continue;
                }
            }

            visibleRecords.add(sr);
            Booking bk = sr.getBooking();
            LocalDateTime start = gs.getStartTime() != null ? gs.getStartTime() : (bk != null ? bk.getStartTime() : null);
            LocalDateTime end = gs.getEndTime() != null ? gs.getEndTime() : (bk != null ? bk.getEndTime() : null);

            tableModel.addRow(new Object[]{
                    gs.getSession_id(),
                    sr.getRoom().getName(),
                    sr.getTeam().getTeamName(),
                    start != null ? start.format(DATE_FMT) : "-",
                    start != null ? start.format(TIME_FMT) : "-",
                    end != null ? end.format(TIME_FMT) : "-",
                    gs.getStatus().name(),
                    gs.getScore() + " pts"
            });
        }
    }

    public void openCreateSessionForRoom(Room room) {
        openSessionDialog(null, room);
    }

    private SessionRecord getSelectedRecord() {
        int idx = sessionTable.getSelectedRow();
        if (idx < 0 || idx >= visibleRecords.size()) {
            return null;
        }
        return visibleRecords.get(idx);
    }

    private void openSessionDialog(SessionRecord existing, Room preselectedRoom) {
        if (context.getRooms().isEmpty() || context.getTeams().isEmpty()) {
            AppTheme.showError(this, "At least one room and one team are required to create a session.");
            return;
        }

        boolean isEdit = existing != null;
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                isEdit ? "Edit Session " + existing.getSession().getSession_id() : "Book New Game Session",
                Dialog.ModalityType.APPLICATION_MODAL);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(AppTheme.BG_SECONDARY);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JComboBox<RoomChoice> roomCombo = new JComboBox<>();
        for (Room r : context.getRooms()) {
            roomCombo.addItem(new RoomChoice(r));
        }
        AppTheme.styleComboBox(roomCombo);

        JComboBox<TeamChoice> teamCombo = new JComboBox<>();
        for (Team t : context.getTeams()) {
            teamCombo.addItem(new TeamChoice(t));
        }
        AppTheme.styleComboBox(teamCombo);

        RoundedTextField startField = new RoundedTextField("yyyy-MM-dd HH:mm");
        LocalDateTime defaultTime = LocalDateTime.now().plusHours(1).withMinute(0).withSecond(0).withNano(0);
        startField.setText(defaultTime.format(INPUT_FMT));

        if (isEdit) {
            for (int i = 0; i < roomCombo.getItemCount(); i++) {
                if (roomCombo.getItemAt(i).room.getRoomId().equals(existing.getRoom().getRoomId())) {
                    roomCombo.setSelectedIndex(i);
                    break;
                }
            }
            for (int i = 0; i < teamCombo.getItemCount(); i++) {
                if (teamCombo.getItemAt(i).team.getTeamId().equals(existing.getTeam().getTeamId())) {
                    teamCombo.setSelectedIndex(i);
                    break;
                }
            }
            if (existing.getBooking() != null) {
                startField.setText(existing.getBooking().getStartTime().format(INPUT_FMT));
            }
        } else if (preselectedRoom != null) {
            for (int i = 0; i < roomCombo.getItemCount(); i++) {
                if (roomCombo.getItemAt(i).room.getRoomId().equals(preselectedRoom.getRoomId())) {
                    roomCombo.setSelectedIndex(i);
                    break;
                }
            }
        }

        addField(form, "Escape Room *", roomCombo);
        addField(form, "Team *", teamCombo);
        addField(form, "Scheduled Start (yyyy-MM-dd HH:mm) *", startField);

        JLabel helper = AppTheme.label(
                "Note: Room team size limits and overlapping booking conflicts are validated automatically.",
                AppTheme.FONT_SMALL, AppTheme.TEXT_MUTED);
        helper.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(helper);
        form.add(Box.createVerticalStrut(14));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedButton cancelBtn = new RoundedButton("Cancel", RoundedButton.Style.SECONDARY);
        cancelBtn.addActionListener(e -> dialog.dispose());

        RoundedButton saveBtn = new RoundedButton(isEdit ? "Save Changes" : "Book Session", RoundedButton.Style.PRIMARY);
        saveBtn.addActionListener(e -> {
            try {
                Room room = ((RoomChoice) roomCombo.getSelectedItem()).room;
                Team team = ((TeamChoice) teamCombo.getSelectedItem()).team;
                LocalDateTime start = LocalDateTime.parse(startField.getText().trim(), INPUT_FMT);
                if (isEdit) {
                    context.updateSession(existing, room, team, start);
                } else {
                    context.createSession(room, team, start);
                }
                dialog.dispose();
            } catch (DateTimeParseException dtpe) {
                AppTheme.showError(dialog, "Use date-time format yyyy-MM-dd HH:mm (for example 2026-12-12 18:30).");
            } catch (InvalidUserDataException ex) {
                AppTheme.showError(dialog, ex.getMessage());
            }
        });

        btnRow.add(cancelBtn);
        btnRow.add(saveBtn);
        form.add(btnRow);

        dialog.setContentPane(form);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(470, dialog.getHeight()));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void openDetailsDialog() {
        SessionRecord sr = getSelectedRecord();
        if (sr == null) {
            AppTheme.showError(this, "Please select a session to inspect.");
            return;
        }
        GameSession gs = sr.getSession();
        Booking bk = sr.getBooking();

        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                "Session Details - " + gs.getSession_id(), Dialog.ModalityType.APPLICATION_MODAL);
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(AppTheme.BG_SECONDARY);
        root.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JPanel summary = new JPanel(new GridLayout(0, 2, 12, 6));
        summary.setOpaque(false);
        summary.add(AppTheme.label("Session ID: " + gs.getSession_id(), AppTheme.FONT_BODY_BOLD, AppTheme.TEXT_PRIMARY));
        summary.add(AppTheme.label("Status: " + gs.getStatus(), AppTheme.FONT_BODY_BOLD, AppTheme.sessionStatusColor(gs.getStatus())));
        summary.add(AppTheme.label("Room: " + sr.getRoom().getName(), AppTheme.FONT_BODY, AppTheme.TEXT_SECONDARY));
        summary.add(AppTheme.label("Team: " + sr.getTeam().getTeamName() + " (" + sr.getTeam().size() + " players)", AppTheme.FONT_BODY, AppTheme.TEXT_SECONDARY));
        summary.add(AppTheme.label("Booking: " + (bk != null ? bk.getBookingId() + " (" + bk.getStatus() + ")" : "-"), AppTheme.FONT_BODY, AppTheme.TEXT_SECONDARY));
        summary.add(AppTheme.label("Score: " + gs.getScore() + " pts  |  Hints: " + gs.getHintsUsed(), AppTheme.FONT_BODY, AppTheme.ACCENT_CYAN));

        DefaultTableModel progModel = new DefaultTableModel(
                new Object[]{"#", "Puzzle", "Status", "Attempts", "Hints Used"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (PuzzleProgress pp : gs.getProgressList()) {
            progModel.addRow(new Object[]{
                    pp.getPuzzle().getSequenceNumber(),
                    pp.getPuzzle().getTitle(),
                    pp.getStatus().name(),
                    pp.getAttempts(),
                    pp.getHintsUsedHere()
            });
        }
        JTable progTable = new JTable(progModel);
        AppTheme.styleTable(progTable);

        RoundedButton closeBtn = new RoundedButton("Close", RoundedButton.Style.SECONDARY);
        closeBtn.addActionListener(e -> dialog.dispose());

        root.add(summary, BorderLayout.NORTH);
        root.add(AppTheme.wrapScroll(progTable), BorderLayout.CENTER);
        root.add(closeBtn, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setSize(620, 420);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void addField(JPanel parent, String label, JComponent field) {
        JLabel lbl = AppTheme.label(label, AppTheme.FONT_SMALL_BOLD, AppTheme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        parent.add(lbl);
        parent.add(Box.createVerticalStrut(4));
        parent.add(field);
        parent.add(Box.createVerticalStrut(10));
    }

    private static final class RoomChoice {
        private final Room room;

        private RoomChoice(Room room) {
            this.room = room;
        }

        @Override
        public String toString() {
            return room.getRoomId() + " - " + room.getName()
                    + " (" + room.getMinTeamSize() + "-" + room.getMaxTeamSize() + " players, "
                    + room.getDurationMinutes() + " min)";
        }
    }

    private static final class TeamChoice {
        private final Team team;

        private TeamChoice(Team team) {
            this.team = team;
        }

        @Override
        public String toString() {
            return team.getTeamId() + " - " + team.getTeamName() + " (" + team.size() + " players)";
        }
    }
}
