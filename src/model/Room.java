package model;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import enums.Difficulty;
import exceptions.InvalidUserDataException;

public class Room {
    private final String roomId;
    private String name;
    private String theme;
    private Difficulty difficulty;
    private int durationMinutes;
    private int minTeamSize;
    private int maxTeamSize;
    private double basePrice ;
    private ArrayList<Puzzle> puzzles;

    public Room( String roomId,  String name,  String theme, Difficulty difficulty,  int durationMinutes,  int minTeamSize, int maxTeamSize,  double basePrice ){
        this.roomId = requireText(roomId, "room id");
        setName(name);
        setTheme(theme);
        setDifficulty(difficulty);
        setTeamSizeRange(maxTeamSize, minTeamSize);
        setDurationMinutes(durationMinutes);
        setBasePrice(basePrice);
        puzzles = new ArrayList<>();
    }


    public void addPuzzle(Puzzle p) {
        if (p == null) throw new InvalidUserDataException("Puzzle must not be null");  // (3)
        puzzles.add(p);
    }

    public void removePuzzle(Puzzle p){
        if (p == null) {
            throw new InvalidUserDataException("Puzzle must not be null");
        }
        if (!puzzles.remove(p)){
            throw new InvalidUserDataException("Puzzle " + p.getPuzzleId() + " is not in room " + roomId);
        }
    }

    public List<Puzzle> getOrderedPuzzle(){
        List<Puzzle> ordered = new ArrayList<>(puzzles);
        ordered.sort(Comparator.comparingInt(Puzzle::getSequenceNumber));
        return ordered;
    }

    public boolean isValidTeamSize(int size){
        return (size >= minTeamSize && size <=maxTeamSize );
    }

    public double calculatePrice(int teamSize){
        if (!isValidTeamSize(teamSize)){
           throw new InvalidUserDataException("Team size" + teamSize + "outside range");
        }
        else {
            return basePrice * teamSize ;
        }
    }


    public void setName(String name) {
        this.name = requireText(name, "room name");
    }

    public void setTheme(String theme) {
        this.theme = requireText(theme, "room theme");
    }

    public void setDifficulty(Difficulty difficulty) {
        if(difficulty == null){
            throw new InvalidUserDataException("Room difficulty cannot be null !");
        }

        this.difficulty = difficulty;
    }

    public void setDurationMinutes(int minutes) {
        if(minutes <= 0){
            throw new InvalidUserDataException("Time can't be negative !");
        }

        this.durationMinutes = minutes;

    }

    public void setTeamSizeRange(int maxTeamSize, int minTeamSize){
        if(minTeamSize < 1){
            throw new InvalidUserDataException("minimum team size can't be less than 1 !");
        }
        if(maxTeamSize < minTeamSize){
            throw new InvalidUserDataException("maximum size can't be less than minimum");
        }

        this.maxTeamSize = maxTeamSize;
        this.minTeamSize = minTeamSize;
    }

    public void setBasePrice(double basePrice) {
        if(basePrice < 0){
            throw new InvalidUserDataException("Base price can't be less than zero !");
        }
        this.basePrice = basePrice;
    }

    private static String requireText(String input, String fieldName){
        if(input == null || input.trim().isEmpty()){
            throw new InvalidUserDataException(fieldName + "Field value can't be empty !");
        }
        return input.trim();
    }

    public String getRoomId(){return roomId;}
    public String getName(){
        return name;
    }
    public String getTheme(){
        return theme;
    }
    public Difficulty getDifficulty(){
        return difficulty;
    }
    public int getDurationMinutes(){
        return durationMinutes;
    }
    public int getMinTeamSize(){
        return minTeamSize;
    }
    public int getMaxTeamSize(){
        return maxTeamSize;
    }
    public double getBasePrice(){
        return basePrice;
    }
}
