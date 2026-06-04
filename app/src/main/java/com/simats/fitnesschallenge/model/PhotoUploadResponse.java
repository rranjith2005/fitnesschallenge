package com.simats.fitnesschallenge.model;

import com.google.gson.annotations.SerializedName;

public class PhotoUploadResponse {
    @SerializedName("status")
    private String status;
    @SerializedName("message")
    private String message;
    @SerializedName("photo_url")
    private String photoUrl;

    public String getStatus() { return status; }
    public String getMessage() { return message; }
    public String getPhotoUrl() { return photoUrl; }
}