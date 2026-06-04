package com.simats.fitnesschallenge.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class FindWarriorsResponse {
    @SerializedName("status")
    private String status;
    @SerializedName("users")
    private List<WarriorSuggestion> users;

    public String getStatus() { return status; }
    public List<WarriorSuggestion> getUsers() { return users; }
}