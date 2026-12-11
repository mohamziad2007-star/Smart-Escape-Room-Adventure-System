package gui.state;

import enums.BookingStatus;
import enums.Difficulty;
import enums.PuzzleStatus;
import enums.SessionStatus;
import exceptions.InvalidUserDataException;
import gui.AuthService;
import model.Booking;
import model.Clue;
import model.GameSession;
import model.Player;
import model.Puzzle;
import model.PuzzleProgress;
import model.Room;
import model.Team;
import model.User;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Shared GUI state registry coordinating existing backend domain objects
 * ({@link Room}, {@link Puzzle}, {@link Team}, {@link Booking}, {@link GameSession},
 * {@link PuzzleProgress}, and {@link AuthService}).
 */
public class EscapeRoomContext {

    public static final class SessionRecord {
        private final GameSession session;
        private Room room;
        private Team team;
        private Booking booking;

        public SessionRecord(GameSession session, Room room, Team team, Booking booking) {
            this.session = session;
            this.room = room;
            this.team = team;
            this.booking = booking;
        }

        public GameSession getSession() {
            return session;
        }

        public Room getRoom() {
            return room;
        }

        public void setRoom(Room room) {
            this.room = room;
        }

        public Team getTeam() {
            return team;
        }

        public void setTeam(Team team) {
            this.team = team;
        }

        public Booking getBooking() {
            return booking;
        }

        public void setBooking(Booking booking) {
            this.booking = booking;
        }

        public long getCompletionSeconds() {
            if (session.getStartTime() != null && session.getEndTime() != null) {
                return Math.max(1, Duration.between(session.getStartTime(), session.getEndTime()).getSeconds());
            }
            if (booking != null) {
                return Math.max(1, Duration.between(booking.getStartTime(), booking.getEndTime()).getSeconds());
            }
            return session.getMaxDurationMinutes() * 60L;
        }
    }

    private final AuthService authService;
    private final List<Room> rooms = new ArrayList<>();
    private final List<Team> teams = new ArrayList<>();
    private final List<SessionRecord> sessions = new ArrayList<>();

    // Supplemental GUI metadata for Room fields not present on model.Room
    private final Map<String, String> roomDescriptions = new LinkedHashMap<>();
    private final Map<String, Boolean> roomAvailability = new LinkedHashMap<>();
    private final List<String> activityLog = new ArrayList<>();
    private final List<Runnable> changeListeners = new ArrayList<>();

    private SessionRecord activeSessionRecord;
    private boolean soundEffectsEnabled = true;
    private boolean autoAdvancePuzzles = true;
    private int nextRoomNumber = 105;
    private int nextPuzzleNumber = 500;
    private int nextTeamNumber = 104;
    private int nextSessionNumber = 200;

    public EscapeRoomContext(AuthService authService) {
        if (authService == null) {
            throw new InvalidUserDataException("AuthService must not be null.");
        }
        this.authService = authService;
        seedInitialWorld();
    }

