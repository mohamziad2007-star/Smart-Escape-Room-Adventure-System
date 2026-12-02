package model;
import exceptions.InvalidUserDataException;
import java.util.List;
import java.util.ArrayList;

public class Team{
    private String teamId;
    private String teamName;
    private final int maxTeamSize;
    List<Player> players = new ArrayList<>();
    private Player captain;

    public Team(String teamId, String teamName, int maxTeamSize, Player captain,List<Player> players){
        this.maxTeamSize = maxTeamSize;
        setTeamId(teamId);
        setTeamName(teamName);
        if(players != null){
            addPlayer(captain);
        }
    }

    public Team(String teamId, String teamName,Player captain, int maxTeamSize){
        this(teamId, teamName, maxTeamSize,captain, null);
    }

    public void setTeamId(String teamId) {
        if(teamId == null || Team.this.teamId.trim().isEmpty()){
            throw new InvalidUserDataException("Please set a team ID");
        }
        this.teamId = teamId;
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
        if(isFull()){
            throw new InvalidUserDataException("Can't add player if team is full");
        }
        players.add(player);

        //Adds first as captain
        if(players.contains(player)){
            captain = player;
        }
    }



    public void removePlayer(Player currentPlayer){
        if(!players.remove(currentPlayer)){
            throw new InvalidUserDataException("Player doesn't exist on the team !");
        }

        if(currentPlayer.equals(captain)){
            captain = players.isEmpty() ? null : players.getFirst();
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
        return players;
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
