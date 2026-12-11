package gui.panels;

import exceptions.InvalidUserDataException;
import gui.AuthService;
import gui.components.BadgeLabel;
import gui.components.RoundedButton;
import gui.components.RoundedPasswordField;
import gui.components.RoundedPanel;
import gui.components.RoundedTextField;
import gui.state.EscapeRoomContext;
import gui.theme.AppTheme;
import model.Admin;
import model.Player;
import model.Staff;
import model.User;

import javax.swing.*;
import java.awt.*;

/**
 * User Profile &amp; Account screen with immutable User ID, editable profile details,
 * password change, live JSON persistence ({@code data/current_user.json}), and logout.
 */
public class ProfilePanel extends JPanel {
    private final EscapeRoomContext context;
    private final Runnable onLogout;

    private final JLabel displayNameLabel = AppTheme.label("User", AppTheme.FONT_TITLE, AppTheme.TEXT_PRIMARY);
    private final BadgeLabel roleBadge = new BadgeLabel("ROLE", AppTheme.ACCENT_PURPLE);
    private final JLabel extraInfoLabel = AppTheme.label("-", AppTheme.FONT_BODY, AppTheme.ACCENT_CYAN);

    private final RoundedTextField userIdField = new RoundedTextField();
    private final RoundedTextField usernameField = new RoundedTextField();
    private final RoundedTextField fullNameField = new RoundedTextField("Full name");
    private final RoundedTextField emailField = new RoundedTextField("Email (optional)");
    private final RoundedTextField phoneField = new RoundedTextField("Phone");
    private final RoundedTextField staffRoomField = new RoundedTextField("Assigned Room ID");
    private final JLabel staffRoomLabel = AppTheme.label("Assigned Room ID", AppTheme.FONT_SMALL_BOLD, AppTheme.TEXT_SECONDARY);

    private final RoundedPasswordField currentPassField = new RoundedPasswordField("Current password");
    private final RoundedPasswordField newPassField = new RoundedPasswordField("New password");
    private final JTextArea jsonPreviewArea = new JTextArea(12, 34);
    private final JLabel statusLabel = AppTheme.label(" ", AppTheme.FONT_BODY_BOLD, AppTheme.COLOR_SUCCESS);

