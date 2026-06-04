package com.simats.fitnesschallenge.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class InvitesResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("invites")
    private List<ChallengeInvite> invites;

    // --- Getters ---
    public String getStatus() { return status; }
    public List<ChallengeInvite> getInvites() { return invites; }
}