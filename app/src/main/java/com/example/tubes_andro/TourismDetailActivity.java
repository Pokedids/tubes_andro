// TourismDetailActivity.java (Revisi untuk Kategori Dinamis)
package com.example.tubes_andro;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import java.util.Locale;

public class TourismDetailActivity extends AppCompatActivity {

    public static final String EXTRA_TOURISM_PLACE = "extra_tourism_place";
    private TourismPlace currentPlace;
    private static final String TAG = "TourismDetailActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.card_wisata_detail);

        currentPlace = (TourismPlace) getIntent().getSerializableExtra(EXTRA_TOURISM_PLACE);

        if (currentPlace != null) {
            displayPlaceDetails(currentPlace);
            setupShowRouteButton();
        } else {
            Toast.makeText(this, "Data tempat wisata tidak ditemukan.", Toast.LENGTH_SHORT).show();
            finish();
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(currentPlace != null ? currentPlace.getName() : "Detail Tempat");
        }
    }

    private void displayPlaceDetails(TourismPlace place) {
        ImageView destinationImage = findViewById(R.id.destinationImage);
        TextView titleText = findViewById(R.id.titleText);
        TextView locationText = findViewById(R.id.locationText);
        TextView descriptionText = findViewById(R.id.descriptionText);
        TextView categoryText = findViewById(R.id.categoryText);
        ImageView categoryIcon = findViewById(R.id.categoryIcon); // Inisialisasi categoryIcon
        TextView hoursText = findViewById(R.id.hoursText);
        TextView priceText = findViewById(R.id.priceText);

        titleText.setText(place.getName());
        locationText.setText(place.getLocation());
        descriptionText.setText(place.getDescription());
        hoursText.setText("Jam Buka: " + place.getHours());
        priceText.setText("Harga Tiket: " + place.getPrice());

        // === PERUBAHAN DI SINI: SET KATEGORI DAN IKON DINAMIS ===
        categoryText.setText(place.getCategory()); // Set teks kategori dari data

        // Set ikon kategori berdasarkan nama kategori
        int iconResId = getCategoryIcon(place.getCategory());
        if (iconResId != 0) {
            categoryIcon.setImageResource(iconResId);
        } else {
            categoryIcon.setImageResource(R.drawable.error); // Ikon default jika kategori tidak dikenal
        }
        // === AKHIR PERUBAHAN ===

        Glide.with(this)
                .load(place.getImageUrl())
                .placeholder(R.drawable.error)
                .error(R.drawable.error)
                .into(destinationImage);
    }

    // --- Metode Baru: Mengembalikan Resource ID Ikon Berdasarkan Kategori ---
    private int getCategoryIcon(String category) {
        // Pastikan nama kategori sesuai dengan yang ada di CSV Anda
        // Dan pastikan drawable ic_recreation, ic_park, dst. ada di res/drawable
        switch (category.toLowerCase(Locale.getDefault())) {
            case "rekreasi":
                return R.drawable.rekreasi; // Sesuaikan dengan nama drawable Anda
            case "taman":
                return R.drawable.taman;     // Sesuaikan dengan nama drawable Anda
            case "kuliner":
                return R.drawable.kuliner;   // Sesuaikan dengan nama drawable Anda
            case "pemandangan":
                return R.drawable.pemandangan; // Sesuaikan dengan nama drawable Anda
            case "agrowisata":
                return R.drawable.agrowisata; // Sesuaikan dengan nama drawable Anda
            case "alam":
                return R.drawable.alam;       // Sesuaikan dengan nama drawable Anda
            case "museum":
                return R.drawable.museum;     // Sesuaikan dengan nama drawable Anda
            case "edukasi":
                return R.drawable.edukasi;   // Sesuaikan dengan nama drawable Anda
            default:
                return 0; // Mengembalikan 0 jika kategori tidak dikenal (akan menggunakan ikon default)
        }
    }

    private void setupShowRouteButton() {
        Button routeButton = findViewById(R.id.routeButton);
        if (routeButton != null) {
            routeButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    findAndShowRoute();
                }
            });
        } else {
            Log.e(TAG, "Button with ID 'routeButton' not found in card_wisata_detail.xml");
        }
    }

    private void findAndShowRoute() {
        if (currentPlace == null) {
            Toast.makeText(this, "Lokasi tujuan tidak tersedia.", Toast.LENGTH_SHORT).show();
            return;
        }

        double latitude = currentPlace.getLatitude();
        double longitude = currentPlace.getLongitude();
        String placeName = currentPlace.getName();

        String uri = String.format(Locale.ENGLISH,
                "http://maps.google.com/maps?saddr=Current+Location&daddr=%f,%f(%s)&travelmode=driving&dir_action=navigate", // Ini adalah format URL yang benar
                latitude, longitude, Uri.encode(placeName));
        Uri gmmIntentUri = Uri.parse(uri);

        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);

        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            Toast.makeText(this, "Tidak ada aplikasi peta yang ditemukan untuk menampilkan rute. Silakan instal Google Maps atau aplikasi peta lainnya.", Toast.LENGTH_LONG).show();
            Log.e(TAG, "No map application found to handle the intent: " + gmmIntentUri.toString());
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}