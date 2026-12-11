package gui;

import exceptions.InvalidUserDataException;
import gui.state.EscapeRoomContext;
import model.Admin;
import model.Player;
import model.Staff;
import model.User;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

public class LoginFrame extends JFrame {
    private static final String CARD_LOGIN = "LOGIN";
    private static final String CARD_WELCOME = "WELCOME";

    private static final Color BG_DARK = new Color(15, 23, 42);
    private static final Color CARD_BG = new Color(30, 41, 59);
    private static final Color INPUT_BG = new Color(15, 23, 42);
    private static final Color BORDER_COLOR = new Color(71, 85, 105);
    private static final Color ACCENT_AMBER = new Color(245, 158, 11);
    private static final Color ACCENT_AMBER_TEXT = new Color(15, 23, 42);
    private static final Color SECONDARY_BTN_BG = new Color(51, 65, 85);
    private static final Color TEXT_PRIMARY = new Color(248, 250, 252);
    private static final Color TEXT_MUTED = new Color(148, 163, 184);
    private static final Color COLOR_ERROR = new Color(248, 113, 113);
    private static final Color COLOR_SUCCESS = new Color(52, 211, 153);

    private final AuthService authService;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel rootCards = new JPanel(cardLayout);

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel statusLabel;
    private JButton signInButton;

    private JLabel welcomeNameLabel;
    private JLabel welcomeRoleLabel;
    private JLabel welcomeDetailsLabel;
    private JTextField profileFullNameField;
    private JTextField profileEmailField;
    private JTextField profilePhoneField;
    private JLabel roleExtraFieldLabel;
    private JTextField roleExtraTextField;
    private JCheckBox superAdminCheckBox;
    private JLabel welcomeStatusLabel;
    //JSON
    private JTextArea jsonPreviewArea;
    private User activeUser;

    // Main application (created lazily on first successful sign-in, then reused)
    private EscapeRoomContext context;
    private MainFrame mainFrame;

    public LoginFrame(AuthService authService) {
        super("Smart Escape Room - Sign In");
        this.authService = authService;
        initWindow();
    }

