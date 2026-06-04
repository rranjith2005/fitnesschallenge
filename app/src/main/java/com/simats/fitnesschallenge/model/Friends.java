package com.simats.fitnesschallenge.model;

import java.io.Serializable;
import java.util.List;

public class Friends implements Serializable { // UPDATED: Implements Serializable
    private String name;
    private String username;
    private int profileImageResId;

    // ADDED: Lists to hold unique data for each friend
    private List<Achievement> achievements;
    private List<Challenges> challenges;

    public Friends(String name, String username, int profileImageResId, List<Achievement> achievements, List<Challenges> challenges) {
        this.name = name;
        this.username = username;
        this.profileImageResId = profileImageResId;
        this.achievements = achievements;
        this.challenges = challenges;
    }

    public String getName() { return name; }
    public String getUsername() { return username; }
    public int getProfileImageResId() { return profileImageResId; }
    public List<Achievement> getAchievements() { return achievements; } // ADDED
    public List<Challenges> getChallenges() { return challenges; }       // ADDED
}