// TourismPlace.java (Revisi untuk Kategori)
package com.example.tubes_andro;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.io.Serializable;

@Entity(tableName = "tourism_places")
public class TourismPlace implements Serializable {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;
    public String location;
    public String description;
    public String imageUrl;
    public double latitude;
    public double longitude;
    public String hours;
    public String price;
    public String category; // Tambahkan field ini

    // Konstruktor baru yang menyertakan kategori
    public TourismPlace(String name, String location, String description, String imageUrl,
                        double latitude, double longitude, String hours, String price, String category) { // Parameter baru
        this.name = name;
        this.location = location;
        this.description = description;
        this.imageUrl = imageUrl;
        this.latitude = latitude;
        this.longitude = longitude;
        this.hours = hours;
        this.price = price;
        this.category = category; // Inisialisasi field baru
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getHours() { return hours; }
    public String getPrice() { return price; }
    public String getCategory() { return category; } // Getter untuk field baru
}