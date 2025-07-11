package com.example.tubes_andro;

import android.content.Context; // Import ini
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher; // Hapus ini
import android.util.Log;
import android.view.KeyEvent; // Import ini
import android.view.View;
import android.view.inputmethod.EditorInfo; // Import ini
import android.view.inputmethod.InputMethodManager; // Import ini
import android.widget.EditText;
import android.widget.TextView;
import android.widget.ImageView; // Import ini
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AllRecommendationsActivity extends AppCompatActivity {

    private RecyclerView fullRecommendationsRecyclerView;
    private FullPlaceListAdapter fullPlaceListAdapter;
    private TourismPlaceDao tourismPlaceDao;
    private List<TourismPlace> allTourismPlaces;
    private EditText searchEditText;
    private ImageView searchIconImageView; // Deklarasi ImageView ikon pencarian

    private FloatingActionButton bookmarkFab;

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
        setupSearch(); // Panggil metode setupSearch
        setupBookmarkFab();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume called. Reloading data...");
        loadDataFromDatabase();
    }

    private void initViews() {
        fullRecommendationsRecyclerView = findViewById(R.id.fullRecommendationsRecyclerView);
        searchEditText = findViewById(R.id.searchEditText);
        searchIconImageView = findViewById(R.id.searchIconImageView); // Inisialisasi ImageView ikon pencarian
        bookmarkFab = findViewById(R.id.bookmarkFab);
    }

    private void setupRecyclerView() {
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

            String currentQuery = searchEditText.getText().toString().toLowerCase(Locale.getDefault());
            filterData(currentQuery);
        });
    }

    // --- Ubah metode setupSearch ---
    private void setupSearch() {
        // HAPUS addTextChangedListener
        // searchEditText.addTextChangedListener(new TextWatcher() { ... });

        // Listener untuk tombol "Enter" di keyboard (akan jadi ikon search)
        searchEditText.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                        (event != null && event.getAction() == KeyEvent.ACTION_DOWN && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                    // Sembunyikan keyboard
                    InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null) {
                        imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                    }
                    // Picu pencarian
                    filterData(searchEditText.getText().toString().toLowerCase(Locale.getDefault()));
                    return true;
                }
                return false;
            }
        });

        // Listener untuk ikon pencarian (di samping EditText)
        if (searchIconImageView != null) {
            searchIconImageView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Sembunyikan keyboard (jika masih terlihat)
                    InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null) {
                        imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                    }
                    // Picu pencarian
                    filterData(searchEditText.getText().toString().toLowerCase(Locale.getDefault()));
                }
            });
        }
    }


    private void filterData(String query) {
        List<TourismPlace> filteredPlaces = new ArrayList<>();

        if (allTourismPlaces != null && !allTourismPlaces.isEmpty()) {
            if (query.isEmpty()) {
                filteredPlaces.addAll(allTourismPlaces);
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
                fullPlaceListAdapter.updateData(filteredPlaces);
                Log.d(TAG, "Adapter updated. Filtered items: " + filteredPlaces.size());
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private void setupBookmarkFab() {
        if (bookmarkFab != null) {
            bookmarkFab.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(AllRecommendationsActivity.this, BookmarksActivity.class);
                    startActivity(intent);
                }
            });
        } else {
            Log.e(TAG, "FloatingActionButton with ID 'bookmarkFab' not found in rekomendasi_selengkapnya.xml");
        }
    }
}