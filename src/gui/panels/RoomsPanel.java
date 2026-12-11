package gui.panels;

import enums.Difficulty;
import enums.Role;
import exceptions.InvalidUserDataException;
import gui.components.BadgeLabel;
import gui.components.RoundedButton;
import gui.components.RoundedPanel;
import gui.components.RoundedTextField;
import gui.state.EscapeRoomContext;
import gui.theme.AppTheme;
import model.Puzzle;
import model.Room;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

/**
 * Escape Room Management screen featuring visual room cards, search/filter,
 * room details with price calculation and ordered puzzles, and full CRUD for Admin/Staff.
 */
public class RoomsPanel extends JPanel {
    private final EscapeRoomContext context;
    private final Consumer<Room> onBookRoom;

    private final RoundedTextField searchField = new RoundedTextField("Search rooms by name, ID, or theme...");
    private final JComboBox<String> difficultyFilter = new JComboBox<>(new String[]{"All Difficulties", "EASY", "MEDIUM", "HARD"});
    private final RoundedButton addRoomBtn = new RoundedButton("+ Add Room", RoundedButton.Style.PRIMARY);
    private final JPanel cardsGrid = new JPanel(new GridLayout(0, 2, 16, 16));

    public RoomsPanel(EscapeRoomContext context, Consumer<Room> onBookRoom) {
        this.context = context;
        this.onBookRoom = onBookRoom;

        setLayout(new BorderLayout(0, 16));
        setBackground(AppTheme.BG_PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(buildToolbar(), BorderLayout.NORTH);

        cardsGrid.setOpaque(false);
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(cardsGrid, BorderLayout.NORTH);

        add(AppTheme.wrapTransparentScroll(holder), BorderLayout.CENTER);

        context.addChangeListener(this::refreshRooms);
        refreshRooms();
    }

    private JPanel buildToolbar() {
        RoundedPanel bar = new RoundedPanel(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
        bar.setLayout(new BorderLayout(12, 0));
        bar.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);

        searchField.setPreferredSize(new Dimension(280, 38));
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { refreshRooms(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { refreshRooms(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refreshRooms(); }
        });

        AppTheme.styleComboBox(difficultyFilter);
        difficultyFilter.setPreferredSize(new Dimension(160, 38));
        difficultyFilter.addActionListener(e -> refreshRooms());

        left.add(searchField);
        left.add(difficultyFilter);

        addRoomBtn.addActionListener(e -> openRoomDialog(null));

        bar.add(left, BorderLayout.CENTER);
        bar.add(addRoomBtn, BorderLayout.EAST);
        return bar;
    }

    public void refreshRooms() {
        User current = context.getAuthService().getCurrentUser();
        boolean canManage = current != null && (current.getRole() == Role.ADMIN || current.getRole() == Role.STAFF);
        addRoomBtn.setVisible(canManage);

        String query = searchField.getText().trim().toLowerCase();
        String selectedDiff = (String) difficultyFilter.getSelectedItem();

        cardsGrid.removeAll();
        int shown = 0;

        for (Room room : context.getRooms()) {
            if (selectedDiff != null && !"All Difficulties".equals(selectedDiff)
                    && !room.getDifficulty().name().equals(selectedDiff)) {
                continue;
            }
            String desc = context.getRoomDescription(room);
            if (!query.isEmpty()) {
                boolean matches = room.getRoomId().toLowerCase().contains(query)
                        || room.getName().toLowerCase().contains(query)
                        || room.getTheme().toLowerCase().contains(query)
                        || desc.toLowerCase().contains(query);
                if (!matches) {
                    continue;
                }
            }
            cardsGrid.add(buildRoomCard(room, canManage));
            shown++;
        }

        if (shown == 0) {
            RoundedPanel empty = new RoundedPanel(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
            empty.setLayout(new GridBagLayout());
            empty.setPreferredSize(new Dimension(400, 140));
            empty.add(AppTheme.label("No escape rooms match your filter.", AppTheme.FONT_SUBTITLE, AppTheme.TEXT_MUTED));
            cardsGrid.add(empty);
        }

        cardsGrid.revalidate();
        cardsGrid.repaint();
    }

    private JPanel buildRoomCard(Room room, boolean canManage) {
        Color diffColor = AppTheme.difficultyColor(room.getDifficulty());
        boolean available = context.isRoomAvailable(room);

        RoundedPanel card = new RoundedPanel(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
        card.setTopAccentColor(diffColor);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        // Top badges + title
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);

        JPanel badgeRow = new JPanel(new BorderLayout(8, 0));
        badgeRow.setOpaque(false);
        badgeRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel leftBadges = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        leftBadges.setOpaque(false);
        leftBadges.add(new BadgeLabel(room.getDifficulty().name(), diffColor));
        leftBadges.add(new BadgeLabel(available ? "AVAILABLE" : "UNAVAILABLE",
                available ? AppTheme.COLOR_SUCCESS : AppTheme.COLOR_ERROR));

        JLabel idLabel = AppTheme.label(room.getRoomId(), AppTheme.FONT_MONO, AppTheme.TEXT_MUTED);
        badgeRow.add(leftBadges, BorderLayout.WEST);
        badgeRow.add(idLabel, BorderLayout.EAST);

        JLabel nameLabel = AppTheme.label(room.getName(), AppTheme.FONT_SUBTITLE, AppTheme.TEXT_PRIMARY);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel themeLabel = AppTheme.label("Theme: " + room.getTheme(), AppTheme.FONT_SMALL_BOLD, AppTheme.ACCENT_CYAN);
        themeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea descArea = new JTextArea(context.getRoomDescription(room));
        descArea.setEditable(false);
        descArea.setFocusable(false);
        descArea.setOpaque(false);
        descArea.setForeground(AppTheme.TEXT_SECONDARY);
        descArea.setFont(AppTheme.FONT_BODY);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setAlignmentX(Component.LEFT_ALIGNMENT);

        top.add(badgeRow);
        top.add(Box.createVerticalStrut(10));
        top.add(nameLabel);
        top.add(Box.createVerticalStrut(3));
        top.add(themeLabel);
        top.add(Box.createVerticalStrut(8));
        top.add(descArea);

        // Metrics Strip
        RoundedPanel metrics = new RoundedPanel(10, AppTheme.BG_INPUT, AppTheme.BORDER_SUBTLE);
        metrics.setLayout(new GridLayout(1, 4, 8, 0));
        metrics.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        metrics.add(createMetricCell("Duration", room.getDurationMinutes() + " min"));
        metrics.add(createMetricCell("Team Size", room.getMinTeamSize() + " - " + room.getMaxTeamSize()));
        metrics.add(createMetricCell("Price/Player", String.format("$%.0f", room.getBasePrice())));
        metrics.add(createMetricCell("Puzzles", String.valueOf(room.getOrderedPuzzle().size())));

        // Action buttons
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        RoundedButton detailsBtn = new RoundedButton("Details", RoundedButton.Style.SECONDARY);
        detailsBtn.addActionListener(e -> openRoomDetailsDialog(room));
        actions.add(detailsBtn);

        RoundedButton bookBtn = new RoundedButton("Book Session", RoundedButton.Style.CYAN);
        bookBtn.setEnabled(available);
        bookBtn.addActionListener(e -> {
            if (onBookRoom != null) {
                onBookRoom.accept(room);
            }
        });
        actions.add(bookBtn);

        if (canManage) {
            RoundedButton editBtn = new RoundedButton("Edit", RoundedButton.Style.PRIMARY);
            editBtn.addActionListener(e -> openRoomDialog(room));

            RoundedButton deleteBtn = new RoundedButton("Delete", RoundedButton.Style.DANGER);
            deleteBtn.addActionListener(e -> {
                if (AppTheme.confirm(this, "Delete Escape Room",
                        "Delete room '" + room.getName() + "' (" + room.getRoomId() + ")?")) {
                    try {
                        context.deleteRoom(room);
                    } catch (InvalidUserDataException ex) {
                        AppTheme.showError(this, ex.getMessage());
                    }
                }
            });
            actions.add(editBtn);
            actions.add(deleteBtn);
        }

        card.add(top, BorderLayout.NORTH);
        card.add(metrics, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createMetricCell(String label, String value) {
        JPanel cell = new JPanel();
        cell.setLayout(new BoxLayout(cell, BoxLayout.Y_AXIS));
        cell.setOpaque(false);
        cell.add(AppTheme.label(label, AppTheme.FONT_BADGE, AppTheme.TEXT_MUTED));
        cell.add(Box.createVerticalStrut(2));
        cell.add(AppTheme.label(value, AppTheme.FONT_BODY_BOLD, AppTheme.TEXT_PRIMARY));
        return cell;
    }

    private void openRoomDetailsDialog(Room room) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                "Room Details - " + room.getName(), Dialog.ModalityType.APPLICATION_MODAL);
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(AppTheme.BG_SECONDARY);
        root.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        info.add(AppTheme.label(room.getRoomId() + " — " + room.getName(), AppTheme.FONT_TITLE, AppTheme.TEXT_PRIMARY));
        info.add(Box.createVerticalStrut(4));
        info.add(AppTheme.label("Theme: " + room.getTheme() + "   |   Difficulty: " + room.getDifficulty()
                + "   |   Duration: " + room.getDurationMinutes() + " min", AppTheme.FONT_BODY, AppTheme.ACCENT_CYAN));
        info.add(Box.createVerticalStrut(8));
        info.add(AppTheme.label("Description: " + context.getRoomDescription(room), AppTheme.FONT_BODY, AppTheme.TEXT_SECONDARY));
        info.add(Box.createVerticalStrut(8));

        // Live backend price calculation preview using room.calculatePrice(size)
        StringBuilder priceSummary = new StringBuilder("Team Pricing: ");
        for (int size = room.getMinTeamSize(); size <= room.getMaxTeamSize(); size++) {
            if (size > room.getMinTeamSize()) {
                priceSummary.append("  |  ");
            }
            priceSummary.append(size).append("p = $").append(String.format("%.0f", room.calculatePrice(size)));
        }
        info.add(AppTheme.label(priceSummary.toString(), AppTheme.FONT_SMALL_BOLD, AppTheme.COLOR_SUCCESS));

        DefaultListModel<String> puzzleModel = new DefaultListModel<>();
        List<Puzzle> ordered = room.getOrderedPuzzle();
        if (ordered.isEmpty()) {
            puzzleModel.addElement("No puzzles assigned to this room yet.");
        } else {
            for (Puzzle p : ordered) {
                puzzleModel.addElement(String.format("#%d [%s] %s (%d clues)",
                        p.getSequenceNumber(), p.getDifficulty(), p.getTitle(), p.getClues().size()));
            }
        }
        JList<String> puzzleList = new JList<>(puzzleModel);
        puzzleList.setBackground(AppTheme.BG_INPUT);
        puzzleList.setForeground(AppTheme.TEXT_PRIMARY);
        puzzleList.setFont(AppTheme.FONT_BODY);
        puzzleList.setFixedCellHeight(30);

        RoundedButton closeBtn = new RoundedButton("Close", RoundedButton.Style.SECONDARY);
        closeBtn.addActionListener(e -> dialog.dispose());

        root.add(info, BorderLayout.NORTH);
        root.add(AppTheme.wrapScroll(puzzleList), BorderLayout.CENTER);
        root.add(closeBtn, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setSize(620, 440);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void openRoomDialog(Room existing) {
        boolean isEdit = existing != null;
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                isEdit ? "Edit Escape Room" : "Add Escape Room", Dialog.ModalityType.APPLICATION_MODAL);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(AppTheme.BG_SECONDARY);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        RoundedTextField nameField = new RoundedTextField("Room name");
        RoundedTextField themeField = new RoundedTextField("Theme (e.g. Sci-Fi)");
        JTextArea descArea = new JTextArea(3, 28);
        AppTheme.styleTextArea(descArea);
        JComboBox<Difficulty> diffCombo = new JComboBox<>(Difficulty.values());
        AppTheme.styleComboBox(diffCombo);
        RoundedTextField durationField = new RoundedTextField("45");
        RoundedTextField minSizeField = new RoundedTextField("2");
        RoundedTextField maxSizeField = new RoundedTextField("6");
        RoundedTextField priceField = new RoundedTextField("35.0");
        JCheckBox availableBox = new JCheckBox("Room is Available for Booking", true);
        availableBox.setOpaque(false);
        availableBox.setForeground(AppTheme.TEXT_PRIMARY);
        availableBox.setFont(AppTheme.FONT_BODY);

        if (isEdit) {
            nameField.setText(existing.getName());
            themeField.setText(existing.getTheme());
            descArea.setText(context.getRoomDescription(existing));
            diffCombo.setSelectedItem(existing.getDifficulty());
            durationField.setText(String.valueOf(existing.getDurationMinutes()));
            minSizeField.setText(String.valueOf(existing.getMinTeamSize()));
            maxSizeField.setText(String.valueOf(existing.getMaxTeamSize()));
            priceField.setText(String.valueOf(existing.getBasePrice()));
            availableBox.setSelected(context.isRoomAvailable(existing));
        }

        addField(form, "Room Name *", nameField);
        addField(form, "Theme *", themeField);
        form.add(AppTheme.label("Description", AppTheme.FONT_SMALL_BOLD, AppTheme.TEXT_SECONDARY));
        form.add(Box.createVerticalStrut(4));
        JScrollPane descScroll = AppTheme.wrapScroll(descArea);
        descScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        descScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(descScroll);
        form.add(Box.createVerticalStrut(10));
        addField(form, "Difficulty *", diffCombo);

        JPanel rowNumbers = new JPanel(new GridLayout(2, 2, 10, 8));
        rowNumbers.setOpaque(false);
        rowNumbers.setAlignmentX(Component.LEFT_ALIGNMENT);
        rowNumbers.add(wrapLabeled("Duration (min) *", durationField));
        rowNumbers.add(wrapLabeled("Base Price ($) *", priceField));
        rowNumbers.add(wrapLabeled("Min Team Size *", minSizeField));
        rowNumbers.add(wrapLabeled("Max Team Size *", maxSizeField));
        form.add(rowNumbers);
        form.add(Box.createVerticalStrut(10));

        availableBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(availableBox);
        form.add(Box.createVerticalStrut(14));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        RoundedButton cancelBtn = new RoundedButton("Cancel", RoundedButton.Style.SECONDARY);
        cancelBtn.addActionListener(e -> dialog.dispose());
        RoundedButton saveBtn = new RoundedButton(isEdit ? "Save Changes" : "Create Room", RoundedButton.Style.PRIMARY);

        saveBtn.addActionListener(e -> {
            try {
                int duration = Integer.parseInt(durationField.getText().trim());
                int minSize = Integer.parseInt(minSizeField.getText().trim());
                int maxSize = Integer.parseInt(maxSizeField.getText().trim());
                double price = Double.parseDouble(priceField.getText().trim());
                Difficulty diff = (Difficulty) diffCombo.getSelectedItem();

                if (isEdit) {
                    context.updateRoom(existing, nameField.getText(), themeField.getText(), descArea.getText(),
                            diff, duration, minSize, maxSize, price, availableBox.isSelected());
                } else {
                    context.addRoom(nameField.getText(), themeField.getText(), descArea.getText(),
                            diff, duration, minSize, maxSize, price, availableBox.isSelected());
                }
                dialog.dispose();
            } catch (NumberFormatException nfe) {
                AppTheme.showError(dialog, "Duration, team sizes, and base price must be valid numbers.");
            } catch (InvalidUserDataException ex) {
                AppTheme.showError(dialog, ex.getMessage());
            }
        });

        btnRow.add(cancelBtn);
        btnRow.add(saveBtn);
        form.add(btnRow);

        dialog.setContentPane(form);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(480, dialog.getHeight()));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void addField(JPanel parent, String label, JComponent comp) {
        JLabel lbl = AppTheme.label(label, AppTheme.FONT_SMALL_BOLD, AppTheme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        comp.setAlignmentX(Component.LEFT_ALIGNMENT);
        comp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        parent.add(lbl);
        parent.add(Box.createVerticalStrut(4));
        parent.add(comp);
        parent.add(Box.createVerticalStrut(10));
    }

    private JPanel wrapLabeled(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(AppTheme.label(label, AppTheme.FONT_SMALL_BOLD, AppTheme.TEXT_SECONDARY), BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }
}
