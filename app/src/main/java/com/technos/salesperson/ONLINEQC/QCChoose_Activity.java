package com.technos.salesperson.ONLINEQC;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.ImageRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.technos.salesperson.R;

public class QCChoose_Activity extends AppCompatActivity {

    private ImageView imageView;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qcchoose);

        imageView = findViewById(R.id.imageView);

        // URL for the API that returns the image
        String url = "http://114.143.151.6:901/WebSalesappApi/api/OnlineQcapi/GetItemDinImagewithdeptprocess/?stritemno=0933BH021220&dept=BF&process=FG";

        // RequestQueue for Volley
        RequestQueue requestQueue = Volley.newRequestQueue(this);

        // Create an ImageRequest to load the image from the URL
        ImageRequest imageRequest = new ImageRequest(url,
                new Response.Listener<Bitmap>() {
                    @Override
                    public void onResponse(Bitmap response) {
                        // Set the Bitmap image to the ImageView
                        imageView.setImageBitmap(response);
                    }
                },
                0, 0, // Width and height (optional)
                ImageView.ScaleType.CENTER_CROP,  // Image scaling type
                Bitmap.Config.RGB_565,            // Bitmap configuration
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Handle error
                        error.printStackTrace();
                    }
                });

        // Add the request to the RequestQueue
        requestQueue.add(imageRequest);


    }


//    // Create a StringRequest to fetch the image data
//    StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
//            new Response.Listener<String>() {
//                @Override
//                public void onResponse(String response) {
//                    try {
//                        // Log the response to inspect it
//                        Log.d("Base64Response", "Response: " + response);
//
//                        // Check if response is not null and is not empty
//                        if (response != null && !response.isEmpty()) {
//                            // Sanitize the Base64 string (e.g., removing extra newlines, spaces, etc.)
//                            response = response.replaceAll("[\\n\\r]", "").trim();
//
//                            // Check if the response length is a multiple of 4 (Base64 requirement)
//                            if (response.length() % 4 == 0) {
//                                // Decode the Base64 string into a byte array
//                                byte[] decodedString = Base64.decode(response, Base64.DEFAULT);
//
//                                // Decode the byte array into a Bitmap
//                                Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
//
//                                // Set the decoded image to the ImageView
//                                imageViews.setImageBitmap(decodedByte);
//
//                                // Show the ImageView and the Cancel button
//                                imageViews.setVisibility(View.VISIBLE);
//                                cancelImage.setVisibility(View.VISIBLE);
//                            } else {
//                                Toast.makeText(Bolt_Screw_Activity.this, "Invalid Base64 image data", Toast.LENGTH_SHORT).show();
//                            }
//                        } else {
//                            Toast.makeText(Bolt_Screw_Activity.this, "Received empty image data", Toast.LENGTH_SHORT).show();
//                        }
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                        Toast.makeText(Bolt_Screw_Activity.this, "Error decoding image", Toast.LENGTH_SHORT).show();
//                    }
//                }
//            }, new Response.ErrorListener() {
//        @Override
//        public void onErrorResponse(VolleyError error) {
//            Toast.makeText(Bolt_Screw_Activity.this, "Error fetching image", Toast.LENGTH_SHORT).show();
//        }
//    });
//
//    // Add the request to the request queue
//    RequestQueue requestQueue = Volley.newRequestQueue(this);
//        requestQueue.add(stringRequest);
//
//}

}