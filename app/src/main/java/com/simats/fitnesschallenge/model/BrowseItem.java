package com.simats.fitnesschallenge.model;

public class BrowseItem {
    private int imageResId;
    private String title;
    private String type; // To know which activity to open

    public BrowseItem(int imageResId, String title, String type) {
        this.imageResId = imageResId;
        this.title = title;
        this.type = type;
    }
    public int getImageResId() { return imageResId; }
    public String getTitle() { return title; }
    public String getType() { return type; }
}