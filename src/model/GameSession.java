package model;
//Gamesession
import enums.PuzzleStatus ;
import enums.SessionStatus ;
import enums.PuzzleStatus;
import java.time.Duration ;
import java.time.LocalDateTime ;
import java.util.ArrayList ;
import java.util.List ;

public class GameSession {
    private String session_id;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int maxDurationMinautes;
    private SessionStatus status;
    private int hintsUsed;
    private int score;

    private List <PuzzleProgress> ;
    progressList = new ArrayList <> ();

    public void start()
    {
        startTime=LocalDateTime.now();

        status=SessionStatus.ACTIVE;
    }

    public GameSession(String session_id , int maxDurationMinautes)
    {
        this.session_id=session_id;
        this.maxDurationMinautes=maxDurationMinautes;
        this.status=SessionStatus.BOOKED;
        this.hintsUsed = 0;
        this.score = 0 ;
    }
    public long getRemainingSeconds()
    {
        if(startTime==null) {
            return maxDurationMinautes * 60L;

        }

        LocalDateTime deadline=startTime.plusMinutes(maxDurationMinautes);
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

    public int getPuzzlesSolved()
    {
        int count = 0 ;

        for(PuzzleProgress p : progressList)
        {
            if (p.status() == PuzzleStatus.SOLVES)
            {
                count++;
            }
        }
        return count;
    }

    public void setScore(int score)
    {
        this.score=score;
    }


}