    private void seedInitialWorld() {
        // Seed Escape Rooms & ordered Puzzles with Clues
        Room alchemist = new Room("R-101", "The Alchemist's Vault", "Medieval Mystery", Difficulty.EASY, 30, 1, 4, 25.0);
        roomDescriptions.put(alchemist.getRoomId(), "Uncover forgotten transmutation formulas hidden inside a candlelit medieval laboratory.");
        roomAvailability.put(alchemist.getRoomId(), Boolean.TRUE);
        Puzzle p1 = new Puzzle("PZ-101", "The Coded Potion Shelf",
                "Four glass vials sit before a brass lock. A torn ledger reads: 'Blue is twice Red. Green is Blue plus one. Red equals the number of candles on the desk (3).' Enter the values as Red-Blue-Green (e.g. 1-2-3).",
                Difficulty.EASY, "3-6-7", 1);
        p1.addClue(new Clue("CL-101-1", "The ledger directly states Red = 3.", 1, 30));
        p1.addClue(new Clue("CL-101-2", "Double Red for Blue (6), then add 1 for Green (7).", 2, 60));
        Puzzle p2 = new Puzzle("PZ-102", "The Brass Emblem",
                "Carved onto the exit chest: 'I have cities, but no houses; mountains, but no trees; and water, but no fish.' What am I?",
                Difficulty.EASY, "map", 2);
        p2.addClue(new Clue("CL-102-1", "Travelers unfold it to navigate unfamiliar lands.", 1, 30));
        alchemist.addPuzzle(p1);
        alchemist.addPuzzle(p2);

        Room clockwork = new Room("R-102", "Chronos Clockwork Lab", "Steampunk Heist", Difficulty.MEDIUM, 45, 2, 5, 35.0);
        roomDescriptions.put(clockwork.getRoomId(), "Synchronize brass pendulums and decode steam-powered mechanisms before the vault seals.");
        roomAvailability.put(clockwork.getRoomId(), Boolean.TRUE);
        Puzzle p3 = new Puzzle("PZ-201", "Synchronized Gears",
                "Gear A advances 15 minutes per turn and starts at 12:00. After 3 turns, Gear A reads 12:45. How many total minutes did Gear A advance?",
                Difficulty.MEDIUM, "45", 1);
        p3.addClue(new Clue("CL-201-1", "Multiply 15 minutes by 3 turns.", 1, 45));
        Puzzle p4 = new Puzzle("PZ-202", "Frequency Lock",
                "Three dials show prime numbers in order: 7, 11, 13, ?. Enter the next prime number to release the main bolt.",
                Difficulty.MEDIUM, "17", 2);
        p4.addClue(new Clue("CL-202-1", "Check the next odd number after 13 that is not divisible by 3 or 5.", 1, 45));
        Puzzle p5 = new Puzzle("PZ-203", "Master Override Word",
                "Unscramble the brass letters found on the turbine core: 'T S A E M'.",
                Difficulty.MEDIUM, "steam", 3);
        p5.addClue(new Clue("CL-203-1", "It powers every engine in this steampunk chamber.", 1, 60));
        clockwork.addPuzzle(p3);
        clockwork.addPuzzle(p4);
        clockwork.addPuzzle(p5);

        Room pharaoh = new Room("R-103", "Pharaoh's Shadow Tomb", "Ancient Egypt", Difficulty.HARD, 60, 2, 6, 45.0);
        roomDescriptions.put(pharaoh.getRoomId(), "Navigate obsidian corridors and decipher royal cartouches to escape the cursed sarcophagus chamber.");
        roomAvailability.put(pharaoh.getRoomId(), Boolean.TRUE);
        Puzzle p6 = new Puzzle("PZ-301", "The Scarab Cipher",
                "Shift every letter of 'SUN' backward by 2 in the alphabet, then reverse the 3-letter result.",
                Difficulty.HARD, "LSQ", 1);
        p6.addClue(new Clue("CL-301-1", "S-2=Q, U-2=S, N-2=L -> QSL, then reverse it.", 1, 60));
        Puzzle p7 = new Puzzle("PZ-302", "Scales of Anubis",
                "Four gold weights balance the pedestal: 12g, 24g, 48g, ?. Enter the next weight in the geometric sequence.",
                Difficulty.HARD, "96", 2);
        p7.addClue(new Clue("CL-302-1", "Each weight doubles the previous one.", 1, 60));
        Puzzle p8 = new Puzzle("PZ-303", "Seal of Eternity",
                "What single 4-digit year did Howard Carter discover Tutankhamun's tomb?",
                Difficulty.HARD, "1922", 3);
        p8.addClue(new Clue("CL-303-1", "Early 1920s, specifically November 1922.", 1, 90));
        pharaoh.addPuzzle(p6);
        pharaoh.addPuzzle(p7);
        pharaoh.addPuzzle(p8);

        Room cyber = new Room("R-104", "Neon Nexus Server", "Cyberpunk Thriller", Difficulty.MEDIUM, 40, 1, 4, 38.0);
        roomDescriptions.put(cyber.getRoomId(), "Breach an isolated quantum mainframe and neutralize the lockdown protocol in 40 minutes.");
        roomAvailability.put(cyber.getRoomId(), Boolean.TRUE);
        Puzzle p9 = new Puzzle("PZ-401", "Binary Port",
                "Convert the binary port identifier '10101' to decimal to open firewall gate 1.",
                Difficulty.MEDIUM, "21", 1);
        p9.addClue(new Clue("CL-401-1", "16 + 0 + 4 + 0 + 1 = ?", 1, 45));
        Puzzle p10 = new Puzzle("PZ-402", "Hex Checksum",
                "Convert hexadecimal '2F' into decimal to complete the root override.",
                Difficulty.MEDIUM, "47", 2);
        p10.addClue(new Clue("CL-402-1", "2 * 16 + 15.", 1, 60));
        cyber.addPuzzle(p9);
        cyber.addPuzzle(p10);

        rooms.add(alchemist);
        rooms.add(clockwork);
        rooms.add(pharaoh);
        rooms.add(cyber);

        // Seed Teams using real Players from AuthService
        List<Player> players = authService.getAllPlayers();
        Team shadowFoxes = new Team("TM-101", "Shadow Foxes", players.get(0), 4);
        shadowFoxes.addPlayer(players.get(1));
        shadowFoxes.addPlayer(players.get(2));

        Team quantumBreakers = new Team("TM-102", "Quantum Breakers", players.get(3), 5);
        quantumBreakers.addPlayer(players.get(4));

        Team apexRaiders = new Team("TM-103", "Apex Raiders", players.get(5), 4);
        apexRaiders.addPlayer(players.get(0));

        teams.add(shadowFoxes);
        teams.add(quantumBreakers);
        teams.add(apexRaiders);

        // Seed Historical & Booked GameSessions backed by real Booking + PuzzleProgress objects
        LocalDateTime now = LocalDateTime.now();

        SessionRecord s1 = buildSeededFinishedSession(
                "SES-101", clockwork, shadowFoxes,
                now.minusDays(2).withHour(14).withMinute(0), 28, SessionStatus.ESCAPED, 940, 1);
        SessionRecord s2 = buildSeededFinishedSession(
                "SES-102", pharaoh, quantumBreakers,
                now.minusDays(1).withHour(18).withMinute(30), 42, SessionStatus.ESCAPED, 1180, 2);
        SessionRecord s3 = buildSeededFinishedSession(
                "SES-103", alchemist, apexRaiders,
                now.minusDays(1).withHour(11).withMinute(0), 17, SessionStatus.ESCAPED, 890, 0);
        SessionRecord s4 = buildSeededFinishedSession(
                "SES-104", pharaoh, shadowFoxes,
                now.minusHours(8), 60, SessionStatus.TIMED_OUT, 310, 3);
        SessionRecord s5 = buildBookedSessionRecord(
                "SES-105", alchemist, shadowFoxes,
                now.plusHours(2).withSecond(0).withNano(0));
        SessionRecord s6 = buildBookedSessionRecord(
                "SES-106", cyber, quantumBreakers,
                now.plusHours(4).withSecond(0).withNano(0));

        sessions.add(s1);
        sessions.add(s2);
        sessions.add(s3);
        sessions.add(s4);
        sessions.add(s5);
        sessions.add(s6);

        // Record completed sessions on seeded Players
        players.get(0).addSessionToHistory("SES-101");
        players.get(0).addSessionToHistory("SES-103");
        players.get(0).addSessionToHistory("SES-104");
        players.get(1).addSessionToHistory("SES-101");
        players.get(3).addSessionToHistory("SES-102");
        players.get(5).addSessionToHistory("SES-103");

        activityLog.add("Shadow Foxes escaped Chronos Clockwork Lab (940 pts)");
        activityLog.add("Quantum Breakers escaped Pharaoh's Shadow Tomb (1180 pts)");
        activityLog.add("Apex Raiders escaped The Alchemist's Vault (890 pts)");
        activityLog.add("Shadow Foxes timed out in Pharaoh's Shadow Tomb");
        activityLog.add("Session SES-105 booked for Shadow Foxes in The Alchemist's Vault");
    }

