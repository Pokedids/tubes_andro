// TourismDetailActivity.java (Final untuk Fitur Tampilkan Rute)
package com.example.tubes_andro;

import android.content.Intent;
import android.net.Uri; // Pastikan ini diimpor
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button; // Import Button
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import java.util.Locale;

public class TourismDetailActivity extends AppCompatActivity {

    public static final String EXTRA_TOURISM_PLACE = "extra_tourism_place"; // Kunci untuk Intent
    private TourismPlace currentPlace;
    private static final String TAG = "TourismDetailActivity"; // Ubah TAG agar lebih spesifik

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.card_wisata_detail); // Pastikan ini adalah nama layout Anda

        // Ambil data TourismPlace dari Intent
        currentPlace = (TourismPlace) getIntent().getSerializableExtra(EXTRA_TOURISM_PLACE);

        if (currentPlace != null) {
            displayPlaceDetails(currentPlace);
            setupShowRouteButton(); // Panggil metode untuk tombol rute
        } else {
            Toast.makeText(this, "Data tempat wisata tidak ditemukan.", Toast.LENGTH_SHORT).show();
            finish(); // Tutup activity jika data tidak ada
        }

        // Mengatur tombol kembali di ActionBar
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
        TextView hoursText = findViewById(R.id.hoursText);
        TextView priceText = findViewById(R.id.priceText);

        titleText.setText(place.getName());
        locationText.setText(place.getLocation());
        descriptionText.setText(place.getDescription());
        hoursText.setText("Jam Buka: " + place.getHours());
        priceText.setText("Harga Tiket: " + place.getPrice());

        // Untuk category, kita masih mengisi placeholder atau menambahkannya ke CSV jika dinamis
        categoryText.setText("Kategori: " + place.getCategory()); // Sekarang menggunakan kategori dari data

        Glide.with(this)
                .load(place.getImageUrl())
                .placeholder(R.drawable.error) // Gunakan placeholder yang sudah Anda punya
                .error(R.drawable.error) // Gunakan error image yang sudah Anda punya
                .into(destinationImage);
    }

    // --- Metode untuk tombol "Tampilkan Rute" ---
    private void setupShowRouteButton() {
        Button routeButton = findViewById(R.id.routeButton); // Gunakan ID yang benar: routeButton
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

        // Bangun URI untuk Intent Google Maps
        // "google.navigation:q=" untuk navigasi langsung
        // "geo:latitude,longitude?q=" untuk menampilkan lokasi di peta dengan marker
        String uri = String.format(Locale.ENGLISH, "google.navigation:q=%f,%f(%s)", latitude, longitude, placeName);
        Uri gmmIntentUri = Uri.parse(uri);

        // Buat Intent untuk membuka Google Maps
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        mapIntent.setPackage("com.google.android.apps.maps"); // Pastikan hanya dibuka oleh Google Maps

        // Cek apakah ada aplikasi yang bisa menangani Intent ini
        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            Toast.makeText(this, "Aplikasi Google Maps tidak ditemukan. Silakan instal Google Maps.", Toast.LENGTH_LONG).show();
            Log.e(TAG, "Google Maps app not found.");
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        // Mengatur fungsionalitas tombol back di ActionBar
        onBackPressed();
        return true;
    }
}