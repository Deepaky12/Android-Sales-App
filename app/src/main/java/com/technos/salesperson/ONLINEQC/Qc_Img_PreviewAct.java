package com.technos.salesperson.ONLINEQC;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.technos.salesperson.OnilneQCAdapter.ImageDatas;
import com.technos.salesperson.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

public class Qc_Img_PreviewAct extends AppCompatActivity {

    private ImageView imageView;
    private ArrayList<Uri> imageList;
    private int currentIndex = 0;
    private Button deleteButton, nextButton, exitButton;
    private ArrayList<String> imageDateTimes;
    private LinearLayout thumbnailsLayout;
    private TextView imageCountTextView, dateTimeTextView;
    private Button btnFetchImage;
    private String forgedEntryId;
    private final String targetGuid = "BLTFG/00000005";
    //private final String URL = "http://114.143.151.6:901/WebSalesappApi/api/OnlineQcapi/GETOnQcAllDatabyuid?struid=BLTFG/00000005";
    private final String URL = "http://172.16.1.106/WebSalesappApi/api/OnlineQcapi/GETOnQcAllDatabyuid?struid=BLTFG/00000005";

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qc_img_preview);

        imageView = findViewById(R.id.imageView);
        deleteButton = findViewById(R.id.deleteButton);
        nextButton = findViewById(R.id.nextButton);
        exitButton = findViewById(R.id.exitButton);
        thumbnailsLayout = findViewById(R.id.thumbnailsLayout);
        imageCountTextView = findViewById(R.id.imageCountTextView);
        dateTimeTextView = findViewById(R.id.dateTimeTextView);
        btnFetchImage = findViewById(R.id.btnFetchImage);

        btnFetchImage.setOnClickListener(v -> fetchImages());

        imageList = getIntent().getParcelableArrayListExtra("imageList");
        forgedEntryId = getIntent().getStringExtra("forgedEntryId");
        imageDateTimes = getIntent().getStringArrayListExtra("imageDateTimes");
       // String token = getIntent().getStringExtra("TOKEN");

//        if (imageList == null || imageList.isEmpty()) {
//            Toast.makeText(this, "No images to display", Toast.LENGTH_SHORT).show();
//            finish();
//            return;
//        }

        if (imageDateTimes == null || imageDateTimes.size() != imageList.size()) {
            imageDateTimes = new ArrayList<>();
            for (int i = 0; i < imageList.size(); i++) {
                imageDateTimes.add("");  // or use default value like current timestamp
            }
        }

        showImage(currentIndex);
        setupThumbnails();
        updateImageCount();

        deleteButton.setOnClickListener(v -> deleteImage());
        nextButton.setOnClickListener(v -> nextImage());
        exitButton.setOnClickListener(v -> finish());
    }

    private void fetchImages() {
        String token = getIntent().getStringExtra("TOKEN");

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, URL, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        ArrayList<ImageDatas> imageList = new ArrayList<>();
                        HashSet<Integer> seenSrnos = new HashSet<>(); // To track added SRNO1 values

                        try {
                            Log.d("Response", response.toString()); // Log the raw response for debugging

                            for (int i = 0; i < response.length(); i++) {
                                JSONObject obj = response.getJSONObject(i);
                                String qcfguid = obj.getString("ONQCUID").trim();  // Trim spaces for accurate comparison

                                if (qcfguid.equals(targetGuid) && !obj.isNull("SAMPIMG")) {
                                    int srno = obj.getInt("SRNO1");

                                    // Skip if we've already seen this SRNO1
                                    if (seenSrnos.contains(srno)) {
                                        continue;
                                    }

                                    // Otherwise, mark it as seen and add it
                                    seenSrnos.add(srno);

                                    String base64 = obj.getString("SAMPIMG");
                                    String time1 = obj.getString("TIME");

                                    // Log the base64 string to see if it's being retrieved correctly
                                    Log.d("Base64String", "Base64 for SRNO " + srno + ": " + base64);

                                    // Check if base64 string is not empty (you may also check for length)
                                    if (base64 != null && !base64.isEmpty()) {
                                        imageList.add(new ImageDatas(base64, srno, time1));
                                    } else {
                                        Log.e("ImageData", "Base64 string is empty for SRNO: " + srno);
                                    }
                                }
                            }

                            // If imageList is not empty, pass it to the next activity
                            if (!imageList.isEmpty()) {
                                Intent intent = new Intent(Qc_Img_PreviewAct.this, DisplayImagesActivity.class);
                                intent.putExtra("imageList", imageList);
                                startActivity(intent);
                            } else {
                                Toast.makeText(Qc_Img_PreviewAct.this, "No images found.", Toast.LENGTH_SHORT).show();
                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(Qc_Img_PreviewAct.this, "JSON parse error!", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                        Log.e("VolleyError", error.toString()); // Log the error for debugging
                        Toast.makeText(Qc_Img_PreviewAct.this, "Failed to fetch images!", Toast.LENGTH_SHORT).show();
                    }
                }) {

            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                return headers;
            }
        };

        // Increase the timeout to 20 seconds (20,000 milliseconds)
        request.setRetryPolicy(new DefaultRetryPolicy(
                20000,  // Timeout (20 seconds)
                1,      // Retries count
                1));    // Backoff multiplier

        // Create the RequestQueue and add the request
        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }

