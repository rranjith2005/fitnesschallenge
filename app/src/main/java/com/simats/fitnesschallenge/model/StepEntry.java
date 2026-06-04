package com.simats.fitnesschallenge.model;

import com.google.gson.annotations.SerializedName; // ADDED

public class StepEntry {
    private String dayOfWeek; // This will be calculated in the adapter/activity

    // ADDED: Annotation to match the JSON key "step_date" from your PHP script
    @SerializedName("step_date")
    private String date;

    // ADDED: Annotation to match the JSON key "step_count" from your PHP script
    @SerializedName("step_count")
    private int stepCount;

    public StepEntry(String dayOfWeek, String date, int stepCount) {
        this.dayOfWeek = dayOfWeek;
        this.date = date;
        this.stepCount = stepCount;
    }

    // Getters
    public String getDayOfWeek() { return dayOfWeek; }
    public String getDate() { return date; }
    public int getStepCount() { return stepCount; }

    // Setter for day of week
    public void setDayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; }
}