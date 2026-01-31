package com.technos.salesperson.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.technos.salesperson.R;

import java.util.List;

public class ItemStockAdapter extends RecyclerView.Adapter<ItemStockAdapter.ItemStockViewHolder> {

    private List<ItemStock> itemStockList;

    public ItemStockAdapter(List<ItemStock> itemStockList) {
        this.itemStockList = itemStockList;
    }

    @Override
    public ItemStockViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_stock_view, parent, false);
        return new ItemStockViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ItemStockViewHolder holder, int position) {
        ItemStock item = itemStockList.get(position);

        // Binding data to TextViews in RecyclerView items
        holder.tvItemNo.setText(item.getItemNo());
        holder.tvDescription.setText(item.getDescription());
        holder.tvLocation.setText(item.getLocation());
        holder.tvStockInHand.setText(String.valueOf(item.getStockInHand()));
        holder.tvQtyCommit.setText(String.valueOf(item.getQtyCommit()));
        holder.tvStockAval.setText(String.valueOf(item.getStockAval()));
    }

    @Override
    public int getItemCount() {
        return itemStockList.size();  // This should return the total number of items in the list
    }

    public static class ItemStockViewHolder extends RecyclerView.ViewHolder {
        TextView tvItemNo, tvDescription, tvLocation, tvStockInHand, tvQtyCommit, tvStockAval;

        public ItemStockViewHolder(View itemView) {
            super(itemView);
//            tvItemNo = itemView.findViewById(R.id.tv_item_no);
//            tvDescription = itemView.findViewById(R.id.tv_description);
//            tvLocation = itemView.findViewById(R.id.tv_location);
//            tvStockInHand = itemView.findViewById(R.id.tv_stock_in_hand);
//            tvQtyCommit = itemView.findViewById(R.id.tv_qty_commit);
//            tvStockAval = itemView.findViewById(R.id.tv_stock_aval);
        }
    }
}


