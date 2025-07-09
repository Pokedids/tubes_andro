// FullPlaceListAdapter.java
package com.example.tubes_andro;

import android.content.Context;
import android.content.Intent;
import android.util.Log; // Untuk debugging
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

    private List<TourismPlace> items; // Adapter ini langsung menerima List<TourismPlace>
    private Context context;
    private static final String TAG = "FullListAdapterDebug";

    public FullPlaceListAdapter(List<TourismPlace> items, Context context) {
        this.items = items;
        this.context = context;
    }

    // Metode untuk memperbarui data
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
        // Menggunakan layout item_full_list_place yang baru
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_full_list_place, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TourismPlace item = items.get(position); // Mengambil objek TourismPlace

        Log.d(TAG, "onBindViewHolder called for position: " + position +
                ", Name: " + item.getName() +
                ", Location: " + item.getLocation() +
                ", Image URL: " + item.getImageUrl());

        holder.destinationName.setText(item.getName());
        holder.destinationLocation.setText(item.getLocation());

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
                intent.putExtra(TourismDetailActivity.EXTRA_TOURISM_PLACE, item); // Mengirim objek TourismPlace
                context.startActivity(intent);
            }
        });

        // Opsional: Menambahkan OnClickListener untuk teks "Selengkapnya >" jika Anda ingin fungsionalitas terpisah
        holder.moreDetailsText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Bisa juga langsung Intent ke detail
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
        TextView moreDetailsText; // Referensi ke TextView "Selengkapnya >"

        ViewHolder(View itemView) {
            super(itemView);
            destinationImage = itemView.findViewById(R.id.destinationImage);
            destinationName = itemView.findViewById(R.id.destinationName);
            destinationLocation = itemView.findViewById(R.id.destinationLocation);
            moreDetailsText = itemView.findViewById(R.id.moreDetailsText);
        }
    }
}