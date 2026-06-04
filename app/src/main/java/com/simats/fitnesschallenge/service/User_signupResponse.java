package com.simats.fitnesschallenge.service; // Or your model package

import com.google.gson.annotations.SerializedName;

public class User_signupResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("message")
    private String message;

    // --- Getters ---
    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    // --- ADDED: The isSuccess() method you requested ---
    /**
     * This is a helper method that checks if the API call was successful
     * by looking at the 'status' string from the server's JSON response.
     * @return true if the status is "success", false otherwise.
     */
    public boolean isSuccess() {
        return "success".equalsIgnoreCase(status);
    }
}