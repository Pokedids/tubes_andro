// RecommendationAdapter.java (Revisi untuk Placeholder Loading)
package com.example.tubes_andro;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.ArrayList;
import java.util.List;

public class RecommendationAdapter extends RecyclerView.Adapter<RecommendationAdapter.ViewHolder> {

    private List<RecommendationItem> items;
    private Context context;
    private BookmarkDao bookmarkDao;

    // Tipe View untuk loading dan normal
    private static final int VIEW_TYPE_NORMAL = 0;
    private static final int VIEW_TYPE_LOADING = 1;

    private boolean showLoadingPlaceholder = true; // Flag untuk menampilkan placeholder

    private static final String TAG = "RecAdapterDebug";

    public RecommendationAdapter(List<RecommendationItem> items, Context context) {
        this.items = items;
        this.context = context;
        this.bookmarkDao = AppDatabase.getDatabase(context).bookmarkDao();
    }

    // Metode untuk memperbarui data
    public void updateData(List<RecommendationItem> newData) {
        this.showLoadingPlaceholder = false; // Setelah data asli datang, sembunyikan placeholder
        this.items.clear();
        this.items.addAll(newData);
        notifyDataSetChanged();
        Log.d(TAG, "Data updated. New item count: " + items.size());
    }

    // Metode untuk menampilkan placeholder saat loading
    public void showLoading(int numberOfPlaceholders) {
        this.showLoadingPlaceholder = true;
        this.items.clear();
        for (int i = 0; i < numberOfPlaceholders; i++) {
            this.items.add(null); // Tambahkan item null sebagai placeholder
        }
        notifyDataSetChanged();
        Log.d(TAG, "Showing " + numberOfPlaceholders + " recommendation placeholders.");
    }

    @Override
    public int getItemViewType(int position) {
        if (showLoadingPlaceholder) {
            return VIEW_TYPE_LOADING;
        }
        return VIEW_TYPE_NORMAL;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        if (viewType == VIEW_TYPE_LOADING) {
            view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recommendation_placeholder, parent, false);
            return new ViewHolder(view, true); // True menandakan ini adalah ViewHolder placeholder
        } else {
            view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recommendation, parent, false);
            return new ViewHolder(view, false); // False menandakan ini adalah ViewHolder normal
        }
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (holder.getItemViewType() == VIEW_TYPE_LOADING) {
            // Tidak perlu mengisi data untuk placeholder
            return;
        }

        // Logika untuk item normal
        RecommendationItem item = items.get(position);
        TourismPlace place = item.getTourismPlace();

        holder.titleTextView.setText(place.getName());
        holder.locationTextView.setText(place.getLocation());

        Glide.with(holder.imageView.getContext())
                .load(place.getImageUrl())
                .placeholder(R.drawable.error)
                .error(R.drawable.error)
                .into(holder.imageView);

        // Logika Bookmark Icon
        if (holder.bookmarkIcon != null) {
            AppDatabase.databaseWriteExecutor.execute(() -> {
                boolean isBookmarked = bookmarkDao.isBookmarked(place.getId());
                holder.itemView.post(() -> {
                    if (isBookmarked) {
                        holder.bookmarkIcon.setImageResource(R.drawable.bookmark_filled);
                    } else {
                        holder.bookmarkIcon.setImageResource(R.drawable.bookmark_border);
                    }
                });
            });

            holder.bookmarkIcon.setOnClickListener(v -> {
                AppDatabase.databaseWriteExecutor.execute(() -> {
                    boolean isCurrentlyBookmarked = bookmarkDao.isBookmarked(place.getId());
                    if (isCurrentlyBookmarked) {
                        bookmarkDao.deleteByTourismPlaceId(place.getId());
                        holder.itemView.post(() -> {
                            holder.bookmarkIcon.setImageResource(R.drawable.bookmark_border);
                            Toast.makeText(context, "Bookmark dihapus!", Toast.LENGTH_SHORT).show();
                        });
                    } else {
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
        }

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
        // Jika menampilkan placeholder, kembalikan jumlah placeholder
        if (showLoadingPlaceholder) {
            return items.size(); // Jumlah placeholder
        }
        return items != null ? items.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        // Views untuk item normal (item_recommendation.xml)
        ImageView imageView;
        TextView titleTextView;
        TextView locationTextView;
        ImageView bookmarkIcon;

        // Flags
        boolean isPlaceholder; // Flag untuk mengetahui apakah ini ViewHolder placeholder

        ViewHolder(View itemView, boolean isPlaceholder) {
            super(itemView);
            this.isPlaceholder = isPlaceholder;

            if (!isPlaceholder) {
                // Inisialisasi hanya jika bukan placeholder
                imageView = itemView.findViewById(R.id.imageView);
                titleTextView = itemView.findViewById(R.id.titleTextView);
                locationTextView = itemView.findViewById(R.id.locationTextView);
                bookmarkIcon = itemView.findViewById(R.id.bookmarkIcon);
            }
            // Tidak perlu findViewByIdAndLog di sini karena sudah ada pengecekan isPlaceholder
        }
    }
}