// MainActivity.java (Revisi)
package com.example.tubes_andro;

import android.os.Bundle;
import android.util.Log;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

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
    }

    private void initViews() {
        recommendationRecyclerView = findViewById(R.id.recommendationRecyclerView);
        nearbyRecyclerView = findViewById(R.id.nearbyRecyclerView);
        searchEditText = findViewById(R.id.searchEditText);
    }

    private void setupRecyclerViews() {
        // PERHATIAN: Adapter sekarang menerima Context sebagai parameter pertama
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
                    filteredRecommendations.add(new RecommendationItem(place)); // Melewatkan objek TourismPlace
                    filteredNearbyItems.add(new NearbyItem(place, "Jarak N/A")); // Melewatkan objek TourismPlace
                }
            } else {
                for (TourismPlace place : allTourismPlaces) {
                    if (place.getName().toLowerCase(Locale.getDefault()).contains(query) ||
                            place.getDescription().toLowerCase(Locale.getDefault()).contains(query) ||
                            place.getLocation().toLowerCase(Locale.getDefault()).contains(query)) {
                        filteredRecommendations.add(new RecommendationItem(place)); // Melewatkan objek TourismPlace
                        filteredNearbyItems.add(new NearbyItem(place, "Jarak N/A")); // Melewatkan objek TourismPlace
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
}