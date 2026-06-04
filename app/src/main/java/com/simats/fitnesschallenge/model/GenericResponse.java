package com.simats.fitnesschallenge.model;

import com.google.gson.annotations.SerializedName;

public class GenericResponse {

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
}