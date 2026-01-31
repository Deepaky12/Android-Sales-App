package com.technos.salesperson.Activity;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.technos.salesperson.Adapter.BrandItem;
import com.technos.salesperson.Adapter.BrandItemAdapter;
import com.technos.salesperson.R;

import java.util.ArrayList;

public class BRANDACTIVITY extends AppCompatActivity implements BrandItemAdapter.OnItemRemoveListener {

    private RecyclerView recyclerView;
    private BrandItemAdapter adapter;
    private ArrayList<BrandItem> selectedItems;

    @SuppressLint({"MissingInflatedId", "RestrictedApi"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_brandactivity);

        // Initialize RecyclerView
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Retrieve the list of selected items passed from the previous activity
        selectedItems = getIntent().getParcelableArrayListExtra("selectedItems");

        // Check if the selectedItems list is null or empty
        if (selectedItems != null && !selectedItems.isEmpty()) {
            // Initialize the adapter with the list of selected items
            adapter = new BrandItemAdapter(this, selectedItems, this);
            recyclerView.setAdapter(adapter);
        } else {
            // Show a message if there are no items to display
            Toast.makeText(this, "No items to display", Toast.LENGTH_SHORT).show();
        }
    }

    // Handle item removal from the list
    @Override
    public void onItemRemove(int position) {
        // Check if the list is not empty
        if (selectedItems != null && !selectedItems.isEmpty()) {
            // Remove the item from the list and notify the adapter
            selectedItems.remove(position);
            adapter.notifyItemRemoved(position);

            // Optionally, you can show a toast message
            Toast.makeText(this, "Item removed", Toast.LENGTH_SHORT).show();
        }
    }

//    @Override
//    public void onBackPressed() {
//        // Handle the back press to return the updated list to the previous activity
//        if (selectedItems != null) {
//            // Optionally, send the updated list back to the calling activity
//            getIntent().putParcelableArrayListExtra("selectedItems", selectedItems);
//            setResult(RESULT_OK, getIntent());
//        }
//
//        super.onBackPressed();
//    }
}
