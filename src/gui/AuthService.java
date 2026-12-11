package gui;

import exceptions.InvalidUserDataException;
import model.Admin;
import model.Player;
import model.Staff;
import model.User;
import storage.UserJsonStorage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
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
        registerUser(new Player(
                "P-002", "elena", "elena123",
                "Elena Vance", "elena@escaperoom.com", "01000000004"
        ));
        registerUser(new Player(
                "P-003", "marcus", "marcus123",
                "Marcus Chen", "marcus@escaperoom.com", "01000000005"
        ));
        registerUser(new Player(
                "P-004", "nadia", "nadia123",
                "Nadia Sterling", "nadia@escaperoom.com", "01000000006"
        ));
        registerUser(new Player(
                "P-005", "liam", "liam123",
                "Liam Cross", "liam@escaperoom.com", "01000000007"
        ));
        registerUser(new Player(
                "P-006", "aria", "aria123",
                "Aria Vance", "aria@escaperoom.com", "01000000008"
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

    public User authenticate(String usernameOrId, String password) {
        if (usernameOrId == null || usernameOrId.trim().isEmpty()) {
            throw new InvalidUserDataException("Please enter your username or user ID.");
        }
        if (password == null || password.isEmpty()) {
            throw new InvalidUserDataException("Please enter your password.");
        }

        String trimmed = usernameOrId.trim();
        User user = usersByUsername.get(normalizeUsername(trimmed));
        if (user == null) {
            user = findUserById(trimmed);
        }
        if (user == null || !user.checkPassword(password)) {
            throw new InvalidUserDataException("Invalid username/ID or password.");
        }
        this.currentUser = user;
        userJsonStorage.saveSignedInUser(user);
        return user;
    }

    public User findUserById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        String target = id.trim();
        for (User user : usersByUsername.values()) {
            if (user.getId().equalsIgnoreCase(target)) {
                return user;
            }
        }
        return null;
    }

    public List<User> getAllUsers() {
        return Collections.unmodifiableList(new ArrayList<>(usersByUsername.values()));
    }

    public List<Player> getAllPlayers() {
        List<Player> players = new ArrayList<>();
        for (User user : usersByUsername.values()) {
            if (user instanceof Player) {
                players.add((Player) user);
            }
        }
        return Collections.unmodifiableList(players);
    }

    public void deleteUser(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new InvalidUserDataException("Username must not be blank.");
        }
        String key = normalizeUsername(username);
        User target = usersByUsername.get(key);
        if (target == null) {
            throw new InvalidUserDataException("User '" + username + "' not found.");
        }
        if (currentUser != null && currentUser.getUsername().equalsIgnoreCase(target.getUsername())) {
            throw new InvalidUserDataException("You cannot delete the currently signed-in account.");
        }
        usersByUsername.remove(key);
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
