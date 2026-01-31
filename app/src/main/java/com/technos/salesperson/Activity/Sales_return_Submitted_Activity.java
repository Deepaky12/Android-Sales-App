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

public class Sales_return_Submitted_Activity extends AppCompatActivity {

    private ImageView arrow;
    private TextView show_id;
    private LottieAnimationView lottie;
    private ArrayList<MenuItem> menuItems;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sales_return_submitted);

        arrow = findViewById(R.id.arrow);
        show_id = findViewById(R.id.show_id);
        lottie = findViewById(R.id.lottie);

        menuItems = getIntent().getParcelableArrayListExtra("menuItems");
        // Get the sales return number from the Intent
        String salesReturnNumber = getIntent().getStringExtra("SALES_RETURN_NUMBER");
        String selectedId = getIntent().getStringExtra("selectedOrgId");
        Set<String> availableModules = (Set<String>) getIntent().getSerializableExtra("AVAILABLE_MODULES");
        String token = getIntent().getStringExtra("TOKEN");
        String spid = getIntent().getStringExtra("SPID");
        String selectedCompanyName = getIntent().getStringExtra("selectedCompanyName");

        if (salesReturnNumber != null) {
            // Display the sales return number in the TextView
            show_id.setText("Sales Return Number: " + salesReturnNumber);
        } else {
            // Handle the case where no number is passed (optional)
            show_id.setText("No Sales Return Number available.");
        }

        // Set up the arrow click listener to finish the activity
        arrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Set up a delayed handler to navigate to MainActivity
        new Handler().postDelayed(() -> {
            Intent mainIntent = new Intent(getApplicationContext(), Main_Menu.class);

            mainIntent.putExtra("TOKEN", token);
            mainIntent.putExtra("SPID", spid);
            mainIntent.putExtra("selectedOrgId", selectedId);
            mainIntent.putExtra("selectedCompanyName", selectedCompanyName);
            mainIntent.putParcelableArrayListExtra("menuItems", menuItems);
            if (availableModules != null) {
                mainIntent.putExtra("AVAILABLE_MODULES", new HashSet<>(availableModules));
            }
            startActivity(mainIntent);
            finish();
        }, 8000); // Delay in milliseconds
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = getIntent();

        // Retrieve the menuItems list
        menuItems = intent.getParcelableArrayListExtra("menuItems");

        String token = getIntent().getStringExtra("TOKEN");
        String spid = getIntent().getStringExtra("SPID");
        String selectedId = getIntent().getStringExtra("selectedOrgId");
        String selectedCompanyName = getIntent().getStringExtra("selectedCompanyName");
        Set<String> availableModules = (Set<String>) getIntent().getSerializableExtra("AVAILABLE_MODULES");

        // When back is pressed, navigate to MainActivity and pass availableModules
        Intent mainIntent = new Intent(getApplicationContext(), Main_Menu.class);

        mainIntent.putExtra("TOKEN", token);
        mainIntent.putExtra("SPID", spid);
        mainIntent.putExtra("selectedCompanyName", selectedCompanyName);
        mainIntent.putParcelableArrayListExtra("menuItems", menuItems);
        mainIntent.putExtra("selectedOrgId", selectedId);
        if (availableModules != null) {
            mainIntent.putExtra("AVAILABLE_MODULES", new HashSet<>(availableModules));
        }

        // Start MainActivity
        startActivity(mainIntent);
        finish();
    }
}
