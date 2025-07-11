// RecommendationAdapter.java (Revisi untuk Bookmark Icon)
package com.example.tubes_andro;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast; // Import Toast
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RecommendationAdapter extends RecyclerView.Adapter<RecommendationAdapter.ViewHolder> {

    private List<RecommendationItem> items;
    private Context context;
    private BookmarkDao bookmarkDao; // Deklarasi BookmarkDao

    private static final String TAG = "RecAdapterDebug";

    // Ubah konstruktor untuk menerima BookmarkDao
    public RecommendationAdapter(List<RecommendationItem> items, Context context) {
        this.items = items;
        this.context = context;
        this.bookmarkDao = AppDatabase.getDatabase(context).bookmarkDao(); // Inisialisasi BookmarkDao
    }

    public void updateData(List<RecommendationItem> newData) {
        if (this.items == null) {
            this.items = new ArrayList<>();
        }
        this.items.clear();
        this.items.addAll(newData);
        notifyDataSetChanged();
        Log.d(TAG, "Data updated. New item count: " + items.size());
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recommendation, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RecommendationItem item = items.get(position);
        TourismPlace place = item.getTourismPlace(); // Dapatkan TourismPlace lengkap

        // Mengisi data
        holder.titleTextView.setText(place.getName());
        holder.locationTextView.setText(place.getLocation());

        // Memuat gambar
        Glide.with(holder.imageView.getContext())
                .load(place.getImageUrl())
                .placeholder(R.drawable.error)
                .error(R.drawable.error)
                .into(holder.imageView);

        // === LOGIKA BOOKMARK ICON ===
        // Cek status bookmark dan set ikon awal
        AppDatabase.databaseWriteExecutor.execute(() -> {
            boolean isBookmarked = bookmarkDao.isBookmarked(place.getId());
            holder.itemView.post(() -> { // Update UI di Main Thread
                if (isBookmarked) {
                    holder.bookmarkIcon.setImageResource(R.drawable.bookmark_filled);
                } else {
                    holder.bookmarkIcon.setImageResource(R.drawable.bookmark_border);
                }
            });
        });

        // Click listener untuk ikon bookmark
        holder.bookmarkIcon.setOnClickListener(v -> {
            AppDatabase.databaseWriteExecutor.execute(() -> { // Jalankan operasi DB di background
                boolean isCurrentlyBookmarked = bookmarkDao.isBookmarked(place.getId());
                if (isCurrentlyBookmarked) {
                    // Hapus dari bookmark
                    bookmarkDao.deleteByTourismPlaceId(place.getId());
                    holder.itemView.post(() -> {
                        holder.bookmarkIcon.setImageResource(R.drawable.bookmark_border);
                        Toast.makeText(context, "Bookmark dihapus!", Toast.LENGTH_SHORT).show();
                    });
                } else {
                    // Tambahkan ke bookmark
                    Bookmark newBookmark = new Bookmark(
                            place.getId(), place.getName(), place.getLocation(), place.getImageUrl(),
                            place.getDescription(), place.getHours(), place.getPrice(), place.getCategory(),
                            place.getLatitude(), place.getLongitude()
                    );
                    bookmarkDao.insert(newBookmark);
                    holder.itemView.post(() -> {
                        holder.bookmarkIcon.setImageResource(R.drawable.bookmark_filled);
                        Toast.makeText(context, "Bookmark ditambahkan!", Toast.LENGTH_SHORT).show();
                    });
                }
            });
        });
        // === AKHIR LOGIKA BOOKMARK ICON ===

        // Click listener untuk keseluruhan item
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, TourismDetailActivity.class);
                intent.putExtra(TourismDetailActivity.EXTRA_TOURISM_PLACE, place);
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView titleTextView;
        TextView locationTextView;
        ImageView bookmarkIcon; // Deklarasi ImageView bookmark

        ViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView);
            titleTextView = itemView.findViewById(R.id.titleTextView);
            locationTextView = itemView.findViewById(R.id.locationTextView);
            bookmarkIcon = itemView.findViewById(R.id.bookmarkIcon); // Inisialisasi ikon bookmark
        }
    }
}