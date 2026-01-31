package com.technos.salesperson.ONLINEQC;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.technos.salesperson.ONLINEQCADAPTER.ImageData;
import com.technos.salesperson.OnilneQCAdapter.ImageDatas;
import com.technos.salesperson.R;

import java.util.ArrayList;

public class DisplayImagesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Create a ScrollView dynamically as the container
        ScrollView scrollView = new ScrollView(this);
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(20, 20, 20, 20);  // Adding padding to the container
        scrollView.addView(container);

        // Set the dynamic layout
        setContentView(scrollView);

        // Retrieve the image list from the Intent
        ArrayList<ImageDatas> imageList = (ArrayList<ImageDatas>) getIntent().getSerializableExtra("imageList");

        // If image list is not null, display each image
        if (imageList != null) {
            for (ImageDatas data : imageList) {
                // Decode base64 string into a Bitmap
                byte[] imageBytes = Base64.decode(data.base64Image, Base64.DEFAULT);
                Bitmap bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);

                // Create ImageView for each image
                ImageView imageView = new ImageView(this);
                imageView.setImageBitmap(bitmap);
                imageView.setAdjustViewBounds(true);
                imageView.setPadding(0, 20, 0, 10);  // Padding for the ImageView

                // Create SRNO TextView for displaying the SRNO
                TextView srnoText = new TextView(this);
                srnoText.setText("SRNO: " + data.srno);
                srnoText.setPadding(0, 10, 0, 10);  // Padding for SRNO

                // Create TIME1 TextView for displaying the Time
                TextView timeText = new TextView(this);
                timeText.setText("Time: " + data.time1);
                timeText.setPadding(0, 10, 0, 10);  // Padding for Time

                // Add the views to the layout container
                container.addView(imageView);
                container.addView(srnoText);
                container.addView(timeText);
            }
        }
    }
}
