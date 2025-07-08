// TourismDetailActivity.java (Revisi untuk menampilkan Jam Buka dan Harga Tiket)
package com.example.tubes_andro;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;

public class TourismDetailActivity extends AppCompatActivity {

    public static final String EXTRA_TOURISM_PLACE = "extra_tourism_place";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.card_wisata_detail);

        ImageView destinationImage = findViewById(R.id.destinationImage);
        TextView titleText = findViewById(R.id.titleText);
        TextView locationText = findViewById(R.id.locationText);
        TextView descriptionText = findViewById(R.id.descriptionText);
        TextView categoryText = findViewById(R.id.categoryText);
        TextView hoursText = findViewById(R.id.hoursText);     // Referensi ke TextView jam buka
        TextView priceText = findViewById(R.id.priceText);     // Referensi ke TextView harga tiket

        TourismPlace tourismPlace = (TourismPlace) getIntent().getSerializableExtra(EXTRA_TOURISM_PLACE);

        if (tourismPlace != null) {
            titleText.setText(tourismPlace.getName());
            locationText.setText(tourismPlace.getLocation());
            descriptionText.setText(tourismPlace.getDescription());

            Glide.with(this)
                    .load(tourismPlace.getImageUrl())
                    .placeholder(R.drawable.error)
                    .error(R.drawable.error)
                    .into(destinationImage);

            // === PENTING: Mengisi data Jam Buka dan Harga Tiket dari objek TourismPlace ===
            hoursText.setText(tourismPlace.getHours());
            priceText.setText(tourismPlace.getPrice());

            // Untuk category, kita masih perlu mengisi placeholder atau menambahkannya ke CSV jika dinamis
            categoryText.setText("Kategori: Umum"); // Contoh placeholder
        } else {
            titleText.setText("Data tidak ditemukan");
            // Anda bisa menyembunyikan view lainnya atau tampilkan pesan error
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(tourismPlace != null ? tourismPlace.getName() : "Detail Tempat");
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}