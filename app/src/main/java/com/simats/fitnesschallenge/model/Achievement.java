package com.simats.fitnesschallenge.model;

import java.io.Serializable;

public class Achievement implements Serializable { // UPDATED: Implements Serializable
    private String title;
    private String description;

    public Achievement(String title, String description) {
        this.title = title;
        this.description = description;
    }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
}