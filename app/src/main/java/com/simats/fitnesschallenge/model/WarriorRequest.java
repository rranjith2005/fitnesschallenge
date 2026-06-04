package com.simats.fitnesschallenge.model;

import com.google.gson.annotations.SerializedName;

public class WarriorRequest {

    @SerializedName("request_id")
    private int requestId;

    @SerializedName("user_id")
    private int userId;

    @SerializedName("full_name")
    private String name;

    // This can be derived or added later if needed from the user's profile
    private int avatarResId;

    // This can be calculated on the client-side if needed
    private String mutualWarriorsInfo;

    // Constructor (optional, as Gson can create the object directly)
    public WarriorRequest(int requestId, int userId, String name) {
        this.requestId = requestId;
        this.userId = userId;
        this.name = name;
    }

    // --- Getters ---
    public int getRequestId() { return requestId; }
    public int getUserId() { return userId; }
    public String getName() { return name; }
    public int getAvatarResId() { return avatarResId; }
    public String getMutualWarriorsInfo() { return mutualWarriorsInfo; }
}