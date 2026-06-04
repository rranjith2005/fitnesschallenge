package com.simats.fitnesschallenge.model; // Or your package name

public class Notification {

    public enum Type {
        CHALLENGE_INVITATION,
        FRIEND_REQUEST,
        ACHIEVEMENT,
        WORKOUT_REMINDER,
        WEEKLY_SUMMARY,
        GROUP_ACTIVITY,
        CHALLENGE_COMPLETED,
        USER_JOINED
    }

    private String id;
    private Type type;
    private String title;
    private String subtitle;
    private String extraInfo;
    private String timestamp;
    private String avatarUrl;
    private boolean isRead;
    private boolean hasActions;
    private NotificationData data;

    // Constructors
    public Notification(String id, Type type, String title, String subtitle) {
        this.id = id;
        this.type = type;
        this.title = title;
        this.subtitle = subtitle;
        this.isRead = false;
        this.hasActions = false;
    }

    // Getters and Setters
    public String getId() { return id; }
    public Type getType() { return type; }
    public String getTitle() { return title; }
    public String getSubtitle() { return subtitle; }
    public String getExtraInfo() { return extraInfo; }
    public String getTimestamp() { return timestamp; }
    public String getAvatarUrl() { return avatarUrl; }
    public boolean isRead() { return isRead; }
    public boolean hasActions() { return hasActions; }
    public NotificationData getData() { return data; }

    public void setExtraInfo(String extraInfo) { this.extraInfo = extraInfo; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
    public void setRead(boolean read) { this.isRead = read; }
    public void setHasActions(boolean hasActions) { this.hasActions = hasActions; }
    public void setData(NotificationData data) { this.data = data; }
}