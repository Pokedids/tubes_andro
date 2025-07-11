// BookmarkListAdapter.java (Revisi untuk Bookmark Icon dan Hapus Bookmark)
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

public class BookmarkListAdapter extends RecyclerView.Adapter<BookmarkListAdapter.ViewHolder> {

    private List<Bookmark> items;
    private Context context;
    private BookmarkDao bookmarkDao; // Deklarasi BookmarkDao

    private static final String TAG = "BookmarkListAdapterDebug";

    public BookmarkListAdapter(List<Bookmark> items, Context context) {
        this.items = items;
        this.context = context;
        this.bookmarkDao = AppDatabase.getDatabase(context).bookmarkDao(); // Inisialisasi BookmarkDao
    }

    public void updateData(List<Bookmark> newData) {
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
        Bookmark item = items.get(position);

        Log.d(TAG, "onBindViewHolder called for position: " + position +
                ", Name: " + item.getName() +
                ", Location: " + item.getLocation() +
                ", Image URL: " + item.getImageUrl());

        holder.destinationName.setText(item.getName());

        // Logika Pemangkasan Nama Lokasi (maks 3 kata)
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

        Glide.with(holder.destinationImage.getContext())
                .load(item.getImageUrl())
                .placeholder(R.drawable.error)
                .error(R.drawable.error)
                .into(holder.destinationImage);

        // === LOGIKA BOOKMARK ICON (Hanya untuk Tampilan Bookmark) ===
        if (holder.bookmarkIcon != null) {
            holder.bookmarkIcon.setImageResource(R.drawable.bookmark_filled); // Selalu terisi di halaman bookmark

            holder.bookmarkIcon.setOnClickListener(v -> {
                AppDatabase.databaseWriteExecutor.execute(() -> {
                    bookmarkDao.delete(item); // Hapus bookmark ini
                    holder.itemView.post(() -> {
                        Toast.makeText(context, "Bookmark dihapus!", Toast.LENGTH_SHORT).show();
                        // Muat ulang daftar setelah menghapus
                        // Anda bisa panggil loadBookmarks() dari BookmarksActivity melalui interface callback
                        // Untuk sederhana, kita akan mengupdate adapter langsung setelah penghapusan
                        // Cara terbaik adalah dengan memberitahu activity untuk me-reload
                        // Jika Anda ingin reload data setelah penghapusan, Anda bisa panggil updateData lagi di BookmarksActivity
                        // atau hapus item dari list adapter dan notifyItemRemoved
                        items.remove(position); // Hapus item dari daftar adapter
                        notifyItemRemoved(position); // Beri tahu RecyclerView
                        notifyItemRangeChanged(position, items.size()); // Perbarui posisi item lain jika ada
                    });
                });
            });
        }
        // === AKHIR LOGIKA BOOKMARK ICON ===


        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Saat diklik, buka TourismDetailActivity.
                // Kita perlu membuat objek TourismPlace dari Bookmark untuk dikirim
                TourismPlace clickedPlace = new TourismPlace(
                        item.getName(), item.getLocation(), item.getDescription(), item.getImageUrl(),
                        item.getLatitude(), item.getLongitude(), item.getHours(), item.getPrice(), item.getCategory()
                );
                Intent intent = new Intent(context, TourismDetailActivity.class);
                intent.putExtra(TourismDetailActivity.EXTRA_TOURISM_PLACE, clickedPlace);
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