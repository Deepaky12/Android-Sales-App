package com.technos.salesperson.Activity;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.technos.salesperson.Adapter.MenuItem;
import com.technos.salesperson.Adapter.MyExceptionHandler;
import com.technos.salesperson.ONLINEQC.Production_Dashboard;
import com.technos.salesperson.R;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class Drive_Act extends AppCompatActivity {

    private CardView din_book,consumer_price,dealer_price,catologue;
    ArrayList<MenuItem> menuItems;
    private ImageView arrow;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_drive);

        Thread.setDefaultUncaughtExceptionHandler(new MyExceptionHandler(this));

        din_book = findViewById(R.id.din_book);
        consumer_price = findViewById(R.id.consumer_price);
        dealer_price = findViewById(R.id.dealer_price);
        catologue = findViewById(R.id.catologue);
        arrow = findViewById(R.id.arrow);

        arrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        din_book.setOnClickListener(v -> {
            String url = "https://drive.google.com/drive/folders/151IW50-jLWjh-zz2BhjzpITnjtn8SmPu?usp=sharing";
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(android.net.Uri.parse(url));
            startActivity(intent);
        });

        consumer_price.setOnClickListener(v -> {
            String url = "https://drive.google.com/drive/folders/1QWdy_ht_tPaV2Wtyk6yP11dW3PL5EiYo?usp=sharing";
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(android.net.Uri.parse(url));
            startActivity(intent);
        });

        dealer_price.setOnClickListener(v -> {
            String url = "https://drive.google.com/drive/folders/1c3b6p7Yg8Ggqchv8zsv6G5a0Exp3KAVC?usp=sharing";
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(android.net.Uri.parse(url));
            startActivity(intent);
        });

        catologue.setOnClickListener(v -> {
            String url = "https://www.aplhome.com/pdf/APL-Industrial-Catalogue.pdf";
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(android.net.Uri.parse(url));
            startActivity(intent);
        });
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