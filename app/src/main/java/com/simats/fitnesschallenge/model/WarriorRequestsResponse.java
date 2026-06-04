package com.simats.fitnesschallenge.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class WarriorRequestsResponse {
    @SerializedName("status")
    private String status;
    @SerializedName("requests")
    private List<WarriorRequest> requests;

    public String getStatus() { return status; }
    public List<WarriorRequest> getRequests() { return requests; }
}