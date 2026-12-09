package gui;

import exceptions.InvalidUserDataException;
import model.Admin;
import model.Player;
import model.Staff;
import model.User;
import storage.UserJsonStorage;

import java.util.LinkedHashMap;
import java.util.Map;


public class AuthService {
    private final Map<String, User> usersByUsername = new LinkedHashMap<>();
    private final UserJsonStorage userJsonStorage;
    private User currentUser;
    private int nextPlayerNumber = 100;

    public AuthService() {
        this(new UserJsonStorage());
    }

    public AuthService(UserJsonStorage userJsonStorage) {
        if (userJsonStorage == null) {
            throw new InvalidUserDataException("UserJsonStorage must not be null.");
        }
        this.userJsonStorage = userJsonStorage;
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
        this.currentUser = user;
        userJsonStorage.saveSignedInUser(user);
        return user;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public UserJsonStorage getUserJsonStorage() {
        return userJsonStorage;
    }

    public void saveCurrentUserToJson() {
        if (currentUser == null) {
            throw new InvalidUserDataException("No user is currently signed in.");
        }
        userJsonStorage.saveUser(currentUser);
    }

    public User reloadCurrentUserFromJson() {
        if (currentUser == null) {
            throw new InvalidUserDataException("No user is currently signed in.");
        }
        userJsonStorage.applyJsonToUser(currentUser);
        return currentUser;
    }

    public void logout() {
        this.currentUser = null;
    }

    private static String normalizeUsername(String username) {
        return username.trim().toLowerCase();
    }
}