    private SessionRecord buildSeededFinishedSession(String sessionId, Room room, Team team,
                                                     LocalDateTime start, int durationUsedMinutes,
                                                     SessionStatus outcome, int score, int hintsUsed) {
        Booking booking = new Booking(
                "BK-" + sessionId,
                start,
                start.plusMinutes(room.getDurationMinutes()),
                outcome == SessionStatus.ABANDONED ? BookingStatus.CANCELLED : BookingStatus.COMPLETED
        );
        GameSession gs = new GameSession(sessionId, room.getDurationMinutes(), SessionStatus.BOOKED, 0, 0);
        for (Puzzle p : room.getOrderedPuzzle()) {
            PuzzleProgress pp = new PuzzleProgress(p);
            pp.unlock();
            if (outcome == SessionStatus.ESCAPED) {
                pp.increaseAttempts();
                pp.markSolved();
            }
            gs.addProgress(pp);
        }
        for (int i = 0; i < hintsUsed; i++) {
            gs.recordHint();
        }
        gs.setScore(score);
        gs.finish(outcome);
        return new SessionRecord(gs, room, team, booking);
    }

    private SessionRecord buildBookedSessionRecord(String sessionId, Room room, Team team, LocalDateTime start) {
        Booking booking = new Booking(
                "BK-" + sessionId,
                start,
                start.plusMinutes(room.getDurationMinutes()),
                BookingStatus.CONFIRMED
        );
        GameSession gs = new GameSession(sessionId, room.getDurationMinutes(), SessionStatus.BOOKED, 0, 0);
        for (Puzzle p : room.getOrderedPuzzle()) {
            gs.addProgress(new PuzzleProgress(p));
        }
        return new SessionRecord(gs, room, team, booking);
    }

