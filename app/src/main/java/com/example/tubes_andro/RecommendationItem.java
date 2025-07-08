// RecommendationItem.java (Revisi)
package com.example.tubes_andro;

import java.io.Serializable; // Pastikan ini diimport

// RecommendationItem juga harus Serializable agar bisa dikirim di Intent jika diperlukan
// Meskipun di kasus ini, kita mengirim TourismPlace, ini good practice.
public class RecommendationItem implements Serializable {

    private TourismPlace tourismPlace; // Simpan objek TourismPlace lengkap

    public RecommendationItem(TourismPlace tourismPlace) {
        this.tourismPlace = tourismPlace;
    }

    public TourismPlace getTourismPlace() { // Getter baru untuk TourismPlace
        return tourismPlace;
    }

    // Getter lama yang sekarang mendelegasikan ke TourismPlace
    public String getTitle() { return tourismPlace.getName(); }
    public String getLocation() { return tourismPlace.getLocation(); }
    public String getImageUrl() { return tourismPlace.getImageUrl(); }
}