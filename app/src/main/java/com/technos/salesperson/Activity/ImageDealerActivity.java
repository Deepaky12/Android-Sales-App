package com.technos.salesperson.Activity;

import android.annotation.SuppressLint;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.technos.salesperson.R;

import java.util.ArrayList;

public class ImageDealerActivity extends AppCompatActivity {

    private ArrayList<Uri> images; // To hold the images
    private int currentIndex; // Current index of the displayed image
    private ImageView imageView;
    private Button next_button, deleteButton, exitButton;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_dealer);

        imageView = findViewById(R.id.preview_image_view);
        next_button = findViewById(R.id.next_button);
        deleteButton = findViewById(R.id.deleteButton);
        exitButton = findViewById(R.id.exitButton);

        exitButton.setOnClickListener(v -> finish());

        // Retrieve the images and current index from the intent
        images = getIntent().getParcelableArrayListExtra("images");
        currentIndex = getIntent().getIntExtra("currentIndex", 0);

        if (images != null && !images.isEmpty()) {
            displayImage(currentIndex);
        } else {
            Toast.makeText(this, "No images to display", Toast.LENGTH_SHORT).show();
            finish(); // Close the activity if there are no images
        }

        next_button.setOnClickListener(v -> {
            if (images != null && !images.isEmpty()) {
                currentIndex++;
                if (currentIndex < images.size()) {
                    displayImage(currentIndex);
                } else {
                    Toast.makeText(this, "No more images", Toast.LENGTH_SHORT).show();
                    currentIndex--; // Revert to the last valid index
                }
            }
        });

        deleteButton.setOnClickListener(v -> {
            if (images != null && !images.isEmpty()) {
                Uri imageToDelete = images.get(currentIndex);
                String imageName = getImageName(imageToDelete); // Get image name for the toast
                images.remove(currentIndex); // Remove the image from the list

                // Show a toast with the image name
                Toast.makeText(this, "Deleted: " + imageName, Toast.LENGTH_SHORT).show();

                // Check if there are images left to display
                if (images.isEmpty()) {
                    finish(); // Close the activity if no images left
                } else {
                    // Adjust current index if necessary
                    if (currentIndex >= images.size()) {
                        currentIndex--; // Move to the previous image
                    }
                    displayImage(currentIndex); // Show the next image
                }
            }
        });
    }

    private void displayImage(int index) {
        imageView.setImageURI(images.get(index));
    }

    private String getImageName(Uri uri) {
        // Implement logic to get image name from Uri if needed
        // Placeholder implementation for now
        return uri.getLastPathSegment(); // Use last path segment as image name
    }
}



/////////// UPDATE CODE WITH THUMBNAIL AND IMAGE COUNT ////////////////////////////////////

//package com.example.salesperson.Activity;
//
//import android.annotation.SuppressLint;
//import android.net.Uri;
//import android.os.Bundle;
//import android.view.View;
//import android.widget.Button;
//import android.widget.ImageView;
//import android.widget.LinearLayout;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import androidx.appcompat.app.AppCompatActivity;
//
//import com.example.salesperson.R;
//
//import java.util.ArrayList;
//
//public class ImageDealerActivity extends AppCompatActivity {
//
//    private ArrayList<Uri> images; // To hold the images
//    private int currentIndex; // Current index of the displayed image
//    private ImageView imageView;
//    private Button next_button, deleteButton, exitButton;
//    private TextView imageCountText;
//    private LinearLayout thumbnailLayout;
//
//    @SuppressLint("MissingInflatedId")
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_image_dealer);
//
//        imageView = findViewById(R.id.preview_image_view);
//        next_button = findViewById(R.id.next_button);
//        deleteButton = findViewById(R.id.deleteButton);
//        exitButton = findViewById(R.id.exitButton);
//        imageCountText = findViewById(R.id.image_count_text);
//        thumbnailLayout = findViewById(R.id.thumbnail_layout);
//
//        exitButton.setOnClickListener(v -> finish());
//
//        // Retrieve the images and current index from the intent
//        images = getIntent().getParcelableArrayListExtra("images");
//        currentIndex = getIntent().getIntExtra("currentIndex", 0);
//
//        if (images != null && !images.isEmpty()) {
//            displayImage(currentIndex);
//            populateThumbnails();
//        } else {
//            Toast.makeText(this, "No images to display", Toast.LENGTH_SHORT).show();
//            finish(); // Close the activity if there are no images
//        }
//
//        next_button.setOnClickListener(v -> {
//            if (images != null && !images.isEmpty()) {
//                currentIndex++;
//                if (currentIndex < images.size()) {
//                    displayImage(currentIndex);
//                } else {
//                    Toast.makeText(this, "No more images", Toast.LENGTH_SHORT).show();
//                    currentIndex--; // Revert to the last valid index
//                }
//            }
//        });
//
//        deleteButton.setOnClickListener(v -> {
//            if (images != null && !images.isEmpty()) {
//                Uri imageToDelete = images.get(currentIndex);
//                String imageName = getImageName(imageToDelete); // Get image name for the toast
//                images.remove(currentIndex); // Remove the image from the list
//
//                // Show a toast with the image name
//                Toast.makeText(this, "Deleted: " + imageName, Toast.LENGTH_SHORT).show();
//
//                // Check if there are images left to display
//                if (images.isEmpty()) {
//                    finish(); // Close the activity if no images left
//                } else {
//                    // Adjust current index if necessary
//                    if (currentIndex >= images.size()) {
//                        currentIndex--; // Move to the previous image
//                    }
//                    displayImage(currentIndex); // Show the next image
//                    populateThumbnails(); // Update the thumbnails
//                }
//
//                // Update image count
//                updateImageCount();
//            }
//        });
//    }
//
//    private void displayImage(int index) {
//        imageView.setImageURI(images.get(index));
//    }
//
//    private String getImageName(Uri uri) {
//        // Placeholder implementation for now
//        return uri.getLastPathSegment(); // Use last path segment as image name
//    }
//
//    private void populateThumbnails() {
//        thumbnailLayout.removeAllViews(); // Clear existing thumbnails
//
//        for (int i = 0; i < images.size(); i++) {
//            Uri imageUri = images.get(i);
//            ImageView thumbnail = new ImageView(this);
//            thumbnail.setImageURI(imageUri);
//            thumbnail.setLayoutParams(new LinearLayout.LayoutParams(200, 200));
//            thumbnail.setPadding(10, 10, 10, 10);
//            thumbnail.setOnClickListener(v -> {
//                currentIndex = i;
//                displayImage(currentIndex);
//            });
//
//            thumbnailLayout.addView(thumbnail);
//        }
//
//        updateImageCount(); // Update count after populating thumbnails
//    }
//
//    private void updateImageCount() {
//        int remainingCount = images.size();
//        imageCountText.setText("Images left: " + remainingCount);
//    }
//}

