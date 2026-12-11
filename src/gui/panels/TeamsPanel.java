package gui.panels;

import exceptions.InvalidUserDataException;
import gui.components.BadgeLabel;
import gui.components.RoundedButton;
import gui.components.RoundedPanel;
import gui.components.RoundedTextField;
import gui.state.EscapeRoomContext;
import gui.theme.AppTheme;
import model.Player;
import model.Team;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Team Management screen: create teams, add/remove players while enforcing
 * {@link Team#isFull()} and maximum team size rules, and inspect team rosters.
 */
public class TeamsPanel extends JPanel {
    private final EscapeRoomContext context;

    private final DefaultTableModel teamsModel;
    private final JTable teamsTable;

    private final DefaultTableModel membersModel;
    private final JTable membersTable;

    private final JLabel selectedTeamTitle = AppTheme.label("Select a team", AppTheme.FONT_SUBTITLE, AppTheme.TEXT_PRIMARY);
    private final BadgeLabel capacityBadge = new BadgeLabel("0 / 0", AppTheme.ACCENT_CYAN);
    private final JLabel captainLabel = AppTheme.label("Captain: -", AppTheme.FONT_BODY, AppTheme.TEXT_SECONDARY);
    private final JComboBox<PlayerItem> addPlayerCombo = new JComboBox<>();

    public TeamsPanel(EscapeRoomContext context) {
        this.context = context;

        setLayout(new BorderLayout(0, 16));
        setBackground(AppTheme.BG_PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        teamsModel = new DefaultTableModel(
                new Object[]{"Team ID", "Team Name", "Captain", "Size", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        teamsTable = new JTable(teamsModel);
        AppTheme.styleTable(teamsTable);
        teamsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        teamsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                refreshMembersInspector();
            }
        });

        membersModel = new DefaultTableModel(
                new Object[]{"Player ID", "Username", "Full Name", "Role in Team"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        membersTable = new JTable(membersModel);
        AppTheme.styleTable(membersTable);
        membersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(buildToolbar(), BorderLayout.NORTH);
        add(buildSplitView(), BorderLayout.CENTER);

        context.addChangeListener(this::refreshAll);
        refreshAll();
    }

    private JPanel buildToolbar() {
        RoundedPanel bar = new RoundedPanel(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
        bar.setLayout(new BorderLayout(12, 0));
        bar.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        bar.add(AppTheme.label("Escape Teams & Squad Rosters", AppTheme.FONT_SECTION, AppTheme.TEXT_PRIMARY), BorderLayout.WEST);

        RoundedButton createTeamBtn = new RoundedButton("+ Create Team", RoundedButton.Style.PRIMARY);
        createTeamBtn.addActionListener(e -> openCreateTeamDialog());
        bar.add(createTeamBtn, BorderLayout.EAST);
        return bar;
    }

    private JComponent buildSplitView() {
        RoundedPanel leftCard = new RoundedPanel(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
        leftCard.setLayout(new BorderLayout(0, 10));
        leftCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        leftCard.add(AppTheme.label("All Teams", AppTheme.FONT_SECTION, AppTheme.TEXT_PRIMARY), BorderLayout.NORTH);
        leftCard.add(AppTheme.wrapScroll(teamsTable), BorderLayout.CENTER);

        RoundedPanel rightCard = new RoundedPanel(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
        rightCard.setLayout(new BorderLayout(0, 12));
        rightCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        rightCard.setPreferredSize(new Dimension(460, 0));

        JPanel infoHeader = new JPanel(new BorderLayout(8, 6));
        infoHeader.setOpaque(false);

        JPanel titleBlock = new JPanel();
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.setOpaque(false);
        selectedTeamTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        captainLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBlock.add(selectedTeamTitle);
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(captainLabel);

        infoHeader.add(titleBlock, BorderLayout.CENTER);
        infoHeader.add(capacityBadge, BorderLayout.EAST);

        // Add / Remove member controls
        JPanel controls = new JPanel();
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
        controls.setOpaque(false);

        JPanel addRow = new JPanel(new BorderLayout(8, 0));
        addRow.setOpaque(false);
        addRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        AppTheme.styleComboBox(addPlayerCombo);

        RoundedButton addMemberBtn = new RoundedButton("+ Add Player", RoundedButton.Style.CYAN);
        addMemberBtn.addActionListener(e -> handleAddMember());
        addRow.add(addPlayerCombo, BorderLayout.CENTER);
        addRow.add(addMemberBtn, BorderLayout.EAST);

        RoundedButton removeMemberBtn = new RoundedButton("Remove Selected Player", RoundedButton.Style.DANGER);
        removeMemberBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        removeMemberBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        removeMemberBtn.addActionListener(e -> handleRemoveMember());

        controls.add(AppTheme.label("Add Registered Player to Team", AppTheme.FONT_SMALL_BOLD, AppTheme.TEXT_MUTED));
        controls.add(Box.createVerticalStrut(4));
        controls.add(addRow);
        controls.add(Box.createVerticalStrut(10));
        controls.add(removeMemberBtn);

        rightCard.add(infoHeader, BorderLayout.NORTH);
        rightCard.add(AppTheme.wrapScroll(membersTable), BorderLayout.CENTER);
        rightCard.add(controls, BorderLayout.SOUTH);

        JPanel split = new JPanel(new BorderLayout(16, 0));
        split.setOpaque(false);
        split.add(leftCard, BorderLayout.CENTER);
        split.add(rightCard, BorderLayout.EAST);
        return split;
    }

    public void refreshAll() {
        int prevRow = teamsTable.getSelectedRow();
        teamsModel.setRowCount(0);
        List<Team> teams = context.getTeams();
        for (Team t : teams) {
            String captainName = t.getCaptain() != null ? t.getCaptain().getFullName() : "None";
            teamsModel.addRow(new Object[]{
                    t.getTeamId(),
                    t.getTeamName(),
                    captainName,
                    t.size() + " / " + t.getMaxTeamSize(),
                    t.isFull() ? "FULL" : "OPEN"
            });
        }
        if (!teams.isEmpty()) {
            int rowToSelect = (prevRow >= 0 && prevRow < teams.size()) ? prevRow : 0;
            teamsTable.setRowSelectionInterval(rowToSelect, rowToSelect);
        }

        addPlayerCombo.removeAllItems();
        for (Player p : context.getAuthService().getAllPlayers()) {
            addPlayerCombo.addItem(new PlayerItem(p));
        }

        refreshMembersInspector();
    }

    private Team getSelectedTeam() {
        int idx = teamsTable.getSelectedRow();
        List<Team> teams = context.getTeams();
        if (idx < 0 || idx >= teams.size()) {
            return null;
        }
        return teams.get(idx);
    }

    private void refreshMembersInspector() {
        membersModel.setRowCount(0);
        Team team = getSelectedTeam();
        if (team == null) {
            selectedTeamTitle.setText("No team selected");
            captainLabel.setText("Captain: -");
            capacityBadge.setBadge("0 / 0", AppTheme.TEXT_MUTED);
            return;
        }

        selectedTeamTitle.setText(team.getTeamName() + " (" + team.getTeamId() + ")");
        String cap = team.getCaptain() != null ? team.getCaptain().getFullName() : "Unassigned";
        captainLabel.setText("Team Captain: " + cap);
        capacityBadge.setBadge(
                team.size() + " / " + team.getMaxTeamSize() + (team.isFull() ? " FULL" : " OPEN"),
                team.isFull() ? AppTheme.COLOR_WARNING : AppTheme.COLOR_SUCCESS
        );

        for (Player p : team.getPlayers()) {
            boolean isCaptain = p.equals(team.getCaptain());
            membersModel.addRow(new Object[]{
                    p.getId(),
                    p.getUsername(),
                    p.getFullName(),
                    isCaptain ? "Captain" : "Member"
            });
        }
    }

    private void handleAddMember() {
        Team team = getSelectedTeam();
        PlayerItem item = (PlayerItem) addPlayerCombo.getSelectedItem();
        if (team == null || item == null) {
            AppTheme.showError(this, "Select both a team and a player.");
            return;
        }
        try {
            context.addPlayerToTeam(team, item.player);
        } catch (InvalidUserDataException ex) {
            AppTheme.showError(this, ex.getMessage());
        }
    }

    private void handleRemoveMember() {
        Team team = getSelectedTeam();
        if (team == null) {
            AppTheme.showError(this, "Select a team first.");
            return;
        }
        int row = membersTable.getSelectedRow();
        List<Player> players = team.getPlayers();
        if (row < 0 || row >= players.size()) {
            AppTheme.showError(this, "Select a team member from the table to remove.");
            return;
        }
        try {
            context.removePlayerFromTeam(team, players.get(row));
        } catch (InvalidUserDataException ex) {
            AppTheme.showError(this, ex.getMessage());
        }
    }

    private void openCreateTeamDialog() {
        List<Player> players = context.getAuthService().getAllPlayers();
        if (players.isEmpty()) {
            AppTheme.showError(this, "Register at least one player before creating a team.");
            return;
        }

        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                "Create New Team", Dialog.ModalityType.APPLICATION_MODAL);
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(AppTheme.BG_SECONDARY);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        RoundedTextField nameField = new RoundedTextField("Team name (e.g. Night Owls)");
        JComboBox<PlayerItem> captainCombo = new JComboBox<>();
        for (Player p : players) {
            captainCombo.addItem(new PlayerItem(p));
        }
        AppTheme.styleComboBox(captainCombo);
        RoundedTextField maxSizeField = new RoundedTextField("4");
        maxSizeField.setText("4");

        addField(form, "Team Name *", nameField);
        addField(form, "Team Captain *", captainCombo);
        addField(form, "Max Team Size *", maxSizeField);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedButton cancelBtn = new RoundedButton("Cancel", RoundedButton.Style.SECONDARY);
        cancelBtn.addActionListener(e -> dialog.dispose());
        RoundedButton createBtn = new RoundedButton("Create Team", RoundedButton.Style.PRIMARY);
        createBtn.addActionListener(e -> {
            try {
                int maxSize = Integer.parseInt(maxSizeField.getText().trim());
                Player captain = ((PlayerItem) captainCombo.getSelectedItem()).player;
                context.createTeam(nameField.getText(), captain, maxSize);
                dialog.dispose();
            } catch (NumberFormatException nfe) {
                AppTheme.showError(dialog, "Max team size must be a valid integer.");
            } catch (InvalidUserDataException ex) {
                AppTheme.showError(dialog, ex.getMessage());
            }
        });

        btnRow.add(cancelBtn);
        btnRow.add(createBtn);
        form.add(btnRow);

        dialog.setContentPane(form);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(420, dialog.getHeight()));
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

    private static final class PlayerItem {
        private final Player player;

        private PlayerItem(Player player) {
            this.player = player;
        }

        @Override
        public String toString() {
            return player.getId() + " - " + player.getFullName() + " (@" + player.getUsername() + ")";
        }
    }
}
