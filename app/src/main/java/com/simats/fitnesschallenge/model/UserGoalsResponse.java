package com.simats.fitnesschallenge.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class UserGoalsResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("goals")
    private List<UserGoal> goals;

    // --- Getters ---
    public String getStatus() { return status; }
    public List<UserGoal> getGoals() { return goals; }

    // --- Setters ---
    public void setStatus(String status) { this.status = status; }
    public void setGoals(List<UserGoal> goals) { this.goals = goals; }
}