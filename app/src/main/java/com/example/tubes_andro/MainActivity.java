// MainActivity.java (Revisi untuk "Lihat Semua" Click Listener)
package com.example.tubes_andro;

import android.content.Intent; // Import Intent
import android.os.Bundle;
import android.util.Log;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View; // Import View
import android.widget.EditText;
import android.widget.TextView; // Import TextView

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recommendationRecyclerView;
    private RecyclerView nearbyRecyclerView;
    private TourismPlaceDao tourismPlaceDao;

    private RecommendationAdapter recommendationAdapter;
    private NearbyAdapter nearbyAdapter;

    private EditText searchEditText;
    private List<TourismPlace> allTourismPlaces;

    private TextView seeAllRecommendationsText; // Deklarasi TextView "Lihat semua" Rekomendasi
    private TextView seeAllNearbyText;           // Deklarasi TextView "Lihat semua" Dekat Lokasimu

    private static final String TAG = "MainActivityDebug";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.beranda);

        tourismPlaceDao = AppDatabase.getDatabase(MainActivity.this).tourismPlaceDao();

        initViews();
        setupRecyclerViews();
        loadDataFromDatabase();
        setupSearch();
        setupSeeAllButtons(); // Panggil metode baru untuk tombol "Lihat Semua"
    }

    private void initViews() {
        recommendationRecyclerView = findViewById(R.id.recommendationRecyclerView);
        nearbyRecyclerView = findViewById(R.id.nearbyRecyclerView);
        searchEditText = findViewById(R.id.searchEditText);
        seeAllRecommendationsText = findViewById(R.id.seeAllRecommendationsText); // Pastikan ID ini ada di beranda.xml
        seeAllNearbyText = findViewById(R.id.seeAllNearbyText);                   // Pastikan ID ini ada di beranda.xml
    }

    private void setupRecyclerViews() {
        recommendationAdapter = new RecommendationAdapter(new ArrayList<RecommendationItem>(), MainActivity.this);
        nearbyAdapter = new NearbyAdapter(new ArrayList<NearbyItem>(), MainActivity.this);

        recommendationRecyclerView.setLayoutManager(
                new LinearLayoutManager(MainActivity.this, LinearLayoutManager.HORIZONTAL, false)
        );
        recommendationRecyclerView.setAdapter(recommendationAdapter);

        nearbyRecyclerView.setLayoutManager(new LinearLayoutManager(MainActivity.this));
        nearbyRecyclerView.setAdapter(nearbyAdapter);

        Log.d(TAG, "RecyclerViews and Adapters initialized.");
    }

    private void loadDataFromDatabase() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<TourismPlace> placesFromDb = tourismPlaceDao.getAllTourismPlaces();
            allTourismPlaces = new ArrayList<>(placesFromDb);
            Log.d(TAG, "Data loaded from DB. Total places: " + allTourismPlaces.size());

            filterData("");
        });
    }

    private void setupSearch() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().toLowerCase(Locale.getDefault());
                filterData(query);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterData(String query) {
        List<RecommendationItem> filteredRecommendations = new ArrayList<>();
        List<NearbyItem> filteredNearbyItems = new ArrayList<>();

        if (allTourismPlaces != null && !allTourismPlaces.isEmpty()) {
            if (query.isEmpty()) {
                for (TourismPlace place : allTourismPlaces) {
                    filteredRecommendations.add(new RecommendationItem(place));
                    filteredNearbyItems.add(new NearbyItem(place, "Jarak N/A"));
                }
            } else {
                for (TourismPlace place : allTourismPlaces) {
                    if (place.getName().toLowerCase(Locale.getDefault()).contains(query) ||
                            place.getDescription().toLowerCase(Locale.getDefault()).contains(query) ||
                            place.getLocation().toLowerCase(Locale.getDefault()).contains(query)) {
                        filteredRecommendations.add(new RecommendationItem(place));
                        filteredNearbyItems.add(new NearbyItem(place, "Jarak N/A"));
                    }
                }
            }
        }

        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                recommendationAdapter.updateData(filteredRecommendations);
                nearbyAdapter.updateData(filteredNearbyItems);
                Log.d(TAG, "Adapters updated. Recommendation items: " + filteredRecommendations.size() + ", Nearby items: " + filteredNearbyItems.size());
            }
        });
    }

    // --- Metode baru untuk setup tombol "Lihat Semua" ---
    private void setupSeeAllButtons() {
        // Pastikan ID TextView "Lihat semua" ada di beranda.xml
        // Jika belum ada, Anda perlu menambahkan android:id pada TextView "Lihat semua" di beranda.xml
        // Contoh: android:id="@+id/seeAllRecommendationsText"
        //         android:id="@+id/seeAllNearbyText"

        // Untuk "Lihat semua" Rekomendasi
        TextView seeAllRecommendations = findViewById(R.id.seeAllRecommendationsText);
        if (seeAllRecommendations != null) {
            seeAllRecommendations.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(MainActivity.this, AllRecommendationsActivity.class);
                    startActivity(intent);
                }
            });
        } else {
            Log.e(TAG, "TextView with ID 'seeAllRecommendationsText' not found in beranda.xml");
        }


        // Untuk "Lihat semua" Dekat Lokasimu
        TextView seeAllNearby = findViewById(R.id.seeAllNearbyText);
        if (seeAllNearby != null) {
            seeAllNearby.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(MainActivity.this, AllNearbyActivity.class);
                    startActivity(intent);
                }
            });
        } else {
            Log.e(TAG, "TextView with ID 'seeAllNearbyText' not found in beranda.xml");
        }
    }
}