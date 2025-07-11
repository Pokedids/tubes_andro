// NearbyAdapter.java (Revisi untuk Bookmark Icon)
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

public class NearbyAdapter extends RecyclerView.Adapter<NearbyAdapter.ViewHolder> {

    private List<NearbyItem> items;
    private Context context;
    private int layoutResId;
    private BookmarkDao bookmarkDao; // Deklarasi BookmarkDao

    private static final String TAG = "NearbyAdapterDebug";

    public NearbyAdapter(List<NearbyItem> items, Context context, int layoutResId) {
        this.items = items;
        this.context = context;
        this.layoutResId = layoutResId;
        this.bookmarkDao = AppDatabase.getDatabase(context).bookmarkDao(); // Inisialisasi BookmarkDao
        Log.d(TAG, "NearbyAdapter initialized with layoutResId: " + context.getResources().getResourceEntryName(layoutResId));
    }

    public void updateData(List<NearbyItem> newData) {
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
                .inflate(layoutResId, parent, false);
        Log.d(TAG, "onCreateViewHolder: Inflating layout " + context.getResources().getResourceEntryName(layoutResId));
        return new ViewHolder(view, context.getResources().getResourceEntryName(layoutResId));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        NearbyItem item = items.get(position);
        TourismPlace place = item.getTourismPlace(); // Dapatkan TourismPlace lengkap

        Log.d(TAG, "onBindViewHolder called for position: " + position +
                ", Name: " + item.getTitle() +
                ", Location: " + item.getLocation() +
                ", Distance: " + item.getDistance() +
                ", Image URL: " + item.getImageUrl());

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
        } else {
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

        // === LOGIKA BOOKMARK ICON ===
        // Hanya tambahkan logika bookmark jika ikon bookmark ada di layout
        if (holder.bookmarkIcon != null) {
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
        } else {
            Log.d(TAG, "Bookmark icon not found in layout " + holder.layoutName);
        }
        // === AKHIR LOGIKA BOOKMARK ICON ===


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
        return items != null ? items.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        // Deklarasi ID dari item_nearby_full_list_place.xml
        ImageView destinationImage;
        TextView destinationName;
        TextView destinationLocation;
        TextView distanceText;
        TextView moreDetailsText;
        ImageView bookmarkIcon; // Deklarasi ImageView bookmark

        // Deklarasi ID dari item_nearby.xml
        ImageView imageView;
        TextView titleTextView;
        TextView locationTextView;
        TextView distanceTextView;
        TextView descriptionTextView;

        String layoutName;

        ViewHolder(View itemView, String layoutName) {
            super(itemView);
            this.layoutName = layoutName;

            imageView = findViewByIdAndLog(itemView, R.id.imageView, "imageView");
            titleTextView = findViewByIdAndLog(itemView, R.id.titleTextView, "titleTextView");
            locationTextView = findViewByIdAndLog(itemView, R.id.locationTextView, "locationTextView");
            distanceTextView = findViewByIdAndLog(itemView, R.id.distanceTextView, "distanceTextView");
            descriptionTextView = findViewByIdAndLog(itemView, R.id.descriptionTextView, "descriptionTextView");

            destinationImage = findViewByIdAndLog(itemView, R.id.destinationImage, "destinationImage");
            destinationName = findViewByIdAndLog(itemView, R.id.destinationName, "destinationName");
            destinationLocation = findViewByIdAndLog(itemView, R.id.destinationLocation, "destinationLocation");
            distanceText = findViewByIdAndLog(itemView, R.id.distanceText, "distanceText");
            moreDetailsText = findViewByIdAndLog(itemView, R.id.moreDetailsText, "moreDetailsText");
            bookmarkIcon = findViewByIdAndLog(itemView, R.id.bookmarkIcon, "bookmarkIcon"); // Inisialisasi ikon bookmark
        }

        private <T extends View> T findViewByIdAndLog(View parentView, int id, String idName) {
            T view = parentView.findViewById(id);
            if (view == null) {
                Log.e(TAG, "ViewHolder: " + idName + " (ID: " + parentView.getContext().getResources().getResourceEntryName(id) + ") NOT FOUND in layout " + layoutName);
            } else {
                Log.d(TAG, "ViewHolder: " + idName + " (ID: " + parentView.getContext().getResources().getResourceEntryName(id) + ") FOUND in layout " + layoutName);
            }
            return view;
        }
    }
}