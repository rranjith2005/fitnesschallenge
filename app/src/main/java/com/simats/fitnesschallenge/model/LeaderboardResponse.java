package com.simats.fitnesschallenge.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class LeaderboardResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("leaderboard")
    private List<LeaderboardEntry> leaderboard;

    // --- Getters ---
    public String getStatus() { return status; }
    public List<LeaderboardEntry> getLeaderboard() { return leaderboard; }
}