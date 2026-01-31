package com.technos.salesperson.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.technos.salesperson.Adapter.MenuItem;
import com.technos.salesperson.R;

import java.util.ArrayList;

public class sub_dup extends AppCompatActivity {

    private ListView subMenuListView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sub_dup);

        subMenuListView = findViewById(R.id.subMenuListView);

        // Get the subMenuItems from the intent
        ArrayList<MenuItem> subMenuItems = getIntent().getParcelableArrayListExtra("subMenuItems");

        if (subMenuItems != null && !subMenuItems.isEmpty()) {
            // Extract sub menu descriptions
            ArrayList<String> subMenuDescList = new ArrayList<>();
            for (MenuItem item : subMenuItems) {
                subMenuDescList.add(item.getMenuDesc().trim());  // Trim extra spaces
            }

            // Set the adapter to display sub menu items
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, subMenuDescList);
            subMenuListView.setAdapter(adapter);

            // Optional: Set a click listener to handle submenu item clicks
            subMenuListView.setOnItemClickListener((parent, view, position, id) -> {
                String selectedSubMenu = subMenuDescList.get(position);
                // Optional: Do something when a submenu item is clicked
                Toast.makeText(this, "Selected: " + selectedSubMenu, Toast.LENGTH_SHORT).show();
                // You can launch a new activity or perform other actions here
            });

        } else {
            // Handle the case where no subMenuItems were passed
            Toast.makeText(this, "No submenus available.", Toast.LENGTH_SHORT).show();
        }
    }
}
