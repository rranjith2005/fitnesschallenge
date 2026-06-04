package com.simats.fitnesschallenge.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class MyWarriorsResponse {
    @SerializedName("status")
    private String status;

    @SerializedName("warriors")
    private List<Warrior> warriors;

    // --- Getters ---
    public String getStatus() { return status; }
    public List<Warrior> getWarriors() { return warriors; }
}
