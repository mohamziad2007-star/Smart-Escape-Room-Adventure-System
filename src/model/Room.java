package model;
import java.util.ArrayList;
import java.util.List;
import enums.Difficulty;

public class Room {
    private String roomId;
    private String name;
    private String theme;
    private Difficulty difficulty;
    private int durationMinutes;
    private int minTeamSize;
    private int maxTeamSize;
    private double basePrice ;
    private ArrayList<Puzzle> puzzles;

    public Room( String roomId,  String name,  String theme, Difficulty difficulty,  int durationMinutes,  int minTeamSize, int maxTeamSize,  double basePrice ){
        this.roomId = roomId;
        this.name =name;
        this.theme =theme;
        this.difficulty =difficulty;
        this.durationMinutes =durationMinutes;
        this.minTeamSize =minTeamSize;
        this.maxTeamSize=maxTeamSize;
        this.basePrice =basePrice;
        puzzles = new ArrayList<>();
    }

    public void addPuzzle(Puzzle p){
        if (p!=null){
            puzzles.add(p);
            System.out.println("Puzzle added");
        }
        else{
            System.out.println("Puzzle not found");
        }
    }

    public void removePuzzle(Puzzle p){
        if (puzzles.remove(p)){
            System.out.println("puzzle removed");
        }
        else{
            System.out.println("Puzzle not found");
        }
    }

    public List<Puzzle> getOrderedPuzzle(){
        return new ArrayList<>(puzzles);
    }

    public boolean isValidTeamSize(int size){
        return (size >= minTeamSize && size <=maxTeamSize );
    }

    public double calculatePrice(int teamSize){
        if (!isValidTeamSize(teamSize)){
            return 0;
        }
        else {
            return basePrice * teamSize ;
        }
    }

    public String getRoomId(){
        return roomId;
    }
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
    };
    public int getMaxTeamSize(){
        return maxTeamSize;
    }
    public double getBasePrice(){
        return basePrice;
    }
}
