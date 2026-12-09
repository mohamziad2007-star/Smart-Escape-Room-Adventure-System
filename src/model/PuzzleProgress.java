package model;
import enums.PuzzleStatus;
import exceptions.InvalidUserDataException;

import java.time.LocalDateTime;

public class PuzzleProgress {
    private  PuzzleStatus status;
    private int hintsUsedHere;
    private int attempts;
    private LocalDateTime solvedAt;
    private final Puzzle puzzle;

    public PuzzleProgress(Puzzle puzzle){
        if(puzzle==null){
            throw new InvalidUserDataException("Puzzle must not be null");
        }
        this.status= PuzzleStatus.LOCKED;
        this.puzzle=puzzle;
        this.hintsUsedHere=0;
        this.attempts=0;
        this.solvedAt=null;
    }


    public void unlock(){
        if(this.status==PuzzleStatus.LOCKED){
             this.status= PuzzleStatus.UNLOCKED;
        }
    }
    public void markSolved(){
        if(this.status==PuzzleStatus.UNLOCKED){
            this.status=PuzzleStatus.SOLVED;
            this.solvedAt=LocalDateTime.now();
        }
    }
    public Clue usehint(){
        if(this.status==PuzzleStatus.UNLOCKED){
            Clue clue=this.puzzle.getClueAt(this.hintsUsedHere);
            if(clue !=null){
            this.hintsUsedHere++;
            }
            return clue;
        }
        return null;
    }

    public int increaseAttempts(){
       return ++attempts;
    }
    public PuzzleStatus getstatus(){
        return status;
    }
    public int getHintsUsedHere(){
        return hintsUsedHere;
    }
    public int getAttempts() {
        return attempts;
    }
    public LocalDateTime getSolvedAt(){
        return solvedAt;
    }
    public Puzzle getPuzzle(){
        return puzzle;
    }

    public PuzzleStatus getStatus() {
        return status;
    }
}