    public ProfilePanel(EscapeRoomContext context, Runnable onLogout) {
        this.context = context;
        this.onLogout = onLogout;

        setLayout(new BorderLayout(0, 16));
        setBackground(AppTheme.BG_PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(buildIdentityHeader(), BorderLayout.NORTH);
        add(buildMainGrid(), BorderLayout.CENTER);

        refreshProfile();
    }

    private JPanel buildIdentityHeader() {
        RoundedPanel card = new RoundedPanel(14, AppTheme.BG_CARD, AppTheme.ACCENT_PURPLE);
        card.setTopAccentColor(AppTheme.ACCENT_PURPLE);
        card.setLayout(new BorderLayout(16, 0));
        card.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.add(displayNameLabel);
        row.add(roleBadge);

        extraInfoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(row);
        left.add(Box.createVerticalStrut(4));
        left.add(extraInfoLabel);

        RoundedButton logoutBtn = new RoundedButton("Log Out", RoundedButton.Style.DANGER);
        logoutBtn.setPreferredSize(new Dimension(120, 38));
        logoutBtn.addActionListener(e -> {
            if (onLogout != null) {
                onLogout.run();
            }
        });

        card.add(left, BorderLayout.CENTER);
        card.add(logoutBtn, BorderLayout.EAST);
        return card;
    }

    private JComponent buildMainGrid() {
        JPanel grid = new JPanel(new GridLayout(1, 2, 16, 0));
        grid.setOpaque(false);

        // Left: Personal Information & Password
        RoundedPanel editCard = new RoundedPanel(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
        editCard.setLayout(new BoxLayout(editCard, BoxLayout.Y_AXIS));
        editCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        userIdField.setEditable(false);
        userIdField.setEnabled(false);
        usernameField.setEditable(false);
        usernameField.setEnabled(false);

        editCard.add(AppTheme.label("Account & Personal Information", AppTheme.FONT_SECTION, AppTheme.TEXT_PRIMARY));
        editCard.add(Box.createVerticalStrut(12));
        addRow(editCard, "User ID (Read-Only)", userIdField);
        addRow(editCard, "Username (Read-Only)", usernameField);
        addRow(editCard, "Full Name *", fullNameField);
        addRow(editCard, "Email", emailField);
        addRow(editCard, "Phone *", phoneField);

        staffRoomLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        staffRoomField.setAlignmentX(Component.LEFT_ALIGNMENT);
        staffRoomField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        editCard.add(staffRoomLabel);
        editCard.add(Box.createVerticalStrut(4));
        editCard.add(staffRoomField);
        editCard.add(Box.createVerticalStrut(10));

        RoundedButton saveBtn = new RoundedButton("Save Changes", RoundedButton.Style.PRIMARY);
        saveBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        saveBtn.addActionListener(e -> handleSaveProfile());
        editCard.add(saveBtn);

        editCard.add(Box.createVerticalStrut(18));
        editCard.add(AppTheme.label("Security — Change Password", AppTheme.FONT_SECTION, AppTheme.TEXT_PRIMARY));
        editCard.add(Box.createVerticalStrut(10));
        addRow(editCard, "Current Password", currentPassField);
        addRow(editCard, "New Password", newPassField);

        RoundedButton changePassBtn = new RoundedButton("Update Password", RoundedButton.Style.CYAN);
        changePassBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        changePassBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        changePassBtn.addActionListener(e -> handleChangePassword());
        editCard.add(changePassBtn);
        editCard.add(Box.createVerticalStrut(10));
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        editCard.add(statusLabel);

        // Right: Live JSON Storage Viewer
        RoundedPanel jsonCard = new RoundedPanel(14, AppTheme.BG_CARD, AppTheme.BORDER_SUBTLE);
        jsonCard.setLayout(new BorderLayout(0, 10));
        jsonCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel jsonHeader = new JPanel(new BorderLayout());
        jsonHeader.setOpaque(false);
        jsonHeader.add(AppTheme.label("User JSON Storage (data/current_user.json)", AppTheme.FONT_SECTION, AppTheme.TEXT_PRIMARY), BorderLayout.WEST);

        RoundedButton reloadJsonBtn = new RoundedButton("Read from JSON", RoundedButton.Style.SECONDARY);
        reloadJsonBtn.addActionListener(e -> handleReloadJson());
        jsonHeader.add(reloadJsonBtn, BorderLayout.EAST);

        jsonPreviewArea.setEditable(false);
        jsonPreviewArea.setBackground(AppTheme.BG_INPUT);
        jsonPreviewArea.setForeground(AppTheme.ACCENT_CYAN);
        jsonPreviewArea.setFont(AppTheme.FONT_MONO);
        jsonPreviewArea.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        jsonCard.add(jsonHeader, BorderLayout.NORTH);
        jsonCard.add(AppTheme.wrapScroll(jsonPreviewArea), BorderLayout.CENTER);

        grid.add(AppTheme.wrapTransparentScroll(editCard));
        grid.add(jsonCard);
        return grid;
    }

    public void refreshProfile() {
        User user = context.getAuthService().getCurrentUser();
        if (user == null) {
            return;
        }
        displayNameLabel.setText(user.getFullName());
        roleBadge.setBadge(user.getRole().name(), AppTheme.roleColor(user.getRole()));

        if (user instanceof Admin) {
            extraInfoLabel.setText("Super Admin: " + (((Admin) user).isSuperAdmin() ? "Yes" : "No"));
            staffRoomLabel.setVisible(false);
            staffRoomField.setVisible(false);
        } else if (user instanceof Staff) {
            String roomId = ((Staff) user).getAssignedRoomId();
            extraInfoLabel.setText("Assigned Room: " + (roomId != null ? roomId : "Unassigned"));
            staffRoomLabel.setVisible(true);
            staffRoomField.setVisible(true);
            staffRoomField.setText(roomId != null ? roomId : "");
        } else if (user instanceof Player) {
            extraInfoLabel.setText("Sessions Recorded: " + ((Player) user).getSessionHistory().size());
            staffRoomLabel.setVisible(false);
            staffRoomField.setVisible(false);
        }

        userIdField.setText(user.getId());
        usernameField.setText(user.getUsername());
        fullNameField.setText(user.getFullName());
        emailField.setText(user.getEmail() != null ? user.getEmail() : "");
        phoneField.setText(user.getPhone());

        refreshJsonPreview();
    }

    private void handleSaveProfile() {
        AuthService auth = context.getAuthService();
        User user = auth.getCurrentUser();
        if (user == null) {
            return;
        }
        try {
            user.updateProfile(fullNameField.getText(), emailField.getText(), phoneField.getText());
            if (user instanceof Staff) {
                String roomId = staffRoomField.getText();
                ((Staff) user).setAssignedRoomId(roomId == null || roomId.isBlank() ? null : roomId.trim());
            }
            auth.saveCurrentUserToJson();
            refreshProfile();
            context.log("Updated profile for " + user.getFullName());
            context.notifyChanged();
            setStatus("Profile changes saved and synced to JSON.", false);
        } catch (InvalidUserDataException ex) {
            setStatus(ex.getMessage(), true);
        }
    }

    private void handleChangePassword() {
        AuthService auth = context.getAuthService();
        User user = auth.getCurrentUser();
        if (user == null) {
            return;
        }
        try {
            user.changePassword(new String(currentPassField.getPassword()), new String(newPassField.getPassword()));
            currentPassField.setText("");
            newPassField.setText("");
            auth.saveCurrentUserToJson();
            setStatus("Password updated successfully.", false);
        } catch (InvalidUserDataException ex) {
            setStatus(ex.getMessage(), true);
        }
    }

    private void handleReloadJson() {
        try {
            context.getAuthService().reloadCurrentUserFromJson();
            refreshProfile();
            context.notifyChanged();
            setStatus("Reloaded user profile from JSON file.", false);
        } catch (InvalidUserDataException ex) {
            setStatus(ex.getMessage(), true);
        }
    }

    private void refreshJsonPreview() {
        try {
            jsonPreviewArea.setText(context.getAuthService().getUserJsonStorage().readRawJson());
            jsonPreviewArea.setCaretPosition(0);
        } catch (InvalidUserDataException ex) {
            jsonPreviewArea.setText(ex.getMessage());
        }
    }

    private void setStatus(String message, boolean isError) {
        statusLabel.setForeground(isError ? AppTheme.COLOR_ERROR : AppTheme.COLOR_SUCCESS);
        statusLabel.setText(message);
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
}
