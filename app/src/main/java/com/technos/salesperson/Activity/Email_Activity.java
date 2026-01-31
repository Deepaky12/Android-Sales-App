package com.technos.salesperson.Activity;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.HttpHeaderParser;
import com.android.volley.toolbox.Volley;

import com.technos.salesperson.R;

public class Email_Activity extends AppCompatActivity {

    private static final String TAG = "Email_Activity";
    private ImageView imageView;
    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_email);

        // Initialize ImageView and Volley RequestQueue
        imageView = findViewById(R.id.imageView);
        requestQueue = Volley.newRequestQueue(this);

        // Make the GET request to the Spring Boot API
        int imageId = 1;  // Replace with the actual image ID you'd like to request
        fetchImage(imageId);
    }

    private void fetchImage(int imageId) {
        // URL of your Spring Boot API endpoint
        String url = "http://172.16.2.73:8080/api/get/" + imageId;

        // Create a custom request to fetch the image data (in byte array form)
        Request<byte[]> request = new Request<byte[]>(Request.Method.GET, url, null) {
            @Override
            protected Response<byte[]> parseNetworkResponse(NetworkResponse response) {
                // Handle image byte array in the response body
                byte[] imageBytes = response.data;
                return Response.success(imageBytes, HttpHeaderParser.parseCacheHeaders(response));
            }

            @Override
            protected void deliverResponse(byte[] response) {
                // Handle the delivery of the response
                setImage(response);
            }

            @Override
            public void deliverError(VolleyError error) {
                super.deliverError(error);
                Log.e(TAG, "Error fetching image: " + error.getMessage());
                Toast.makeText(Email_Activity.this, "Error fetching image", Toast.LENGTH_SHORT).show();
            }
        };

        // Add the request to the Volley queue
        requestQueue.add(request);
    }

    // This method sets the image from the byte array into the ImageView
    private void setImage(byte[] imageBytes) {
        if (imageBytes != null && imageBytes.length > 0) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
            imageView.setImageBitmap(bitmap);
        } else {
            Toast.makeText(this, "Image not found!", Toast.LENGTH_SHORT).show();
        }
    }
}
