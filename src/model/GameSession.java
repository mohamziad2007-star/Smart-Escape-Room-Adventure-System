package model;
import model.PuzzleProgress;
import enums.PuzzleStatus ;
import enums.SessionStatus ;
import exceptions.InvalidUserDataException;
import java.time.Duration ;
import java.time.LocalDateTime ;
import java.util.Collections;
import java.util.List ;
import java.util.ArrayList ;

public class GameSession {
    private final String session_id;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private final int maxDurationMinutes;
    private SessionStatus sessionStatus;
    private int hintsUsed;
    private int score;
    //Puzzle progress data
    private final List<PuzzleProgress> progressList;


    public GameSession(String session_id , int maxDurationMinutes, SessionStatus status, int hintsUsed, int score, List<PuzzleProgress> progressList)
    {
        if(session_id == null || session_id.trim().isEmpty()) {
            throw new InvalidUserDataException("Session id must not be blank");
        }
        if(maxDurationMinutes <= 0) {
            throw new InvalidUserDataException("Max duration minutes must be positive");
        }
        if(hintsUsed < 0) {
            throw new InvalidUserDataException("Hints used cannot be negative");
        }

        this.session_id = session_id.trim();
        this.maxDurationMinutes = maxDurationMinutes;
        this.sessionStatus = status != null ? status : SessionStatus.BOOKED;
        this.hintsUsed = hintsUsed;
        this.score = score;
        this.progressList = progressList == null ? new ArrayList<>() : new ArrayList<>(progressList);
    }

    public GameSession(String session_id , int maxDurationMinutes, SessionStatus status, int hintsUsed, int score)
    {
        this(session_id, maxDurationMinutes, status, hintsUsed, score, null);
    }

    public void start()
    {
        if(sessionStatus != SessionStatus.BOOKED) {
            throw new InvalidUserDataException("Session can only start from BOOKED status");
        }
        startTime = LocalDateTime.now();
        sessionStatus = SessionStatus.ACTIVE;
    }

    public long getRemainingSeconds()
    {
        if(startTime == null) {
            return maxDurationMinutes * 60L;
        }

        LocalDateTime deadline = startTime.plusMinutes(maxDurationMinutes);
        LocalDateTime referenceTime = endTime != null ? endTime : LocalDateTime.now();
        long seconds = Duration.between(referenceTime, deadline).getSeconds();

        return Math.max(0, seconds);
    }

    public void finish(SessionStatus outcome)
    {
        if(outcome == null) {
            throw new InvalidUserDataException("Outcome must not be null");
        }
        endTime = LocalDateTime.now();
        sessionStatus = outcome;
    }

    public void addProgress(PuzzleProgress progress)
    {
        if(progress == null) {
            throw new InvalidUserDataException("Puzzle progress must not be null");
        }
        progressList.add(progress);
    }

    public void recordHint()
    {
        hintsUsed++;
    }

    public int getPuzzlesSolved()
    {
        int count = 0 ;

        for(PuzzleProgress p : progressList)
        {
            if (p.getStatus() == PuzzleStatus.SOLVED)
            {
                count++;
            }
        }
        return count;
    }

    public void escape()
    {
        endTime=LocalDateTime.now();
        sessionStatus=SessionStatus.ESCAPED;
    }

    public void timeOut()
    {
        endTime=LocalDateTime.now();
        sessionStatus=SessionStatus.TIMED_OUT;
    }

    public void abandoned()
    {
        endTime=LocalDateTime.now();
        sessionStatus=SessionStatus.ABANDONED;
    }


    //Get functions :

    public void setScore(int score)
    {
        this.score=score;
    }

    public int getHintsUsed() {
        return hintsUsed;
    }

    public int getMaxDurationMinutes() {
        return maxDurationMinutes;
    }

    public int getScore() {
        return score;
    }

    public List<PuzzleProgress> getProgressList() {
        return Collections.unmodifiableList(progressList);
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public SessionStatus getStatus() {
        return sessionStatus;
    }

    public String getSession_id() {
        return session_id;
    }

}
