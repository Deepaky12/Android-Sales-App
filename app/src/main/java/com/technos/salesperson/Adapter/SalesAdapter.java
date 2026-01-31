package com.technos.salesperson.Adapter;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.technos.salesperson.R;

import java.util.ArrayList;

public class SalesAdapter extends RecyclerView.Adapter<SalesAdapter.ProductViewHolder> {

    private ArrayList<ProductDetails> productDetailsList;
    private OnInvoiceRemovedListener onInvoiceRemovedListener;

    public SalesAdapter(ArrayList<ProductDetails> productDetailsList) {
        this.productDetailsList = productDetailsList;
    }

    // Setter for the listener
    public void setOnInvoiceRemovedListener(OnInvoiceRemovedListener listener) {
        this.onInvoiceRemovedListener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.sales_product_single_view, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        ProductDetails productDetails = productDetailsList.get(position);

        // Bind product data to views
        holder.productText.setText("Product Name: " + productDetails.getProduct());
        holder.invoiceText.setText("Invoice No: " + productDetails.getInvoice());
        holder.dateText.setText("Date: " + productDetails.getDate());
        holder.spinner_one_text.setText("Remark: " + productDetails.getSpinnerOne());
        holder.item_no.setText("Item No: " + productDetails.getItemno());

        String formattedQuantity = String.format("Quantity: " + productDetails.getQuantity());
        holder.qtyText.setText(formattedQuantity);

        holder.cancelButton.setOnClickListener(v -> {
            // If only one product remains, prevent deletion
            if (productDetailsList.size() == 1) {
                Toast.makeText(holder.itemView.getContext(), "Cannot delete the last invoice", Toast.LENGTH_SHORT).show();
            } else {
                // Remove the item and notify the adapter of the change
                productDetailsList.remove(position);
                notifyItemRemoved(position);  // Notify the adapter about the item removal

                // Notify the listener (in MainActivity) about the updated list
                if (onInvoiceRemovedListener != null) {
                    onInvoiceRemovedListener.onInvoiceRemoved(productDetailsList);
                }

                // Send result back to MainActivity with the updated product list
                Activity activity = (Activity) v.getContext();
                Intent resultIntent = new Intent();
                resultIntent.putExtra("updatedProductList", productDetailsList);
                activity.setResult(Activity.RESULT_OK, resultIntent);
                activity.finish(); // Close the activity and go back to MainActivity
            }
        });
    }

    @Override
    public int getItemCount() {
        return productDetailsList.size();
    }

    // Interface to notify the activity
    public interface OnInvoiceRemovedListener {
        void onInvoiceRemoved(ArrayList<ProductDetails> updatedProductList);
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView productText, invoiceText, dateText, qtyText, spinner_one_text,item_no;
        ImageView cancelButton;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);

            productText = itemView.findViewById(R.id.product_text);
            invoiceText = itemView.findViewById(R.id.invoice_text);
            dateText = itemView.findViewById(R.id.date_text);
            qtyText = itemView.findViewById(R.id.qty_text);
            spinner_one_text = itemView.findViewById(R.id.spinner_one_text);
            cancelButton = itemView.findViewById(R.id.cancel);
            item_no = itemView.findViewById(R.id.item_no);

        }
    }
}

