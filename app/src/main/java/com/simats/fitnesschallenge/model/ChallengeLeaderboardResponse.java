package com.simats.fitnesschallenge.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ChallengeLeaderboardResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("leaderboard")
    private List<LeaderboardParticipant> leaderboard;

    public String getStatus() { return status; }
    public List<LeaderboardParticipant> getLeaderboard() { return leaderboard; }
}