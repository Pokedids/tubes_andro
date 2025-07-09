// FullNearbyListAdapter.java (Adapter Baru)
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

public class FullNearbyListAdapter extends RecyclerView.Adapter<FullNearbyListAdapter.ViewHolder> {

    private List<NearbyItem> items; // Menerima List<NearbyItem>
    private Context context;
    private static final String TAG = "FullNearbyListAdapterDebug";

    public FullNearbyListAdapter(List<NearbyItem> items, Context context) {
        this.items = items;
        this.context = context;
    }

    // Metode untuk memperbarui data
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
        // Menggunakan layout item_nearby_full_list_place yang baru
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_nearby_full_list_place, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        NearbyItem item = items.get(position); // Mengambil objek NearbyItem

        Log.d(TAG, "onBindViewHolder called for position: " + position +
                ", Name: " + item.getTitle() +
                ", Location: " + item.getLocation() +
                ", Distance: " + item.getDistance() +
                ", Image URL: " + item.getImageUrl());

        holder.destinationName.setText(item.getTitle());
        holder.destinationLocation.setText(item.getLocation());
        holder.distanceText.setText(item.getDistance()); // Mengisi teks jarak
        // holder.descriptionText.setText(item.getDescription()); // Jika ada di layout, isi juga

        // Memuat gambar dengan Glide
        Glide.with(holder.destinationImage.getContext())
                .load(item.getImageUrl())
                .placeholder(R.drawable.error)
                .error(R.drawable.error)
                .into(holder.destinationImage);

        // Menambahkan OnClickListener untuk keseluruhan item
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, TourismDetailActivity.class);
                intent.putExtra(TourismDetailActivity.EXTRA_TOURISM_PLACE, item.getTourismPlace()); // Mengirim objek TourismPlace
                context.startActivity(intent);
            }
        });

        // Opsional: Menambahkan OnClickListener untuk teks "Selengkapnya >"
        holder.moreDetailsText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                holder.itemView.performClick(); // Memanggil onClick dari itemView
            }
        });
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView destinationImage;
        TextView destinationName;
        TextView destinationLocation;
        TextView distanceText; // Deklarasi ini
        // TextView descriptionText; // Jika ada di layout ini
        TextView moreDetailsText;

        ViewHolder(View itemView) {
            super(itemView);
            destinationImage = itemView.findViewById(R.id.destinationImage);
            destinationName = itemView.findViewById(R.id.destinationName);
            destinationLocation = itemView.findViewById(R.id.destinationLocation);
            distanceText = itemView.findViewById(R.id.distanceText); // Inisialisasi ini
            // descriptionText = itemView.findViewById(R.id.descriptionText); // Inisialisasi ini
            moreDetailsText = itemView.findViewById(R.id.moreDetailsText);
        }
    }
}