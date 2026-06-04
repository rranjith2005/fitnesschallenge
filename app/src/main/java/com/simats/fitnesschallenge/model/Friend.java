package com.simats.fitnesschallenge.model;

public class Friend {
    private String name;
    private int imageResId;
    private boolean isSelected;

    public Friend(String name, int imageResId) {
        this.name = name;
        this.imageResId = imageResId;
        this.isSelected = false;
    }

    public Friend(String davidChen, String s, String urlToImage3) {
    }

    public String getName() {
        return name;
    }

    public int getImageResId() {
        return imageResId;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }
}
