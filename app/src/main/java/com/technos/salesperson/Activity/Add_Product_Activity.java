package com.technos.salesperson.Activity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.technos.salesperson.Adapter.ProductDetails;
import com.technos.salesperson.Adapter.SalesAdapter;
import com.technos.salesperson.R;

import java.util.ArrayList;

public class Add_Product_Activity extends AppCompatActivity implements SalesAdapter.OnInvoiceRemovedListener {

    private RecyclerView recyclerView;
    private SalesAdapter productAdapter;
    private ArrayList<ProductDetails> salesList;
    private ImageView arrow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        recyclerView = findViewById(R.id.sales_rv);
        arrow = findViewById(R.id.arrow);

        // Handle back button
        arrow.setOnClickListener(v -> finish());

        // Set up RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Retrieve the product details list from the previous activity
        salesList = getIntent().getParcelableArrayListExtra("productList");

        if (salesList == null) {
            salesList = new ArrayList<>(); // Initialize if the list is null
        }

        // Initialize the ProductAdapter with the product list
        productAdapter = new SalesAdapter(salesList);
        productAdapter.setOnInvoiceRemovedListener(this); // Set the listener
        recyclerView.setAdapter(productAdapter);
    }

    // This method is called when a product is removed
    @Override
    public void onInvoiceRemoved(ArrayList<ProductDetails> updatedProductList) {
        // Send the updated product list back to MainActivity
        Intent resultIntent = new Intent();
        resultIntent.putExtra("updatedProductList", updatedProductList);
        setResult(Activity.RESULT_OK, resultIntent);
        finish();  // Close the current activity
    }
}
