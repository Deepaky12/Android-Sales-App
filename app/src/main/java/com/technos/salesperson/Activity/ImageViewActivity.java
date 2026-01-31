package com.technos.salesperson.Activity;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.technos.salesperson.R;

import java.io.File;

public class ImageViewActivity extends AppCompatActivity {

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_view);

        ImageView fullImageDisplay = findViewById(R.id.full_image_display);
        Button backButton = findViewById(R.id.back_button);

        // Get the image path from the intent
        String imagePath = getIntent().getStringExtra("imagePath");
        if (imagePath != null) {
            // Load the image using Glide or another image loading library
            Glide.with(this)
                    .load(new File(imagePath))
                    .into(fullImageDisplay);
        } else {
            Toast.makeText(this, "Image path is null", Toast.LENGTH_SHORT).show();
        }

        // Set up the back button listener
        backButton.setOnClickListener(v -> finish());
    }
}