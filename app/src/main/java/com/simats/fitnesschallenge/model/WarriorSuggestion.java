package com.simats.fitnesschallenge.model;

import com.google.gson.annotations.SerializedName;

public class WarriorSuggestion {

    @SerializedName("id")
    private int id;

    @SerializedName("full_name")
    private String name;

    private int avatarResId; // Placeholder for profile picture
    private String suggestionReason; // e.g., "Suggested for you"

    public WarriorSuggestion(int id, String name, int avatarResId, String suggestionReason) {
        this.id = id;
        this.name = name;
        this.avatarResId = avatarResId;
        this.suggestionReason = suggestionReason;
    }

    // --- Getters ---
    public int getId() { return id; }
    public String getName() { return name; }
    public int getAvatarResId() { return avatarResId; }
    public String getSuggestionReason() { return suggestionReason; }
}