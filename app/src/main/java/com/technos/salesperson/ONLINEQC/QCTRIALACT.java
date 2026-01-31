package com.technos.salesperson.ONLINEQC;

import android.content.Intent;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.AuthFailureError;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

public class QCTRIALACT extends AppCompatActivity {

    private Button btnFetchImage;
    private final String URL = "http://114.143.151.6:901/WebSalesappApi/api/OnlineQcapi/GETOnQcAllDatabyuid?struid=BLTFG/00000005";
    private final String targetGuid = "BLTFG/00000005";  // Ensure targetGuid is the same as in the URL (no extra spaces)
    private final String AUTH_TOKEN = "oAw0O6qHY2faWBRgYrej2bqrgo2Z-ijt38HdeGZSm_-xzO-uUw206Yy-0CT0mfd2ug_bD2wjMUSU1cw_ZuHVyEPDQbU0gSG5E7cx5VBECpsekdo81-_BcLM20LXzHS2lwg3YZkBFdgz8iNFBrcIFprf110a5SKJr6d3QYVtr7_M9v_6SEZF8mF4C7EHXr-YI9M5cZtT77nyVotjhnP9NV6XjFJA3kScZwiXDASP-K15LnMNAS60vGFyHvHgGJhOPK2iaiWNNYfaAhlGap4TLhT7c_P3fFH0NsVAt5Isu0W2bxXimDTm0qN2seLMxqTCcgCZheW34Iw5JwTU0tT5OWQ"; // Replace with your actual token

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qctrialact);

        btnFetchImage = findViewById(R.id.btnFetchImage);

        btnFetchImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                fetchImages();
            }
        });
    }

    private void fetchImages() {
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
                                Intent intent = new Intent(QCTRIALACT.this, DisplayImagesActivity.class);
                                intent.putExtra("imageList", imageList);
                                startActivity(intent);
                            } else {
                                Toast.makeText(QCTRIALACT.this, "No images found.", Toast.LENGTH_SHORT).show();
                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(QCTRIALACT.this, "JSON parse error!", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                        Log.e("VolleyError", error.toString()); // Log the error for debugging
                        Toast.makeText(QCTRIALACT.this, "Failed to fetch images!", Toast.LENGTH_SHORT).show();
                    }
                }) {

            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + AUTH_TOKEN);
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
}