    private void initWindow() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(560, 700));
        setSize(620, 780);
        setLocationRelativeTo(null);

        rootCards.setBackground(BG_DARK);
        rootCards.add(buildLoginScreen(), CARD_LOGIN);
        rootCards.add(buildWelcomeScreen(), CARD_WELCOME);

        setContentPane(rootCards);
        getRootPane().setDefaultButton(signInButton);
        cardLayout.show(rootCards, CARD_LOGIN);
    }

    private JPanel buildLoginScreen() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(BG_DARK);
        wrapper.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 5),
                BorderFactory.createEmptyBorder(28, 32, 28, 32)));
        Dimension fixedWidth = new Dimension(360, 0);
        Box.Filler widthStrut = new Box.Filler(fixedWidth, fixedWidth, fixedWidth);
        widthStrut.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(widthStrut);

        JLabel badge = new JLabel("SMART ESCAPE ROOM");
        badge.setFont(new Font("SansSerif", Font.BOLD, 12));
        badge.setForeground(ACCENT_AMBER);
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("Welcome Back");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Sign in to manage rooms, bookings, or start a session.");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        usernameField = new JTextField();
        styleInputField(usernameField);

        passwordField = new JPasswordField();
        styleInputField(passwordField);

        JCheckBox showPasswordCheck = createShowPasswordCheckBox(passwordField);

        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusLabel.setForeground(COLOR_ERROR);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        signInButton = createPrimaryButton("Sign In");
        signInButton.addActionListener(e -> handleSignIn());

        JButton registerButton = createSecondaryButton("Create Player Account");
        registerButton.addActionListener(e -> openRegistrationDialog());

        card.add(badge);
        card.add(Box.createVerticalStrut(6));
        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(24));

        card.add(createFieldLabel("Username"));
        card.add(Box.createVerticalStrut(6));
        card.add(usernameField);
        card.add(Box.createVerticalStrut(14));

        card.add(createFieldLabel("Password"));
        card.add(Box.createVerticalStrut(6));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(8));
        card.add(showPasswordCheck);
        card.add(Box.createVerticalStrut(12));

        card.add(statusLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(signInButton);
        card.add(Box.createVerticalStrut(10));
        card.add(registerButton);
        card.add(Box.createVerticalStrut(20));
        card.add(buildDemoAccountsPanel());

        wrapper.add(card);
        return wrapper;
    }

    private JPanel buildDemoAccountsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(INPUT_BG);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        JLabel hintLabel = new JLabel("Quick-fill demo account:");
        hintLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        hintLabel.setForeground(TEXT_MUTED);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        buttons.setBackground(INPUT_BG);
        buttons.add(createQuickFillButton("Admin", "admin", "admin123"));
        buttons.add(createQuickFillButton("Staff", "staff", "staff123"));
        buttons.add(createQuickFillButton("Player", "player", "player123"));

        panel.add(hintLabel, BorderLayout.NORTH);
        panel.add(buttons, BorderLayout.CENTER);
        return panel;
    }

    private JButton createQuickFillButton(String label, String demoUser, String demoPass) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("SansSerif", Font.BOLD, 11));
        btn.setBackground(SECONDARY_BTN_BG);
        btn.setForeground(TEXT_PRIMARY);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        btn.addActionListener(e -> {
            usernameField.setText(demoUser);
            passwordField.setText(demoPass);
            clearStatus();
        });
        return btn;
    }

    private JPanel buildWelcomeScreen() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(BG_DARK);
        wrapper.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(22, 28, 22, 28)));

        Dimension fixedWidth = new Dimension(460, 0);
        Box.Filler widthStrut = new Box.Filler(fixedWidth, fixedWidth, fixedWidth);
        widthStrut.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(widthStrut);

        welcomeRoleLabel = new JLabel("ROLE");
        welcomeRoleLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        welcomeRoleLabel.setForeground(ACCENT_AMBER);
        welcomeRoleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        welcomeNameLabel = new JLabel("Welcome");
        welcomeNameLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        welcomeNameLabel.setForeground(TEXT_PRIMARY);
        welcomeNameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        welcomeDetailsLabel = new JLabel();
        welcomeDetailsLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        welcomeDetailsLabel.setForeground(TEXT_MUTED);
        welcomeDetailsLabel.setVerticalAlignment(SwingConstants.TOP);
        welcomeDetailsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        profileFullNameField = new JTextField();
        styleCompactInputField(profileFullNameField);
        profileEmailField = new JTextField();
        styleCompactInputField(profileEmailField);
        profilePhoneField = new JTextField();
        styleCompactInputField(profilePhoneField);

        roleExtraFieldLabel = createFieldLabel("Role Detail");
        roleExtraTextField = new JTextField();
        styleCompactInputField(roleExtraTextField);

        superAdminCheckBox = new JCheckBox("Super Admin");
        superAdminCheckBox.setBackground(CARD_BG);
        superAdminCheckBox.setForeground(TEXT_PRIMARY);
        superAdminCheckBox.setFont(new Font("SansSerif", Font.PLAIN, 12));
        superAdminCheckBox.setFocusPainted(false);
        superAdminCheckBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        welcomeStatusLabel = new JLabel(" ");
        welcomeStatusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        welcomeStatusLabel.setForeground(COLOR_SUCCESS);
        welcomeStatusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton saveJsonButton = createPrimaryButton("Save to JSON");
        saveJsonButton.addActionListener(e -> handleSaveToJson());

        JButton readJsonButton = createSecondaryButton("Read from JSON");
        readJsonButton.addActionListener(e -> handleReadFromJson());

        JPanel jsonButtonRow = new JPanel(new GridLayout(1, 2, 10, 0));
        jsonButtonRow.setBackground(CARD_BG);
        jsonButtonRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        jsonButtonRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        jsonButtonRow.add(saveJsonButton);
        jsonButtonRow.add(readJsonButton);

        jsonPreviewArea = new JTextArea(7, 36);
        jsonPreviewArea.setEditable(false);
        jsonPreviewArea.setBackground(INPUT_BG);
        jsonPreviewArea.setForeground(TEXT_PRIMARY);
        jsonPreviewArea.setCaretColor(TEXT_PRIMARY);
        jsonPreviewArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        jsonPreviewArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JScrollPane jsonScrollPane = new JScrollPane(jsonPreviewArea);
        jsonScrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        jsonScrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        jsonScrollPane.setPreferredSize(new Dimension(460, 145));
        jsonScrollPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, 155));

        JButton logoutButton = createSecondaryButton("Log Out");
        logoutButton.addActionListener(e -> handleLogout());

        card.add(welcomeRoleLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(welcomeNameLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(welcomeDetailsLabel);
        card.add(Box.createVerticalStrut(12));

        addCompactLabeledField(card, "Full Name", profileFullNameField);
        addCompactLabeledField(card, "Email", profileEmailField);
        addCompactLabeledField(card, "Phone", profilePhoneField);
        card.add(roleExtraFieldLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(roleExtraTextField);
        card.add(superAdminCheckBox);
        card.add(Box.createVerticalStrut(10));

        card.add(welcomeStatusLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(jsonButtonRow);
        card.add(Box.createVerticalStrut(12));
        card.add(createFieldLabel("Stored JSON Data"));
        card.add(Box.createVerticalStrut(4));
        card.add(jsonScrollPane);
        card.add(Box.createVerticalStrut(12));
        card.add(logoutButton);

        wrapper.add(card);
        return wrapper;
    }

    private void handleSignIn() {
        String username = usernameField.getText(); //JTextfield
        String password = new String(passwordField.getPassword());//JPasswordField

        try {
            authService.authenticate(username, password);
            clearStatus();
            openMainApp();
        } catch (InvalidUserDataException ex) {
            setStatus(ex.getMessage(), true);
        }
    }

    private void openMainApp() {
        if (context == null) {
            context = new EscapeRoomContext(authService);
        }
        if (mainFrame == null) {
            mainFrame = new MainFrame(context, this::returnToLogin);
        }
        passwordField.setText("");
        mainFrame.onUserSignedIn();
        mainFrame.setVisible(true);
        setVisible(false);
    }

    private void returnToLogin() {
        authService.logout();
        if (mainFrame != null) {
            mainFrame.setVisible(false);
        }
        passwordField.setText("");
        clearStatus();
        cardLayout.show(rootCards, CARD_LOGIN);
        setVisible(true);
        usernameField.requestFocusInWindow();
    }

    private void showWelcomeFor(User user) {
        this.activeUser = user;
        refreshWelcomeDetails(user);
        populateProfileFields(user);
        refreshJsonPreview();
        cardLayout.show(rootCards, CARD_WELCOME);
    }

    private void refreshWelcomeDetails(User user) {
        welcomeRoleLabel.setText("SIGNED IN AS " + user.getRole());
        welcomeNameLabel.setText("Hello, " + user.getFullName());

        String extraInfo;
        if (user instanceof Admin) {
            Admin admin = (Admin) user;
            extraInfo = "Super Admin: " + (admin.isSuperAdmin() ? "Yes" : "No");
        } else if (user instanceof Staff) {
            Staff staff = (Staff) user;
            String room = staff.getAssignedRoomId() != null ? staff.getAssignedRoomId() : "Unassigned";
            extraInfo = "Assigned Room: " + room;
        } else if (user instanceof Player) {
            Player player = (Player) user;
            extraInfo = "Sessions Played: " + player.getSessionHistory().size();
        } else {
            extraInfo = "";
        }

        String jsonPath = authService.getUserJsonStorage().getFilePath().toString();
        welcomeDetailsLabel.setText("<html>"
                + "ID: " + escapeHtml(user.getId())
                + " &nbsp;|&nbsp; Username: " + escapeHtml(user.getUsername())
                + " &nbsp;|&nbsp; " + escapeHtml(extraInfo) + "<br>"
                + "JSON File: " + escapeHtml(jsonPath)
                + "</html>");
    }

    private void populateProfileFields(User user) {
        profileFullNameField.setText(user.getFullName());
        profileEmailField.setText(user.getEmail() != null ? user.getEmail() : "");
        profilePhoneField.setText(user.getPhone());

        if (user instanceof Admin) {
            roleExtraFieldLabel.setVisible(false);
            roleExtraTextField.setVisible(false);
            superAdminCheckBox.setVisible(true);
            superAdminCheckBox.setSelected(((Admin) user).isSuperAdmin());
        } else if (user instanceof Staff) {
            superAdminCheckBox.setVisible(false);
            roleExtraFieldLabel.setText("Assigned Room ID");
            roleExtraFieldLabel.setVisible(true);
            roleExtraTextField.setVisible(true);
            String roomId = ((Staff) user).getAssignedRoomId();
            roleExtraTextField.setText(roomId != null ? roomId : "");
        } else if (user instanceof Player) {
            superAdminCheckBox.setVisible(false);
            roleExtraFieldLabel.setText("Add Session ID (optional)");
            roleExtraFieldLabel.setVisible(true);
            roleExtraTextField.setVisible(true);
            roleExtraTextField.setText("");
        } else {
            roleExtraFieldLabel.setVisible(false);
            roleExtraTextField.setVisible(false);
            superAdminCheckBox.setVisible(false);
        }
    }

    private void handleSaveToJson() {
        if (activeUser == null) {
            return;
        }
        try {
            activeUser.updateProfile(
                    profileFullNameField.getText(),
                    profileEmailField.getText(),
                    profilePhoneField.getText());

            if (activeUser instanceof Admin) {
                ((Admin) activeUser).setSuperAdmin(superAdminCheckBox.isSelected());
            } else if (activeUser instanceof Staff) {
                String roomId = roleExtraTextField.getText();
                ((Staff) activeUser).setAssignedRoomId(roomId == null || roomId.isBlank() ? null : roomId.trim());
            } else if (activeUser instanceof Player) {
                String newSessionId = roleExtraTextField.getText();
                if (newSessionId != null && !newSessionId.isBlank()) {
                    ((Player) activeUser).addSessionToHistory(newSessionId);
                    roleExtraTextField.setText("");
                }
            }

            authService.saveCurrentUserToJson();
            refreshWelcomeDetails(activeUser);
            refreshJsonPreview();
            setWelcomeStatus("Saved updated user data to JSON.", false);
        } catch (InvalidUserDataException ex) {
            setWelcomeStatus(ex.getMessage(), true);
        }
    }

    private void handleReadFromJson() {
        if (activeUser == null) {
            return;
        }
        try {
            User reloaded = authService.reloadCurrentUserFromJson();
            refreshWelcomeDetails(reloaded);
            populateProfileFields(reloaded);
            refreshJsonPreview();
            setWelcomeStatus("Loaded user data from JSON file.", false);
        } catch (InvalidUserDataException ex) {
            setWelcomeStatus(ex.getMessage(), true);
        }
    }

    private void refreshJsonPreview() {
        try {
            jsonPreviewArea.setText(authService.getUserJsonStorage().readRawJson());
            jsonPreviewArea.setCaretPosition(0);
        } catch (InvalidUserDataException ex) {
            jsonPreviewArea.setText(ex.getMessage());
        }
    }

    private void setWelcomeStatus(String message, boolean isError) {
        welcomeStatusLabel.setForeground(isError ? COLOR_ERROR : COLOR_SUCCESS);
        welcomeStatusLabel.setText(message);
    }

    private void addCompactLabeledField(JPanel parent, String labelText, JTextField field) {
        parent.add(createFieldLabel(labelText));
        parent.add(Box.createVerticalStrut(3));
        parent.add(field);
        parent.add(Box.createVerticalStrut(8));
    }

    private void styleCompactInputField(JTextField field) {
        styleInputField(field);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        field.setPreferredSize(new Dimension(200, 32));
    }

    private void handleLogout() {
        activeUser = null;
        authService.logout();
        passwordField.setText("");
        clearStatus();
        welcomeStatusLabel.setText(" ");
        cardLayout.show(rootCards, CARD_LOGIN);
        usernameField.requestFocusInWindow();
    }

    private void openRegistrationDialog() {
        JDialog dialog = new JDialog(this, "Create Player Account", true);
        dialog.setResizable(false);
        JPanel card = new JPanel();
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(CARD_BG);
        content.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        Dimension dialogWidth = new Dimension(360, 0);
        Box.Filler widthStrut = new Box.Filler(dialogWidth, dialogWidth, dialogWidth);
        widthStrut.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(widthStrut);

        JTextField regUsername = new JTextField();
        JPasswordField regPassword = new JPasswordField();
        JTextField regFullName = new JTextField();
        JTextField regEmail = new JTextField();
        JTextField regPhone = new JTextField();
        JPasswordField regConfirmPassword = new JPasswordField();

        styleInputField(regUsername);
        styleInputField(regPassword);
        styleInputField(regFullName);
        styleInputField(regEmail);
        styleInputField(regPhone);
        styleInputField(regConfirmPassword);

        JLabel dialogError = new JLabel(" ");
        dialogError.setFont(new Font("SansSerif", Font.PLAIN, 12));
        dialogError.setForeground(COLOR_ERROR);
        dialogError.setAlignmentX(Component.LEFT_ALIGNMENT);

        addLabeledField(content, "Username", regUsername);
        addLabeledField(content, "Full Name", regFullName);
        addLabeledField(content, "Email", regEmail);
        addLabeledField(content, "Phone", regPhone);
        addLabeledField(content, "Password", regPassword);
        addLabeledField(content, "Confirm Password", regConfirmPassword);

        JCheckBox showPasswordCheck = createShowPasswordCheckBox(regPassword, regConfirmPassword);
        content.add(showPasswordCheck);
        content.add(Box.createVerticalStrut(10));

        JButton createBtn = createPrimaryButton("Register");
        createBtn.addActionListener(e -> {
            String password = new String(regPassword.getPassword());
            String confirmPassword = new String(regConfirmPassword.getPassword());
            if (!password.equals(confirmPassword)) {
                dialogError.setText("Passwords do not match.");
                return;
            }

            try {
                Player created = authService.registerPlayer(
                        regUsername.getText(),
                        password,
                        regFullName.getText(),
                        regEmail.getText(),
                        regPhone.getText());
                usernameField.setText(created.getUsername());
                passwordField.setText("");
                setStatus("Account created for '" + created.getUsername() + "'. You can sign in now.", false);
                dialog.dispose();
            } catch (InvalidUserDataException ex) {
                dialogError.setText(ex.getMessage());
            }
        });

        content.add(dialogError);
        content.add(Box.createVerticalStrut(12));
        content.add(createBtn);
        dialog.setContentPane(content);
        dialog.getRootPane().setDefaultButton(createBtn);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void addLabeledField(JPanel parent, String labelText, JTextField field) {
        parent.add(createFieldLabel(labelText));
        parent.add(Box.createVerticalStrut(4));
        parent.add(field);
        parent.add(Box.createVerticalStrut(10));
    }

    private JCheckBox createShowPasswordCheckBox(JPasswordField... targetFields) {
        char[] defaultEchoChars = new char[targetFields.length];
        for (int i = 0; i < targetFields.length; i++) {
            defaultEchoChars[i] = targetFields[i].getEchoChar();
        }
        JCheckBox checkBox = new JCheckBox("Show password");
        checkBox.setBackground(CARD_BG);
        checkBox.setForeground(TEXT_MUTED);
        checkBox.setFont(new Font("SansSerif", Font.PLAIN, 12));
        checkBox.setFocusPainted(false);
        checkBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        checkBox.addActionListener(e -> {
            boolean show = checkBox.isSelected();
            for (int i = 0; i < targetFields.length; i++) {
                targetFields[i].setEchoChar(show ? (char) 0 : defaultEchoChars[i]);
            }
        });
        return checkBox;
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(TEXT_PRIMARY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private void styleInputField(JTextField field) {
        field.setBackground(INPUT_BG);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        field.setPreferredSize(new Dimension(200, 36));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        Border line = BorderFactory.createLineBorder(BORDER_COLOR, 1);
        Border padding = BorderFactory.createEmptyBorder(6, 10, 6, 10);
        field.setBorder(BorderFactory.createCompoundBorder(line, padding));
    }

    private JButton createPrimaryButton(String text) {
        return createStyledButton(text, ACCENT_AMBER, ACCENT_AMBER_TEXT, 14, 40);
    }

    private JButton createSecondaryButton(String text) {
        return createStyledButton(text, SECONDARY_BTN_BG, TEXT_PRIMARY, 13, 38);
    }

    private JButton createStyledButton(String text, Color background, Color foreground, int fontSize, int height) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, fontSize));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        button.setPreferredSize(new Dimension(200, height));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        return button;
    }

    private void setStatus(String message, boolean isError) {
        statusLabel.setForeground(isError ? COLOR_ERROR : COLOR_SUCCESS);
        statusLabel.setText(message);
    }

    private void clearStatus() {
        statusLabel.setText(" ");
    }

    private static String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing look and feel
        }

        SwingUtilities.invokeLater(() -> {
            AuthService service = new AuthService();
            LoginFrame frame = new LoginFrame(service);
            frame.setVisible(true);
        });
    }
}
