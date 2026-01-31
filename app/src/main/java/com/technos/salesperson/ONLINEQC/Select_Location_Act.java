package com.technos.salesperson.ONLINEQC;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.technos.salesperson.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class Select_Location_Act extends AppCompatActivity {

    private AutoCompleteTextView loc_text;
    private ArrayList<String> locationList = new ArrayList<>();
    private ArrayList<String> locationDescList = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private Button draw_btn;
    private ImageView arrow;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_location);

        loc_text = findViewById(R.id.loc_text);
        draw_btn = findViewById(R.id.draw_btn);
        arrow = findViewById(R.id.arrow);

        arrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        String token = getIntent().getStringExtra("TOKEN");
        int dockey = getIntent().getIntExtra("DOCKEY", -1);  // Default to -1 if no DOCKEY is found
        String spid = getIntent().getStringExtra("SPID");

        // Now you have the TOKEN, DOCKEY, and SPID, you can use them as needed
        Log.d("QCDetailActivity", "TOKEN: " + token);
        Log.d("QCDetailActivity", "DOCKEY: " + dockey);
        Log.d("QCDetailActivity", "SPID: " + spid);

        draw_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Get the selected text from the AutoCompleteTextView
                String selectedLocationDesc = loc_text.getText().toString();

                // Find the index of the selected location description
                int index = locationDescList.indexOf(selectedLocationDesc);

                if (index >= 0) {
                    // Get the LOCATION from the locationList (this is the actual LOCATION value)
                    String selectedLocation = locationList.get(index).split(" - ")[0];

                    // Create an Intent to pass the selected LOCATION to the next activity
                    Intent intent = new Intent(Select_Location_Act.this, Production_Dashboard.class);  // Replace NextActivity.class with your next activity
                    intent.putExtra("LOCATION", selectedLocation);
                    intent.putExtra("TOKEN", token);
                    intent.putExtra("DOCKEY", dockey);
                    intent.putExtra("SPID", spid);
                    // Start the next activity
                    startActivity(intent);
                } else {
                    // If no valid selection, show a message
                    Toast.makeText(Select_Location_Act.this, "Please select a valid location", Toast.LENGTH_SHORT).show();
                }
            }
        });

        loc_text.setText("P"); // Default value
        loc_text.setThreshold(1);

        fetchLocationData();
    }

    private void fetchLocationData() {
        String url = "http://114.143.151.6:901/WebSalesappApi/api/OnlineQcapi/Getppcloc";
        Log.d("API Request", "Calling API with URL: " + url);

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        parseLocationData(response);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(Select_Location_Act.this, "Error fetching data", Toast.LENGTH_SHORT).show();
                    }
                });

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }

    private void parseLocationData(JSONArray response) {
        try {
            locationList.clear();
            locationDescList.clear();

            for (int i = 0; i < response.length(); i++) {
                JSONObject obj = response.getJSONObject(i);
                String location = obj.getString("LOCATION");
                String locDesc = obj.getString("LOCDESC");

                // Show LOCATION and LOCDESC in suggestions
                locationList.add(location + " - " + locDesc);
                locationDescList.add(location);
            }

            setupAutoComplete();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void setupAutoComplete() {
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, locationList);
        loc_text.setAdapter(adapter);

        loc_text.setOnItemClickListener((parent, view, position, id) -> {
            String selected = (String) parent.getItemAtPosition(position);
            int index = locationList.indexOf(selected);

            if (index >= 0) {
                // Show only LOCATION in loc_text after selection
                loc_text.setText(locationDescList.get(index));
            } else {
                loc_text.setText("P"); // Reset to default if no selection
            }
        });
    }
}