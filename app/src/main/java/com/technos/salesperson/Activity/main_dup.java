package com.technos.salesperson.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.technos.salesperson.Adapter.MenuItem;
import com.technos.salesperson.R;

import java.util.ArrayList;

public class main_dup extends AppCompatActivity {

    private ListView menuListView;
    private ArrayList<MenuItem> menuItems;
    private ArrayList<MenuItem> subMenuItems;  // To hold submenu items

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_dup);

        menuListView = findViewById(R.id.menuListView);

        // Receive the menuItems from the Intent
        menuItems = getIntent().getParcelableArrayListExtra("mainMenuItems");
        subMenuItems = getIntent().getParcelableArrayListExtra("subMenuItems");

        // Log to ensure the data is being passed correctly
        if (menuItems != null && !menuItems.isEmpty()) {
            Log.d("MainMenu", "Received menuItems: " + menuItems.size());
        } else {
            Log.e("MainMenu", "menuItems is either null or empty!");
            return; // Early exit if no data is available
        }

        // Extract main menu descriptions where PARENTID == 0
        ArrayList<String> mainMenuDesc = new ArrayList<>();
        for (MenuItem item : menuItems) {
            if (item.getParentId() == 0) {
                mainMenuDesc.add(item.getMenuDesc().trim());  // Trim extra spaces
            }
        }

        // Log filtered main menu descriptions
        Log.d("MainMenu", "Filtered main menu descriptions: " + mainMenuDesc);

        if (!mainMenuDesc.isEmpty()) {
            // Set the adapter to display main menu items
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, mainMenuDesc);
            menuListView.setAdapter(adapter);

            // Set click listener for the main menu
            menuListView.setOnItemClickListener((parent, view, position, id) -> {
                String selectedMainMenu = mainMenuDesc.get(position);

                // Find the main menu item that was clicked
                MenuItem selectedItem = null;
                for (MenuItem item : menuItems) {
                    if (item.getMenuDesc().trim().equals(selectedMainMenu)) {
                        selectedItem = item;
                        break;
                    }
                }

                if (selectedItem != null) {
                    // Fetch submenus corresponding to the selected menu ID
                    subMenuItems = getSubMenuItems(selectedItem.getMenuId());

                    // Debugging Log to verify submenus
                    Log.d("MainMenu", "Selected Menu ID: " + selectedItem.getMenuId());
                    Log.d("MainMenu", "Found Submenus: " + subMenuItems.size());

                    if (!subMenuItems.isEmpty()) {
                        // Debugging: Log subMenuItems before passing to the intent
                        Log.d("MainMenu", "SubMenuItems to pass: " + subMenuItems.toString());

                        // Start sub_dup activity with the submenus
                        Intent intent = new Intent(main_dup.this, sub_dup.class);
                        intent.putParcelableArrayListExtra("subMenuItems", subMenuItems);
                        startActivity(intent);
                    } else {
                        Toast.makeText(main_dup.this, "No submenus available", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        } else {
            Toast.makeText(this, "No main menu items available", Toast.LENGTH_SHORT).show();
        }
    }

    private ArrayList<MenuItem> getSubMenuItems(int parentMenuId) {
        ArrayList<MenuItem> subMenus = new ArrayList<>();

        // Iterate through the menuItems to fetch submenus
        for (MenuItem item : menuItems) {
            // Check if the PARENTID of the item matches the MENUID of the main menu
            if (item.getParentId() == parentMenuId) {
                subMenus.add(item);
                Log.d("SubMenu", "Added Submenu: " + item.getMenuDesc() + " (ParentID: " + item.getParentId() + ")");
            }
        }

        Log.d("SubMenu", "Total Submenus found for MenuID " + parentMenuId + ": " + subMenus.size());
        return subMenus;
    }
}
