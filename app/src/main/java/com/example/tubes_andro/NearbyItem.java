// NearbyItem.java (Revisi)
package com.example.tubes_andro;

import java.io.Serializable; // Pastikan ini diimport

// NearbyItem juga harus Serializable
public class NearbyItem implements Serializable {

    private TourismPlace tourismPlace; // Simpan objek TourismPlace lengkap
    private String distance; // Ini tetap perlu untuk section "Dekat lokasimu"

    public NearbyItem(TourismPlace tourismPlace, String distance) {
        this.tourismPlace = tourismPlace;
        this.distance = distance;
    }

    public TourismPlace getTourismPlace() { // Getter baru untuk TourismPlace
        return tourismPlace;
    }

    // Getter lama yang mendelegasikan ke TourismPlace
    public String getTitle() { return tourismPlace.getName(); }
    public String getLocation() { return tourismPlace.getLocation(); }
    public String getDescription() { return tourismPlace.getDescription(); }
    public String getImageUrl() { return tourismPlace.getImageUrl(); }

    public String getDistance() { return distance; } // Getter untuk distance tetap
}