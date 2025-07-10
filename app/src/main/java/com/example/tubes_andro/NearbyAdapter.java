// NearbyAdapter.java (Revisi untuk Pemangkasan Nama Tempat Wisata)
package com.example.tubes_andro;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.ArrayList;
import java.util.List;

public class NearbyAdapter extends RecyclerView.Adapter<NearbyAdapter.ViewHolder> {

    private List<NearbyItem> items;
    private Context context;
    private int layoutResId;

    private static final String TAG = "NearbyAdapterDebug";

    public NearbyAdapter(List<NearbyItem> items, Context context, int layoutResId) {
        this.items = items;
        this.context = context;
        this.layoutResId = layoutResId;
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

        Log.d(TAG, "onBindViewHolder called for position: " + position +
                ", Name: " + item.getTitle() +
                ", Location: " + item.getLocation() +
                ", Distance: " + item.getDistance() +
                ", Image URL: " + item.getImageUrl());

        // === PERUBAHAN DI SINI: Logika Pemangkasan Nama Tempat Wisata ===
        String fullPlaceName = item.getTitle(); // Ambil nama tempat wisata asli
        String displayPlaceName;
        if (fullPlaceName != null && !fullPlaceName.isEmpty()) {
            String[] words = fullPlaceName.split("\\s+");
            StringBuilder truncatedName = new StringBuilder();
            int wordLimit = 3; // Batas 3 kata untuk nama tempat wisata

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

        if (holder.titleTextView != null) { // Untuk item_nearby.xml
            holder.titleTextView.setText(fullPlaceName); // Nama di beranda tetap penuh
        } else if (holder.destinationName != null) { // Untuk item_nearby_full_list_place.xml
            holder.destinationName.setText(displayPlaceName); // Nama di "Lihat Semua" dipangkas
        }
        // === AKHIR PERUBAHAN PEMANGKASAN NAMA TEMPAT WISATA ===


        // Pengaturan Lokasi
        String fullLocationName = item.getLocation();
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
            String fullDescription = item.getDescription();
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
                    .load(item.getTourismPlace().getImageUrl())
                    .placeholder(R.drawable.error)
                    .error(R.drawable.error)
                    .into(targetImageView);
        } else {
            Log.e(TAG, "ImageView not found for item: " + item.getTitle() + " in layout " + holder.layoutName);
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
        return items != null ? items.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        // Deklarasi ID dari item_nearby_full_list_place.xml
        ImageView destinationImage;
        TextView destinationName;
        TextView destinationLocation;
        TextView distanceText;
        TextView moreDetailsText;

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