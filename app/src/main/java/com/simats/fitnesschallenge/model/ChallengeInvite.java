package com.simats.fitnesschallenge.model;

import com.google.gson.annotations.SerializedName;

public class ChallengeInvite {

    @SerializedName("invite_id")
    private int inviteId;

    @SerializedName("challenge_title")
    private String challengeTitle;

    @SerializedName("inviter_name")
    private String inviterName;

    @SerializedName("created_at")
    private String createdAt;

    // --- Getters ---
    public int getInviteId() { return inviteId; }
    public String getChallengeTitle() { return challengeTitle; }
    public String getInviterName() { return inviterName; }
    public String getCreatedAt() { return createdAt; }
}