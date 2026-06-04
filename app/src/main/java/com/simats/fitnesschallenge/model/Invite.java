package com.simats.fitnesschallenge.model;

import java.io.Serializable; // ADDED

public class Invite implements Serializable { // UPDATED: Implements Serializable
    private String inviterName;
    private int inviterAvatarResId;
    private String challengeName;
    private String challengeDate;

    public Invite(String inviterName, int inviterAvatarResId, String challengeName, String challengeDate) {
        this.inviterName = inviterName;
        this.inviterAvatarResId = inviterAvatarResId;
        this.challengeName = challengeName;
        this.challengeDate = challengeDate;
    }

    public String getInviterName() { return inviterName; }
    public int getInviterAvatarResId() { return inviterAvatarResId; }
    public String getChallengeName() { return challengeName; }
    public String getChallengeDate() { return challengeDate; }
}