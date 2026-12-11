package gui.panels;

import exceptions.InvalidUserDataException;
import gui.components.RoundedButton;
import gui.components.RoundedPasswordField;
import gui.components.RoundedPanel;
import gui.components.RoundedTextField;
import gui.state.EscapeRoomContext;
import gui.state.EscapeRoomContext.SessionRecord;
import gui.theme.AppTheme;
import model.Player;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Player Management screen for registering, editing, deleting, searching players,
 * and inspecting participation history.
 */
public class PlayersPanel extends JPanel {
    private final EscapeRoomContext context;
    private final RoundedTextField searchField = new RoundedTextField("Search players by ID, username, name, or email...");
    private final DefaultTableModel tableModel;
    private final JTable playerTable;
    private final List<Player> visiblePlayers = new ArrayList<>();

    public PlayersPanel(EscapeRoomContext context) {
        this.context = context;

        setLayout(new BorderLayout(0, 16));
        setBackground(AppTheme.BG_PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        tableModel = new DefaultTableModel(
                new Object[]{"Player ID", "Username", "Full Name", "Email", "Phone", "Sessions Played"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        playerTable = new JTable(tableModel);
        AppTheme.styleTable(playerTable);
        playerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(buildToolbar(), BorderLayout.NORTH);

        RoundedPanel tableCard = new RoundedPanel(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
        tableCard.setLayout(new BorderLayout(0, 12));
        tableCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        tableCard.add(AppTheme.label("Registered Players", AppTheme.FONT_SECTION, AppTheme.TEXT_PRIMARY), BorderLayout.NORTH);
        tableCard.add(AppTheme.wrapScroll(playerTable), BorderLayout.CENTER);
        tableCard.add(buildActionRow(), BorderLayout.SOUTH);

        add(tableCard, BorderLayout.CENTER);

        context.addChangeListener(this::refreshTable);
        refreshTable();
    }

    private JPanel buildToolbar() {
        RoundedPanel bar = new RoundedPanel(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
        bar.setLayout(new BorderLayout(12, 0));
        bar.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        searchField.setPreferredSize(new Dimension(340, 38));
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { refreshTable(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { refreshTable(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refreshTable(); }
        });

        RoundedButton registerBtn = new RoundedButton("+ Register Player", RoundedButton.Style.PRIMARY);
        registerBtn.addActionListener(e -> openPlayerDialog(null));

        bar.add(searchField, BorderLayout.WEST);
        bar.add(registerBtn, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildActionRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        row.setOpaque(false);

        RoundedButton historyBtn = new RoundedButton("View History", RoundedButton.Style.CYAN);
        historyBtn.addActionListener(e -> openHistoryDialog());

        RoundedButton editBtn = new RoundedButton("Edit Player", RoundedButton.Style.PRIMARY);
        editBtn.addActionListener(e -> {
            Player selected = getSelectedPlayer();
            if (selected == null) {
                AppTheme.showError(this, "Please select a player from the table.");
                return;
            }
            openPlayerDialog(selected);
        });

        RoundedButton deleteBtn = new RoundedButton("Delete Player", RoundedButton.Style.DANGER);
        deleteBtn.addActionListener(e -> {
            Player selected = getSelectedPlayer();
            if (selected == null) {
                AppTheme.showError(this, "Please select a player to delete.");
                return;
            }
            if (AppTheme.confirm(this, "Delete Player",
                    "Delete player '" + selected.getFullName() + "' (" + selected.getId() + ")?")) {
                try {
                    context.deletePlayer(selected);
                } catch (InvalidUserDataException ex) {
                    AppTheme.showError(this, ex.getMessage());
                }
            }
        });

        row.add(historyBtn);
        row.add(editBtn);
        row.add(deleteBtn);
        return row;
    }

    public void refreshTable() {
        String q = searchField.getText().trim().toLowerCase();
        visiblePlayers.clear();
        tableModel.setRowCount(0);

        for (Player p : context.getAuthService().getAllPlayers()) {
            if (!q.isEmpty()) {
                String email = p.getEmail() != null ? p.getEmail().toLowerCase() : "";
                boolean matches = p.getId().toLowerCase().contains(q)
                        || p.getUsername().toLowerCase().contains(q)
                        || p.getFullName().toLowerCase().contains(q)
                        || email.contains(q)
                        || p.getPhone().toLowerCase().contains(q);
                if (!matches) {
                    continue;
                }
            }
            visiblePlayers.add(p);
            tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getUsername(),
                    p.getFullName(),
                    p.getEmail() != null ? p.getEmail() : "-",
                    p.getPhone(),
                    p.getSessionHistory().size()
            });
        }
    }

    private Player getSelectedPlayer() {
        int idx = playerTable.getSelectedRow();
        if (idx < 0 || idx >= visiblePlayers.size()) {
            return null;
        }
        return visiblePlayers.get(idx);
    }

    private void openPlayerDialog(Player existing) {
        boolean isEdit = existing != null;
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                isEdit ? "Edit Player" : "Register New Player", Dialog.ModalityType.APPLICATION_MODAL);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(AppTheme.BG_SECONDARY);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        RoundedTextField usernameField = new RoundedTextField("Username");
        RoundedTextField fullNameField = new RoundedTextField("Full name");
        RoundedTextField emailField = new RoundedTextField("Email (optional)");
        RoundedTextField phoneField = new RoundedTextField("Phone number");
        RoundedPasswordField passwordField = new RoundedPasswordField("Password");

        if (isEdit) {
            usernameField.setText(existing.getUsername());
            usernameField.setEnabled(false);
            fullNameField.setText(existing.getFullName());
            emailField.setText(existing.getEmail() != null ? existing.getEmail() : "");
            phoneField.setText(existing.getPhone());
        }

        addField(form, "Username *", usernameField);
        addField(form, "Full Name *", fullNameField);
        addField(form, "Email (optional)", emailField);
        addField(form, "Phone *", phoneField);
        if (!isEdit) {
            addField(form, "Password *", passwordField);
        }

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedButton cancelBtn = new RoundedButton("Cancel", RoundedButton.Style.SECONDARY);
        cancelBtn.addActionListener(e -> dialog.dispose());
        RoundedButton saveBtn = new RoundedButton(isEdit ? "Save Changes" : "Register Player", RoundedButton.Style.PRIMARY);
        saveBtn.addActionListener(e -> {
            try {
                if (isEdit) {
                    existing.updateProfile(fullNameField.getText(), emailField.getText(), phoneField.getText());
                    if (existing == context.getAuthService().getCurrentUser()) {
                        context.getAuthService().saveCurrentUserToJson();
                    }
                    context.log("Updated player '" + existing.getFullName() + "'");
                    context.notifyChanged();
                } else {
                    Player created = context.getAuthService().registerPlayer(
                            usernameField.getText(),
                            new String(passwordField.getPassword()),
                            fullNameField.getText(),
                            emailField.getText(),
                            phoneField.getText()
                    );
                    context.log("Registered new player '" + created.getFullName() + "' (" + created.getId() + ")");
                    context.notifyChanged();
                }
                dialog.dispose();
            } catch (InvalidUserDataException ex) {
                AppTheme.showError(dialog, ex.getMessage());
            }
        });

        btnRow.add(cancelBtn);
        btnRow.add(saveBtn);
        form.add(btnRow);

        dialog.setContentPane(form);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(440, dialog.getHeight()));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void openHistoryDialog() {
        Player player = getSelectedPlayer();
        if (player == null) {
            AppTheme.showError(this, "Please select a player to view history.");
            return;
        }
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                "Participation History - " + player.getFullName(), Dialog.ModalityType.APPLICATION_MODAL);
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(AppTheme.BG_SECONDARY);
        root.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        root.add(AppTheme.label(
                player.getId() + "  |  " + player.getFullName() + " (" + player.getSessionHistory().size() + " sessions)",
                AppTheme.FONT_SECTION, AppTheme.ACCENT_CYAN), BorderLayout.NORTH);

        DefaultTableModel histModel = new DefaultTableModel(
                new Object[]{"Session ID", "Room", "Team", "Status", "Score"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (String sessionId : player.getSessionHistory()) {
            SessionRecord match = null;
            for (SessionRecord sr : context.getSessions()) {
                if (sr.getSession().getSession_id().equalsIgnoreCase(sessionId)) {
                    match = sr;
                    break;
                }
            }
            if (match != null) {
                histModel.addRow(new Object[]{
                        sessionId,
                        match.getRoom().getName(),
                        match.getTeam().getTeamName(),
                        match.getSession().getStatus().name(),
                        match.getSession().getScore() + " pts"
                });
            } else {
                histModel.addRow(new Object[]{sessionId, "Archived / External", "-", "RECORDED", "-"});
            }
        }

        JTable histTable = new JTable(histModel);
        AppTheme.styleTable(histTable);
        root.add(AppTheme.wrapScroll(histTable), BorderLayout.CENTER);

        RoundedButton closeBtn = new RoundedButton("Close", RoundedButton.Style.SECONDARY);
        closeBtn.addActionListener(e -> dialog.dispose());
        root.add(closeBtn, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setSize(600, 380);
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
}
