package com.technos.salesperson.ONLINEQC;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.airbnb.lottie.LottieAnimationView;
import com.technos.salesperson.Activity.Main_Menu;
import com.technos.salesperson.Adapter.MenuItem;
import com.technos.salesperson.R;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class Bolt_Screw_Submit_Act extends AppCompatActivity {

    private ImageView arrow;
    private TextView payment_entry;
    private LottieAnimationView lottie;
    private ArrayList<MenuItem> menuItems;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bolt_screw_submit);

        arrow = findViewById(R.id.arrow);
        payment_entry = findViewById(R.id.payment_entry);
        lottie = findViewById(R.id.lottie);
        menuItems = getIntent().getParcelableArrayListExtra("menuItems");

        // Retrieve the payment entry, token, spid, and dockey from the Intent
        Intent intent = getIntent();
        String paymentEntry = intent.getStringExtra("forgedEntryId");
      //  String token = intent.getStringExtra("TOKEN");
        //String spid = intent.getStringExtra("SPID");
        //String dockey = intent.getStringExtra("dockey");
        int dockey = getIntent().getIntExtra("DOCKEY", 1);
        String deptid = getIntent().getStringExtra("SELECTED_DEPARTMENT");

        SharedPreferences sharedPreference = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreference.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreference.getString("TOKEN", null);
        String selectedCompanyName = sharedPreference.getString("selectedCompanyName", null);
        String selectedOrgId = sharedPreference.getString("selectedOrgId", null);
        String spname = sharedPreference.getString("SPNAME", null);

        // Log the fetched values for debugging purposes
        Log.d("Bolt_Screw_Submit_Act", "Fetched forgedEntryId: " + paymentEntry);
        Log.d("Bolt_Screw_Submit_Act", "Fetched TOKEN: " + token);
        Log.d("Bolt_Screw_Submit_Act", "Fetched SPID: " + spid);
        Log.d("Bolt_Screw_Submit_Act", "Fetched dockey: " + dockey);

        // Set the payment entry text if it is not null
        if (paymentEntry != null) {
            payment_entry.setText("Bolt/Screw ID: " + paymentEntry);
        }

        // Start a delayed transition to QCMainActivity after 8 seconds
        new Handler().postDelayed(() -> {
            // Prepare to transition to the next activity
            Intent mainIntent = new Intent(getApplicationContext(), Production_Dashboard.class);
            mainIntent.putExtra("TOKEN", token);
            mainIntent.putExtra("SPID", spid);
            mainIntent.putExtra("DOCKEY", dockey);
            mainIntent.putExtra("SELECTED_DEPARTMENT", deptid);
            mainIntent.putExtra("SPNAME", spname);
            mainIntent.putExtra("selectedOrgId", selectedOrgId);
            mainIntent.putExtra("selectedCompanyName", selectedCompanyName);
            mainIntent.putParcelableArrayListExtra("menuItems", menuItems);

            // Log the values being passed to the next activity
            Log.d("Bolt_Screw_Submit_Act", "Passing TOKEN to next activity: " + token);
            Log.d("Bolt_Screw_Submit_Act", "Passing SPID to next activity: " + spid);
            Log.d("Bolt_Screw_Submit_Act", "Passing dockey to next activity: " + dockey);

            startActivity(mainIntent);
            finish();
        }, 8000);

        // Set up the arrow click listener to finish the activity
        arrow.setOnClickListener(v -> finish());
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = getIntent();

        // Retrieve the menuItems list
        menuItems = intent.getParcelableArrayListExtra("menuItems");

        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
        //  String token = getIntent().getStringExtra("TOKEN");
        //  String spid = getIntent().getStringExtra("SPID");
        Set<String> availableModules = (Set<String>) getIntent().getSerializableExtra("AVAILABLE_MODULES");

        // When back is pressed, navigate to MainActivity and pass availableModules
        Intent mainIntent = new Intent(getApplicationContext(), Main_Menu.class);

        mainIntent.putExtra("TOKEN", token);
        mainIntent.putExtra("SPID", spid);
        mainIntent.putExtra("selectedOrgId", selectedOrgId);
        mainIntent.putParcelableArrayListExtra("menuItems", menuItems);
        if (availableModules != null) {
            mainIntent.putExtra("AVAILABLE_MODULES", new HashSet<>(availableModules));
        }

        // Start MainActivity
        startActivity(mainIntent);
        finish();

    }
}
