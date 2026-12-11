package gui.panels;

import exceptions.InvalidUserDataException;
import gui.components.RoundedButton;
import gui.components.RoundedPanel;
import gui.state.EscapeRoomContext;
import gui.theme.AppTheme;

import javax.swing.*;
import java.awt.*;

/**
 * Application Settings &amp; Storage diagnostics screen.
 */
public class SettingsPanel extends JPanel {
    private final EscapeRoomContext context;
    private final JCheckBox soundToggle = new JCheckBox("Enable gameplay audio/visual cues");
    private final JCheckBox autoAdvanceToggle = new JCheckBox("Automatically unlock next puzzle upon solve");
    private final JLabel storagePathLabel = AppTheme.label("-", AppTheme.FONT_MONO, AppTheme.ACCENT_CYAN);
    private final JLabel systemStatsLabel = AppTheme.label("-", AppTheme.FONT_BODY, AppTheme.TEXT_SECONDARY);
    private final JLabel statusLabel = AppTheme.label(" ", AppTheme.FONT_BODY_BOLD, AppTheme.COLOR_SUCCESS);

    public SettingsPanel(EscapeRoomContext context) {
        this.context = context;

        setLayout(new BorderLayout(0, 16));
        setBackground(AppTheme.BG_PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel stack = new JPanel();
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.setOpaque(false);

        // Gameplay Preferences Card
        RoundedPanel prefsCard = new RoundedPanel(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
        prefsCard.setLayout(new BoxLayout(prefsCard, BoxLayout.Y_AXIS));
        prefsCard.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        prefsCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        prefsCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));

        prefsCard.add(AppTheme.label("Gameplay & Interface Preferences", AppTheme.FONT_SECTION, AppTheme.TEXT_PRIMARY));
        prefsCard.add(Box.createVerticalStrut(12));

        styleCheckBox(soundToggle, context.isSoundEffectsEnabled());
        soundToggle.addActionListener(e -> {
            context.setSoundEffectsEnabled(soundToggle.isSelected());
            statusLabel.setText("Updated gameplay cue preference.");
        });

        styleCheckBox(autoAdvanceToggle, context.isAutoAdvancePuzzles());
        autoAdvanceToggle.addActionListener(e -> {
            context.setAutoAdvancePuzzles(autoAdvanceToggle.isSelected());
            statusLabel.setText("Updated puzzle progression preference.");
        });

        prefsCard.add(soundToggle);
        prefsCard.add(Box.createVerticalStrut(8));
        prefsCard.add(autoAdvanceToggle);
        prefsCard.add(Box.createVerticalStrut(12));
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        prefsCard.add(statusLabel);

        // Storage & Diagnostics Card
        RoundedPanel storageCard = new RoundedPanel(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
        storageCard.setLayout(new BoxLayout(storageCard, BoxLayout.Y_AXIS));
        storageCard.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        storageCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        storageCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        storageCard.add(AppTheme.label("JSON User Storage & Runtime Diagnostics", AppTheme.FONT_SECTION, AppTheme.TEXT_PRIMARY));
        storageCard.add(Box.createVerticalStrut(10));
        storagePathLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        systemStatsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        storageCard.add(storagePathLabel);
        storageCard.add(Box.createVerticalStrut(8));
        storageCard.add(systemStatsLabel);
        storageCard.add(Box.createVerticalStrut(14));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedButton saveJsonBtn = new RoundedButton("Save Current User JSON", RoundedButton.Style.PRIMARY);
        saveJsonBtn.addActionListener(e -> {
            try {
                context.getAuthService().saveCurrentUserToJson();
                statusLabel.setForeground(AppTheme.COLOR_SUCCESS);
                statusLabel.setText("Saved current user to JSON storage.");
            } catch (InvalidUserDataException ex) {
                statusLabel.setForeground(AppTheme.COLOR_ERROR);
                statusLabel.setText(ex.getMessage());
            }
        });

        RoundedButton reloadJsonBtn = new RoundedButton("Reload User JSON", RoundedButton.Style.CYAN);
        reloadJsonBtn.addActionListener(e -> {
            try {
                context.getAuthService().reloadCurrentUserFromJson();
                context.notifyChanged();
                statusLabel.setForeground(AppTheme.COLOR_SUCCESS);
                statusLabel.setText("Reloaded user data from JSON.");
            } catch (InvalidUserDataException ex) {
                statusLabel.setForeground(AppTheme.COLOR_ERROR);
                statusLabel.setText(ex.getMessage());
            }
        });

        btnRow.add(saveJsonBtn);
        btnRow.add(reloadJsonBtn);
        storageCard.add(btnRow);

        stack.add(prefsCard);
        stack.add(Box.createVerticalStrut(16));
        stack.add(storageCard);

        add(stack, BorderLayout.CENTER);
        context.addChangeListener(this::refreshInfo);
        refreshInfo();
    }

    public void refreshInfo() {
        storagePathLabel.setText("Storage File: "
                + context.getAuthService().getUserJsonStorage().getFilePath().toAbsolutePath());
        systemStatsLabel.setText(String.format(
                "Loaded Entities: %d Rooms  |  %d Players  |  %d Teams  |  %d Sessions  |  Java %s",
                context.getRooms().size(),
                context.getAuthService().getAllPlayers().size(),
                context.getTeams().size(),
                context.getSessions().size(),
                System.getProperty("java.version")
        ));
    }

    private void styleCheckBox(JCheckBox box, boolean selected) {
        box.setSelected(selected);
        box.setOpaque(false);
        box.setForeground(AppTheme.TEXT_PRIMARY);
        box.setFont(AppTheme.FONT_BODY);
        box.setFocusPainted(false);
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
    }
}
