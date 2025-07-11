// FullPlaceListAdapter.java (Revisi untuk Bookmark Icon)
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

public class FullPlaceListAdapter extends RecyclerView.Adapter<FullPlaceListAdapter.ViewHolder> {

    private List<TourismPlace> items;
    private Context context;
    private BookmarkDao bookmarkDao; // Deklarasi BookmarkDao

    private static final String TAG = "FullListAdapterDebug";

    // Ubah konstruktor untuk menerima BookmarkDao
    public FullPlaceListAdapter(List<TourismPlace> items, Context context) {
        this.items = items;
        this.context = context;
        this.bookmarkDao = AppDatabase.getDatabase(context).bookmarkDao(); // Inisialisasi BookmarkDao
    }

    public void updateData(List<TourismPlace> newData) {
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
                .inflate(R.layout.item_full_list_place, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TourismPlace item = items.get(position);

        Log.d(TAG, "onBindViewHolder called for position: " + position +
                ", Name: " + item.getName() +
                ", Location: " + item.getLocation() +
                ", Image URL: " + item.getImageUrl());

        // Pengaturan Nama Tempat Wisata
        String fullPlaceName = item.getName();
        String displayPlaceName;
        if (fullPlaceName != null && !fullPlaceName.isEmpty()) {
            String[] words = fullPlaceName.split("\\s+");
            StringBuilder truncatedName = new StringBuilder();
            int wordLimit = 3;
            for (int i = 0; i < Math.min(words.length, wordLimit); i++) {
                truncatedName.append(words[i]).append(" ");
            }
            displayPlaceName = truncatedName.toString().trim();
            if (words.length > wordLimit) {
                displayPlaceName += "...";
            }
        } else {
            displayPlaceName = "";
        }
        holder.destinationName.setText(displayPlaceName);

        // Pengaturan Nama Lokasi
        String fullLocationName = item.getLocation();
        String displayLocationName;
        if (fullLocationName != null && !fullLocationName.isEmpty()) {
            String[] words = fullLocationName.split("\\s+");
            StringBuilder truncatedLocation = new StringBuilder();
            int wordLimit = 3;
            for (int i = 0; i < Math.min(words.length, wordLimit); i++) {
                truncatedLocation.append(words[i]).append(" ");
            }
            displayLocationName = truncatedLocation.toString().trim();
            if (words.length > wordLimit) {
                displayLocationName += "...";
            }
        } else {
            displayLocationName = "";
        }
        holder.destinationLocation.setText(displayLocationName);

        // Mengisi Gambar
        Glide.with(holder.destinationImage.getContext())
                .load(item.getImageUrl())
                .placeholder(R.drawable.error)
                .error(R.drawable.error)
                .into(holder.destinationImage);

        // === LOGIKA BOOKMARK ICON ===
        // Hanya tambahkan logika bookmark jika ikon bookmark ada di layout
        if (holder.bookmarkIcon != null) {
            // Cek status bookmark dan set ikon awal
            AppDatabase.databaseWriteExecutor.execute(() -> {
                boolean isBookmarked = bookmarkDao.isBookmarked(item.getId());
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
                    boolean isCurrentlyBookmarked = bookmarkDao.isBookmarked(item.getId());
                    if (isCurrentlyBookmarked) {
                        // Hapus dari bookmark
                        bookmarkDao.deleteByTourismPlaceId(item.getId());
                        holder.itemView.post(() -> {
                            holder.bookmarkIcon.setImageResource(R.drawable.bookmark_border);
                            Toast.makeText(context, "Bookmark dihapus!", Toast.LENGTH_SHORT).show();
                        });
                    } else {
                        // Tambahkan ke bookmark
                        Bookmark newBookmark = new Bookmark(
                                item.getId(), item.getName(), item.getLocation(), item.getImageUrl(),
                                item.getDescription(), item.getHours(), item.getPrice(), item.getCategory(),
                                item.getLatitude(), item.getLongitude()
                        );
                        bookmarkDao.insert(newBookmark);
                        holder.itemView.post(() -> {
                            holder.bookmarkIcon.setImageResource(R.drawable.bookmark_filled);
                            Toast.makeText(context, "Bookmark ditambahkan!", Toast.LENGTH_SHORT).show();
                        });
                    }
                });
            });
        } else {
            Log.d(TAG, "Bookmark icon not found in layout " + holder.itemView.getContext().getResources().getResourceEntryName(holder.itemView.getId()));
        }
        // === AKHIR LOGIKA BOOKMARK ICON ===


        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, TourismDetailActivity.class);
                intent.putExtra(TourismDetailActivity.EXTRA_TOURISM_PLACE, item);
                context.startActivity(intent);
            }
        });

        if (holder.moreDetailsText != null) {
            holder.moreDetailsText.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    holder.itemView.performClick();
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView destinationImage;
        TextView destinationName;
        TextView destinationLocation;
        TextView moreDetailsText;
        ImageView bookmarkIcon; // Deklarasi ImageView bookmark

        ViewHolder(View itemView) {
            super(itemView);
            destinationImage = itemView.findViewById(R.id.destinationImage);
            destinationName = itemView.findViewById(R.id.destinationName);
            destinationLocation = itemView.findViewById(R.id.destinationLocation);
            moreDetailsText = itemView.findViewById(R.id.moreDetailsText);
            bookmarkIcon = itemView.findViewById(R.id.bookmarkIcon); // Inisialisasi ikon bookmark
        }
    }
}