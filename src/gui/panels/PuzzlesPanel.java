package gui.panels;

import enums.Difficulty;
import exceptions.InvalidUserDataException;
import gui.components.BadgeLabel;
import gui.components.RoundedButton;
import gui.components.RoundedPanel;
import gui.components.RoundedTextField;
import gui.state.EscapeRoomContext;
import gui.theme.AppTheme;
import model.Clue;
import model.Puzzle;
import model.Room;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Puzzle Management screen for Admin and Staff: search/filter puzzles across rooms,
 * add/edit/delete puzzles, and manage clues.
 */
public class PuzzlesPanel extends JPanel {
    private static final class PuzzleRow {
        private final Room room;
        private final Puzzle puzzle;

        private PuzzleRow(Room room, Puzzle puzzle) {
            this.room = room;
            this.puzzle = puzzle;
        }
    }

    private final EscapeRoomContext context;
    private final RoundedTextField searchField = new RoundedTextField("Search puzzle by ID, title, or prompt...");
    private final JComboBox<String> roomFilterCombo = new JComboBox<>();
    private final JComboBox<String> difficultyFilterCombo = new JComboBox<>(new String[]{"All Difficulties", "EASY", "MEDIUM", "HARD"});

    private final DefaultTableModel tableModel;
    private final JTable puzzleTable;
    private final List<PuzzleRow> visibleRows = new ArrayList<>();

    private final JLabel detailTitleLabel = AppTheme.label("Select a puzzle", AppTheme.FONT_SUBTITLE, AppTheme.TEXT_PRIMARY);
    private final BadgeLabel detailDiffBadge = new BadgeLabel("DIFFICULTY", AppTheme.ACCENT_PURPLE);
    private final JLabel detailMetaLabel = AppTheme.label("-", AppTheme.FONT_SMALL, AppTheme.ACCENT_CYAN);
    private final JTextArea detailPromptArea = new JTextArea(5, 24);
    private final JLabel detailSolutionLabel = AppTheme.label("Solution: -", AppTheme.FONT_BODY_BOLD, AppTheme.COLOR_SUCCESS);
    private final DefaultListModel<String> cluesListModel = new DefaultListModel<>();

    private boolean suppressingFilterEvents;

    public PuzzlesPanel(EscapeRoomContext context) {
        this.context = context;

        setLayout(new BorderLayout(0, 16));
        setBackground(AppTheme.BG_PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        tableModel = new DefaultTableModel(
                new Object[]{"Puzzle ID", "Order", "Title", "Room", "Difficulty", "Clues", "Solution"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        puzzleTable = new JTable(tableModel);
        AppTheme.styleTable(puzzleTable);
        puzzleTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        puzzleTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateInspector();
            }
        });

        add(buildToolbar(), BorderLayout.NORTH);
        add(buildMainSplit(), BorderLayout.CENTER);

        context.addChangeListener(this::refreshAll);
        refreshAll();
    }

