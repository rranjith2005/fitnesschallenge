package com.simats.fitnesschallenge.model;

public class Habit {
    private int imageResId;
    private String title;

    public Habit(int imageResId, String title) {
        this.imageResId = imageResId;
        this.title = title;
    }

    public int getImageResId() {
        return imageResId;
    }

    public String getTitle() {
        return title;
    }
}