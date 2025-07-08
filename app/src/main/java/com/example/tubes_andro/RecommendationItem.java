package com.example.tubes_andro;

public class RecommendationItem {
    private String title;
    private String location;
    private int imageResource;

    public RecommendationItem(String title, String location, int imageResource) {
        this.title = title;
        this.location = location;
        this.imageResource = imageResource;
    }

    public String getTitle() {
        return title;
    }

    public String getLocation() {
        return location;
    }

    public int getImageResource() {
        return imageResource;
    }
}