package com.simats.fitnesschallenge.model;

import java.io.Serializable;

public class UserChallenge implements Serializable {
    private String name;
    private String dates;
    private String participantInfo;
    private String createdBy;
    private String imageUriString;
    private int creatorImageResId;

    public UserChallenge(String name, String dates, String participantInfo, String createdBy, String imageUriString, int creatorImageResId) {
        this.name = name;
        this.dates = dates;
        this.participantInfo = participantInfo;
        this.createdBy = createdBy;
        this.imageUriString = imageUriString;
        this.creatorImageResId = creatorImageResId;
    }

    // Add getters for all fields
    public String getName() { return name; }
    public String getDates() { return dates; }
    public String getParticipantInfo() { return participantInfo; }
    public String getCreatedBy() { return createdBy; }
    public String getImageUriString() { return imageUriString; }
    public int getCreatorImageResId() { return creatorImageResId; }
}