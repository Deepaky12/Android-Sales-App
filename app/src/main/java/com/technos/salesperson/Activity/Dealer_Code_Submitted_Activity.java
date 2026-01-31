package com.technos.salesperson.Activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.airbnb.lottie.LottieAnimationView;
import com.technos.salesperson.Adapter.MenuItem;
import com.technos.salesperson.R;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class Dealer_Code_Submitted_Activity extends AppCompatActivity {
    private ImageView arrow;
    private TextView show_id;
    LottieAnimationView lottie;
    private ArrayList<MenuItem> menuItems;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dealer_code_submitted);

        // Initialize views
        arrow = findViewById(R.id.arrow);
        show_id = findViewById(R.id.show_id);
        lottie = findViewById(R.id.lottie);
        menuItems = getIntent().getParcelableArrayListExtra("menuItems");

        Intent intent = getIntent();
        // Retrieve the dealer number passed from the previous activity
        String dealerNumber = intent.getStringExtra("entry_number");
        String selectedId = intent.getStringExtra("selectedOrgId");
        String selectedCompanyName = getIntent().getStringExtra("selectedCompanyName");
        Set<String> availableModules = (Set<String>) getIntent().getSerializableExtra("AVAILABLE_MODULES");
        String token = intent.getStringExtra("TOKEN");
        String spid = intent.getStringExtra("SPID");
        String menuId = intent.getStringExtra("MENU_ID");

        // Check if the dealer number is not null and display it
        if (dealerNumber != null) {
            show_id.setText(dealerNumber);  // Set the dealer number in the TextView
        } else {
            show_id.setText("No Dealer Number");  // Default text if no dealer number is found
        }

        // Start a new activity after a delay of 3 seconds
        new Handler().postDelayed(() -> {
            Intent mainIntent = new Intent(getApplicationContext(), Main_Menu.class);

            mainIntent.putExtra("TOKEN", token);
            mainIntent.putExtra("SPID", spid);
            mainIntent.putExtra("selectedOrgId", selectedId);
            mainIntent.putExtra("MENU_ID", menuId); // Pass menu ID if needed
            mainIntent.putExtra("selectedCompanyName", selectedCompanyName); // Pass menu ID if needed
            mainIntent.putParcelableArrayListExtra("menuItems", menuItems);
//            if (availableModules != null) {
//                mainIntent.putExtra("AVAILABLE_MODULES", new HashSet<>(availableModules));
//            }
            startActivity(mainIntent);
            finish();
        }, 8000); // Delay in seconds

        // Set the arrow button to finish the activity when clicked
        arrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();

        Intent intent = getIntent();

        // Retrieve the menuItems list
        menuItems = intent.getParcelableArrayListExtra("menuItems");
        String selectedId = getIntent().getStringExtra("selectedOrgId");
        String selectedCompanyName = getIntent().getStringExtra("selectedCompanyName");

        String token = getIntent().getStringExtra("TOKEN");
        String spid = getIntent().getStringExtra("SPID");

        Set<String> availableModules = (Set<String>) getIntent().getSerializableExtra("AVAILABLE_MODULES");
        String menuId = getIntent().getStringExtra("MENU_ID");

        // When back is pressed, navigate to MainActivity and pass availableModules
        Intent mainIntent = new Intent(getApplicationContext(), Main_Menu.class);

        mainIntent.putExtra("TOKEN", token);
        mainIntent.putExtra("SPID", spid);
        mainIntent.putExtra("selectedOrgId", selectedId);
        mainIntent.putExtra("selectedCompanyName", selectedCompanyName);
        mainIntent.putExtra("MENU_ID", menuId); // Pass menu ID if needed
        mainIntent.putParcelableArrayListExtra("menuItems", menuItems);
//        if (availableModules != null) {
//            mainIntent.putExtra("AVAILABLE_MODULES", new HashSet<>(availableModules));
//        }

        // Start MainActivity
        startActivity(mainIntent);
        finish();
    }
}
