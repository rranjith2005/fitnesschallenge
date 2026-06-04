package com.simats.fitnesschallenge.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class UserGoal implements Serializable {

    @SerializedName("id")
    private int id;

    @SerializedName("title")
    private String title;

    @SerializedName("progress")
    private int progress;

    // --- Getters ---
    public int getId() { return id; }
    public String getTitle() { return title; }
    public int getProgress() { return progress; }

    // --- Setters (Good practice for Gson) ---
    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setProgress(int progress) { this.progress = progress; }
}