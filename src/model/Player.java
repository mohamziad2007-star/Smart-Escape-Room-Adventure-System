package model;
import enums.Role;
import exceptions.InvalidUserDataException;

import java.util.Collections;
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
        return Collections.unmodifiableList(sessionHistory);
    }

    public void addSessionToHistory(String sessionId){
        if(isFieldEmpty(sessionId)){
            throw new InvalidUserDataException("Session Id is blank !");
        }

        String trimmedId = sessionId.trim();
        if(!sessionHistory.contains(trimmedId)){
            sessionHistory.add(trimmedId);
        }

    }

    public void setSessionHistory(List<String> sessionHistory){
        List<String> updated = new ArrayList<>();
        if(sessionHistory != null){
            for(String sessionId : sessionHistory){
                if(!isFieldEmpty(sessionId)){
                    String trimmedId = sessionId.trim();
                    if(!updated.contains(trimmedId)){
                        updated.add(trimmedId);
                    }
                }
            }
        }
        this.sessionHistory = updated;
    }
    @Override
    public Role getRole(){
        return Role.PLAYER;
    }

}