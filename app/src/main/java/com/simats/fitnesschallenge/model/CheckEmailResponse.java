package com.simats.fitnesschallenge.model;

import com.google.gson.annotations.SerializedName;

public class CheckEmailResponse {

    // This field will capture the "status" key from the JSON (e.g., "success").
    @SerializedName("status")
    private String status;

    // This field will capture the "exists" key from the JSON (true or false).
    @SerializedName("exists")
    private boolean exists;

    // --- Getters ---

    public String getStatus() {
        return status;
    }

    /**
     * This is the getter for the boolean field. By convention,
     * the getter for a boolean is named with "is" instead of "get".
     * @return true if the email exists on the server, false otherwise.
     */
    public boolean isExists() {
        return exists;
    }
}