    public AuthService getAuthService() {
        return authService;
    }

    public List<Room> getRooms() {
        return Collections.unmodifiableList(rooms);
    }

    public List<Team> getTeams() {
        return Collections.unmodifiableList(teams);
    }

    public List<SessionRecord> getSessions() {
        return Collections.unmodifiableList(sessions);
    }

    public List<String> getActivityLog() {
        return Collections.unmodifiableList(activityLog);
    }

    public String getRoomDescription(Room room) {
        if (room == null) {
            return "";
        }
        return roomDescriptions.getOrDefault(room.getRoomId(), room.getTheme() + " escape challenge.");
    }

    public boolean isRoomAvailable(Room room) {
        if (room == null) {
            return false;
        }
        return roomAvailability.getOrDefault(room.getRoomId(), Boolean.TRUE);
    }

    public void setRoomAvailability(Room room, boolean available) {
        if (room != null) {
            roomAvailability.put(room.getRoomId(), available);
            notifyChanged();
        }
    }

    public Room addRoom(String name, String theme, String description, Difficulty difficulty,
                        int durationMinutes, int minTeamSize, int maxTeamSize,
                        double basePrice, boolean available) {
        String id = "R-" + (++nextRoomNumber);
        Room room = new Room(id, name, theme, difficulty, durationMinutes, minTeamSize, maxTeamSize, basePrice);
        rooms.add(room);
        roomDescriptions.put(id, description == null || description.isBlank() ? theme + " escape room." : description.trim());
        roomAvailability.put(id, available);
        log("Created escape room '" + room.getName() + "' (" + id + ")");
        notifyChanged();
        return room;
    }

    public void updateRoom(Room room, String name, String theme, String description, Difficulty difficulty,
                           int durationMinutes, int minTeamSize, int maxTeamSize,
                           double basePrice, boolean available) {
        if (room == null) {
            throw new InvalidUserDataException("Room must not be null.");
        }
        room.setName(name);
        room.setTheme(theme);
        room.setDifficulty(difficulty);
        room.setDurationMinutes(durationMinutes);
        room.setTeamSizeRange(maxTeamSize, minTeamSize);
        room.setBasePrice(basePrice);
        roomDescriptions.put(room.getRoomId(), description == null || description.isBlank() ? theme + " escape room." : description.trim());
        roomAvailability.put(room.getRoomId(), available);
        log("Updated escape room '" + room.getName() + "'");
        notifyChanged();
    }

    public void deleteRoom(Room room) {
        if (room == null) {
            throw new InvalidUserDataException("Room must not be null.");
        }
        for (SessionRecord sr : sessions) {
            if (sr.getRoom().getRoomId().equals(room.getRoomId())
                    && (sr.getSession().getStatus() == SessionStatus.ACTIVE || sr.getSession().getStatus() == SessionStatus.BOOKED)) {
                throw new InvalidUserDataException("Cannot delete room '" + room.getName() + "' while it has BOOKED or ACTIVE sessions.");
            }
        }
        rooms.remove(room);
        roomDescriptions.remove(room.getRoomId());
        roomAvailability.remove(room.getRoomId());
        log("Deleted escape room '" + room.getName() + "'");
        notifyChanged();
    }

