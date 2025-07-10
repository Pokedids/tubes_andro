// MainActivity.java (Revisi Final untuk Filter Kategori)
package com.example.tubes_andro;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;

import java.io.IOException;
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

    private TextView seeAllRecommendationsText;
    private TextView seeAllNearbyText;
    private TextView currentLocationTextView;

    // Deklarasi semua LinearLayout kategori
    private LinearLayout categoryRekreasiLayout;
    private LinearLayout categoryTamanLayout;
    private LinearLayout categoryKulinerLayout;
    private LinearLayout categoryPemandanganLayout;
    private LinearLayout categoryAgrowisataLayout;
    private LinearLayout categoryAlamLayout;
    private LinearLayout categoryMuseumLayout;
    private LinearLayout categoryEdukasiLayout;

    private String currentCategoryFilter = ""; // Menyimpan kategori yang sedang aktif

    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    private Location userCurrentLocation;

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
        setupSeeAllButtons();
        setupCategoryFilters(); // Panggil metode ini

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        requestLocationPermissions();
    }

    private void initViews() {
        recommendationRecyclerView = findViewById(R.id.recommendationRecyclerView);
        nearbyRecyclerView = findViewById(R.id.nearbyRecyclerView);
        searchEditText = findViewById(R.id.searchEditText);
        seeAllRecommendationsText = findViewById(R.id.seeAllRecommendationsText);
        seeAllNearbyText = findViewById(R.id.seeAllNearbyText);
        currentLocationTextView = findViewById(R.id.currentLocationTextView);

        // Inisialisasi semua layout kategori dengan ID yang sesuai
        categoryRekreasiLayout = findViewById(R.id.categoryRekreasiLayout);
        categoryTamanLayout = findViewById(R.id.categoryTamanLayout);
        categoryKulinerLayout = findViewById(R.id.categoryKulinerLayout);
        categoryPemandanganLayout = findViewById(R.id.categoryPemandanganLayout);
        categoryAgrowisataLayout = findViewById(R.id.categoryAgrowisataLayout);
        categoryAlamLayout = findViewById(R.id.categoryAlamLayout);
        categoryMuseumLayout = findViewById(R.id.categoryMuseumLayout);
        categoryEdukasiLayout = findViewById(R.id.categoryEdukasiLayout);
    }

    private void setupRecyclerViews() {
        recommendationAdapter = new RecommendationAdapter(new ArrayList<RecommendationItem>(), MainActivity.this);
        nearbyAdapter = new NearbyAdapter(new ArrayList<NearbyItem>(), MainActivity.this, R.layout.item_nearby);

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

            // Panggil filterData dengan query dan kategori kosong di awal
            filterData("", "");
        });
    }

    private void setupSearch() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().toLowerCase(Locale.getDefault());
                filterData(query, currentCategoryFilter);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupCategoryFilters() {
        // Helper untuk mengatur listener
        setupCategoryClickListener(categoryRekreasiLayout, "Rekreasi");
        setupCategoryClickListener(categoryTamanLayout, "Taman");
        setupCategoryClickListener(categoryKulinerLayout, "Kuliner");
        setupCategoryClickListener(categoryPemandanganLayout, "Pemandangan");
        setupCategoryClickListener(categoryAgrowisataLayout, "Agrowisata");
        setupCategoryClickListener(categoryAlamLayout, "Alam");
        setupCategoryClickListener(categoryMuseumLayout, "Museum");
        setupCategoryClickListener(categoryEdukasiLayout, "Edukasi");

        // Opsional: Tambahkan cara untuk menghapus filter (misalnya, klik dua kali atau tombol reset)
        // Untuk saat ini, jika Anda ingin menghapus filter, Anda bisa mengosongkan searchEditText
        // atau menambahkan tombol "Hapus Filter" terpisah.
    }

    // Metode helper untuk menghindari pengulangan kode
    private void setupCategoryClickListener(LinearLayout layout, String categoryName) {
        if (layout != null) {
            layout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (currentCategoryFilter.equals(categoryName)) {
                        // Jika kategori yang sama diklik lagi, hapus filter
                        currentCategoryFilter = "";
                        Toast.makeText(MainActivity.this, "Filter dihapus", Toast.LENGTH_SHORT).show();
                    } else {
                        // Terapkan filter kategori baru
                        currentCategoryFilter = categoryName;
                        Toast.makeText(MainActivity.this, "Filter: " + categoryName, Toast.LENGTH_SHORT).show();
                    }
                    filterData(searchEditText.getText().toString().toLowerCase(Locale.getDefault()), currentCategoryFilter);
                }
            });
        }
    }


    private void filterData(String query, String categoryFilter) {
        List<RecommendationItem> filteredRecommendations = new ArrayList<>();
        List<NearbyItem> filteredNearbyItems = new ArrayList<>();

        if (allTourismPlaces != null && !allTourismPlaces.isEmpty()) {
            for (TourismPlace place : allTourismPlaces) {
                boolean matchesQuery = query.isEmpty() ||
                        place.getName().toLowerCase(Locale.getDefault()).contains(query) ||
                        place.getDescription().toLowerCase(Locale.getDefault()).contains(query) ||
                        place.getLocation().toLowerCase(Locale.getDefault()).contains(query);

                boolean matchesCategory = categoryFilter.isEmpty() ||
                        place.getCategory().equalsIgnoreCase(categoryFilter);

                if (matchesQuery && matchesCategory) {
                    filteredRecommendations.add(new RecommendationItem(place));
                    String distanceString = "Jarak N/A";
                    if (userCurrentLocation != null) {
                        float[] distanceResults = new float[1];
                        android.location.Location.distanceBetween(
                                userCurrentLocation.getLatitude(), userCurrentLocation.getLongitude(),
                                place.getLatitude(), place.getLongitude(),
                                distanceResults
                        );
                        float distanceInMeters = distanceResults[0];
                        if (distanceInMeters < 1000) {
                            distanceString = String.format(Locale.getDefault(), "%.0f Meter", distanceInMeters);
                        } else {
                            distanceString = String.format(Locale.getDefault(), "%.2f KM", distanceInMeters / 1000);
                        }
                    }
                    filteredNearbyItems.add(new NearbyItem(place, distanceString));
                }
            }
        }

        if (userCurrentLocation != null && !filteredNearbyItems.isEmpty()) {
            filteredNearbyItems.sort((item1, item2) -> {
                try {
                    // Pastikan parsing jarak aman dari NullPointerException
                    String distStr1 = item1.getDistance() != null ? item1.getDistance() : "0 Meter";
                    String distStr2 = item2.getDistance() != null ? item2.getDistance() : "0 Meter";

                    double dist1 = Double.parseDouble(distStr1.replace(" Meter", "").replace(" KM", "").replace(",", "."));
                    if (distStr1.endsWith(" KM")) dist1 *= 1000;

                    double dist2 = Double.parseDouble(distStr2.replace(" Meter", "").replace(" KM", "").replace(",", "."));
                    if (distStr2.endsWith(" KM")) dist2 *= 1000;

                    return Double.compare(dist1, dist2);
                } catch (NumberFormatException e) {
                    Log.e(TAG, "Error parsing distance for sorting: " + e.getMessage());
                    return 0;
                }
            });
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

    private void setupSeeAllButtons() {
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

    private void requestLocationPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            getLastLocation();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getLastLocation();
            } else {
                Toast.makeText(this, "Izin lokasi diperlukan untuk fitur ini.", Toast.LENGTH_LONG).show();
                currentLocationTextView.setText("Lokasi tidak tersedia");
            }
        }
    }

    private void getLastLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, new OnSuccessListener<android.location.Location>() {
                    @Override
                    public void onSuccess(android.location.Location location) {
                        if (location != null) {
                            userCurrentLocation = location;
                            Log.d(TAG, "Location found: " + location.getLatitude() + ", " + location.getLongitude());
                            updateLocationUI(location);
                        } else {
                            Log.w(TAG, "Last known location is null. Trying for current location or prompt user.");
                            currentLocationTextView.setText("Mencari lokasi...");
                        }
                    }
                })
                .addOnFailureListener(this, e -> {
                    Log.e(TAG, "Error getting location: " + e.getMessage());
                    currentLocationTextView.setText("Gagal mendapatkan lokasi");
                });
    }

    private void updateLocationUI(android.location.Location location) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                String fullAddress = address.getAddressLine(0);
                String city = address.getLocality();

                if (fullAddress != null && !fullAddress.isEmpty()) {
                    currentLocationTextView.setText(fullAddress);
                    Log.d(TAG, "Location address: " + fullAddress);
                } else if (city != null && !city.isEmpty()) {
                    currentLocationTextView.setText(city);
                    Log.d(TAG, "Location city: " + city);
                } else {
                    currentLocationTextView.setText(String.format(Locale.getDefault(), "Lat: %.4f, Long: %.4f", location.getLatitude(), location.getLongitude()));
                    Log.d(TAG, "Location coordinates: " + location.getLatitude() + ", " + location.getLongitude());
                }
            } else {
                currentLocationTextView.setText(String.format(Locale.getDefault(), "Lat: %.4f, Long: %.4f", location.getLatitude(), location.getLongitude()));
                Log.d(TAG, "No address found for location. Coordinates: " + location.getLatitude() + ", " + location.getLongitude());
            }
        } catch (IOException e) {
            Log.e(TAG, "Geocoder service not available or network issue: " + e.getMessage());
            currentLocationTextView.setText("Gagal mendapatkan alamat");
        }
        filterData(searchEditText.getText().toString().toLowerCase(Locale.getDefault()), currentCategoryFilter);
    }
}