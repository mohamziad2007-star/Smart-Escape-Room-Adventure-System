package model;
import enums.PuzzleStatus ;
import enums.SessionStatus ;
import java.time.Duration ;
import java.time.LocalDateTime ;
import java.util.List ;
import java.util.ArrayList ;

public class GameSession {
    private String session_id;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int maxDurationMinutes;
    private SessionStatus status;
    private int hintsUsed;
    private int score;
    //Puzzle progress data
    List <PuzzleProgress> progressList;


    public GameSession(String session_id , int maxDurationMinutes, SessionStatus status, int hintsUsed, int score, List<PuzzleProgress> progressList)
    {

        this.session_id=session_id;
        this.maxDurationMinutes=maxDurationMinutes;
        this.status=SessionStatus.BOOKED;
        this.hintsUsed = 0;
        this.score = 0 ;
    }

    public GameSession(String session_id , int maxDurationMinutes, SessionStatus status, int hintsUsed, int score)
    {
        this(session_id, maxDurationMinutes, SessionStatus.BOOKED, 0, 0, null);
    }

    public void start()
    {
        startTime=LocalDateTime.now();

        status=SessionStatus.ACTIVE;
    }

    public long getRemainingSeconds()
    {
        if(startTime==null) {
            return maxDurationMinutes * 60L;

        }

        LocalDateTime deadline=startTime.plusMinutes(maxDurationMinutes);
        long seconds= Duration.between(LocalDateTime.now(),deadline).getSeconds();

        return Math.max(0,seconds);
    }

    public void finish(SessionStatus outcome)
    {
        endTime=LocalDateTime.now();
        status = outcome ;

    }

    public void recordHint()
    {
        hintsUsed++;
    }
    /**
    public int getPuzzlesSolved()
    {
        int count = 0 ;

        for(PuzzleProgress p : progressList)
        {
            if (p.status() == PuzzleStatus.SOLVED)
            {
                count++;
            }
        }
        return count;
    }

    public void escape()
    {
        endTime=LocalDateTime.now();
        status=SessionStatus.ESCAPED;
    }

    public void timeOut()
    {
        endTime=LocalDateTime.now();
        status=SessionStatus.TIMED_OUT;
    }

    public void abandoned()
    {
        endTime=LocalDateTime.now();
        status=SessionStatus.ABANDONED;
    }

*/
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
        return progressList;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public SessionStatus getStatus() {
        return status;
    }

    public String getSession_id() {
        return session_id;
    }

}