    public Puzzle addPuzzle(Room room, String title, String prompt, Difficulty difficulty,
                            String solution, int sequenceNumber, String clueText, int cluePenaltySeconds) {
        if (room == null) {
            throw new InvalidUserDataException("Target room is required.");
        }
        String id = "PZ-" + (++nextPuzzleNumber);
        Puzzle puzzle = new Puzzle(id, title, prompt, difficulty, solution, sequenceNumber);
        if (clueText != null && !clueText.isBlank()) {
            puzzle.addClue(new Clue("CL-" + id + "-1", clueText.trim(), 1, Math.max(0, cluePenaltySeconds)));
        }
        room.addPuzzle(puzzle);
        log("Added puzzle '" + puzzle.getTitle() + "' to " + room.getName());
        notifyChanged();
        return puzzle;
    }

    public Puzzle replacePuzzle(Room oldRoom, Puzzle oldPuzzle, Room newRoom,
                                String title, String prompt, Difficulty difficulty,
                                String solution, int sequenceNumber,
                                String primaryClueText, int primaryCluePenalty) {
        if (oldRoom == null || oldPuzzle == null || newRoom == null) {
            throw new InvalidUserDataException("Room and puzzle must not be null.");
        }
        Puzzle updated = new Puzzle(oldPuzzle.getPuzzleId(), title, prompt, difficulty, solution, sequenceNumber);
        List<Clue> existingClues = oldPuzzle.getClues();
        if (primaryClueText != null && !primaryClueText.isBlank()) {
            updated.addClue(new Clue("CL-" + oldPuzzle.getPuzzleId() + "-1", primaryClueText.trim(), 1, Math.max(0, primaryCluePenalty)));
            for (int i = 1; i < existingClues.size(); i++) {
                updated.addClue(existingClues.get(i));
            }
        } else {
            for (Clue c : existingClues) {
                updated.addClue(c);
            }
        }
        oldRoom.removePuzzle(oldPuzzle);
        newRoom.addPuzzle(updated);
        log("Updated puzzle '" + updated.getTitle() + "'");
        notifyChanged();
        return updated;
    }

    public void deletePuzzle(Room room, Puzzle puzzle) {
        if (room == null || puzzle == null) {
            throw new InvalidUserDataException("Room and puzzle must not be null.");
        }
        room.removePuzzle(puzzle);
        log("Deleted puzzle '" + puzzle.getTitle() + "' from " + room.getName());
        notifyChanged();
    }

    public void addClueToPuzzle(Puzzle puzzle, String text, int penaltySeconds) {
        if (puzzle == null) {
            throw new InvalidUserDataException("Select a puzzle first.");
        }
        int nextOrder = puzzle.getClues().size() + 1;
        Clue clue = new Clue("CL-" + puzzle.getPuzzleId() + "-" + nextOrder, text, nextOrder, penaltySeconds);
        puzzle.addClue(clue);
        log("Added clue #" + nextOrder + " to '" + puzzle.getTitle() + "'");
        notifyChanged();
    }

    public Team createTeam(String teamName, Player captain, int maxTeamSize) {
        String id = "TM-" + (++nextTeamNumber);
        Team team = new Team(id, teamName, captain, maxTeamSize);
        teams.add(team);
        log("Created team '" + team.getTeamName() + "' (" + id + ")");
        notifyChanged();
        return team;
    }

    public void addPlayerToTeam(Team team, Player player) {
        if (team == null) {
            throw new InvalidUserDataException("Select a team first.");
        }
        team.addPlayer(player);
        log("Added " + player.getFullName() + " to team '" + team.getTeamName() + "'");
        notifyChanged();
    }

    public void removePlayerFromTeam(Team team, Player player) {
        if (team == null) {
            throw new InvalidUserDataException("Select a team first.");
        }
        team.removePlayer(player);
        log("Removed " + player.getFullName() + " from team '" + team.getTeamName() + "'");
        notifyChanged();
    }

    public void deletePlayer(Player player) {
        if (player == null) {
            throw new InvalidUserDataException("Select a player first.");
        }
        authService.deleteUser(player.getUsername());
        for (Team team : teams) {
            if (team.getPlayers().contains(player)) {
                team.removePlayer(player);
            }
        }
        log("Deleted player '" + player.getUsername() + "'");
        notifyChanged();
    }

