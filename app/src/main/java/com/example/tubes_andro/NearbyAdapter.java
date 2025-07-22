// NearbyAdapter.java (Revisi untuk Placeholder Loading)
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
import java.util.Locale;

public class NearbyAdapter extends RecyclerView.Adapter<NearbyAdapter.ViewHolder> {

    private List<NearbyItem> items;
    private Context context;
    private int layoutResId;
    private BookmarkDao bookmarkDao;

    // Tipe View untuk loading dan normal
    private static final int VIEW_TYPE_NORMAL = 0;
    private static final int VIEW_TYPE_LOADING = 1;

    private boolean showLoadingPlaceholder = true; // Flag untuk menampilkan placeholder

    private static final String TAG = "NearbyAdapterDebug";

    public NearbyAdapter(List<NearbyItem> items, Context context, int layoutResId) {
        this.items = items;
        this.context = context;
        this.layoutResId = layoutResId;
        this.bookmarkDao = AppDatabase.getDatabase(context).bookmarkDao();
        Log.d(TAG, "NearbyAdapter initialized with layoutResId: " + context.getResources().getResourceEntryName(layoutResId));
    }

    // Metode untuk memperbarui data
    public void updateData(List<NearbyItem> newData) {
        this.showLoadingPlaceholder = false;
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
        Log.d(TAG, "Showing " + numberOfPlaceholders + " nearby placeholders.");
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
            view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_nearby_placeholder, parent, false);
            return new ViewHolder(view, true); // True menandakan ini adalah ViewHolder placeholder
        } else {
            view = LayoutInflater.from(parent.getContext()).inflate(layoutResId, parent, false);
            return new ViewHolder(view, false, context.getResources().getResourceEntryName(layoutResId)); // False menandakan ini adalah ViewHolder normal
        }
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (holder.getItemViewType() == VIEW_TYPE_LOADING) {
            // Tidak perlu mengisi data untuk placeholder
            return;
        }

        // Logika untuk item normal
        NearbyItem item = items.get(position);
        TourismPlace place = item.getTourismPlace();

        // Mengisi Title/Name
        if (holder.titleTextView != null) {
            holder.titleTextView.setText(place.getName());
        } else if (holder.destinationName != null) {
            holder.destinationName.setText(place.getName());
        }

        // Pengaturan Lokasi
        String fullLocationName = place.getLocation();
        String displayLocationName;
        if (layoutResId == R.layout.item_nearby) {
            displayLocationName = fullLocationName;
        } else { // item_nearby_full_list_place.xml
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
        }

        if (holder.locationTextView != null) {
            holder.locationTextView.setText(displayLocationName);
        } else if (holder.destinationLocation != null) {
            holder.destinationLocation.setText(displayLocationName);
        }

        // Pengaturan Jarak
        if (holder.distanceTextView != null) {
            holder.distanceTextView.setText(item.getDistance());
        } else if (holder.distanceText != null) {
            holder.distanceText.setText(item.getDistance());
        } else {
            Log.e(TAG, "ERROR: Neither distanceTextView nor distanceText found in layout " + holder.layoutName);
        }

        // Pengaturan Deskripsi (untuk item_nearby.xml)
        if (holder.descriptionTextView != null) {
            String fullDescription = place.getDescription();
            if (fullDescription != null && !fullDescription.isEmpty()) {
                String[] words = fullDescription.split("\\s+");
                StringBuilder truncatedDescription = new StringBuilder();
                int wordLimit = 10;
                for (int i = 0; i < Math.min(words.length, wordLimit); i++) {
                    truncatedDescription.append(words[i]).append(" ");
                }
                String finalDescription = truncatedDescription.toString().trim();
                if (words.length > wordLimit) {
                    finalDescription += "...";
                }
                holder.descriptionTextView.setText(finalDescription);
            } else {
                holder.descriptionTextView.setText("");
            }
        }

        // Mengisi Gambar
        ImageView targetImageView = null;
        if (holder.imageView != null) {
            targetImageView = holder.imageView;
        } else if (holder.destinationImage != null) {
            targetImageView = holder.destinationImage;
        }

        if (targetImageView != null) {
            Glide.with(targetImageView.getContext())
                    .load(place.getImageUrl())
                    .placeholder(R.drawable.error)
                    .error(R.drawable.error)
                    .into(targetImageView);
        } else {
            Log.e(TAG, "ImageView not found for item: " + place.getName() + " in layout " + holder.layoutName);
        }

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
        } else {
            Log.d(TAG, "Bookmark icon not found in layout " + holder.layoutName);
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, TourismDetailActivity.class);
                intent.putExtra(TourismDetailActivity.EXTRA_TOURISM_PLACE, item.getTourismPlace());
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
        if (showLoadingPlaceholder) {
            return items.size();
        }
        return items != null ? items.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        // Deklarasi ID dari item_nearby_full_list_place.xml
        ImageView destinationImage;
        TextView destinationName;
        TextView destinationLocation;
        TextView distanceText;
        TextView moreDetailsText;
        ImageView bookmarkIcon;

        // Deklarasi ID dari item_nearby.xml
        ImageView imageView;
        TextView titleTextView;
        TextView locationTextView;
        TextView distanceTextView;
        TextView descriptionTextView;

        boolean isPlaceholder;
        String layoutName;

        ViewHolder(View itemView, boolean isPlaceholder) { // Konstruktor untuk item normal
            super(itemView);
            this.isPlaceholder = isPlaceholder;
            this.layoutName = ""; // Default kosong

            if (!isPlaceholder) {
                // Inisialisasi views normal (sesuai ID di item_nearby.xml dan item_nearby_full_list_place.xml)
                imageView = itemView.findViewById(R.id.imageView);
                titleTextView = itemView.findViewById(R.id.titleTextView);
                locationTextView = itemView.findViewById(R.id.locationTextView);
                distanceTextView = itemView.findViewById(R.id.distanceTextView);
                descriptionTextView = itemView.findViewById(R.id.descriptionTextView);

                destinationImage = itemView.findViewById(R.id.destinationImage);
                destinationName = itemView.findViewById(R.id.destinationName);
                destinationLocation = itemView.findViewById(R.id.destinationLocation);
                distanceText = itemView.findViewById(R.id.distanceText);
                moreDetailsText = itemView.findViewById(R.id.moreDetailsText);
                bookmarkIcon = itemView.findViewById(R.id.bookmarkIcon); // Bookmark icon
            }
            // Tidak perlu findViewByIdAndLog di sini
        }

        // Tambahan konstruktor untuk ViewHolder normal dengan layoutName
        ViewHolder(View itemView, boolean isPlaceholder, String layoutName) {
            this(itemView, isPlaceholder);
            this.layoutName = layoutName;
        }
    }
}