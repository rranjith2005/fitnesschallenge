package com.simats.fitnesschallenge.model;

public class ChallengeMode {
    private int iconResId;
    private String title;
    private String description;

    public ChallengeMode(int iconResId, String title, String description) {
        this.iconResId = iconResId;
        this.title = title;
        this.description = description;
    }

    public int getIconResId() {
        return iconResId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }
}