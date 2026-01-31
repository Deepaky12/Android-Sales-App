package com.technos.salesperson.Activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.technos.salesperson.Adapter.INVfetch;
import com.technos.salesperson.Adapter.InvoiceAdapter;
import com.technos.salesperson.R;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

public class ShowInvoicesActivity extends AppCompatActivity implements InvoiceAdapter.OnInvoiceRemovedListener, InvoiceAdapter.OnInvoiceEditedListener {
    private RecyclerView showInvoicesRecyclerView;
    private InvoiceAdapter invoiceAdapter;
    private List<INVfetch> receivedInvoiceDataList;
    private static final String TAG = "ShowInvoicesActivity";
    private ImageView arrow;
    private TextView paidAmountBox; // TextView for displaying total paid amount

    @Override
    @SuppressLint({"RestrictedApi", "MissingInflatedId"})
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_show_invoices);

        // Initialize the RecyclerView and other UI components
        showInvoicesRecyclerView = findViewById(R.id.inv_rv);
        arrow = findViewById(R.id.arrow);
        paidAmountBox = findViewById(R.id.paid_amount_box);  // Display total paid amount

        // Setup back button
        arrow.setOnClickListener(v -> finish());

        // Set the RecyclerView to a horizontal layout
        showInvoicesRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        // Retrieve the invoice data list from the Intent
        if (getIntent().hasExtra("invoiceDataList")) {
            receivedInvoiceDataList = (List<INVfetch>) getIntent().getSerializableExtra("invoiceDataList");

            Log.d(TAG, "Invoice data list received, size: " + (receivedInvoiceDataList != null ? receivedInvoiceDataList.size() : 0));

            if (receivedInvoiceDataList != null) {
                // Initialize the adapter with the received invoice data list and set listeners
                invoiceAdapter = new InvoiceAdapter(receivedInvoiceDataList, this, this);

                // Set the adapter to the RecyclerView
                showInvoicesRecyclerView.setAdapter(invoiceAdapter);

                // Update the invoice count (e.g., 1/3, 2/3, etc.)
                updateInvoiceCount(0, receivedInvoiceDataList.size());

                // Update the total paid amount on initial load
                updateTotalPaidAmount();
            } else {
                Log.e(TAG, "Received invoice data list is null.");
                Toast.makeText(this, "No invoices found", Toast.LENGTH_SHORT).show();
            }
        } else {
            Log.e(TAG, "No invoice data passed in the intent.");
            Toast.makeText(this, "No invoices to show", Toast.LENGTH_SHORT).show();
        }

        // Scroll listener to update the invoice count dynamically when scrolling
        showInvoicesRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                if (layoutManager != null) {
                    int firstVisiblePosition = layoutManager.findFirstVisibleItemPosition();
                    int lastVisiblePosition = layoutManager.findLastVisibleItemPosition();

                    // Update invoice count based on the last visible item
                    updateInvoiceCount(lastVisiblePosition, receivedInvoiceDataList.size());
                }
            }
        });
    }

    private void updateInvoiceCount(int currentPosition, int totalInvoices) {
        // Update the invoice count in the 'invoices_srno' TextView (e.g., "1/3", "2/3")
        TextView invoicesSrnoTextView = findViewById(R.id.invoices_srno);
        invoicesSrnoTextView.setText((currentPosition + 1) + "/" + totalInvoices);
    }

    // Method to update the total paid amount by recalculating from all invoices
    private void updateTotalPaidAmount() {
        BigDecimal totalPaidAmount = BigDecimal.ZERO;

        // Iterate through the list and sum up the "AmountPay" for all invoices
        for (INVfetch invoice : receivedInvoiceDataList) {
            totalPaidAmount = totalPaidAmount.add(invoice.getAmountPay());
        }

        // Update the total paid amount UI (assuming 'paidAmountBox' is the TextView displaying the amount)
        if (paidAmountBox != null) {
            paidAmountBox.setText(totalPaidAmount.toString());  // Display updated total
        }

        // Log the updated total for debugging
        Log.d(TAG, "Total Paid Amount updated: " + totalPaidAmount);
    }

    @Override
    public void onInvoiceRemoved(int position) {
        if (receivedInvoiceDataList != null && position >= 0 && position < receivedInvoiceDataList.size()) {
            // Get the removed invoice
            INVfetch removedInvoice = receivedInvoiceDataList.get(position);

            // Get the amount to be subtracted (pay amount of the removed invoice)
            BigDecimal payAmountToRemove = removedInvoice.getAmountPay();

            // Remove the invoice from the list
            receivedInvoiceDataList.remove(position);

            // Notify the listener that the total paid amount needs to be updated
            onTotalPaidAmountUpdated(payAmountToRemove.negate());

            // Notify the adapter to remove the item from the RecyclerView
            invoiceAdapter.notifyItemRemoved(position);
            invoiceAdapter.notifyDataSetChanged();  // Refresh the RecyclerView

            // Show a Toast message confirming the removal
            Toast.makeText(this, "Invoice " + removedInvoice.getIdInvC() + " deleted", Toast.LENGTH_SHORT).show();

            // Check if the list is empty after removal
            if (receivedInvoiceDataList.isEmpty()) {
                // Show a Toast message if there are no more invoices
                Toast.makeText(this, "No invoices left", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onTotalPaidAmountUpdated(BigDecimal payAmountDifference) {
        // Recalculate the total paid amount based on the difference
        updateTotalPaidAmount();  // This will automatically handle both additions and subtractions
    }

    @Override
    public void onInvoiceEdited(int position) {
        if (receivedInvoiceDataList != null && position >= 0 && position < receivedInvoiceDataList.size()) {
            INVfetch invoice = receivedInvoiceDataList.get(position);
            Log.d(TAG, "Editing invoice at position " + position + ": " + invoice.getIdInvC());

            // Show a dialog to input the new pay amount
            showEditDialog(invoice, position);

            // Update the invoice count (this will ensure the correct count is shown after editing)
            updateInvoiceCount(position, receivedInvoiceDataList.size());

            // Trigger total paid amount update after editing
            onTotalPaidAmountUpdated(BigDecimal.ZERO);  // Will trigger the update correctly
        } else {
            Log.e(TAG, "Invalid position for editing: " + position);
            Toast.makeText(this, "Error: Invalid invoice position", Toast.LENGTH_SHORT).show();
        }
    }

    private void showEditDialog(INVfetch invoice, int position) {
        // Create an EditText field inside an AlertDialog
        EditText inputField = new EditText(this);
        inputField.setText(invoice.getAmountPay().toString());  // Set current value of Pay Amount
        Log.d(TAG, "Current pay amount for invoice " + invoice.getIdInvC() + ": " + invoice.getAmountPay());

        // Create and configure the AlertDialog
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Pay Amount")
                .setView(inputField)
                .setPositiveButton("Update", (dialog, which) -> {
                    // Get the user input
                    String newPayAmountStr = inputField.getText().toString().trim();
                    Log.d(TAG, "User input for new pay amount: " + newPayAmountStr);

                    // Validate the input and convert it to BigDecimal
                    try {
                        BigDecimal newPayAmount = new BigDecimal(newPayAmountStr);

                        // Ensure that the new pay amount is valid
                        if (newPayAmount.compareTo(BigDecimal.ZERO) < 0) {
                            Log.e(TAG, "Invalid pay amount: " + newPayAmount);
                            Toast.makeText(this, "Amount cannot be negative", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        BigDecimal oldPayAmount = invoice.getAmountPay();  // Store the old value before updating
                        invoice.setAmountPay(newPayAmount);  // Update invoice with the new pay amount
                        Log.d(TAG, "Updated pay amount for invoice " + invoice.getIdInvC() + ": " + newPayAmount);

                        // Notify the adapter that the item has been updated
                        invoiceAdapter.notifyItemChanged(position);

                        // Show a Toast message confirming the update
                        Toast.makeText(this, "Invoice Updated", Toast.LENGTH_SHORT).show();

                        // Update the total paid amount
                        updateTotalPaidAmount();

                        // Return the updated list back to the calling activity
                        returnUpdatedInvoiceList();
                    } catch (NumberFormatException e) {
                        // If input is invalid, show an error message
                        Log.e(TAG, "Invalid pay amount input: " + newPayAmountStr, e);
                        Toast.makeText(this, "Invalid Pay Amount", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)  // Cancel button to close the dialog
                .show();
    }

    private void returnUpdatedInvoiceList() {
        // Return the updated invoice list back to the calling activity
        Intent resultIntent = new Intent();
        resultIntent.putExtra("updatedInvoiceDataList", (Serializable) receivedInvoiceDataList);
        setResult(RESULT_OK, resultIntent);  // Send the result back
        Log.d(TAG, "Returning updated invoice data list to the calling activity.");
        finish();  // Close this activity and return to the previous one
    }
}
