package com.simats.fitnesschallenge.model; // Or your package name

public class NotificationData {

    private String challengeId;
    private String userId;
    private String groupId;
    private int progressPercentage;
    private String actionUrl;

    // Constructor and getters/setters
    public NotificationData() {}

    public String getChallengeId() { return challengeId; }
    public String getUserId() { return userId; }
    public String getGroupId() { return groupId; }
    public int getProgressPercentage() { return progressPercentage; }
    public String getActionUrl() { return actionUrl; }

    public void setChallengeId(String challengeId) { this.challengeId = challengeId; }
    public void setUserId(String userId) { this.userId = userId; }
    public void setGroupId(String groupId) { this.groupId = groupId; }
    public void setProgressPercentage(int progressPercentage) { this.progressPercentage = progressPercentage; }
    public void setActionUrl(String actionUrl) { this.actionUrl = actionUrl; }
}