    public SessionRecord createSession(Room room, Team team, LocalDateTime startTime) {
        if (room == null) {
            throw new InvalidUserDataException("Please select an escape room.");
        }
        if (team == null) {
            throw new InvalidUserDataException("Please select a team.");
        }
        if (!isRoomAvailable(room)) {
            throw new InvalidUserDataException("Room '" + room.getName() + "' is currently marked unavailable.");
        }
        if (!room.isValidTeamSize(team.size())) {
            throw new InvalidUserDataException("Team size (" + team.size() + ") is outside room range ("
                    + room.getMinTeamSize() + "-" + room.getMaxTeamSize() + ").");
        }
        if (room.getOrderedPuzzle().isEmpty()) {
            throw new InvalidUserDataException("Room '" + room.getName() + "' has no puzzles configured yet.");
        }
        if (startTime == null) {
            throw new InvalidUserDataException("Start date/time is required.");
        }

        LocalDateTime endTime = startTime.plusMinutes(room.getDurationMinutes());
        String sessionId = "SES-" + (++nextSessionNumber);
        Booking candidateBooking = new Booking("BK-" + sessionId, startTime, endTime, BookingStatus.CONFIRMED);

        checkBookingConflict(room, candidateBooking, null);

        GameSession gameSession = new GameSession(sessionId, room.getDurationMinutes(), SessionStatus.BOOKED, 0, 0);
        for (Puzzle puzzle : room.getOrderedPuzzle()) {
            gameSession.addProgress(new PuzzleProgress(puzzle));
        }

        SessionRecord record = new SessionRecord(gameSession, room, team, candidateBooking);
        sessions.add(record);
        log("Booked session " + sessionId + " for " + team.getTeamName() + " in " + room.getName());
        notifyChanged();
        return record;
    }

    public void updateSession(SessionRecord record, Room newRoom, Team newTeam, LocalDateTime newStartTime) {
        if (record == null) {
            throw new InvalidUserDataException("Select a session first.");
        }
        if (record.getSession().getStatus() != SessionStatus.BOOKED) {
            throw new InvalidUserDataException("Only BOOKED sessions can be rescheduled or edited.");
        }
        if (newRoom == null || newTeam == null || newStartTime == null) {
            throw new InvalidUserDataException("Room, team, and start time are required.");
        }
        if (!newRoom.isValidTeamSize(newTeam.size())) {
            throw new InvalidUserDataException("Team size (" + newTeam.size() + ") is outside room range ("
                    + newRoom.getMinTeamSize() + "-" + newRoom.getMaxTeamSize() + ").");
        }
        Booking updatedBooking = new Booking(
                record.getBooking().getBookingId(),
                newStartTime,
                newStartTime.plusMinutes(newRoom.getDurationMinutes()),
                BookingStatus.CONFIRMED
        );
        checkBookingConflict(newRoom, updatedBooking, record);

        record.setRoom(newRoom);
        record.setTeam(newTeam);
        record.setBooking(updatedBooking);
        log("Updated session " + record.getSession().getSession_id());
        notifyChanged();
    }

    public void cancelSession(SessionRecord record) {
        if (record == null) {
            throw new InvalidUserDataException("Select a session first.");
        }
        SessionStatus status = record.getSession().getStatus();
        if (status == SessionStatus.ESCAPED || status == SessionStatus.TIMED_OUT || status == SessionStatus.ABANDONED) {
            throw new InvalidUserDataException("Completed or closed sessions cannot be cancelled.");
        }
        record.getBooking().cancel();
        record.getSession().abandoned();
        if (activeSessionRecord == record) {
            activeSessionRecord = null;
        }
        log("Cancelled session " + record.getSession().getSession_id());
        notifyChanged();
    }

    public void startSession(SessionRecord record) {
        if (record == null) {
            throw new InvalidUserDataException("Select a session to start.");
        }
        GameSession gs = record.getSession();
        if (gs.getStatus() == SessionStatus.BOOKED) {
            gs.start();
            List<PuzzleProgress> list = gs.getProgressList();
            if (!list.isEmpty() && list.get(0).getStatus() == PuzzleStatus.LOCKED) {
                list.get(0).unlock();
            }
            log("Started session " + gs.getSession_id() + " (" + record.getRoom().getName() + ")");
        } else if (gs.getStatus() != SessionStatus.ACTIVE) {
            throw new InvalidUserDataException("Session " + gs.getSession_id() + " is already " + gs.getStatus() + ".");
        }
        this.activeSessionRecord = record;
        notifyChanged();
    }

