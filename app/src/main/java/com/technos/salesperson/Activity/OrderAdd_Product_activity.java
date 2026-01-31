package com.technos.salesperson.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.technos.salesperson.Adapter.MyExceptionHandler;
import com.technos.salesperson.Adapter.Order_ProductAdapter;
import com.technos.salesperson.Adapter.Orderdata;
import com.technos.salesperson.R;

import java.util.ArrayList;
import java.util.List;

public class OrderAdd_Product_activity extends AppCompatActivity implements Order_ProductAdapter.OnProductCancelListener {

    private RecyclerView rv_order;
    private Order_ProductAdapter adapter;
    private List<Orderdata> orderList;
    private ImageView arrow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_add_product);

       // Thread.setDefaultUncaughtExceptionHandler(new MyExceptionHandler(this));

        rv_order = findViewById(R.id.rv_order);
        arrow = findViewById(R.id.arrow);

        // Handle back button click to close the activity
        arrow.setOnClickListener(v -> finish());

        // Initialize the orderList
        orderList = new ArrayList<>();

        // Set up the RecyclerView with LinearLayoutManager
        rv_order.setLayoutManager(new LinearLayoutManager(this));

        // Initialize the adapter with the current order list, cancel listener, and context
        adapter = new Order_ProductAdapter(this, orderList, this); // Pass context (this) here
        rv_order.setAdapter(adapter);

        // Get the list of products passed from the previous activity
        Intent intent = getIntent();
        ArrayList<Orderdata> receivedOrderList = intent.getParcelableArrayListExtra("PRODUCT_LIST");

        // Add received products to the orderList and notify the adapter
        if (receivedOrderList != null && !receivedOrderList.isEmpty()) {
            orderList.addAll(receivedOrderList);
            adapter.notifyDataSetChanged();
        } else {
            Toast.makeText(this, "No products to display.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onProductCanceled(List<Orderdata> updatedOrderList, int position) {
        // Remove the canceled product from the order list
        orderList.remove(position);

        // Notify the adapter to remove the item from the RecyclerView
        adapter.notifyItemRemoved(position);

        // Send the updated list back to the parent activity
        Intent resultIntent = new Intent();
        resultIntent.putParcelableArrayListExtra("UPDATED_PRODUCT_LIST", new ArrayList<>(orderList));

        // Set the result and finish the activity
        setResult(RESULT_OK, resultIntent);
        finish();  // Close the activity
    }
}
