// FullPlaceListAdapter.java (Revisi untuk Pemangkasan Nama Tempat Wisata)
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

public class FullPlaceListAdapter extends RecyclerView.Adapter<FullPlaceListAdapter.ViewHolder> {

    private List<TourismPlace> items;
    private Context context;
    private static final String TAG = "FullListAdapterDebug";

    public FullPlaceListAdapter(List<TourismPlace> items, Context context) {
        this.items = items;
        this.context = context;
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

        // === PERUBAHAN DI SINI: Logika Pemangkasan Nama Tempat Wisata ===
        String fullPlaceName = item.getName(); // Ambil nama tempat wisata asli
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
        holder.destinationName.setText(displayPlaceName); // Set nama yang sudah dipangkas
        // === AKHIR PERUBAHAN PEMANGKASAN NAMA TEMPAT WISATA ===


        // Logika Pemangkasan Nama Lokasi (sama seperti di NearbyAdapter)
        String fullLocationName = item.getLocation();
        String displayLocationName;
        if (fullLocationName != null && !fullLocationName.isEmpty()) {
            String[] words = fullLocationName.split("\\s+");
            StringBuilder truncatedLocation = new StringBuilder();
            int wordLimit = 3; // Batas 3 kata untuk lokasi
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
        TextView destinationName; // Ini yang akan kita pangkas
        TextView destinationLocation; // Ini yang akan kita pangkas
        TextView moreDetailsText;

        ViewHolder(View itemView) {
            super(itemView);
            destinationImage = itemView.findViewById(R.id.destinationImage);
            destinationName = itemView.findViewById(R.id.destinationName);
            destinationLocation = itemView.findViewById(R.id.destinationLocation);
            moreDetailsText = itemView.findViewById(R.id.moreDetailsText);
        }
    }
}