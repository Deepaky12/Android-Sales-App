package com.technos.salesperson.Adapter;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.technos.salesperson.R;

import java.io.Serializable;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class InvoiceAdapter extends RecyclerView.Adapter<InvoiceAdapter.InvoiceViewHolder> {

    private List<INVfetch> invoiceList;
    private OnInvoiceRemovedListener onInvoiceRemovedListener;
    private OnInvoiceEditedListener onInvoiceEditedListener;

    // Constructor with listeners for edit and remove actions
    public InvoiceAdapter(List<INVfetch> invoiceList, OnInvoiceRemovedListener onInvoiceRemovedListener, OnInvoiceEditedListener onInvoiceEditedListener) {
        this.invoiceList = invoiceList;
        this.onInvoiceRemovedListener = onInvoiceRemovedListener;
        this.onInvoiceEditedListener = onInvoiceEditedListener;
    }

    @Override
    public InvoiceViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        // Inflate the item_invoice.xml layout for each list item
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_invoice, parent, false);
        return new InvoiceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(InvoiceViewHolder holder, int position) {
        // Get the invoice at the current position
        INVfetch invoice = invoiceList.get(position);

        // Set the "Invoice No" text with black color for label
        String invoiceNoText = "Invoice No: " + invoice.getIdInvC();
        SpannableString invoiceNoSpannable = new SpannableString(invoiceNoText);
        invoiceNoSpannable.setSpan(new ForegroundColorSpan(Color.BLACK), 0, 12, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        holder.invoiceIdTextView.setText(invoiceNoSpannable);

        // Format the date for display (dd/MM/yyyy format)
        String invoiceDateText = "Invoice Date: " + formatDateForDisplay(invoice.getInvDate());
        SpannableString invoiceDateSpannable = new SpannableString(invoiceDateText);
        invoiceDateSpannable.setSpan(new ForegroundColorSpan(Color.BLACK), 0, 14, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        holder.invoiceDateTextView.setText(invoiceDateSpannable);

        // Set the "Pending Amount" text with black color for label
        String outstandingAmountText = "Pending Amount: " + invoice.getOutSamt();
        SpannableString outstandingAmountSpannable = new SpannableString(outstandingAmountText);
        outstandingAmountSpannable.setSpan(new ForegroundColorSpan(Color.BLACK), 0, 14, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        holder.outstandingAmountTextView.setText(outstandingAmountSpannable);

        // Set the "Pay Amount" text with black color for label
        String payAmountText = "Pay Amount: " + invoice.getAmountPay();
        SpannableString payAmountSpannable = new SpannableString(payAmountText);
        payAmountSpannable.setSpan(new ForegroundColorSpan(Color.BLACK), 0, 11, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        holder.invoiceNetWeightTextView.setText(payAmountSpannable);

        // Set the "Bill Amount" text with black color for label
        String billAmountText = "Bill Amount: " + invoice.getInvNetWtx();
        SpannableString billAmountSpannable = new SpannableString(billAmountText);
        billAmountSpannable.setSpan(new ForegroundColorSpan(Color.BLACK), 0, 11, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        holder.paymentAmountTextView.setText(billAmountSpannable);

        // Set up the cancel button to remove this invoice
        holder.cancelButton.setOnClickListener(v -> {
            // Show a Toast message when trying to delete the last invoice
            if (invoiceList.size() == 1) {
                Toast.makeText(holder.itemView.getContext(), "Cannot delete the last invoice", Toast.LENGTH_SHORT).show();
            } else {
                // Proceed with removing the invoice
                BigDecimal payAmountToRemove = invoice.getAmountPay();  // Store the pay amount of the invoice to be removed

                // Remove the invoice from the list
                onInvoiceRemovedListener.onInvoiceRemoved(position);

                // Notify the listener to update the total paid amount **after subtracting** the removed invoice's pay amount
                onInvoiceRemovedListener.onTotalPaidAmountUpdated(payAmountToRemove.negate()); // Pass the negative amount to subtract it

                // After the invoice is removed, send the updated data back to the previous activity
                Intent resultIntent = new Intent();
                resultIntent.putExtra("updatedInvoiceDataList", (Serializable) invoiceList);
                resultIntent.putExtra("updatedPaidAmount", getTotalPaidAmount());  // Pass updated total paid amount
                resultIntent.putExtra("updatedInvoiceCount", invoiceList.size());  // Pass the updated invoice count
                Activity activity = (Activity) v.getContext(); // Get context directly from the view (v) that was clicked
                activity.setResult(Activity.RESULT_OK, resultIntent);
                activity.finish(); // Close the current activity and return to the previous one
            }
        });

        // Set up the edit button to allow the user to edit the "Pay Amount"
        holder.editButton.setOnClickListener(v -> {
            // Open dialog to input the new Pay Amount
            showEditDialog((Activity) holder.itemView.getContext(), invoice, position); // Pass the correct context
        });

        // Disable the cancel button if no invoices are left
        if (invoiceList.size() == 1) {
            holder.cancelButton.setEnabled(false);  // Disable the button if there's only one invoice left
        }
    }

    // Helper method for displaying the date in the GUI (DD/MM/YYYY format)
    private String formatDateForDisplay(String dateString) {
        try {
            // Convert the date string to a Date object using the yyyyMMdd format
            SimpleDateFormat backendDateFormat = new SimpleDateFormat("yyyyMMdd");
            Date date = backendDateFormat.parse(dateString);

            // Format it for display (dd/MM/yyyy format)
            SimpleDateFormat displayFormat = new SimpleDateFormat("dd/MM/yyyy");
            return displayFormat.format(date);
        } catch (Exception e) {
            e.printStackTrace();
            return dateString;  // Return original date if there is an error
        }
    }

    // Helper method for formatting the date for the server (YYYYMMDD format)
    public static String formatDateForServer(String dateString) {
        try {
            // Convert the date string to a Date object (Assuming it's in dd/MM/yyyy format)
            SimpleDateFormat displayFormat = new SimpleDateFormat("dd/MM/yyyy");
            Date date = displayFormat.parse(dateString);

            // Format it for the server (yyyyMMdd format)
            SimpleDateFormat backendDateFormat = new SimpleDateFormat("yyyyMMdd");
            return backendDateFormat.format(date);
        } catch (Exception e) {
            e.printStackTrace();
            return "";  // Return empty if the date is invalid
        }
    }

    private void showEditDialog(Activity context, INVfetch invoice, int position) {
        // Create an EditText to input the new Pay Amount
        EditText inputField = new EditText(context);
        inputField.setText(invoice.getAmountPay().toString()); // Set current value

        // Create and show the AlertDialog
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Edit Pay Amount")
                .setView(inputField)
                .setPositiveButton("Update", (dialog, which) -> {
                    // Get the new value from the EditText
                    String newPayAmountStr = inputField.getText().toString().trim();

                    // Validate the input as a valid BigDecimal
                    try {
                        // Check if the input is empty or invalid
                        if (newPayAmountStr.isEmpty()) {
                            Toast.makeText(context, "Pay Amount cannot be empty", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        BigDecimal newPayAmount = new BigDecimal(newPayAmountStr);

                        // Ensure the amount is non-negative
                        if (newPayAmount.compareTo(BigDecimal.ZERO) < 0) {
                            Toast.makeText(context, "Pay Amount cannot be negative", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        // Get the old Pay Amount to calculate the difference
                        BigDecimal oldPayAmount = invoice.getAmountPay();
                        invoice.setAmountPay(newPayAmount);  // Update the invoice object

                        // Notify the adapter that the item has been updated
                        notifyItemChanged(position);  // Notify adapter immediately

                        // Notify the activity or callback that the invoice has been edited
                        onInvoiceEditedListener.onInvoiceEdited(position);

                        // Calculate the difference between new and old Pay Amount
                        BigDecimal difference = newPayAmount.subtract(oldPayAmount);

                        // Update the total paid amount by applying the difference (subtract if the amount decreased)
                        onInvoiceEditedListener.onTotalPaidAmountUpdated(difference);

                        // Dismiss the dialog after updating
                        dialog.dismiss();

                        // Show a Toast message confirming the update
                        Toast.makeText(context, "Invoice Updated", Toast.LENGTH_SHORT).show();
                    } catch (NumberFormatException e) {
                        Toast.makeText(context, "Invalid Pay Amount", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    // Dismiss the dialog when Cancel is pressed
                    dialog.dismiss();
                })
                .show();
    }

    @Override
    public int getItemCount() {
        return invoiceList.size();  // Returns the size of the invoice list
    }

    // ViewHolder class for holding references to each item in the list
    public static class InvoiceViewHolder extends RecyclerView.ViewHolder {
        TextView invoiceIdTextView;
        TextView outstandingAmountTextView;
        TextView invoiceDateTextView;
        TextView invoiceNetWeightTextView;
        TextView paymentAmountTextView;
        ImageView cancelButton;
        ImageView editButton;  // Edit button

        public InvoiceViewHolder(View itemView) {
            super(itemView);
            // Find the TextViews and ImageView (cancel button, edit button) in the item layout
            invoiceIdTextView = itemView.findViewById(R.id.invoiceIdTextView);
            outstandingAmountTextView = itemView.findViewById(R.id.outstandingAmountTextView);
            invoiceDateTextView = itemView.findViewById(R.id.invoiceDateTextView);
            invoiceNetWeightTextView = itemView.findViewById(R.id.invoiceNetWeightTextView);
            paymentAmountTextView = itemView.findViewById(R.id.paymentAmountTextView);
            cancelButton = itemView.findViewById(R.id.cancel);  // Cancel button
            editButton = itemView.findViewById(R.id.edit);  // Edit button
        }
    }

    // Define an interface to handle the cancellation action
    public interface OnInvoiceRemovedListener {
        void onInvoiceRemoved(int position);
        void onTotalPaidAmountUpdated(BigDecimal removedPayAmount);  // Pass the removed pay amount
    }

    // Define an interface to handle the edit action
    public interface OnInvoiceEditedListener {
        void onInvoiceEdited(int position);
        void onTotalPaidAmountUpdated(BigDecimal payAmountDifference);  // Method to notify when the total paid amount should be updated
    }

    // Method to calculate total paid amount
    private BigDecimal getTotalPaidAmount() {
        BigDecimal total = BigDecimal.ZERO;
        for (INVfetch invoice : invoiceList) {
            total = total.add(invoice.getAmountPay());
        }
        return total;
    }
}
