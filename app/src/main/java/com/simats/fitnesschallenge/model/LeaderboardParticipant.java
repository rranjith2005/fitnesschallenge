package com.simats.fitnesschallenge.model;

import com.google.gson.annotations.SerializedName;

public class LeaderboardParticipant {

    @SerializedName("user_id")
    private int userId;

    @SerializedName("full_name")
    private String fullName;

    @SerializedName("total_score")
    private int totalScore;

    // --- Getters ---
    public int getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public int getTotalScore() { return totalScore; }
}