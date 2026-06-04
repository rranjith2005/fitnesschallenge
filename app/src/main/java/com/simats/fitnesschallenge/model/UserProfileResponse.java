package com.simats.fitnesschallenge.model;

import com.google.gson.annotations.SerializedName;

public class UserProfileResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("user")
    private UserProfile user;

    public String getStatus() { return status; }
    public UserProfile getUser() { return user; }
}