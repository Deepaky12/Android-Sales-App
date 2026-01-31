package com.technos.salesperson.Activity;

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

public class Cash_Entry_Submitted_Activity extends AppCompatActivity {
    private ImageView arrow;
    private TextView payment_entry, batch_list;
    private LottieAnimationView lottie;
    private ArrayList<MenuItem> menuItems;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cash_entry_submitted);

        // Initialize the views
        arrow = findViewById(R.id.arrow);
        batch_list = findViewById(R.id.batch_list);
        payment_entry = findViewById(R.id.payment_entry);
        lottie = findViewById(R.id.lottie);

        // Retrieve the payment entry, batch list ID, and available modules from the Intent
        Intent intent = getIntent();
        String paymentEntry = intent.getStringExtra("paymentEntry");
        String batchListId = intent.getStringExtra("batchListId");
        String token = intent.getStringExtra("TOKEN");
        String spid = intent.getStringExtra("SPID");
        menuItems = getIntent().getParcelableArrayListExtra("menuItems");
        String selectedId = getIntent().getStringExtra("selectedOrgId");
        String selectedCompanyName = getIntent().getStringExtra("selectedCompanyName");

        // Retrieve the Set of available modules from the Intent
        Set<String> availableModules = (Set<String>) intent.getSerializableExtra("AVAILABLE_MODULES");

        // Set the values to the TextViews if they're not null
        if (paymentEntry != null && batchListId != null) {
            payment_entry.setText("Payment Entry: " + paymentEntry);
            batch_list.setText("Batch List: " + batchListId);
        }

        // Start a delayed transition to the MainActivity after 5 seconds
        new Handler().postDelayed(() -> {
            Intent mainIntent = new Intent(getApplicationContext(), Main_Menu.class);

            mainIntent.putExtra("TOKEN", token);
            mainIntent.putExtra("SPID", spid);
            mainIntent.putExtra("selectedCompanyName", selectedCompanyName);
            mainIntent.putParcelableArrayListExtra("menuItems", menuItems);
            mainIntent.putExtra("selectedOrgId", selectedId);
            if (availableModules != null) {
                mainIntent.putExtra("AVAILABLE_MODULES", new HashSet<>(availableModules));
            }
            startActivity(mainIntent);
            finish();
        }, 8000);

        // Set up the arrow click listener to finish the activity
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
