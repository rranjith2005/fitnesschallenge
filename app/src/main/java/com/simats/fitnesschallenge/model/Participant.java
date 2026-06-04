package com.simats.fitnesschallenge.model;

public class Participant {
    private int rank;
    private String name;
    private int avatarResId;
    private String score;
    private int progressPercentage; // ADDED

    public Participant(int rank, String name, int avatarResId, String score, int progressPercentage) {
        this.rank = rank;
        this.name = name;
        this.avatarResId = avatarResId;
        this.score = score;
        this.progressPercentage = progressPercentage; // ADDED
    }

    public int getRank() { return rank; }
    public String getName() { return name; }
    public int getAvatarResId() { return avatarResId; }
    public String getScore() { return score; }
    public int getProgressPercentage() { return progressPercentage; } // ADDED
}