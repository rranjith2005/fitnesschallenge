package com.simats.fitnesschallenge.model;

import java.io.Serializable;

public class Challenges implements Serializable { // UPDATED: Implements Serializable
    private String title;
    private int progress;

    public Challenges(String title, int progress) {
        this.title = title;
        this.progress = progress;
    }
    public String getTitle() { return title; }
    public int getProgress() { return progress; }
}