package com.technos.salesperson.ONLINEQC;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.airbnb.lottie.LottieAnimationView;
import com.technos.salesperson.R;

public class Nut_submit_act extends AppCompatActivity {

    private ImageView arrow;
    private TextView payment_entry;
    private LottieAnimationView lottie;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nut_submit);

        arrow = findViewById(R.id.arrow);
        payment_entry = findViewById(R.id.payment_entry);
        lottie = findViewById(R.id.lottie);

        // Retrieve the payment entry, token, spid, and dockey from the Intent
        Intent intent = getIntent();
        String paymentEntry = intent.getStringExtra("forgedEntryId");
        String token = intent.getStringExtra("TOKEN");
        String spid = intent.getStringExtra("SPID");
        //String dockey = intent.getStringExtra("dockey");
        int dockey = getIntent().getIntExtra("DOCKEY", 2);
        String deptid = getIntent().getStringExtra("SELECTED_DEPARTMENT");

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

        // Retrieve data from Intent
        String token = getIntent().getStringExtra("TOKEN");
        String spid = getIntent().getStringExtra("SPID");
        String dockey = getIntent().getStringExtra("DOCKEY");
        String deptid = getIntent().getStringExtra("SELECTED_DEPARTMENT");

        // Log the values being used when back is pressed
        Log.d("Bolt_Screw_Submit_Act", "Back pressed - Fetched TOKEN: " + token);
        Log.d("Bolt_Screw_Submit_Act", "Back pressed - Fetched SPID: " + spid);
        Log.d("Bolt_Screw_Submit_Act", "Back pressed - Fetched dockey: " + dockey);

        // Navigate to QCMainActivity when back is pressed
        Intent mainIntent = new Intent(getApplicationContext(), Production_Dashboard.class);
        mainIntent.putExtra("TOKEN", token);
        mainIntent.putExtra("SPID", spid);
        mainIntent.putExtra("DOCKEY", dockey);
        mainIntent.putExtra("SELECTED_DEPARTMENT", deptid);
        startActivity(mainIntent);
        finish();
    }
}
