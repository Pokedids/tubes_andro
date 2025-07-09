package com.example.tubes_andro;

import android.Manifest; // Import ini
import android.content.Intent;
import android.content.pm.PackageManager; // Import ini
import android.location.Address; // Import ini
import android.location.Geocoder; // Import ini
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast; // Import ini

import androidx.annotation.NonNull; // Import ini
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat; // Import ini
import androidx.core.content.ContextCompat; // Import ini
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient; // Import ini
import com.google.android.gms.location.LocationServices; // Import ini
import com.google.android.gms.tasks.OnSuccessListener; // Import ini

import java.io.IOException; // Import ini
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

    private TextView currentLocationTextView; // Deklarasi TextView untuk lokasi

    // Untuk Lokasi
    private FusedLocationProviderClient fusedLocationClient; // Deklarasi FusedLocationProviderClient
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001; // Kode request permission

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

        // Inisialisasi FusedLocationProviderClient
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Memulai proses mendapatkan lokasi
        requestLocationPermissions();
    }

    private void initViews() {
        recommendationRecyclerView = findViewById(R.id.recommendationRecyclerView);
        nearbyRecyclerView = findViewById(R.id.nearbyRecyclerView);
        searchEditText = findViewById(R.id.searchEditText);
        seeAllRecommendationsText = findViewById(R.id.seeAllRecommendationsText);
        seeAllNearbyText = findViewById(R.id.seeAllNearbyText);
        currentLocationTextView = findViewById(R.id.currentLocationTextView); // Inisialisasi TextView lokasi
    }

    private void setupRecyclerViews() {
        recommendationAdapter = new RecommendationAdapter(new ArrayList<RecommendationItem>(), MainActivity.this);
        // UBAH BARIS INI: Gunakan R.layout.nearby_item untuk NearbyAdapter di MainActivity
        nearbyAdapter = new NearbyAdapter(new ArrayList<NearbyItem>(), MainActivity.this, R.layout.item_nearby);        recommendationRecyclerView.setLayoutManager(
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

    // --- Metode untuk meminta izin lokasi ---
    private void requestLocationPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            // Izin sudah diberikan, langsung dapatkan lokasi
            getLastLocation();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Izin diberikan, dapatkan lokasi
                getLastLocation();
            } else {
                // Izin ditolak
                Toast.makeText(this, "Izin lokasi diperlukan untuk fitur ini.", Toast.LENGTH_LONG).show();
                currentLocationTextView.setText("Lokasi tidak tersedia");
            }
        }
    }

    // --- Metode untuk mendapatkan lokasi terakhir ---
    private void getLastLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // Permissions are not granted, should not happen if requestLocationPermissions is called first
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, new OnSuccessListener<android.location.Location>() {
                    @Override
                    public void onSuccess(android.location.Location location) {
                        if (location != null) {
                            // Lokasi ditemukan
                            Log.d(TAG, "Location found: " + location.getLatitude() + ", " + location.getLongitude());
                            updateLocationUI(location);
                            // TODO: Hitung jarak untuk nearby items di sini atau panggil metode lain
                        } else {
                            // Lokasi tidak ditemukan (bisa jadi karena GPS mati atau belum ada lokasi yang disimpan)
                            Log.w(TAG, "Last known location is null. Trying for current location or prompt user.");
                            currentLocationTextView.setText("Mencari lokasi...");
                            // Anda bisa menambahkan requestLocationUpdates() di sini untuk mendapatkan update lokasi real-time
                        }
                    }
                })
                .addOnFailureListener(this, e -> {
                    Log.e(TAG, "Error getting location: " + e.getMessage());
                    currentLocationTextView.setText("Gagal mendapatkan lokasi");
                });
    }

    // --- Metode untuk memperbarui UI dengan lokasi ---
    private void updateLocationUI(android.location.Location location) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                String fullAddress = address.getAddressLine(0); // Alamat lengkap
                String city = address.getLocality(); // Kota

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
        // Sekarang setelah lokasi didapat, kita bisa memfilter nearby items
        filterNearbyItemsByDistance(location);
    }

    // --- Metode baru untuk memfilter nearby items berdasarkan jarak ---
    private void filterNearbyItemsByDistance(android.location.Location currentLocation) {
        List<NearbyItem> calculatedNearbyItems = new ArrayList<>();

        if (allTourismPlaces != null && !allTourismPlaces.isEmpty()) {
            for (TourismPlace place : allTourismPlaces) {
                float[] distanceResults = new float[1];
                android.location.Location.distanceBetween(
                        currentLocation.getLatitude(), currentLocation.getLongitude(),
                        place.getLatitude(), place.getLongitude(),
                        distanceResults
                );
                float distanceInMeters = distanceResults[0];
                String distanceString;
                if (distanceInMeters < 1000) {
                    distanceString = String.format(Locale.getDefault(), "%.0f Meter", distanceInMeters);
                } else {
                    distanceString = String.format(Locale.getDefault(), "%.2f KM", distanceInMeters / 1000);
                }

                calculatedNearbyItems.add(new NearbyItem(place, distanceString));
            }

            // Urutkan berdasarkan jarak terdekat
            calculatedNearbyItems.sort((item1, item2) -> {
                // Untuk perbandingan, ekstrak angka jarak dari string
                // Ini bisa jadi tricky jika format string jarak berubah,
                // lebih baik menyimpan jarak dalam float/double di NearbyItem
                // Namun, untuk sederhana, kita parse ulang
                try {
                    double dist1 = Double.parseDouble(item1.getDistance().replace(" Meter", "").replace(" KM", "").replace(",", "."));
                    if (item1.getDistance().endsWith(" KM")) dist1 *= 1000;

                    double dist2 = Double.parseDouble(item2.getDistance().replace(" Meter", "").replace(" KM", "").replace(",", "."));
                    if (item2.getDistance().endsWith(" KM")) dist2 *= 1000;

                    return Double.compare(dist1, dist2);
                } catch (NumberFormatException e) {
                    Log.e(TAG, "Error parsing distance for sorting: " + e.getMessage());
                    return 0; // Gagal parsing, tidak ada perubahan urutan
                }
            });
        }

        runOnUiThread(() -> {
            // Update nearbyAdapter dengan data yang sudah dihitung jaraknya dan diurutkan
            nearbyAdapter.updateData(calculatedNearbyItems);
            Log.d(TAG, "Nearby adapters updated with sorted distance data. Items: " + calculatedNearbyItems.size());
        });
    }
}