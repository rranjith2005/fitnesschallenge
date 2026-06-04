package com.simats.fitnesschallenge.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class UserProfile implements Serializable {

    @SerializedName("id")
    private int id;
    @SerializedName("full_name")
    private String fullName;
    @SerializedName("username")
    private String username;
    @SerializedName("email")
    private String email;
    @SerializedName("phone")
    private String phone;
    @SerializedName("height")
    private String height;
    @SerializedName("weight")
    private String weight;
    @SerializedName("age")
    private int age;
    @SerializedName("fitness_level")
    private String fitnessLevel;
    @SerializedName("weekly_goal")
    private String weeklyGoal;
    @SerializedName("bio")
    private String bio;
    @SerializedName("profile_photo_url")
    private String profilePhotoUrl;

    // --- Getters for all fields ---
    public int getId() { return id; }
    public String getFullName() { return fullName; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getHeight() { return height; }
    public String getWeight() { return weight; }
    public int getAge() { return age; }
    public String getFitnessLevel() { return fitnessLevel; }
    public String getWeeklyGoal() { return weeklyGoal; }
    public String getBio() { return bio; }
    public String getProfilePhotoUrl() { return profilePhotoUrl; }
}