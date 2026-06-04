package com.simats.fitnesschallenge.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class StepsHistoryResponse {
    @SerializedName("status")
    private String status;

    @SerializedName("history")
    private List<StepEntry> history;

    // ADDED: Getter for the 'status' field
    public String getStatus() {
        return status;
    }

    // ADDED: Getter for the 'history' field
    public List<StepEntry> getHistory() {
        return history;
    }
}