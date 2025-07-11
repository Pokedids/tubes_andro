// AppDatabase.java (Revisi untuk Bookmark)
package com.example.tubes_andro;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;
import android.util.Log;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// === PENTING: NAIKKAN VERSI DATABASE ===
@Database(entities = {TourismPlace.class, Bookmark.class}, version = 5, exportSchema = false) // Tambahkan Bookmark.class, ubah version menjadi 5
public abstract class AppDatabase extends RoomDatabase {

    public abstract TourismPlaceDao tourismPlaceDao();
    public abstract BookmarkDao bookmarkDao(); // Tambahkan DAO untuk Bookmark

    private static volatile AppDatabase INSTANCE;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newSingleThreadExecutor();

    private static Context applicationContext;
    private static final String TAG = "AppDatabaseDebug";

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "tourism_database")
                            .addCallback(sRoomDatabaseCallback)
                            .fallbackToDestructiveMigration() // Biarkan ini aktif untuk debugging
                            .build();
                    applicationContext = context.getApplicationContext();
                }
            }
        }
        return INSTANCE;
    }

    private static RoomDatabase.Callback sRoomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            Log.d(TAG, "Database onCreate called.");

            databaseWriteExecutor.execute(() -> {
                TourismPlaceDao tourismDao = INSTANCE.tourismPlaceDao(); // Dapatkan TourismPlaceDao
                tourismDao.deleteAll(); // Hapus semua data yang ada
                Log.d(TAG, "TourismPlace Database cleared before loading CSV.");

                readCsvDataAndInsert(tourismDao); // Isi data TourismPlace dari CSV

                List<TourismPlace> placesInDb = tourismDao.getAllTourismPlaces();
                Log.d(TAG, "DEBUG: Places found in TourismPlace DB immediately after onCreate inserts: " + placesInDb.size());
                if (!placesInDb.isEmpty()) {
                    Log.d(TAG, "DEBUG: First place in TourismPlace DB after onCreate: " + placesInDb.get(0).getName() + " URL: " + placesInDb.get(0).getImageUrl());
                }
            });
        }

        @Override
        public void onOpen(@NonNull SupportSQLiteDatabase db) {
            super.onOpen(db);
            Log.d(TAG, "Database onOpen called.");
        }
    };

    private static void readCsvDataAndInsert(TourismPlaceDao dao) {
        if (applicationContext == null) {
            Log.e(TAG, "Application context is null, cannot read CSV.");
            return;
        }

        try {
            InputStream inputStream = applicationContext.getResources().openRawResource(R.raw.tourism_data);
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
            String line;

            reader.readLine(); // Lewati baris header

            int insertedCount = 0;
            while ((line = reader.readLine()) != null) {
                String[] tokens = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");

                if (tokens.length >= 9) { // Sekarang 9 kolom
                    try {
                        String name = tokens[0].trim().replace("\"", "");
                        String location = tokens[1].trim().replace("\"", "");
                        String description = tokens[2].trim().replace("\"", "");
                        String imageUrl = tokens[3].trim().replace("\"", "");

                        double latitude = Double.parseDouble(tokens[4].trim().replace("\"", "").replace(",", "."));
                        double longitude = Double.parseDouble(tokens[5].trim().replace("\"", "").replace(",", "."));

                        String hours = tokens[6].trim().replace("\"", "");
                        String price = tokens[7].trim().replace("\"", "");
                        String category = tokens[8].trim().replace("\"", "");

                        dao.insert(new TourismPlace(name, location, description, imageUrl,
                                latitude, longitude, hours, price, category));
                        insertedCount++;
                    } catch (NumberFormatException e) {
                        Log.e(TAG, "Error parsing number (latitude/longitude/etc.) in CSV. Line: " + line + ". Error: " + e.getMessage());
                    }
                } else {
                    Log.w(TAG, "Skipping malformed CSV line (less than 9 columns): " + line);
                }
            }
            reader.close();
            inputStream.close();
            Log.i(TAG, "CSV data parsing completed. Total rows attempted to insert: " + insertedCount);

        } catch (IOException e) {
            Log.e(TAG, "Error reading or closing CSV file: " + e.getMessage());
        }
    }
}