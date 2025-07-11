package com.example.tubes_andro;

import android.Manifest;
import android.app.Activity;
import android.content.Context; // Import ini
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher; // Hapus ini
import android.util.Log;
import android.view.KeyEvent; // Import ini
import android.view.View;
import android.view.inputmethod.EditorInfo; // Import ini
import android.view.inputmethod.InputMethodManager; // Import ini
import android.widget.EditText;
import android.widget.ImageView; // Import ini
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResponse;
import com.google.android.gms.location.SettingsClient;
import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.tasks.OnSuccessListener;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AllNearbyActivity extends AppCompatActivity {

    private RecyclerView fullNearbyRecyclerView;
    private NearbyAdapter nearbyAdapter;
    private TourismPlaceDao tourismPlaceDao;
    private List<TourismPlace> allTourismPlaces;
    private EditText searchEditText;
    private ImageView searchIconImageView; // Deklarasi ImageView ikon pencarian

    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1002;
    private static final int REQUEST_CHECK_SETTINGS = 2002;
    private Location userCurrentLocation;

    private FloatingActionButton bookmarkFab;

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
        setupSearch(); // Panggil metode setupSearch
        setupBookmarkFab();

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume called. Requesting location and reloading data...");
        requestLocationPermissions();
    }


    private void initViews() {
        fullNearbyRecyclerView = findViewById(R.id.fullNearbyRecyclerView);
        searchEditText = findViewById(R.id.searchEditText);
        searchIconImageView = findViewById(R.id.searchIconImageView); // Inisialisasi ImageView ikon pencarian
        bookmarkFab = findViewById(R.id.bookmarkFab);
    }

    private void setupRecyclerView() {
        nearbyAdapter = new NearbyAdapter(new ArrayList<NearbyItem>(), AllNearbyActivity.this, R.layout.item_nearby_full_list_place);
        fullNearbyRecyclerView.setLayoutManager(new LinearLayoutManager(AllNearbyActivity.this));
        fullNearbyRecyclerView.setAdapter(nearbyAdapter);
        Log.d(TAG, "RecyclerView and Adapter initialized.");
    }

    private void requestLocationPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            checkLocationSettingsAndGetLocation();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                checkLocationSettingsAndGetLocation();
            } else {
                Toast.makeText(this, "Izin lokasi diperlukan untuk menampilkan tempat terdekat.", Toast.LENGTH_LONG).show();
                loadDataFromDatabaseWithoutLocation();
            }
        }
    }

    private void checkLocationSettingsAndGetLocation() {
        LocationRequest locationRequest = LocationRequest.create();
        locationRequest.setInterval(10000);
        locationRequest.setFastestInterval(5000);
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);

        LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder()
                .addLocationRequest(locationRequest);

        SettingsClient client = LocationServices.getSettingsClient(this);
        com.google.android.gms.tasks.Task<LocationSettingsResponse> task = client.checkLocationSettings(builder.build());

        task.addOnSuccessListener(this, locationSettingsResponse -> {
            getLastLocation();
        });

        task.addOnFailureListener(this, e -> {
            if (e instanceof ResolvableApiException) {
                try {
                    ResolvableApiException resolvable = (ResolvableApiException) e;
                    resolvable.startResolutionForResult(AllNearbyActivity.this, REQUEST_CHECK_SETTINGS);
                } catch (IntentSender.SendIntentException sendEx) {
                    Log.e(TAG, "Error starting resolution for location settings: " + sendEx.getMessage());
                    Toast.makeText(this, "Gagal mengaktifkan lokasi. Silakan aktifkan manual.", Toast.LENGTH_LONG).show();
                    loadDataFromDatabaseWithoutLocation();
                }
            } else {
                Log.e(TAG, "Location settings not met: " + e.getMessage());
                Toast.makeText(this, "Pengaturan lokasi tidak memadai. Silakan aktifkan lokasi di Pengaturan.", Toast.LENGTH_LONG).show();
                loadDataFromDatabaseWithoutLocation();
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CHECK_SETTINGS) {
            if (resultCode == Activity.RESULT_OK) {
                Log.d(TAG, "User enabled location via dialog.");
                getLastLocation();
            } else {
                Log.w(TAG, "User denied enabling location via dialog.");
                Toast.makeText(this, "Aplikasi memerlukan lokasi untuk fitur ini.", Toast.LENGTH_LONG).show();
                loadDataFromDatabaseWithoutLocation();
            }
        }
    }

    private void getLastLocation() {
        if (fusedLocationClient == null) {
            fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
            Log.w(TAG, "fusedLocationClient was null in getLastLocation, re-initializing it defensively.");
        }

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Log.e(TAG, "Permissions not granted in getLastLocation, cannot proceed.");
            Toast.makeText(this, "Izin lokasi tidak diberikan.", Toast.LENGTH_LONG).show();
            loadDataFromDatabaseWithoutLocation();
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
                            Log.w(TAG, "Last known location is null. Loading data without location.");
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

            String currentQuery = searchEditText.getText().toString().toLowerCase(Locale.getDefault());
            filterData(currentQuery);
        });
    }

    private void loadDataFromDatabaseWithoutLocation() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<TourismPlace> placesFromDb = tourismPlaceDao.getAllTourismPlaces();
            allTourismPlaces = new ArrayList<>(placesFromDb);
            Log.d(TAG, "Data loaded from DB without location. Total places: " + allTourismPlaces.size());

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
        }

        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                nearbyAdapter.updateData(filteredNearbyItems);
                Log.d(TAG, "Nearby adapter updated with filtered and sorted items: " + filteredNearbyItems.size());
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
                    Intent intent = new Intent(AllNearbyActivity.this, BookmarksActivity.class);
                    startActivity(intent);
                }
            });
        } else {
            Log.e(TAG, "FloatingActionButton with ID 'bookmarkFab' not found in nearby_selengkapnya.xml");
        }
    }
}