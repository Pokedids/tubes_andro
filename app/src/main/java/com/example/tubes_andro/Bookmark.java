// Bookmark.java
package com.example.tubes_andro;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.io.Serializable;

// Entity untuk menyimpan bookmark. Primary key adalah id bookmark.
// Kita akan menyimpan ID dari TourismPlace asli sebagai foreign key (opsional, untuk sederhana tidak perlu dulu)
// dan juga data yang diperlukan untuk ditampilkan.
@Entity(tableName = "bookmarks")
public class Bookmark implements Serializable { // Serializable agar bisa dikirim antar activity jika perlu

    @PrimaryKey(autoGenerate = true)
    public int bookmarkId; // ID unik untuk setiap bookmark di database bookmark

    // Menyimpan ID dari TourismPlace asli, berguna jika perlu mengambil data TourismPlace lengkap
    public int tourismPlaceId;

    // Field-field dari TourismPlace yang ingin disimpan atau ditampilkan
    public String name;
    public String location;
    public String imageUrl;
    public String description; // Juga simpan deskripsi untuk ditampilkan di halaman detail bookmark
    public String hours;
    public String price;
    public String category;
    public double latitude;
    public double longitude;


    // Konstruktor
    public Bookmark(int tourismPlaceId, String name, String location, String imageUrl,
                    String description, String hours, String price, String category,
                    double latitude, double longitude) {
        this.tourismPlaceId = tourismPlaceId;
        this.name = name;
        this.location = location;
        this.imageUrl = imageUrl;
        this.description = description;
        this.hours = hours;
        this.price = price;
        this.category = category;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // Getters
    public int getBookmarkId() { return bookmarkId; }
    public int getTourismPlaceId() { return tourismPlaceId; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public String getImageUrl() { return imageUrl; }
    public String getDescription() { return description; }
    public String getHours() { return hours; }
    public String getPrice() { return price; }
    public String getCategory() { return category; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
}