// BookmarksActivity.java
package com.example.tubes_andro;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class BookmarksActivity extends AppCompatActivity {

    private RecyclerView bookmarksRecyclerView;
    private BookmarkListAdapter bookmarkListAdapter; // Adapter khusus bookmark
    private BookmarkDao bookmarkDao;
    private TextView noBookmarksText; // Untuk pesan jika kosong

    private static final String TAG = "BookmarksActivityDebug";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bookmarks);

        // Setup ActionBar untuk tombol kembali
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Bookmark Saya");
        }

        bookmarkDao = AppDatabase.getDatabase(this).bookmarkDao(); // Dapatkan BookmarkDao

        initViews();
        setupRecyclerView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBookmarks(); // Muat ulang bookmark setiap kali Activity resume (jika ada perubahan)
    }

    private void initViews() {
        bookmarksRecyclerView = findViewById(R.id.bookmarksRecyclerView);
        noBookmarksText = findViewById(R.id.noBookmarksText);
    }

    private void setupRecyclerView() {
        // BookmarkListAdapter akan menampilkan TourismPlace (dari Bookmark) menggunakan item_full_list_place.xml
        bookmarkListAdapter = new BookmarkListAdapter(new ArrayList<Bookmark>(), this);
        bookmarksRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        bookmarksRecyclerView.setAdapter(bookmarkListAdapter);
        Log.d(TAG, "Bookmarks RecyclerView and Adapter initialized.");
    }

    private void loadBookmarks() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Bookmark> bookmarks = bookmarkDao.getAllBookmarks();
            Log.d(TAG, "Bookmarks loaded from DB. Total: " + bookmarks.size());

            runOnUiThread(() -> {
                bookmarkListAdapter.updateData(bookmarks);
                if (bookmarks.isEmpty()) {
                    noBookmarksText.setVisibility(View.VISIBLE);
                    bookmarksRecyclerView.setVisibility(View.GONE);
                } else {
                    noBookmarksText.setVisibility(View.GONE);
                    bookmarksRecyclerView.setVisibility(View.VISIBLE);
                }
                Log.d(TAG, "Bookmarks adapter updated. Visible items: " + bookmarks.size());
            });
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}