private void showImage(int index) {
        if (index < imageList.size() && index < imageDateTimes.size()) {
            imageView.setImageURI(imageList.get(index));
            dateTimeTextView.setText(imageDateTimes.get(index));
        } else {
            //Toast.makeText(this, "Image or DateTime data missing", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteImage() {
        if (!imageList.isEmpty()) {
            imageList.remove(currentIndex);
            if (imageDateTimes.size() > currentIndex) {
                imageDateTimes.remove(currentIndex);
            }

            Toast.makeText(this, "Image deleted", Toast.LENGTH_SHORT).show();

            if (imageList.isEmpty()) {
                Toast.makeText(this, "No images left to display", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK, getIntent()
                        .putParcelableArrayListExtra("updatedImageList", imageList)
                        .putStringArrayListExtra("updatedImageDateTimes", imageDateTimes));
                finish();
            } else {
                if (currentIndex >= imageList.size()) {
                    currentIndex = imageList.size() - 1;
                }
                showImage(currentIndex);
                setupThumbnails();
                updateImageCount();
                setResult(RESULT_OK, getIntent()
                        .putParcelableArrayListExtra("updatedImageList", imageList)
                        .putStringArrayListExtra("updatedImageDateTimes", imageDateTimes));
            }
        }
    }

    private void setupThumbnails() {
        thumbnailsLayout.removeAllViews();

        for (int i = 0; i < imageList.size(); i++) {
            Uri imageUri = imageList.get(i);
            ImageView thumbnailView = new ImageView(this);
            thumbnailView.setLayoutParams(new LinearLayout.LayoutParams(100, 100));
            Bitmap bitmap = getThumbnail(imageUri);
            thumbnailView.setImageBitmap(bitmap);

            final int index = i;
            thumbnailView.setOnClickListener(v -> {
                currentIndex = index;
                showImage(currentIndex);
            });

            thumbnailsLayout.addView(thumbnailView);
        }
    }

    private void nextImage() {
        if (!imageList.isEmpty()) {
            currentIndex = (currentIndex + 1) % imageList.size();
            showImage(currentIndex);
        }
    }

    private Bitmap getThumbnail(Uri imageUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            if (inputStream != null) {
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                return Bitmap.createScaledBitmap(bitmap, 100, 100, false);
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        return null;
    }

    private void updateImageCount() {
        imageCountTextView.setText("No. of Images: " + imageList.size());
    }

    @Override
    public void onBackPressed() {
        setResult(RESULT_OK, getIntent()
                .putParcelableArrayListExtra("updatedImageList", imageList)
                .putStringArrayListExtra("updatedImageDateTimes", imageDateTimes));
        super.onBackPressed();
    }
}
