package com.simats.fitnesschallenge.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class AvailableChallengesResponse {

    @SerializedName("status")
    private String status;

    // UPDATED: This now correctly uses the new 'Challenge' model.
    // The JSON key from your PHP is "data".
    @SerializedName("data")
    private List<Challenge> challenges;

    // --- Getters ---
    public String getStatus() { return status; }

    // This method will now correctly return a List<Challenge>
    public List<Challenge> getChallenges() { return challenges; }
}