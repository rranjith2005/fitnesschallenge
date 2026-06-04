package com.simats.fitnesschallenge.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class CaloriesHistoryResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("history")
    private List<CalorieEntry> history;

    // --- Getters ---

    public String getStatus() {
        return status;
    }

    public List<CalorieEntry> getHistory() {
        return history;
    }
}