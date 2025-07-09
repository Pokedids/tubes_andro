// NearbyAdapter.java (Revisi)
package com.example.tubes_andro;

import android.content.Context; // Import Context
import android.content.Intent; // Import Intent
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;
import java.util.ArrayList;

public class NearbyAdapter extends RecyclerView.Adapter<NearbyAdapter.ViewHolder> {

    private List<NearbyItem> items;
    private Context context; // Tambahkan variabel context
    private static final String TAG = "NearbyAdapterDebug";

    // Ubah konstruktor untuk menerima Context
    public NearbyAdapter(List<NearbyItem> items, Context context) {
        this.items = items;
        this.context = context; // Inisialisasi context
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
                .inflate(R.layout.item_nearby, parent, false); // Pastikan ini layout yang benar
        Log.d(TAG, "onCreateViewHolder called.");
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        NearbyItem item = items.get(position);
        Log.d(TAG, "onBindViewHolder called for position: " + position +
                ", Title: " + item.getTitle() +
                ", Location: " + item.getLocation() +
                ", Image URL: " + item.getImageUrl());

        holder.titleTextView.setText(item.getTitle());
        holder.locationTextView.setText(item.getLocation());
        holder.distanceTextView.setText(item.getDistance());
        holder.descriptionTextView.setText(item.getDescription());

        Glide.with(holder.imageView.getContext())
                .load(item.getImageUrl())
                .placeholder(R.drawable.error)
                .error(R.drawable.error)
                .into(holder.imageView);

        // --- Tambahkan OnClickListener ke itemView (keseluruhan item) ---
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Dapatkan objek TourismPlace yang terkait dengan item yang diklik
                TourismPlace clickedPlace = item.getTourismPlace();

                // Buat Intent untuk memulai TourismDetailActivity
                Intent intent = new Intent(context, TourismDetailActivity.class); // Gunakan context yang disimpan
                // Kirim objek TourismPlace melalui Intent
                intent.putExtra(TourismDetailActivity.EXTRA_TOURISM_PLACE, clickedPlace);
                // Mulai Activity
                context.startActivity(intent); // Gunakan context yang disimpan
            }
        });
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView titleTextView;
        TextView locationTextView;
        TextView distanceTextView;
        TextView descriptionTextView;

        ViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView);
            titleTextView = itemView.findViewById(R.id.titleTextView);
            locationTextView = itemView.findViewById(R.id.locationTextView);
            distanceTextView = itemView.findViewById(R.id.distanceTextView);
            descriptionTextView = itemView.findViewById(R.id.descriptionTextView);
        }
    }
}