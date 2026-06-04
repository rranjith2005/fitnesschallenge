package com.simats.fitnesschallenge.model;

import com.google.gson.annotations.SerializedName;

public class CreateChallengeResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("message")
    private String message;

    // This field catches the "challenge_id" from the PHP response
    @SerializedName("challenge_id")
    private int challengeId;

    // --- Getters ---
    public String getStatus() { return status; }
    public String getMessage() { return message; }
    public int getChallengeId() { return challengeId; } // The getter for the ID
}