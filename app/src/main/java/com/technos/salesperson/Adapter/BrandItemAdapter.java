package com.technos.salesperson.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.technos.salesperson.R;

import java.util.List;

public class BrandItemAdapter extends RecyclerView.Adapter<BrandItemAdapter.ViewHolder> {
    private Context context;
    private List<BrandItem> brandItemList;
    private OnItemRemoveListener onItemRemoveListener;

    // Constructor
    public BrandItemAdapter(Context context, List<BrandItem> brandItemList, OnItemRemoveListener onItemRemoveListener) {
        this.context = context;
        this.brandItemList = brandItemList;
        this.onItemRemoveListener = onItemRemoveListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the item layout
        View view = LayoutInflater.from(context).inflate(R.layout.item_brand, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BrandItem brandItem = brandItemList.get(position);

        // Get the black color using ContextCompat for backward compatibility
        int blackColor = ContextCompat.getColor(holder.itemView.getContext(), android.R.color.black);

        // Set data into the views
        holder.brandId.setText("ID: " + brandItem.getShowId());
        holder.brandId.setTextColor(blackColor);

        holder.brandDesc.setText("Brand: " + brandItem.getBrand());
        holder.brandDesc.setTextColor(blackColor);

        holder.category.setText("Category: " + brandItem.getCategory());
        holder.category.setTextColor(blackColor);

        // Set up the remove button (ImageView)
        holder.removeButton.setOnClickListener(v -> {
            // Check if it's the last item in the list
            if (brandItemList.size() == 1) {
                // If it's the last item, show a Toast message
                Toast.makeText(context, "At least one item should be in the list!", Toast.LENGTH_SHORT).show();
            } else {
                // Otherwise, proceed with removal
                onItemRemoveListener.onItemRemove(position);
                Toast.makeText(context, brandItem.getBrand()     + " removed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return brandItemList.size();
    }

    // ViewHolder class for binding data
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView brandId, brandDesc, category;
        ImageView removeButton;

        public ViewHolder(View itemView) {
            super(itemView);
            // Initialize the views
            brandId = itemView.findViewById(R.id.brandId);
            brandDesc = itemView.findViewById(R.id.brandDesc);
            category = itemView.findViewById(R.id.category);
            removeButton = itemView.findViewById(R.id.removeButton);
        }
    }

    // Interface to handle item removal
    public interface OnItemRemoveListener {
        void onItemRemove(int position);
    }
}
