// NearbyAdapter.java (Revisi Final untuk Menyelaraskan ID View)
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
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        NearbyItem item = items.get(position);

        Log.d(TAG, "onBindViewHolder called for position: " + position +
                ", Name: " + item.getTitle() +
                ", Location: " + item.getLocation() +
                ", Distance: " + item.getDistance() +
                ", Image URL: " + item.getImageUrl());

        // Mengisi data ke View dengan pengecekan null untuk kompatibilitas layout
        if (holder.titleTextView != null) { // Untuk item_nearby.xml
            holder.titleTextView.setText(item.getTitle());
        } else if (holder.destinationName != null) { // Untuk item_nearby_full_list_place.xml
            holder.destinationName.setText(item.getTitle());
        }

        if (holder.locationTextView != null) { // Untuk item_nearby.xml
            holder.locationTextView.setText(item.getLocation());
        } else if (holder.destinationLocation != null) { // Untuk item_nearby_full_list_place.xml
            holder.destinationLocation.setText(item.getLocation());
        }

        if (holder.distanceTextView != null) { // Untuk item_nearby.xml
            holder.distanceTextView.setText(item.getDistance());
        } else if (holder.distanceText != null) { // Untuk item_nearby_full_list_place.xml
            holder.distanceText.setText(item.getDistance());
        }

        if (holder.descriptionTextView != null) { // Hanya ada di item_nearby.xml
            holder.descriptionTextView.setText(item.getDescription());
        }

        // Untuk ImageView
        ImageView targetImageView = null;
        if (holder.imageView != null) { // Untuk item_nearby.xml
            targetImageView = holder.imageView;
        } else if (holder.destinationImage != null) { // Untuk item_nearby_full_list_place.xml
            targetImageView = holder.destinationImage;
        }

        if (targetImageView != null) {
            Glide.with(targetImageView.getContext())
                    .load(item.getTourismPlace().getImageUrl())
                    .placeholder(R.drawable.error)
                    .error(R.drawable.error)
                    .into(targetImageView);
        } else {
            Log.e(TAG, "ImageView not found for item: " + item.getTitle());
        }


        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, TourismDetailActivity.class);
                intent.putExtra(TourismDetailActivity.EXTRA_TOURISM_PLACE, item.getTourismPlace());
                context.startActivity(intent);
            }
        });

        if (holder.moreDetailsText != null) { // Hanya ada di item_nearby_full_list_place.xml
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
        // Deklarasi semua ID yang mungkin ada di kedua layout
        // ID dari item_nearby_full_list_place.xml
        ImageView destinationImage;
        TextView destinationName;
        TextView destinationLocation;
        TextView distanceText;
        TextView moreDetailsText;

        // ID dari item_nearby.xml
        ImageView imageView; // Menggunakan imageView sesuai item_nearby.xml
        TextView titleTextView; // Menggunakan titleTextView sesuai item_nearby.xml
        TextView locationTextView; // Menggunakan locationTextView sesuai item_nearby.xml
        TextView distanceTextView; // Menggunakan distanceTextView sesuai item_nearby.xml
        TextView descriptionTextView; // Menggunakan descriptionTextView sesuai item_nearby.xml


        ViewHolder(View itemView) {
            super(itemView);
            // Inisialisasi semua ID dengan pengecekan null karena tidak semua akan ada di setiap layout
            destinationImage = itemView.findViewById(R.id.destinationImage);
            destinationName = itemView.findViewById(R.id.destinationName);
            destinationLocation = itemView.findViewById(R.id.destinationLocation);
            distanceText = itemView.findViewById(R.id.distanceText);
            moreDetailsText = itemView.findViewById(R.id.moreDetailsText);

            imageView = itemView.findViewById(R.id.imageView);
            titleTextView = itemView.findViewById(R.id.titleTextView);
            locationTextView = itemView.findViewById(R.id.locationTextView);
            distanceTextView = itemView.findViewById(R.id.distanceTextView);
            descriptionTextView = itemView.findViewById(R.id.descriptionTextView);
        }
    }
}