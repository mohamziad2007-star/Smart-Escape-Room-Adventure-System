package gui;

import exceptions.InvalidUserDataException;
import model.Admin;
import model.Player;
import model.Staff;
import model.User;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * In-memory authentication and player registration service for the Swing UI.
 */
public class AuthService {
    private final Map<String, User> usersByUsername = new LinkedHashMap<>();
    private int nextPlayerNumber = 100;

    public AuthService() {
        seedDemoUsers();
    }

    private void seedDemoUsers() {
        registerUser(new Admin(
                "A-001", "admin", "admin123",
                "System Administrator", "admin@escaperoom.com", "01000000001", true
        ));
        registerUser(new Staff(
                "S-001", "staff", "staff123",
                "Game Master", "staff@escaperoom.com", "01000000002", "R-101"
        ));
        registerUser(new Player(
                "P-001", "player", "player123",
                "Alex Mercer", "alex@escaperoom.com", "01000000003"
        ));
    }

    public void registerUser(User user) {
        if (user == null) {
            throw new InvalidUserDataException("User must not be null.");
        }
        String key = normalizeUsername(user.getUsername());
        if (usersByUsername.containsKey(key)) {
            throw new InvalidUserDataException("Username '" + user.getUsername() + "' is already taken.");
        }
        usersByUsername.put(key, user);
    }

    public Player registerPlayer(String username, String password, String fullName, String email, String phone) {
        if (username == null || username.trim().isEmpty()) {
            throw new InvalidUserDataException("Username must not be blank.");
        }
        String key = normalizeUsername(username);
        if (usersByUsername.containsKey(key)) {
            throw new InvalidUserDataException("Username '" + username.trim() + "' is already taken.");
        }

        String id = "P-" + (++nextPlayerNumber);
        Player player = new Player(id, username, password, fullName, email, phone);
        usersByUsername.put(key, player);
        return player;
    }

    public User authenticate(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            throw new InvalidUserDataException("Please enter your username.");
        }
        if (password == null || password.isEmpty()) {
            throw new InvalidUserDataException("Please enter your password.");
        }

        User user = usersByUsername.get(normalizeUsername(username));
        if (user == null || !user.checkPassword(password)) {
            throw new InvalidUserDataException("Invalid username or password.");
        }
        return user;
    }

    private static String normalizeUsername(String username) {
        return username.trim().toLowerCase();
    }
}
