package model;
import exceptions.InvalidUserDataException;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

public class Team{
    private String teamId;
    private String teamName;
    private final int maxTeamSize;
    private final List<Player> players = new ArrayList<>();
    private Player captain;

    public Team(String teamId, String teamName, int maxTeamSize, Player captain,List<Player> players){
        if(maxTeamSize < 1){
            throw new InvalidUserDataException("Max team size must be at least 1");
        }
        this.maxTeamSize = maxTeamSize;
        setTeamId(teamId);
        setTeamName(teamName);
        if(captain != null){
            addPlayer(captain);
            this.captain = captain;
        }
        if(players != null){
            for(Player player : players){
                if(player == null || !this.players.contains(player)){
                    addPlayer(player);
                }
            }
        }
    }

    public Team(String teamId, String teamName,Player captain, int maxTeamSize){
        this(teamId, teamName, maxTeamSize,captain, null);
    }

    public void setTeamId(String teamId) {
        if(teamId == null || teamId.trim().isEmpty()){
            throw new InvalidUserDataException("Please set a team ID");
        }
        this.teamId = teamId.trim();
    }

    public void setTeamName(String teamName) {
        if(teamName == null || teamName.trim().isEmpty()){
            throw new InvalidUserDataException("Please set a team Name");
        }
        this.teamName = teamName;
    }


    public void addPlayer(Player player){
        if(player == null){
            throw new InvalidUserDataException("Player can't be nothing !");
        }
        if(players.contains(player)){
            throw new InvalidUserDataException("Player is already on the team !");
        }
        if(isFull()){
            throw new InvalidUserDataException("Can't add player if team is full");
        }
        players.add(player);

        //Adds first as captain
        if(captain == null){
            captain = player;
        }
    }



    public void removePlayer(Player currentPlayer){
        if(currentPlayer == null || !players.remove(currentPlayer)){
            throw new InvalidUserDataException("Player doesn't exist on the team !");
        }

        if(currentPlayer.equals(captain)){
            captain = players.isEmpty() ? null : players.get(0);
        }

    }
    public int size(){
        return players.size();
    }
    public boolean isFull(){
        return players.size() >= maxTeamSize;
    }


    public int getMaxTeamSize() {
        return maxTeamSize;
    }

    public List<Player> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    public Player getCaptain() {
        return captain;
    }

    public String getTeamId() {
        return teamId;
    }

    public String getTeamName() {
        return teamName;
    }
}
