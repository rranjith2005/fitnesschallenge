package com.simats.fitnesschallenge.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable; // ADD THIS IMPORT

// This model is now the "source of truth" for all challenge data.
// It implements Serializable so it can be passed between activities in an Intent.
public class Challenge implements Serializable {

    @SerializedName("id")
    private int id;

    @SerializedName("title")
    private String title;

    @SerializedName("description")
    private String description;

    @SerializedName("creator_name")
    private String creatorName;

    @SerializedName("participant_count")
    private int participantCount;

    @SerializedName("duration")
    private int duration;

    // --- Getters for all fields ---
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCreatorName() { return creatorName; }
    public int getParticipantCount() { return participantCount; }
    public int getDuration() { return duration; }
}