    private JPanel buildToolbar() {
        RoundedPanel bar = new RoundedPanel(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
        bar.setLayout(new BorderLayout(12, 0));
        bar.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);

        searchField.setPreferredSize(new Dimension(250, 38));
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { refreshTable(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { refreshTable(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refreshTable(); }
        });

        AppTheme.styleComboBox(roomFilterCombo);
        roomFilterCombo.setPreferredSize(new Dimension(200, 38));
        roomFilterCombo.addActionListener(e -> {
            if (!suppressingFilterEvents) {
                refreshTable();
            }
        });

        AppTheme.styleComboBox(difficultyFilterCombo);
        difficultyFilterCombo.setPreferredSize(new Dimension(150, 38));
        difficultyFilterCombo.addActionListener(e -> refreshTable());

        left.add(searchField);
        left.add(roomFilterCombo);
        left.add(difficultyFilterCombo);

        RoundedButton addPuzzleBtn = new RoundedButton("+ Add Puzzle", RoundedButton.Style.PRIMARY);
        addPuzzleBtn.addActionListener(e -> openPuzzleDialog(null));

        bar.add(left, BorderLayout.CENTER);
        bar.add(addPuzzleBtn, BorderLayout.EAST);
        return bar;
    }

    private JComponent buildMainSplit() {
        RoundedPanel tableCard = new RoundedPanel(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        tableCard.add(AppTheme.label("Configured Puzzles", AppTheme.FONT_SECTION, AppTheme.TEXT_PRIMARY), BorderLayout.NORTH);
        tableCard.add(AppTheme.wrapScroll(puzzleTable), BorderLayout.CENTER);

        RoundedPanel inspector = new RoundedPanel(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
        inspector.setLayout(new BorderLayout(0, 12));
        inspector.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        inspector.setPreferredSize(new Dimension(370, 0));

        JPanel head = new JPanel();
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        head.setOpaque(false);
        detailTitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        detailDiffBadge.setAlignmentX(Component.LEFT_ALIGNMENT);
        detailMetaLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        head.add(detailDiffBadge);
        head.add(Box.createVerticalStrut(6));
        head.add(detailTitleLabel);
        head.add(Box.createVerticalStrut(4));
        head.add(detailMetaLabel);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);

        AppTheme.styleTextArea(detailPromptArea);
        detailPromptArea.setEditable(false);
        JScrollPane promptScroll = AppTheme.wrapScroll(detailPromptArea);
        promptScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        promptScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        detailSolutionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JList<String> cluesList = new JList<>(cluesListModel);
        cluesList.setBackground(AppTheme.BG_INPUT);
        cluesList.setForeground(AppTheme.TEXT_SECONDARY);
        cluesList.setFont(AppTheme.FONT_SMALL);
        cluesList.setFixedCellHeight(28);
        JScrollPane cluesScroll = AppTheme.wrapScroll(cluesList);
        cluesScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        body.add(AppTheme.label("Scenario / Prompt", AppTheme.FONT_SMALL_BOLD, AppTheme.TEXT_MUTED));
        body.add(Box.createVerticalStrut(4));
        body.add(promptScroll);
        body.add(Box.createVerticalStrut(10));
        body.add(detailSolutionLabel);
        body.add(Box.createVerticalStrut(12));
        body.add(AppTheme.label("Clues", AppTheme.FONT_SMALL_BOLD, AppTheme.TEXT_MUTED));
        body.add(Box.createVerticalStrut(4));
        body.add(cluesScroll);

        JPanel actions = new JPanel(new GridLayout(1, 3, 8, 0));
        actions.setOpaque(false);

        RoundedButton addClueBtn = new RoundedButton("+ Clue", RoundedButton.Style.CYAN);
        addClueBtn.addActionListener(e -> openAddClueDialog());

        RoundedButton editBtn = new RoundedButton("Edit", RoundedButton.Style.PRIMARY);
        editBtn.addActionListener(e -> {
            PuzzleRow selected = getSelectedRow();
            if (selected == null) {
                AppTheme.showError(this, "Please select a puzzle from the table first.");
                return;
            }
            openPuzzleDialog(selected);
        });

        RoundedButton deleteBtn = new RoundedButton("Delete", RoundedButton.Style.DANGER);
        deleteBtn.addActionListener(e -> {
            PuzzleRow selected = getSelectedRow();
            if (selected == null) {
                AppTheme.showError(this, "Please select a puzzle to delete.");
                return;
            }
            if (AppTheme.confirm(this, "Delete Puzzle",
                    "Remove puzzle '" + selected.puzzle.getTitle() + "' from " + selected.room.getName() + "?")) {
                try {
                    context.deletePuzzle(selected.room, selected.puzzle);
                } catch (InvalidUserDataException ex) {
                    AppTheme.showError(this, ex.getMessage());
                }
            }
        });

        actions.add(addClueBtn);
        actions.add(editBtn);
        actions.add(deleteBtn);

        inspector.add(head, BorderLayout.NORTH);
        inspector.add(body, BorderLayout.CENTER);
        inspector.add(actions, BorderLayout.SOUTH);

        JPanel split = new JPanel(new BorderLayout(16, 0));
        split.setOpaque(false);
        split.add(tableCard, BorderLayout.CENTER);
        split.add(inspector, BorderLayout.EAST);
        return split;
    }

    public void refreshAll() {
        suppressingFilterEvents = true;
        String currentFilter = (String) roomFilterCombo.getSelectedItem();
        roomFilterCombo.removeAllItems();
        roomFilterCombo.addItem("All Rooms");
        for (Room r : context.getRooms()) {
            roomFilterCombo.addItem(r.getRoomId() + " - " + r.getName());
        }
        if (currentFilter != null) {
            roomFilterCombo.setSelectedItem(currentFilter);
        }
        suppressingFilterEvents = false;
        refreshTable();
    }

    private void refreshTable() {
        String query = searchField.getText().trim().toLowerCase();
        String roomFilter = (String) roomFilterCombo.getSelectedItem();
        String diffFilter = (String) difficultyFilterCombo.getSelectedItem();

        visibleRows.clear();
        tableModel.setRowCount(0);

        for (Room room : context.getRooms()) {
            if (roomFilter != null && !"All Rooms".equals(roomFilter)
                    && !roomFilter.startsWith(room.getRoomId() + " ")) {
                continue;
            }
            for (Puzzle p : room.getOrderedPuzzle()) {
                if (diffFilter != null && !"All Difficulties".equals(diffFilter)
                        && !p.getDifficulty().name().equals(diffFilter)) {
                    continue;
                }
                if (!query.isEmpty()) {
                    boolean matches = p.getPuzzleId().toLowerCase().contains(query)
                            || p.getTitle().toLowerCase().contains(query)
                            || p.getPrompt().toLowerCase().contains(query);
                    if (!matches) {
                        continue;
                    }
                }
                visibleRows.add(new PuzzleRow(room, p));
                tableModel.addRow(new Object[]{
                        p.getPuzzleId(),
                        "#" + p.getSequenceNumber(),
                        p.getTitle(),
                        room.getName(),
                        p.getDifficulty().name(),
                        p.getClues().size(),
                        p.getSolution()
                });
            }
        }

        if (!visibleRows.isEmpty() && puzzleTable.getSelectedRow() < 0) {
            puzzleTable.setRowSelectionInterval(0, 0);
        }
        updateInspector();
    }

    private PuzzleRow getSelectedRow() {
        int idx = puzzleTable.getSelectedRow();
        if (idx < 0 || idx >= visibleRows.size()) {
            return null;
        }
        return visibleRows.get(idx);
    }

    private void updateInspector() {
        PuzzleRow row = getSelectedRow();
        cluesListModel.clear();
        if (row == null) {
            detailTitleLabel.setText("No puzzle selected");
            detailDiffBadge.setBadge("NONE", AppTheme.TEXT_MUTED);
            detailMetaLabel.setText("Select a row to inspect clues and details");
            detailPromptArea.setText("");
            detailSolutionLabel.setText("Solution: -");
            return;
        }

        Puzzle p = row.puzzle;
        detailTitleLabel.setText(p.getTitle());
        detailDiffBadge.setBadge(p.getDifficulty().name(), AppTheme.difficultyColor(p.getDifficulty()));
        detailMetaLabel.setText(p.getPuzzleId() + "  |  Order #" + p.getSequenceNumber() + "  |  Room: " + row.room.getName());
        detailPromptArea.setText(p.getPrompt());
        detailPromptArea.setCaretPosition(0);
        detailSolutionLabel.setText("Solution: " + p.getSolution());

        if (p.getClues().isEmpty()) {
            cluesListModel.addElement("No clues configured.");
        } else {
            for (Clue c : p.getClues()) {
                cluesListModel.addElement(String.format("#%d (-%ds): %s",
                        c.getOrder(), c.getTimePenaltySeconds(), c.getText()));
            }
        }
    }

    private void openAddClueDialog() {
        PuzzleRow selected = getSelectedRow();
        if (selected == null) {
            AppTheme.showError(this, "Select a puzzle first to add a clue.");
            return;
        }
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                "Add Clue to " + selected.puzzle.getTitle(), Dialog.ModalityType.APPLICATION_MODAL);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(AppTheme.BG_SECONDARY);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        RoundedTextField clueField = new RoundedTextField("Hint text...");
        RoundedTextField penaltyField = new RoundedTextField("30");
        penaltyField.setText("30");

        form.add(AppTheme.label("Clue Text *", AppTheme.FONT_SMALL_BOLD, AppTheme.TEXT_SECONDARY));
        form.add(Box.createVerticalStrut(4));
        form.add(clueField);
        form.add(Box.createVerticalStrut(10));
        form.add(AppTheme.label("Time Penalty (seconds) *", AppTheme.FONT_SMALL_BOLD, AppTheme.TEXT_SECONDARY));
        form.add(Box.createVerticalStrut(4));
        form.add(penaltyField);
        form.add(Box.createVerticalStrut(14));

        RoundedButton saveBtn = new RoundedButton("Add Clue", RoundedButton.Style.PRIMARY);
        saveBtn.addActionListener(e -> {
            try {
                int penalty = Integer.parseInt(penaltyField.getText().trim());
                context.addClueToPuzzle(selected.puzzle, clueField.getText(), penalty);
                dialog.dispose();
            } catch (NumberFormatException nfe) {
                AppTheme.showError(dialog, "Time penalty must be a valid integer.");
            } catch (InvalidUserDataException ex) {
                AppTheme.showError(dialog, ex.getMessage());
            }
        });
        form.add(saveBtn);

        dialog.setContentPane(form);
        dialog.setSize(420, 240);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void openPuzzleDialog(PuzzleRow existing) {
        if (context.getRooms().isEmpty()) {
            AppTheme.showError(this, "Create an Escape Room before adding puzzles.");
            return;
        }
        boolean isEdit = existing != null;
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                isEdit ? "Edit Puzzle" : "Add New Puzzle", Dialog.ModalityType.APPLICATION_MODAL);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(AppTheme.BG_SECONDARY);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JComboBox<RoomItem> roomCombo = new JComboBox<>();
        for (Room r : context.getRooms()) {
            roomCombo.addItem(new RoomItem(r));
        }
        AppTheme.styleComboBox(roomCombo);

        RoundedTextField titleField = new RoundedTextField("Puzzle title");
        JTextArea promptArea = new JTextArea(4, 28);
        AppTheme.styleTextArea(promptArea);
        JComboBox<Difficulty> diffCombo = new JComboBox<>(Difficulty.values());
        AppTheme.styleComboBox(diffCombo);
        RoundedTextField solutionField = new RoundedTextField("Expected answer");
        RoundedTextField orderField = new RoundedTextField("1");
        RoundedTextField clueField = new RoundedTextField("Primary clue (optional)");
        RoundedTextField penaltyField = new RoundedTextField("30");
        penaltyField.setText("30");

        if (isEdit) {
            for (int i = 0; i < roomCombo.getItemCount(); i++) {
                if (roomCombo.getItemAt(i).room.getRoomId().equals(existing.room.getRoomId())) {
                    roomCombo.setSelectedIndex(i);
                    break;
                }
            }
            titleField.setText(existing.puzzle.getTitle());
            promptArea.setText(existing.puzzle.getPrompt());
            diffCombo.setSelectedItem(existing.puzzle.getDifficulty());
            solutionField.setText(existing.puzzle.getSolution());
            orderField.setText(String.valueOf(existing.puzzle.getSequenceNumber()));
            if (!existing.puzzle.getClues().isEmpty()) {
                Clue first = existing.puzzle.getClues().get(0);
                clueField.setText(first.getText());
                penaltyField.setText(String.valueOf(first.getTimePenaltySeconds()));
            }
        } else {
            Room selectedRoom = ((RoomItem) roomCombo.getSelectedItem()).room;
            orderField.setText(String.valueOf(selectedRoom.getOrderedPuzzle().size() + 1));
        }

        addRow(form, "Associated Room *", roomCombo);
        addRow(form, "Puzzle Title *", titleField);

        JLabel promptLbl = AppTheme.label("Scenario / Description *", AppTheme.FONT_SMALL_BOLD, AppTheme.TEXT_SECONDARY);
        promptLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(promptLbl);
        form.add(Box.createVerticalStrut(4));
        JScrollPane promptScroll = AppTheme.wrapScroll(promptArea);
        promptScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        promptScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(promptScroll);
        form.add(Box.createVerticalStrut(10));

        addRow(form, "Difficulty *", diffCombo);
        addRow(form, "Solution *", solutionField);
        addRow(form, "Puzzle Order (Sequence #) *", orderField);
        addRow(form, "Primary Clue", clueField);
        addRow(form, "Clue Penalty (seconds)", penaltyField);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedButton cancelBtn = new RoundedButton("Cancel", RoundedButton.Style.SECONDARY);
        cancelBtn.addActionListener(e -> dialog.dispose());
        RoundedButton saveBtn = new RoundedButton(isEdit ? "Save Puzzle" : "Create Puzzle", RoundedButton.Style.PRIMARY);
        saveBtn.addActionListener(e -> {
            try {
                Room targetRoom = ((RoomItem) roomCombo.getSelectedItem()).room;
                int order = Integer.parseInt(orderField.getText().trim());
                int penalty = penaltyField.getText().trim().isEmpty() ? 0 : Integer.parseInt(penaltyField.getText().trim());
                Difficulty diff = (Difficulty) diffCombo.getSelectedItem();

                if (isEdit) {
                    context.replacePuzzle(existing.room, existing.puzzle, targetRoom,
                            titleField.getText(), promptArea.getText(), diff,
                            solutionField.getText(), order, clueField.getText(), penalty);
                } else {
                    context.addPuzzle(targetRoom, titleField.getText(), promptArea.getText(), diff,
                            solutionField.getText(), order, clueField.getText(), penalty);
                }
                dialog.dispose();
            } catch (NumberFormatException nfe) {
                AppTheme.showError(dialog, "Order and penalty seconds must be valid integers.");
            } catch (InvalidUserDataException ex) {
                AppTheme.showError(dialog, ex.getMessage());
            }
        });

        btnRow.add(cancelBtn);
        btnRow.add(saveBtn);
        form.add(btnRow);

        dialog.setContentPane(form);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(500, dialog.getHeight()));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void addRow(JPanel parent, String label, JComponent field) {
        JLabel lbl = AppTheme.label(label, AppTheme.FONT_SMALL_BOLD, AppTheme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        parent.add(lbl);
        parent.add(Box.createVerticalStrut(4));
        parent.add(field);
        parent.add(Box.createVerticalStrut(10));
    }

    private static final class RoomItem {
        private final Room room;

        private RoomItem(Room room) {
            this.room = room;
        }

        @Override
        public String toString() {
            return room.getRoomId() + " - " + room.getName();
        }
    }
}
