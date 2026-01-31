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

public class Order_Entry_Submitted_Activity extends AppCompatActivity {

    private ImageView arrow;
    private TextView ORD_NO, ORD_ENT_NO;
    private LottieAnimationView lottie;
    private ArrayList<MenuItem> menuItems;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_entry_submitted);

        // Initialize views
        arrow = findViewById(R.id.arrow);
        ORD_ENT_NO = findViewById(R.id.ORD_ENT_NO);
        ORD_NO = findViewById(R.id.ORD_NO);
        lottie = findViewById(R.id.lottie);
        menuItems = getIntent().getParcelableArrayListExtra("menuItems");
        String selectedId = getIntent().getStringExtra("selectedOrgId");

        // Get the order number, entry number, and availableModules from the Intent
        Intent intent = getIntent();
        String orderNumber = intent.getStringExtra("ORDER_NUMBER");
        String orderEntryNumber = intent.getStringExtra("ORDER_ENTRY_NUMBER");
        String token = intent.getStringExtra("TOKEN");
        String spid = intent.getStringExtra("SPID");
        String selectedCompanyName = intent.getStringExtra("selectedCompanyName");

        // Get availableModules from the Intent
        Set<String> availableModules = (Set<String>) getIntent().getSerializableExtra("AVAILABLE_MODULES");

        if (orderNumber != null && orderEntryNumber != null) {
            ORD_NO.setText("Order Number: " + orderNumber);
            ORD_ENT_NO.setText("Order Entry Number: " + orderEntryNumber);
        }

        // Navigate to MainActivity after a delay
        new Handler().postDelayed(() -> {
            Intent mainIntent = new Intent(getApplicationContext(), Main_Menu.class);

            mainIntent.putExtra("TOKEN", token);
            mainIntent.putExtra("SPID", spid);
            mainIntent.putParcelableArrayListExtra("menuItems", menuItems);
            mainIntent.putExtra("selectedOrgId", selectedId);
            mainIntent.putExtra("selectedCompanyName", selectedCompanyName);
            if (availableModules != null) {
                mainIntent.putExtra("AVAILABLE_MODULES", new HashSet<>(availableModules));
            }
            startActivity(mainIntent);
            finish();
        }, 8000); // Delay in milliseconds

        // Set up the back arrow to finish the current activity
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

        // When back is pressed, navigate to MainActivity and pass availableModules
        Intent mainIntent = new Intent(getApplicationContext(), Main_Menu.class);

        mainIntent.putExtra("TOKEN", token);
        mainIntent.putExtra("SPID", spid);
        mainIntent.putExtra("selectedOrgId", selectedId);
        mainIntent.putExtra("selectedCompanyName", selectedCompanyName);
        mainIntent.putParcelableArrayListExtra("menuItems", menuItems);
        if (availableModules != null) {
            mainIntent.putExtra("AVAILABLE_MODULES", new HashSet<>(availableModules));
        }

        // Start MainActivity
        startActivity(mainIntent);
        finish();
    }
}
