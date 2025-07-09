// AllRecommendationsActivity.java (Revisi untuk pakai FullPlaceListAdapter)
package com.example.tubes_andro;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AllRecommendationsActivity extends AppCompatActivity {

    private RecyclerView fullRecommendationsRecyclerView;
    private FullPlaceListAdapter fullPlaceListAdapter; // Gunakan adapter baru ini
    private TourismPlaceDao tourismPlaceDao;
    private List<TourismPlace> allTourismPlaces;
    private EditText searchEditText;

    private static final String TAG = "AllRecActivityDebug";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.rekomendasi_selengkapnya);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Semua Rekomendasi");
        }

        tourismPlaceDao = AppDatabase.getDatabase(AllRecommendationsActivity.this).tourismPlaceDao();

        initViews();
        setupRecyclerView();
        loadDataFromDatabase();
        setupSearch();
    }

    private void initViews() {
        fullRecommendationsRecyclerView = findViewById(R.id.fullRecommendationsRecyclerView);
        searchEditText = findViewById(R.id.searchEditText);
    }

    private void setupRecyclerView() {
        // Inisialisasi FullPlaceListAdapter
        fullPlaceListAdapter = new FullPlaceListAdapter(new ArrayList<TourismPlace>(), AllRecommendationsActivity.this);
        fullRecommendationsRecyclerView.setLayoutManager(new LinearLayoutManager(AllRecommendationsActivity.this));
        fullRecommendationsRecyclerView.setAdapter(fullPlaceListAdapter);
        Log.d(TAG, "RecyclerView and Adapter initialized.");
    }

    private void loadDataFromDatabase() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<TourismPlace> placesFromDb = tourismPlaceDao.getAllTourismPlaces();
            allTourismPlaces = new ArrayList<>(placesFromDb);
            Log.d(TAG, "Data loaded from DB. Total places: " + allTourismPlaces.size());

            filterData(""); // Tampilkan semua data di awal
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
        List<TourismPlace> filteredPlaces = new ArrayList<>(); // Sekarang langsung filtering TourismPlace

        if (allTourismPlaces != null && !allTourismPlaces.isEmpty()) {
            if (query.isEmpty()) {
                filteredPlaces.addAll(allTourismPlaces); // Jika kosong, tambahkan semua
            } else {
                for (TourismPlace place : allTourismPlaces) {
                    if (place.getName().toLowerCase(Locale.getDefault()).contains(query) ||
                            place.getDescription().toLowerCase(Locale.getDefault()).contains(query) ||
                            place.getLocation().toLowerCase(Locale.getDefault()).contains(query)) {
                        filteredPlaces.add(place);
                    }
                }
            }
        }

        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                fullPlaceListAdapter.updateData(filteredPlaces); // Update dengan List<TourismPlace>
                Log.d(TAG, "Adapter updated. Filtered items: " + filteredPlaces.size());
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}