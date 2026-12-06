package model;

public class Puzzle {
    private final int id;
    private String question;
    private String difficulty;
    private String solution;

    public Puzzle(int id, String question, String difficulty, String solution) {
        this.id = id;
        this.question = question;
        this.difficulty = difficulty;
        this.solution = solution;
    }

    public int getId() {
        return id;
    }

    public String getQuestion() {
        return question;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getSolution() {
        return solution;
    }

    public String toString() {
        return "Puzzle #" + id + " [" + difficulty + "]"
                + "\n  Question: " + question
                + "\n  Solution: " + solution;
    }
}
