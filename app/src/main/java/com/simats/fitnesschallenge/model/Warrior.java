package com.simats.fitnesschallenge.model;

import com.google.gson.annotations.SerializedName;

public class Warrior {

    @SerializedName("id")
    private int id;

    @SerializedName("full_name")
    private String name;

    @SerializedName("email")
    private String email;

    // --- Getters ---
    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
}