package com.technos.salesperson.Activity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.technos.salesperson.R;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class Dealer_image_Activity extends AppCompatActivity {

    private ArrayList<Uri>[] imageLists; // Array of ArrayLists for different image slots
    private ImageView[] imageViews;
    private ImageView[] addCustImages;
    private ImageView[] previewButtons; // Preview buttons for each image slot
    private TextView[] texts;
    private static final int CAMERA_REQUEST = 1;
    private static final int GALLERY_REQUEST = 2;
    private static final int PERMISSION_REQUEST_CODE = 100;
    private Uri photoURI;
    private int currentImageSlot = -1; // Track which image slot is currently being used
    Button btn;
    private String token;  // Variable to hold the token

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dealer_image);

        btn = findViewById(R.id. btn);

        token = getIntent().getStringExtra("TOKEN");

        if (token != null && !token.isEmpty()) {
            // Token is valid, proceed with your logic
            Log.d("SecondActivity", "Received Token: " + token);
        } else {
            // Handle the case where token is missing
            Toast.makeText(this, "No token received", Toast.LENGTH_SHORT).show();
        }

        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Call your method and pass the token
                if (token != null && !token.isEmpty()) {
                    //uploaddealer(token);  // Pass the token to your API method
                } else {
                    Toast.makeText(Dealer_image_Activity.this, "Token is missing!", Toast.LENGTH_SHORT).show();
                }
            }
        });

       //  Initialize imageLists
        imageLists = new ArrayList[5];
        for (int i = 0; i < imageLists.length; i++) {
            imageLists[i] = new ArrayList<>();
        }

        // Initialize imageViews, addCustImages, texts, and previewButtons arrays
        imageViews = new ImageView[] {
                findViewById(R.id.imageView), // imageLists[0] → AADHAR FRONT
                findViewById(R.id.imageView2), // imageLists[1] → AADHAR BACK
                findViewById(R.id.imageView3), // imageLists[2] → PANCARD IMAGE
                findViewById(R.id.imageView4), // imageLists[3] → GST IMAGE
                findViewById(R.id.imageView5), // imageLists[4] → VISIT CARD
                findViewById(R.id.imageView6), // imageLists[5] → SHOP DOCUMENT
                findViewById(R.id.imageView7), // imageLists[6] → PARTNER DOCUMENT
                findViewById(R.id.imageView8)  // imageLists[7] → GUMASTA DOCUMENT
        };

        addCustImages = new ImageView[]{
                findViewById(R.id.add_cust_image),
                findViewById(R.id.add_cust_image2),
                findViewById(R.id.add_cust_image3),
                findViewById(R.id.add_cust_image4),
                findViewById(R.id.add_cust_image5),
                findViewById(R.id.add_cust_image6),
                findViewById(R.id.add_cust_image7),
                findViewById(R.id.add_cust_image8)
        };

        texts = new TextView[]{
                findViewById(R.id.texts),
                findViewById(R.id.texts_2),
                findViewById(R.id.texts_3),
                findViewById(R.id.texts_4),
                findViewById(R.id.texts_5),
                findViewById(R.id.texts_6),
                findViewById(R.id.texts_7),
                findViewById(R.id.texts_8)
        };

        previewButtons = new ImageView[]{
                findViewById(R.id.preview_photo),
                findViewById(R.id.preview_photo2),
                findViewById(R.id.preview_photo3),
                findViewById(R.id.preview_photo4),
                findViewById(R.id.preview_photo5),
                findViewById(R.id.preview_photo6),
                findViewById(R.id.preview_photo7),
                findViewById(R.id.preview_photo8)
        };

        // Set click listeners for each imageView to open the camera or gallery
        for (int i = 0; i < imageViews.length; i++) {
            final int index = i; // Capture current index
            imageViews[i].setOnClickListener(v -> {
                currentImageSlot = index; // Set current image slot
                checkPermissionsAndShowOptions();
            });
        }

        // Set click listeners for addCustImages to add the selected image
        for (int i = 0; i < addCustImages.length; i++) {
            final int index = i; // Capture current index
            addCustImages[i].setOnClickListener(v -> {
                if (currentImageSlot == index && !imageLists[currentImageSlot].isEmpty()) {
                    // User confirms adding image
                    Toast.makeText(this, "Image added successfully", Toast.LENGTH_SHORT).show();
                    texts[currentImageSlot].setText(""); // Clear the image name text
                    imageViews[currentImageSlot].setImageResource(R.drawable.photo); // Reset image view to default
                    currentImageSlot = -1; // Reset the current image slot
                } else {
                    Toast.makeText(this, "Select an image first", Toast.LENGTH_SHORT).show();
                }
            });
        }

        // Set click listeners for previewButtons to show all images for the respective slot
        for (int i = 0; i < previewButtons.length; i++) {
            final int index = i; // Capture current index
            previewButtons[i].setOnClickListener(v -> {
                if (!imageLists[index].isEmpty()) {
                    showImagePreview(index); // Show images for the respective slot
                } else {
                    Toast.makeText(this, "No images added for this slot", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void checkPermissionsAndShowOptions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA, Manifest.permission.READ_EXTERNAL_STORAGE},
                    PERMISSION_REQUEST_CODE);
        } else {
            showImageSourceOptions();
        }
    }

    private void showImageSourceOptions() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Image Source")
                .setItems(new CharSequence[]{"Camera", "Gallery"}, (dialog, which) -> {
                    if (which == 0) {
                        openCamera();
                    } else {
                        openGallery();
                    }
                })
                .show();
    }

    private void openCamera() {
        File photoFile;
        try {
            photoFile = File.createTempFile("camera_image", ".jpg", getExternalFilesDir(null));
            photoURI = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", photoFile);
            Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
            cameraIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            startActivityForResult(cameraIntent, CAMERA_REQUEST);
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to create file for camera image", Toast.LENGTH_SHORT).show();
        }
    }

    private void openGallery() {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        if (galleryIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(galleryIntent, GALLERY_REQUEST);
        } else {
            Toast.makeText(this, "No gallery app available", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && currentImageSlot != -1) {
            Uri selectedImage = null;

            if (requestCode == CAMERA_REQUEST && photoURI != null) {
                selectedImage = photoURI;
                texts[currentImageSlot].setText("Image Name: Camera Image");
                Toast.makeText(this, "Camera image added!", Toast.LENGTH_SHORT).show();
            } else if (requestCode == GALLERY_REQUEST && data != null) {
                selectedImage = data.getData();
                if (selectedImage != null) {
                    String imageName = getImageName(selectedImage);
                    texts[currentImageSlot].setText("Image Name: " + imageName);
                    Toast.makeText(this, "Gallery image added!", Toast.LENGTH_SHORT).show();
                }
            }

            if (selectedImage != null) {
                // Store the image URI in the list for the current image slot
                imageLists[currentImageSlot].add(selectedImage);
            }
        } else {
            Toast.makeText(this, "Data is null or image slot is invalid", Toast.LENGTH_SHORT).show();
        }
    }


    private String getImageName(Uri uri) {
        String result = null;
        String[] projection = {MediaStore.Images.Media.DISPLAY_NAME};
        Cursor cursor = getContentResolver().query(uri, projection, null, null, null);
        if (cursor != null) {
            int nameIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME);
            cursor.moveToFirst();
            result = cursor.getString(nameIndex);
            cursor.close();
        }
        return result != null ? result : "Unknown Image";
    }

    private void showImagePreview(int index) {
        Intent intent = new Intent(this, ImageDealerActivity.class);
        intent.putParcelableArrayListExtra("images", imageLists[index]);
        intent.putExtra("currentIndex", 0); // Start from the first image
        startActivity(intent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                showImageSourceOptions();
            } else {
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
