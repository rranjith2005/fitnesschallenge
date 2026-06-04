package com.simats.fitnesschallenge.model;

import com.google.gson.annotations.SerializedName;

public class StepSaveResponse {
    @SerializedName("status")
    private String status;
    @SerializedName("message")
    private String message;

    // Add getters for status and message
}