    public PuzzleProgress getCurrentUnlockedPuzzle(SessionRecord record) {
        if (record == null) {
            return null;
        }
        for (PuzzleProgress pp : record.getSession().getProgressList()) {
            if (pp.getStatus() == PuzzleStatus.UNLOCKED) {
                return pp;
            }
        }
        return null;
    }

    public boolean submitPuzzleAnswer(SessionRecord record, String answer) {
        if (record == null) {
            throw new InvalidUserDataException("No active game session.");
        }
        GameSession gs = record.getSession();
        if (gs.getStatus() != SessionStatus.ACTIVE) {
            throw new InvalidUserDataException("Session is not active.");
        }
        PuzzleProgress current = getCurrentUnlockedPuzzle(record);
        if (current == null) {
            throw new InvalidUserDataException("No unlocked puzzle remaining.");
        }
        if (answer == null || answer.trim().isEmpty()) {
            throw new InvalidUserDataException("Please enter an answer before submitting.");
        }

        current.increaseAttempts();
        boolean correct = current.getPuzzle().isCorrectAnswer(answer);
        if (correct) {
            current.markSolved();
            unlockNextPuzzleIfAny(gs);

            if (gs.getPuzzlesSolved() >= gs.getProgressList().size()) {
                int finalScore = computeSessionScore(record);
                gs.setScore(finalScore);
                gs.escape();
                recordCompletedSessionForPlayers(record);
                log(record.getTeam().getTeamName() + " escaped " + record.getRoom().getName() + " (" + finalScore + " pts)");
            } else {
                log("Solved puzzle '" + current.getPuzzle().getTitle() + "' in " + gs.getSession_id());
            }
        }
        notifyChanged();
        return correct;
    }

    public Clue requestHint(SessionRecord record) {
        if (record == null) {
            throw new InvalidUserDataException("No active game session.");
        }
        GameSession gs = record.getSession();
        if (gs.getStatus() != SessionStatus.ACTIVE) {
            throw new InvalidUserDataException("Session is not active.");
        }
        PuzzleProgress current = getCurrentUnlockedPuzzle(record);
        if (current == null) {
            throw new InvalidUserDataException("No unlocked puzzle found.");
        }
        Clue clue = current.usehint();
        if (clue != null) {
            gs.recordHint();
            log("Hint #" + clue.getOrder() + " used in " + gs.getSession_id());
            notifyChanged();
        }
        return clue;
    }

    public void abandonActiveSession(SessionRecord record) {
        if (record == null) {
            return;
        }
        if (record.getSession().getStatus() == SessionStatus.ACTIVE) {
            record.getSession().abandoned();
            recordCompletedSessionForPlayers(record);
            log("Session " + record.getSession().getSession_id() + " abandoned");
            notifyChanged();
        }
    }

    public void timeoutSession(SessionRecord record) {
        if (record == null) {
            return;
        }
        if (record.getSession().getStatus() == SessionStatus.ACTIVE) {
            record.getSession().timeOut();
            recordCompletedSessionForPlayers(record);
            log("Session " + record.getSession().getSession_id() + " timed out");
            notifyChanged();
        }
    }

    private void unlockNextPuzzleIfAny(GameSession gs) {
        for (PuzzleProgress pp : gs.getProgressList()) {
            if (pp.getStatus() == PuzzleStatus.LOCKED) {
                pp.unlock();
                break;
            }
        }
    }

    private int computeSessionScore(SessionRecord record) {
        GameSession gs = record.getSession();
        Difficulty diff = record.getRoom().getDifficulty();
        int base = diff == Difficulty.HARD ? 1200 : diff == Difficulty.MEDIUM ? 900 : 650;
        int timeBonus = (int) Math.min(400, gs.getRemainingSeconds() / 10);
        int extraAttempts = 0;
        for (PuzzleProgress pp : gs.getProgressList()) {
            extraAttempts += Math.max(0, pp.getAttempts() - 1);
        }
        int penalty = gs.getHintsUsed() * 60 + extraAttempts * 25;
        return Math.max(150, base + timeBonus - penalty);
    }

    private void recordCompletedSessionForPlayers(SessionRecord record) {
        String sessionId = record.getSession().getSession_id();
        for (Player member : record.getTeam().getPlayers()) {
            member.addSessionToHistory(sessionId);
        }
        User current = authService.getCurrentUser();
        if (current instanceof Player && record.getTeam().getPlayers().contains(current)) {
            authService.saveCurrentUserToJson();
        }
    }

