package com.technos.salesperson.Activity;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.technos.salesperson.R;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.ArrayList;

public class ImagePreviewActivity extends AppCompatActivity {
    private ImageView imageView;
    private ArrayList<Uri> imageList;
    private int currentIndex = 0;
    private Button deleteButton, nextButton, exitButton;
    private LinearLayout thumbnailsLayout; // For holding thumbnails in horizontal scroll
    private TextView imageCountTextView;  // TextView to display image count

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_preview);

        // Initialize views
        imageView = findViewById(R.id.imageView);
        deleteButton = findViewById(R.id.deleteButton);
        nextButton = findViewById(R.id.nextButton);
        exitButton = findViewById(R.id.exitButton);
        thumbnailsLayout = findViewById(R.id.thumbnailsLayout);
        imageCountTextView = findViewById(R.id.imageCountTextView);  // Get the image count TextView

        // Get image list passed from previous activity
        imageList = getIntent().getParcelableArrayListExtra("imageList");

        if (imageList != null && !imageList.isEmpty()) {
            showImage(currentIndex);  // Display the first image
            setupThumbnails();        // Set up the thumbnail views at the bottom
            updateImageCount();       // Show the initial count of images
        } else {
            Toast.makeText(this, "No images to display", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Set up click listeners for buttons
        deleteButton.setOnClickListener(v -> deleteImage());
        nextButton.setOnClickListener(v -> nextImage());
        exitButton.setOnClickListener(v -> finish());
    }

    // Show the selected image in the main ImageView
    private void showImage(int index) {
        imageView.setImageURI(imageList.get(index));
    }

    // Delete the current image
    private void deleteImage() {
        if (!imageList.isEmpty()) {
            imageList.remove(currentIndex);  // Remove the current image
            Toast.makeText(this, "Image deleted", Toast.LENGTH_SHORT).show();

            // After deletion, if the list is empty, close the activity
            if (imageList.isEmpty()) {
                Toast.makeText(this, "No images left to display", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                // Adjust currentIndex if it's out of bounds
                if (currentIndex >= imageList.size()) {
                    currentIndex = 0;
                }
                showImage(currentIndex);  // Show the next image or the first one
                setupThumbnails();        // Update the thumbnails after deletion
                updateImageCount();       // Update the image count
            }
        }
    }

    // Go to the next image
    private void nextImage() {
        if (!imageList.isEmpty()) {
            currentIndex++;
            if (currentIndex >= imageList.size()) {
                currentIndex = 0;
            }
            showImage(currentIndex);
        }
    }

    // Set up the thumbnails at the bottom
    private void setupThumbnails() {
        thumbnailsLayout.removeAllViews(); // Clear any previous thumbnails

        for (int i = 0; i < imageList.size(); i++) {
            Uri imageUri = imageList.get(i);
            ImageView thumbnailView = new ImageView(this);
            thumbnailView.setLayoutParams(new LinearLayout.LayoutParams(100, 100)); // Set thumbnail size (100x100)
            Bitmap bitmap = getThumbnail(imageUri);  // Get the scaled-down image for the thumbnail
            thumbnailView.setImageBitmap(bitmap);

            // Set an onClickListener for each thumbnail
            final int index = i; // Capture the index for the onClick listener
            thumbnailView.setOnClickListener(v -> {
                currentIndex = index;  // Update the current index when the thumbnail is clicked
                showImage(currentIndex); // Show the corresponding full-size image
            });

            // Add the thumbnail to the layout
            thumbnailsLayout.addView(thumbnailView);
        }
    }

    // Get a scaled-down version of the image for the thumbnail
    private Bitmap getThumbnail(Uri imageUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            if (inputStream != null) {
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                return Bitmap.createScaledBitmap(bitmap, 100, 100, false); // Scale to thumbnail size (100x100)
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        return null;  // Return null if the image cannot be decoded
    }

    // Update the image count TextView
    private void updateImageCount() {
        String countText = "No. of Images: " + imageList.size();
        imageCountTextView.setText(countText);  // Update the image count displayed
    }
}
