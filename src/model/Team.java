package model;
import exceptions.InvalidUserDataException;

public class Team {
    String teamId;
    String teamName;
    int teamSize;
    final int maxTeamSize;
    Player captain;

    public Team(String teamId, String teamName, int teamSize, int maxTeamSize, Player captain){
        setTeamId(teamId);
        setTeamSize(teamSize);
        this.maxTeamSize = 6;
        setTeamName(teamName);
        addPlayer(captain);
    }

    public void setTeamId(String teamId) {
        this.teamId = teamId;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public void setTeamSize(int teamSize) {
        this.teamSize = teamSize;
    }

    //Revise:
    public void addPlayer(Player captain){
        if(captain != null){
            this.captain = captain;
        }
        throw new InvalidUserDataException("Please add player !");
    }

    public void removePlayer(Player currentCaptain){

    }
    public int size(){
        return teamSize;
    }
    public boolean ifFull(){
        return teamSize == maxTeamSize;
    }
}
