// AllNearbyActivity.java (Revisi untuk menggunakan NearbyAdapter dengan layoutResId)
package com.example.tubes_andro;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.EditText;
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

public class AllNearbyActivity extends AppCompatActivity {

    private RecyclerView fullNearbyRecyclerView;
    private NearbyAdapter nearbyAdapter; // UBAH: Gunakan NearbyAdapter
    private TourismPlaceDao tourismPlaceDao;
    private List<TourismPlace> allTourismPlaces;
    private EditText searchEditText;

    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1002;
    private Location userCurrentLocation;

    private static final String TAG = "AllNearbyActivityDebug";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.nearby_selengkapnya);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Dekat Lokasimu");
        }

        tourismPlaceDao = AppDatabase.getDatabase(AllNearbyActivity.this).tourismPlaceDao();

        initViews();
        setupRecyclerView();
        setupSearch();

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        requestLocationPermissions();
    }

    private void initViews() {
        fullNearbyRecyclerView = findViewById(R.id.fullNearbyRecyclerView);
        searchEditText = findViewById(R.id.searchEditText);
    }

    private void setupRecyclerView() {
        // UBAH: Inisialisasi NearbyAdapter dengan R.layout.item_nearby_full_list_place
        nearbyAdapter = new NearbyAdapter(new ArrayList<NearbyItem>(), AllNearbyActivity.this, R.layout.item_nearby_full_list_place);
        fullNearbyRecyclerView.setLayoutManager(new LinearLayoutManager(AllNearbyActivity.this));
        fullNearbyRecyclerView.setAdapter(nearbyAdapter);
        Log.d(TAG, "RecyclerView and Adapter initialized.");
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
                Toast.makeText(this, "Izin lokasi diperlukan untuk menampilkan tempat terdekat.", Toast.LENGTH_LONG).show();
                loadDataFromDatabaseWithoutLocation();
            }
        }
    }

    private void getLastLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, new OnSuccessListener<Location>() {
                    @Override
                    public void onSuccess(Location location) {
                        if (location != null) {
                            userCurrentLocation = location;
                            Log.d(TAG, "Location found: " + location.getLatitude() + ", " + location.getLongitude());
                            loadDataFromDatabaseWithLocation(location);
                        } else {
                            Log.w(TAG, "Last known location is null in AllNearbyActivity. Loading data without location.");
                            loadDataFromDatabaseWithoutLocation();
                        }
                    }
                })
                .addOnFailureListener(this, e -> {
                    Log.e(TAG, "Error getting location in AllNearbyActivity: " + e.getMessage());
                    loadDataFromDatabaseWithoutLocation();
                });
    }

    private void loadDataFromDatabaseWithLocation(Location currentLocation) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<TourismPlace> placesFromDb = tourismPlaceDao.getAllTourismPlaces();
            allTourismPlaces = new ArrayList<>(placesFromDb);
            Log.d(TAG, "Data loaded from DB. Total places: " + allTourismPlaces.size());

            filterData("");
        });
    }

    private void loadDataFromDatabaseWithoutLocation() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<TourismPlace> placesFromDb = tourismPlaceDao.getAllTourismPlaces();
            allTourismPlaces = new ArrayList<>(placesFromDb);
            Log.d(TAG, "Data loaded from DB without location. Total places: " + allTourismPlaces.size());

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
        List<NearbyItem> filteredNearbyItems = new ArrayList<>();

        if (allTourismPlaces != null && !allTourismPlaces.isEmpty()) {
            List<TourismPlace> tempFilteredPlaces = new ArrayList<>();

            if (query.isEmpty()) {
                tempFilteredPlaces.addAll(allTourismPlaces);
            } else {
                for (TourismPlace place : allTourismPlaces) {
                    if (place.getName().toLowerCase(Locale.getDefault()).contains(query) ||
                            place.getDescription().toLowerCase(Locale.getDefault()).contains(query) ||
                            place.getLocation().toLowerCase(Locale.getDefault()).contains(query)) {
                        tempFilteredPlaces.add(place);
                    }
                }
            }

            for (TourismPlace place : tempFilteredPlaces) {
                String distanceString = "Jarak N/A";
                if (userCurrentLocation != null) {
                    float[] distanceResults = new float[1];
                    Location.distanceBetween(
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

            if (userCurrentLocation != null) {
                filteredNearbyItems.sort((item1, item2) -> {
                    try {
                        double dist1 = Double.parseDouble(item1.getDistance().replace(" Meter", "").replace(" KM", "").replace(",", "."));
                        if (item1.getDistance().endsWith(" KM")) dist1 *= 1000;

                        double dist2 = Double.parseDouble(item2.getDistance().replace(" Meter", "").replace(" KM", "").replace(",", "."));
                        if (item2.getDistance().endsWith(" KM")) dist2 *= 1000;

                        return Double.compare(dist1, dist2);
                    } catch (NumberFormatException e) {
                        Log.e(TAG, "Error parsing distance for sorting: " + e.getMessage());
                        return 0;
                    }
                });
            }
        }

        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                nearbyAdapter.updateData(filteredNearbyItems); // UBAH: Gunakan nearbyAdapter
                Log.d(TAG, "Nearby adapter updated with filtered and sorted items: " + filteredNearbyItems.size());
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}