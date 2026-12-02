package model;
import exceptions.InvalidUserDataException;

public class Clue {
    private final String clueId;
    private String text;
    private int order;
    private int timePenaltySeconds;

    public Clue(String clueId, String text, int order, int timePenaltySeconds){
        if(clueId == null || clueId.isBlank()){
            throw new InvalidUserDataException("Clue id can't be empty !");
        }
        if(text == null || text.isBlank()){
            throw new InvalidUserDataException("text can't be empty !");
        }
        if(order < 1){
            throw new InvalidUserDataException("order needs to be at least 1 !");
        }
        this.clueId = clueId;
        setOrder(order);
        setText(text);
        setTimePenaltySeconds(timePenaltySeconds);
    }

    public int getOrder() {
        return order;
    }

    public int getTimePenaltySeconds() {
        return timePenaltySeconds;
    }

    public String getClueId() {
        return clueId;
    }

    public String getText() {
        return text;
    }

    public void setOrder(int order) {
        if(order < 1){
            throw new InvalidUserDataException("Order needs to be at least 1 !");
        }
        this.order = order;
    }

    public void setText(String text) {
        if(text == null || text.isBlank()){
            throw new InvalidUserDataException("Text can't be empty !");
        }
        this.text = text;
    }

    public void setTimePenaltySeconds(int timePenaltySeconds) {
        if(timePenaltySeconds < 0){
            throw new InvalidUserDataException("Time can't be negative !");
        }
        this.timePenaltySeconds = timePenaltySeconds;
    }
}
