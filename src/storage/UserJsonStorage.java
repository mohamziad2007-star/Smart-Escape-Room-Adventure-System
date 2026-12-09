package storage;

import enums.Role;
import exceptions.InvalidUserDataException;
import model.Admin;
import model.Player;
import model.Staff;
import model.User;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class UserJsonStorage {
    public static final Path DEFAULT_FILE_PATH = Paths.get("data", "current_user.json");

    private static final Set<String> STANDARD_KEYS = new HashSet<>(Arrays.asList(
            "id", "username", "role", "fullName", "email", "phone",
            "signedInAt", "updatedAt", "superAdmin", "assignedRoomId", "sessionHistory"));

    private final Path filePath;

    public UserJsonStorage() {
        this(DEFAULT_FILE_PATH);
    }

    public UserJsonStorage(Path filePath) {
        if (filePath == null) {
            throw new InvalidUserDataException("JSON file path must not be null.");
        }
        this.filePath = filePath;
    }

    public Path getFilePath() {
        return filePath;
    }

    public boolean exists() {
        return Files.exists(filePath);
    }

    public void saveSignedInUser(User user) {
        saveUserInternal(user, true);
    }

    public void saveUser(User user) {
        saveUserInternal(user, false);
    }

    private void saveUserInternal(User user, boolean freshSignIn) {
        if (user == null) {
            throw new InvalidUserDataException("User must not be null.");
        }

        String now = LocalDateTime.now().toString();
        String signedInAt = now;
        Map<String, Object> customFields = new LinkedHashMap<>();

        if (!freshSignIn && exists()) {
            Map<String, Object> existing = readData();
            String existingUsername = asString(existing.get("username"));
            if (existingUsername != null && existingUsername.equalsIgnoreCase(user.getUsername())) {
                String existingSignedInAt = asString(existing.get("signedInAt"));
                if (existingSignedInAt != null && !existingSignedInAt.isBlank()) {
                    signedInAt = existingSignedInAt;
                }
                for (Map.Entry<String, Object> entry : existing.entrySet()) {
                    if (!STANDARD_KEYS.contains(entry.getKey())) {
                        customFields.put(entry.getKey(), entry.getValue());
                    }
                }
            }
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("id", user.getId());
        payload.put("username", user.getUsername());
        payload.put("role", user.getRole().name());
        payload.put("fullName", user.getFullName());
        payload.put("email", user.getEmail());
        payload.put("phone", user.getPhone());
        payload.put("signedInAt", signedInAt);
        payload.put("updatedAt", now);

        if (user instanceof Admin) {
            payload.put("superAdmin", ((Admin) user).isSuperAdmin());
        } else if (user instanceof Staff) {
            payload.put("assignedRoomId", ((Staff) user).getAssignedRoomId());
        } else if (user instanceof Player) {
            payload.put("sessionHistory", new ArrayList<>(((Player) user).getSessionHistory()));
        }

        payload.putAll(customFields);
        writeData(payload);
    }

    public Map<String, Object> readData() {
        return SimpleJson.parseObject(readRawJson());
    }

    public void writeData(Map<String, Object> data) {
        if (data == null) {
            throw new InvalidUserDataException("JSON data map must not be null.");
        }
        writeRawJson(SimpleJson.toJson(data));
    }

    public Object readField(String key) {
        if (key == null || key.trim().isEmpty()) {
            throw new InvalidUserDataException("Field key must not be blank.");
        }
        return readData().get(key);
    }

    public void writeField(String key, Object value) {
        if (key == null || key.trim().isEmpty()) {
            throw new InvalidUserDataException("Field key must not be blank.");
        }
        Map<String, Object> data = exists() ? readData() : new LinkedHashMap<>();
        data.put(key, value);
        data.put("updatedAt", LocalDateTime.now().toString());
        writeData(data);
    }

    public String readRawJson() {
        if (!exists()) {
            throw new InvalidUserDataException("User JSON file does not exist: " + filePath.toAbsolutePath());
        }
        try {
            return Files.readString(filePath, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new InvalidUserDataException("Failed to read user JSON file: " + ex.getMessage());
        }
    }

    public void writeRawJson(String jsonContent) {
        if (jsonContent == null || jsonContent.trim().isEmpty()) {
            throw new InvalidUserDataException("JSON content must not be blank.");
        }
        try {
            Path parent = filePath.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(filePath, jsonContent, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new InvalidUserDataException("Failed to write user JSON file: " + ex.getMessage());
        }
    }

    public User loadUser(String password) {
        Map<String, Object> data = readData();
        String id = requireString(data, "id");
        String username = requireString(data, "username");
        String fullName = requireString(data, "fullName");
        String email = asString(data.get("email"));
        String phone = requireString(data, "phone");
        Role role = parseRole(requireString(data, "role"));

        switch (role) {
            case ADMIN:
                return new Admin(id, username, password, fullName, email, phone, asBoolean(data.get("superAdmin")));
            case STAFF:
                return new Staff(id, username, password, fullName, email, phone, asString(data.get("assignedRoomId")));
            case PLAYER:
                return new Player(id, username, password, fullName, email, phone,
                        asStringList(data.get("sessionHistory")));
            default:
                throw new InvalidUserDataException("Unsupported role in JSON: " + role);
        }
    }

    public void applyJsonToUser(User user) {
        if (user == null) {
            throw new InvalidUserDataException("User must not be null.");
        }
        Map<String, Object> data = readData();

        String jsonUsername = asString(data.get("username"));
        if (jsonUsername != null && !jsonUsername.equalsIgnoreCase(user.getUsername())) {
            throw new InvalidUserDataException(
                    "JSON file belongs to '" + jsonUsername + "', not '" + user.getUsername() + "'.");
        }

        String fullName = requireString(data, "fullName");
        String email = asString(data.get("email"));
        String phone = requireString(data, "phone");
        user.updateProfile(fullName, email, phone);

        if (user instanceof Admin && data.containsKey("superAdmin")) {
            ((Admin) user).setSuperAdmin(asBoolean(data.get("superAdmin")));
        } else if (user instanceof Staff && data.containsKey("assignedRoomId")) {
            String roomId = asString(data.get("assignedRoomId"));
            ((Staff) user).setAssignedRoomId(roomId == null || roomId.isBlank() ? null : roomId.trim());
        } else if (user instanceof Player && data.containsKey("sessionHistory")) {
            ((Player) user).setSessionHistory(asStringList(data.get("sessionHistory")));
        }
    }

    private static Role parseRole(String rawRole) {
        try {
            return Role.valueOf(rawRole.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new InvalidUserDataException("Invalid role in JSON: " + rawRole);
        }
    }

    private static String requireString(Map<String, Object> data, String key) {
        String value = asString(data.get(key));
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidUserDataException("Missing or blank JSON field '" + key + "'.");
        }
        return value;
    }

    private static String asString(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private static boolean asBoolean(Object value) {
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        if (value instanceof String) {
            return Boolean.parseBoolean((String) value);
        }
        return false;
    }

    private static List<String> asStringList(Object value) {
        List<String> result = new ArrayList<>();
        if (value instanceof List<?>) {
            for (Object item : (List<?>) value) {
                if (item != null) {
                    result.add(String.valueOf(item));
                }
            }
        }
        return result;
    }
}
