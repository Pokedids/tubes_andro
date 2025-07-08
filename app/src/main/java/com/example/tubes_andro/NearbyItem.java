package com.example.tubes_andro;

public class NearbyItem {
    private String title;
    private String location;
    private String distance;
    private String description;
    private int imageResource;

    public NearbyItem(String title, String location, String distance, String description, int imageResource) {
        this.title = title;
        this.location = location;
        this.distance = distance;
        this.description = description;
        this.imageResource = imageResource;
    }

    public String getTitle() {
        return title;
    }

    public String getLocation() {
        return location;
    }

    public String getDistance() {
        return distance;
    }

    public String getDescription() {
        return description;
    }

    public int getImageResource() {
        return imageResource;
    }
}