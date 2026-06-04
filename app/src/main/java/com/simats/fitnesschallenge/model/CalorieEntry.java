package com.simats.fitnesschallenge.model;

import com.google.gson.annotations.SerializedName;

public class CalorieEntry {
    private String dayOfWeek;

    @SerializedName("step_date")
    private String date;

    // UPDATED: Changed from int to float to handle decimal values
    @SerializedName("calories_burned")
    private float calorieCount;

    public CalorieEntry(String dayOfWeek, String date, float calorieCount) { // UPDATED
        this.dayOfWeek = dayOfWeek;
        this.date = date;
        this.calorieCount = calorieCount;
    }

    // Getters and Setters
    public String getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public float getCalorieCount() { return calorieCount; } // UPDATED
    public void setCalorieCount(float calorieCount) { this.calorieCount = calorieCount; } // UPDATED
}