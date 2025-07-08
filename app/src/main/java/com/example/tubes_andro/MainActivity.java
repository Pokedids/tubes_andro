package com.example.tubes_andro;

import android.os.Bundle;
import android.util.Log;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recommendationRecyclerView;
    private RecyclerView nearbyRecyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.beranda);

        initViews();
        setupRecyclerViews();
        loadData();
    }

    private void initViews() {
        recommendationRecyclerView = findViewById(R.id.recommendationRecyclerView);
        nearbyRecyclerView = findViewById(R.id.nearbyRecyclerView);
    }

    private void setupRecyclerViews() {
        // Setup recommendation RecyclerView (horizontal)
        recommendationRecyclerView.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );

        // Setup nearby RecyclerView (vertical)
        nearbyRecyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    private void loadData() {
        // RECOMMENDATION DATA - MENGGUNAKAN GAMBAR4
        List<RecommendationItem> recommendations = new ArrayList<>();
        recommendations.add(new RecommendationItem(
                "Gn. Tengkuban Perahu",
                "Lembang, Bandung",
                R.drawable.gambar4
        ));
        recommendations.add(new RecommendationItem(
                "Gn. Tangkuban Perahu",
                "Lembang, Bandung",
                R.drawable.gambar4
        ));

        RecommendationAdapter recommendationAdapter = new RecommendationAdapter(recommendations);
        recommendationRecyclerView.setAdapter(recommendationAdapter);

        // NEARBY DATA - MENGGUNAKAN GAMBAR5
        List<NearbyItem> nearbyItems = new ArrayList<>();
        nearbyItems.add(new NearbyItem(
                "Ranca Upas",
                "Rancabali, Kab. Bandung",
                "900 Meter",
                "Wisata alam favorit di Rancabali dengan...",
                R.drawable.gambar5
        ));

        NearbyAdapter nearbyAdapter = new NearbyAdapter(nearbyItems);
        nearbyRecyclerView.setAdapter(nearbyAdapter);
    }
}