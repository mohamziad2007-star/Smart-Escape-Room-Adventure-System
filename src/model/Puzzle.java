package model;

import enums.Difficulty;
import exceptions.InvalidUserDataException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Puzzle {
    private final String puzzleId;
    private String title;
    private String prompt;
    private Difficulty difficulty;
    private String solution;
    private final int sequenceNumber;
    private final List<Clue> clues = new ArrayList<>();

    public Puzzle(String puzzleId, String title, String prompt, Difficulty difficulty, String solution,
            int sequenceNumber) {
        if (puzzleId == null || puzzleId.trim().isEmpty()) {
            throw new InvalidUserDataException("puzzle id is required");
        }
        if ((prompt == null || prompt.trim().isEmpty()) || (difficulty == null) ||
                (title == null || title.trim().isEmpty()) || (solution == null || solution.trim().isEmpty())) {
            throw new InvalidUserDataException("puzzle or prompt or title or difficulty or solution is required");
        }
        if (sequenceNumber <= 0) {
            throw new InvalidUserDataException("sequence number must be greater than zero");
        }

        this.puzzleId = puzzleId;
        this.title = title;
        this.prompt = prompt;
        this.difficulty = difficulty;
        this.solution = solution;
        this.sequenceNumber = sequenceNumber;
    }

    public boolean isCorrectAnswer(String answer) {
        if (answer == null || this.solution == null) {
            return false;
        }
        return this.solution.trim().equalsIgnoreCase(answer.trim());
    }

    public void addClue(Clue c) {
        if (c != null) {
            this.clues.add(c);
            this.clues.sort(Comparator.comparingInt(Clue::getOrder));
        }
    }

    public Clue getClueAt(int index) {
        if (index < 0 || index >= this.clues.size()) {
            return null;
        }
        return this.clues.get(index);
    }

    public String getPuzzleId() {
        return puzzleId;
    }

    public String getTitle() {
        return title;
    }

    public String getPrompt() {
        return prompt;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public String getSolution() {
        return solution;
    }

    public int getSequenceNumber() {
        return sequenceNumber;
    }

    public List<Clue> getClues() {
        return Collections.unmodifiableList(clues);
    }

}
