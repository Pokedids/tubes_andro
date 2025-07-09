// TourismPlace.java (Revisi untuk Jam Buka dan Harga Tiket)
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
    public String hours;    // Tambahkan field ini
    public String price;    // Tambahkan field ini

    // Konstruktor baru yang menyertakan hours dan price
    public TourismPlace(String name, String location, String description, String imageUrl,
                        double latitude, double longitude, String hours, String price) { // Parameter baru
        this.name = name;
        this.location = location;
        this.description = description;
        this.imageUrl = imageUrl;
        this.latitude = latitude;
        this.longitude = longitude;
        this.hours = hours; // Inisialisasi field baru
        this.price = price; // Inisialisasi field baru
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getHours() { return hours; } // Getter untuk field baru
    public String getPrice() { return price; } // Getter untuk field baru
}