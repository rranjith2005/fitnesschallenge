package com.simats.fitnesschallenge.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

// This class is a wrapper for the response from 'get_user_challenge.php'
public class UserChallengesResponse {
    @SerializedName("status")
    private String status;

    // UPDATED: This now correctly uses the new 'Challenge' model.
    // This is the main fix for your error.
    @SerializedName("challenges")
    private List<Challenge> challenges;

    // --- Getters ---
    public String getStatus() { return status; }

    // This method will now correctly return a List<Challenge>
    public List<Challenge> getChallenges() { return challenges; }
}