    private void checkBookingConflict(Room room, Booking candidate, SessionRecord ignoreRecord) {
        for (SessionRecord existing : sessions) {
            if (existing == ignoreRecord) {
                continue;
            }
            if (!existing.getRoom().getRoomId().equals(room.getRoomId())) {
                continue;
            }
            SessionStatus st = existing.getSession().getStatus();
            if (st == SessionStatus.ABANDONED) {
                continue;
            }
            if (existing.getBooking() != null && existing.getBooking().OverlapsWith(candidate)) {
                throw new InvalidUserDataException("Booking conflict: '" + room.getName()
                        + "' already has session " + existing.getSession().getSession_id() + " overlapping this time slot.");
            }
        }
    }

    public SessionRecord getActiveSessionRecord() {
        if (activeSessionRecord != null && activeSessionRecord.getSession().getStatus() == SessionStatus.ACTIVE) {
            return activeSessionRecord;
        }
        for (SessionRecord sr : sessions) {
            if (sr.getSession().getStatus() == SessionStatus.ACTIVE) {
                activeSessionRecord = sr;
                return sr;
            }
        }
        return activeSessionRecord;
    }

    public void setActiveSessionRecord(SessionRecord record) {
        this.activeSessionRecord = record;
    }

    public List<SessionRecord> getLeaderboardEntries() {
        List<SessionRecord> escaped = new ArrayList<>();
        for (SessionRecord sr : sessions) {
            if (sr.getSession().getStatus() == SessionStatus.ESCAPED) {
                escaped.add(sr);
            }
        }
        escaped.sort(Comparator
                .comparingInt((SessionRecord sr) -> sr.getSession().getScore()).reversed()
                .thenComparingLong(SessionRecord::getCompletionSeconds)
                .thenComparingInt(sr -> sr.getSession().getHintsUsed()));
        return escaped;
    }

    public int countSessionsWithStatus(SessionStatus status) {
        int count = 0;
        for (SessionRecord sr : sessions) {
            if (sr.getSession().getStatus() == status) {
                count++;
            }
        }
        return count;
    }

    public int countCompletedSessions() {
        int count = 0;
        for (SessionRecord sr : sessions) {
            SessionStatus st = sr.getSession().getStatus();
            if (st == SessionStatus.ESCAPED || st == SessionStatus.TIMED_OUT || st == SessionStatus.ABANDONED) {
                count++;
            }
        }
        return count;
    }

    public double getSuccessRatePercent() {
        int completed = countCompletedSessions();
        if (completed == 0) {
            return 0.0;
        }
        return (countSessionsWithStatus(SessionStatus.ESCAPED) * 100.0) / completed;
    }

    public long getAverageCompletionSeconds() {
        List<SessionRecord> escaped = getLeaderboardEntries();
        if (escaped.isEmpty()) {
            return 0;
        }
        long sum = 0;
        for (SessionRecord sr : escaped) {
            sum += sr.getCompletionSeconds();
        }
        return sum / escaped.size();
    }

    public Map<Room, Integer> getSessionCountsByRoom() {
        Map<Room, Integer> counts = new LinkedHashMap<>();
        for (Room room : rooms) {
            counts.put(room, 0);
        }
        for (SessionRecord sr : sessions) {
            counts.merge(sr.getRoom(), 1, Integer::sum);
        }
        return counts;
    }

    public boolean isSoundEffectsEnabled() {
        return soundEffectsEnabled;
    }

    public void setSoundEffectsEnabled(boolean soundEffectsEnabled) {
        this.soundEffectsEnabled = soundEffectsEnabled;
    }

    public boolean isAutoAdvancePuzzles() {
        return autoAdvancePuzzles;
    }

    public void setAutoAdvancePuzzles(boolean autoAdvancePuzzles) {
        this.autoAdvancePuzzles = autoAdvancePuzzles;
    }

    public void addChangeListener(Runnable listener) {
        if (listener != null && !changeListeners.contains(listener)) {
            changeListeners.add(listener);
        }
    }

    public void notifyChanged() {
        for (Runnable listener : new ArrayList<>(changeListeners)) {
            listener.run();
        }
    }

    public void log(String entry) {
        activityLog.add(0, entry);
        if (activityLog.size() > 30) {
            activityLog.remove(activityLog.size() - 1);
        }
    }
}
