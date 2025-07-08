// TourismPlaceDao.java
package com.example.tubes_andro;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import java.util.List;

// Anotasi @Dao menandakan ini adalah Data Access Object
@Dao
public interface TourismPlaceDao {

    // Metode untuk memasukkan satu atau lebih TourismPlace ke database
    @Insert
    void insert(TourismPlace tourismPlace);

    // Metode untuk mendapatkan semua tempat wisata dari database, diurutkan berdasarkan nama
    @Query("SELECT * FROM tourism_places ORDER BY name ASC")
    List<TourismPlace> getAllTourismPlaces();

    // Metode untuk mendapatkan tempat wisata berdasarkan ID
    @Query("SELECT * FROM tourism_places WHERE id = :id")
    TourismPlace getTourismPlaceById(int id);

    // Metode untuk memperbarui tempat wisata yang sudah ada
    @Update
    void update(TourismPlace tourismPlace);

    // Metode untuk menghapus satu atau lebih tempat wisata
    @Delete
    void delete(TourismPlace tourismPlace);

    // Metode untuk menghapus semua data (berguna untuk testing atau mengisi ulang)
    @Query("DELETE FROM tourism_places")
    void deleteAll();
}