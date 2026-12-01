package model;
import enums.Role;
import exceptions.InvalidUserDataException;

import java.util.List;
import java.util.ArrayList;

public class Player extends User{
    private List<String> sessionHistory;

    public Player(String id, String username, String password,
                  String fullName, String email, String phone, List<String> sessionHistory){
        super(id, username, password,  fullName,  email, phone);
        this.sessionHistory = sessionHistory == null? new ArrayList<>(): new ArrayList<>(sessionHistory);
    }

    public Player(String id, String username, String password,
                  String fullName, String email, String phone){
        this(id, username, password, fullName,email,phone, new ArrayList<>());
    }




    public List<String> getSessionHistory(){
        return sessionHistory;
    }

    public void addSessionToHistory(String sessionId){
        if(isFieldEmpty(sessionId)){
            throw new InvalidUserDataException("Session Id is blank !");
       }

        if(!sessionHistory.contains(sessionId)){
            sessionHistory.add(sessionId);
        }

    }
    @Override
    public Role getRole(){
        return Role.PLAYER;
    }

}