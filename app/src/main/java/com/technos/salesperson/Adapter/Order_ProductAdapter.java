package com.technos.salesperson.Adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.technos.salesperson.R;

import java.util.List;

public class Order_ProductAdapter extends RecyclerView.Adapter<Order_ProductAdapter.ViewHolder> {

    private List<Orderdata> orderList;
    private Context context;
    private OnProductCancelListener cancelListener;

    // Constructor to initialize the adapter with context, order list and cancel listener
    public Order_ProductAdapter(Context context, List<Orderdata> orderList, OnProductCancelListener listener) {
        this.context = context;  // Store the context
        this.orderList = orderList;
        this.cancelListener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        // Inflate the view for each product item
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.orderadd_prdct_singleview, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Orderdata product = orderList.get(position);

        int blackColor = holder.itemView.getContext().getResources().getColor(android.R.color.black);

        // Bind the product data to the views and set text color to black
        holder.productName.setText("Product: " + product.getProductName());
        holder.productName.setTextColor(blackColor);  // Set black color

        holder.uom.setText("UOM: " + product.getUom());
        holder.uom.setTextColor(blackColor);  // Set black color

        holder.qty.setText("Quantity: " + product.getReturnQuantity().toString());
        holder.qty.setTextColor(blackColor);  // Set black color

        holder.remark.setText("Remark: " + product.getRemark());
        holder.remark.setTextColor(blackColor);  // Set black color

        holder.discount.setText("Amount: " + product.getDiscount());
        holder.discount.setTextColor(blackColor);  // Set black color

        holder.item_no.setText("Item No: " + product.getItemNo().toString());
        holder.item_no.setTextColor(blackColor);  // Set black color

        // Display the percentage field
        holder.percentage.setText("Percentage: " + product.getPercentage().toString());
        holder.percentage.setTextColor(blackColor);  // Set black color

        // Handle the cancel button click to remove the product
        holder.cancelButton.setOnClickListener(v -> {
            // Check if it's the last item in the list
            if (orderList.size() == 1) {
                // If it's the last item, show a Toast message
                Toast.makeText(context, "At least one item should be in the list!", Toast.LENGTH_SHORT).show();
            } else {
                // Otherwise, proceed with cancellation
                if (cancelListener != null) {
                    cancelListener.onProductCanceled(orderList, position);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    // ViewHolder to hold views for each product item
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView productName, uom, qty, remark, discount, percentage, item_no;  // Add percentage field
        ImageView cancelButton;

        @SuppressLint("WrongViewCast")
        public ViewHolder(View itemView) {
            super(itemView);
            productName = itemView.findViewById(R.id.product_box);
            uom = itemView.findViewById(R.id.uom_box);
            qty = itemView.findViewById(R.id.qty_box);
            remark = itemView.findViewById(R.id.remark_box);
            discount = itemView.findViewById(R.id.discount);
            percentage = itemView.findViewById(R.id.percentage_box);  // Initialize the percentage field
            cancelButton = itemView.findViewById(R.id.cancel);
            item_no = itemView.findViewById(R.id.item_no);
        }
    }

    // Interface to handle product cancellation
    public interface OnProductCancelListener {
        void onProductCanceled(List<Orderdata> updatedOrderList, int position);
    }
}
