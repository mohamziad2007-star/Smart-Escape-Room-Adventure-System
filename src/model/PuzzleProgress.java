package model;
import enums.PuzzleStatus;
import exceptions.InvalidUserDataException;

import java.time.LocalDateTime;

public class PuzzleProgress {
    private  PuzzleStatus status;
    private int hintsUesdher;
    private int attempts;
    private LocalDateTime solvedat;
    private final Puzzle puzzle;

    public PuzzleProgress(Puzzle puzzle){
        if(puzzle==null){
            throw new InvalidUserDataException("Puzzle must not be null");
        }
        this.status= PuzzleStatus.LOCKED;
        this.puzzle=puzzle;
        this.hintsUesdher=0;
        this.attempts=0;
        this.solvedat=null;
    }


    public void unlock(){
        if(this.status==PuzzleStatus.LOCKED){
             this.status= PuzzleStatus.UNLOCKED;
        }
    }
    public void markSolved(){
        if(this.status==PuzzleStatus.UNLOCKED){
            this.status=PuzzleStatus.SOLVED;
            this.solvedat=LocalDateTime.now();
        }
    }
    public Clue usehint(){
        if(this.status==PuzzleStatus.UNLOCKED){
            Clue clue=this.puzzle.getClueAt(this.hintsUesdher);
            if(clue !=null){
            this.hintsUesdher++;
            }
            return clue;
        }
        return null;
    }

    public int increattempts(){
       return ++attempts;
    }
    public PuzzleStatus getstatus(){
        return status;
    }
    public int getHintsUesdher(){
        return hintsUesdher;
    }
    public int getAttempts() {
        return attempts;
    }
    public LocalDateTime getSolvedat(){
        return solvedat;
    }
    public Puzzle getPuzzle(){
        return puzzle;
    }

}


