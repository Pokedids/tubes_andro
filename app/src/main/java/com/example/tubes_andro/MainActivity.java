package com.example.tubes_andro;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResponse;
import com.google.android.gms.location.SettingsClient;
import com.google.android.gms.tasks.OnSuccessListener;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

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
    private ImageView searchIconImageView;
    private List<TourismPlace> allTourismPlaces;

    private TextView seeAllRecommendationsText;
    private TextView seeAllNearbyText;
    private TextView currentLocationTextView;

    // === TAMBAHKAN INI ===
    private TextView noRecommendationDataText;
    private TextView noNearbyDataText;
    // === AKHIR TAMBAH ===

    private LinearLayout categoryRekreasiLayout;
    private LinearLayout categoryTamanLayout;
    private LinearLayout categoryKulinerLayout;
    private LinearLayout categoryPemandanganLayout;
    private LinearLayout categoryAgrowisataLayout;
    private LinearLayout categoryAlamLayout;
    private LinearLayout categoryMuseumLayout;
    private LinearLayout categoryEdukasiLayout;

    private String currentCategoryFilter = "";

    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    private static final int REQUEST_CHECK_SETTINGS = 2001;
    private Location userCurrentLocation;

    private SwipeRefreshLayout swipeRefreshLayout;

    private FloatingActionButton bookmarkFab;

    private static final String TAG = "MainActivityDebug";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.beranda);

        tourismPlaceDao = AppDatabase.getDatabase(MainActivity.this).tourismPlaceDao(); // Perbaikan: Pastikan ini tourismDao()

        initViews();
        setupRecyclerViews();
        setupSearch();
        setupSeeAllButtons();
        setupCategoryFilters();
        setupSwipeRefresh();
        setupBookmarkFab();

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        Log.d(TAG, "fusedLocationClient initialized in onCreate.");

        // Permintaan lokasi awal akan dipicu di onResume atau setelah permission
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume called. Requesting location and reloading data...");
        requestLocationPermissions();
    }


    private void initViews() {
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);

        recommendationRecyclerView = findViewById(R.id.recommendationRecyclerView);
        nearbyRecyclerView = findViewById(R.id.nearbyRecyclerView);
        searchEditText = findViewById(R.id.searchEditText);
        searchIconImageView = findViewById(R.id.searchIconImageView);
        seeAllRecommendationsText = findViewById(R.id.seeAllRecommendationsText);
        seeAllNearbyText = findViewById(R.id.seeAllNearbyText);
        currentLocationTextView = findViewById(R.id.currentLocationTextView);

        // === TAMBAHKAN INI ===
        noRecommendationDataText = findViewById(R.id.noRecommendationDataText);
        noNearbyDataText = findViewById(R.id.noNearbyDataText);
        // === AKHIR TAMBAH ===

        categoryRekreasiLayout = findViewById(R.id.categoryRekreasiLayout);
        categoryTamanLayout = findViewById(R.id.categoryTamanLayout);
        categoryKulinerLayout = findViewById(R.id.categoryKulinerLayout);
        categoryPemandanganLayout = findViewById(R.id.categoryPemandanganLayout);
        categoryAgrowisataLayout = findViewById(R.id.categoryAgrowisataLayout);
        categoryAlamLayout = findViewById(R.id.categoryAlamLayout);
        categoryMuseumLayout = findViewById(R.id.categoryMuseumLayout);
        categoryEdukasiLayout = findViewById(R.id.categoryEdukasiLayout);

        bookmarkFab = findViewById(R.id.bookmarkFab);
    }

    private void setupRecyclerViews() {
        recommendationAdapter = new RecommendationAdapter(new ArrayList<RecommendationItem>(), MainActivity.this);
        recommendationRecyclerView.setLayoutManager(
                new LinearLayoutManager(MainActivity.this, LinearLayoutManager.HORIZONTAL, false)
        );
        recommendationRecyclerView.setAdapter(recommendationAdapter);

        nearbyAdapter = new NearbyAdapter(new ArrayList<NearbyItem>(), MainActivity.this, R.layout.item_nearby);
        nearbyRecyclerView.setLayoutManager(new LinearLayoutManager(MainActivity.this));
        nearbyRecyclerView.setAdapter(nearbyAdapter);

        Log.d(TAG, "RecyclerViews and Adapters initialized.");
    }

    private void loadDataFromDatabase(boolean isRefreshTriggeredByPull) {
        if (isRefreshTriggeredByPull) {
            searchEditText.setText("");
            currentCategoryFilter = "";
        }

        if (!swipeRefreshLayout.isRefreshing()) {
            swipeRefreshLayout.setRefreshing(true);
        }
        recommendationAdapter.showLoading(3);
        nearbyAdapter.showLoading(3);

        // === TAMBAHKAN INI: Sembunyikan pesan "Tidak ada data" saat loading ===
        noRecommendationDataText.setVisibility(View.GONE);
        noNearbyDataText.setVisibility(View.GONE);
        // === AKHIR TAMBAH ===

        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<TourismPlace> placesFromDb = tourismPlaceDao.getAllTourismPlaces();
            allTourismPlaces = new ArrayList<>(placesFromDb);
            Log.d(TAG, "Data loaded from DB. Total places: " + allTourismPlaces.size());

            runOnUiThread(() -> {
                filterData(searchEditText.getText().toString().toLowerCase(Locale.getDefault()), currentCategoryFilter);

                if (swipeRefreshLayout.isRefreshing()) {
                    swipeRefreshLayout.setRefreshing(false);
                }
                if (isRefreshTriggeredByPull) {
                    Toast.makeText(MainActivity.this, "Data diperbarui!", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void setupSearch() {
        searchEditText.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                        (event != null && event.getAction() == KeyEvent.ACTION_DOWN && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                    InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null) {
                        imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                    }
                    filterData(searchEditText.getText().toString().toLowerCase(Locale.getDefault()), currentCategoryFilter);
                    return true;
                }
                return false;
            }
        });

        if (searchIconImageView != null) {
            searchIconImageView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null) {
                        imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                    }
                    filterData(searchEditText.getText().toString().toLowerCase(Locale.getDefault()), currentCategoryFilter);
                }
            });
        }
    }

    private void setupCategoryFilters() {
        setupCategoryClickListener(categoryRekreasiLayout, "Rekreasi");
        setupCategoryClickListener(categoryTamanLayout, "Taman");
        setupCategoryClickListener(categoryKulinerLayout, "Kuliner");
        setupCategoryClickListener(categoryPemandanganLayout, "Pemandangan");
        setupCategoryClickListener(categoryAgrowisataLayout, "Agrowisata");
        setupCategoryClickListener(categoryAlamLayout, "Alam");
        setupCategoryClickListener(categoryMuseumLayout, "Museum");
        setupCategoryClickListener(categoryEdukasiLayout, "Edukasi");
    }

    private void setupCategoryClickListener(LinearLayout layout, String categoryName) {
        if (layout != null) {
            layout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (currentCategoryFilter.equals(categoryName)) {
                        currentCategoryFilter = "";
                        Toast.makeText(MainActivity.this, "Filter dihapus", Toast.LENGTH_SHORT).show();
                    } else {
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

                // === TAMBAHKAN INI: Kontrol visibilitas pesan "Tidak ada data" ===
                if (filteredRecommendations.isEmpty()) {
                    noRecommendationDataText.setVisibility(View.VISIBLE);
                    recommendationRecyclerView.setVisibility(View.GONE);
                } else {
                    noRecommendationDataText.setVisibility(View.GONE);
                    recommendationRecyclerView.setVisibility(View.VISIBLE);
                }

                if (filteredNearbyItems.isEmpty()) {
                    noNearbyDataText.setVisibility(View.VISIBLE);
                    nearbyRecyclerView.setVisibility(View.GONE);
                } else {
                    noNearbyDataText.setVisibility(View.GONE);
                    nearbyRecyclerView.setVisibility(View.VISIBLE);
                }
                // === AKHIR TAMBAH ===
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

    private void setupBookmarkFab() {
        if (bookmarkFab != null) {
            bookmarkFab.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(MainActivity.this, BookmarksActivity.class);
                    startActivity(intent);
                }
            });
        } else {
            Log.e(TAG, "FloatingActionButton with ID 'bookmarkFab' not found in beranda.xml");
        }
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
                Toast.makeText(this, "Izin lokasi diperlukan untuk fitur ini.", Toast.LENGTH_LONG).show();
                currentLocationTextView.setText("Lokasi tidak tersedia");
                loadDataFromDatabase(false);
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
                    resolvable.startResolutionForResult(MainActivity.this, REQUEST_CHECK_SETTINGS);
                } catch (IntentSender.SendIntentException sendEx) {
                    Log.e(TAG, "Error starting resolution for location settings: " + sendEx.getMessage());
                    Toast.makeText(this, "Gagal mengaktifkan lokasi. Silakan aktifkan manual.", Toast.LENGTH_LONG).show();
                    currentLocationTextView.setText("Lokasi tidak tersedia");
                    loadDataFromDatabase(false);
                }
            } else {
                Log.e(TAG, "Location settings not met: " + e.getMessage());
                Toast.makeText(this, "Pengaturan lokasi tidak memadai. Silakan aktifkan lokasi di Pengaturan.", Toast.LENGTH_LONG).show();
                currentLocationTextView.setText("Lokasi tidak tersedia");
                loadDataFromDatabase(false);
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
                currentLocationTextView.setText("Lokasi tidak tersedia");
                loadDataFromDatabase(false);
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
            currentLocationTextView.setText("Lokasi tidak tersedia");
            loadDataFromDatabase(false);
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
                            Log.w(TAG, "Last known location is null. Loading data without location.");
                            currentLocationTextView.setText("Mencari lokasi...");
                            loadDataFromDatabase(false);
                        }
                    }
                })
                .addOnFailureListener(this, e -> {
                    Log.e(TAG, "Error getting location: " + e.getMessage());
                    currentLocationTextView.setText("Gagal mendapatkan lokasi");
                    loadDataFromDatabase(false);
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
        loadDataFromDatabase(false);
    }

    private void setupSwipeRefresh() {
        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                requestLocationPermissions();
            }
        });

        swipeRefreshLayout.setRefreshing(true);
    }
}