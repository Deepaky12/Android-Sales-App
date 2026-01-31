package com.technos.salesperson.Activity;

import static com.technos.salesperson.Adapter.ApiConstants.BASE_URL_6;
import static com.technos.salesperson.Adapter.ApiConstants.gate_pass_pdf;
import static com.technos.salesperson.Adapter.ApiConstants.invoice_2;
import static com.technos.salesperson.Adapter.ApiConstants.invoicewise_pdf;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.technos.salesperson.Adapter.MenuItem;
import com.technos.salesperson.Adapter.MyExceptionHandler;
import com.technos.salesperson.R;

import org.json.JSONArray;
import org.json.JSONException;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Gate_Pass_Act extends AppCompatActivity {

    private ImageView arrow;
    private AutoCompleteTextView shipment_box;
    ProgressBar gatepass_progressBar;
    Button gatepass_btn;
    private ArrayList<MenuItem> menuItems;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gate_pass);

        Thread.setDefaultUncaughtExceptionHandler(new MyExceptionHandler(this));
        menuItems = getIntent().getParcelableArrayListExtra("menuItems");

        arrow = findViewById(R.id.arrow);
        shipment_box = findViewById(R.id.shipment_box);
        gatepass_progressBar = findViewById(R.id.gatepass_progressBar);
        gatepass_btn = findViewById(R.id.gatepass_btn);
        RadioGroup radioGroup = findViewById(R.id.radioGroup);

        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);

        if ("BHI".equals(selectedOrgId)) {
            radioGroup.setVisibility(View.VISIBLE);   // Only show when value is BHI
        } else {
            radioGroup.setVisibility(View.GONE);      // Otherwise hide
        }

        shipment_box.setThreshold(1);

        fetchInvoiceSuggestions(token);

        gatepass_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String shipment = shipment_box.getText().toString().trim();

                if (shipment.isEmpty()) {
                    Toast.makeText(Gate_Pass_Act.this, "Please select Shipment", Toast.LENGTH_LONG).show();
                    return;
                }

                gatepass_progressBar.setVisibility(View.VISIBLE);
                gatepass_btn.setVisibility(View.GONE);

//                String pdfUrl = BASE_URL_6 + gate_pass_pdf + "?" +
//                        "strshipno=" + "26/004000" +
//                        "&strdbnm=" + "AGDATA";

                String pdfUrl = BASE_URL_6 + gate_pass_pdf + "?" +
                        "strshipno=" + shipment +
                        "&strdbnm=" + selectedOrgId;

                Log.i("gatepass_fetchpdf", pdfUrl);

                fetchgatepasspdf(pdfUrl, token);
            }
        });

        arrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void fetchgatepasspdf(String pdfUrl, String token) {

        RequestQueue queue = Volley.newRequestQueue(this);

        // Create request to fetch PDF
        StringRequest pdfRequest = new StringRequest(Request.Method.GET, pdfUrl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        // Handle any string response (if any) here, you may not need this part for the PDF
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Handle error
                        Log.e("Volley Error", error.toString());
                        Toast.makeText(Gate_Pass_Act.this, "Error fetching PDF: " + error.toString(), Toast.LENGTH_SHORT).show();
                        gatepass_progressBar.setVisibility(View.GONE);
                        gatepass_btn.setVisibility(View.VISIBLE);
                    }
                }) {

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                //  String token = "KVjSNNsKAReVtf8jHzT_0HW9Sf-z54lrIi7ob44ecxfBU9qjoHxrJu775qudkgSabQr7Mu-l2rdwP1jV3-7DM4T7ER4_4t6ecLBfi25HIka1Fp69BU2EOXFOA7voJ4jG5sXJymdBR9FxRdpa9XpYT3_syzoQJmugItJOMGnajUTUJ-BezxzglRwi2V3cqnS5RCDS-ux5_Auf5Lb7qa3E0VUcaxbXK3gPh2i_TouNOobWYXIV5qf_ANHJuXBJMssUQ7agtE8ICCMsqPhR0g7G1dj3gn3zPkI_c9ahuIDtiPPDgz1HKwtqth5r8aC9EzwokK-kdLgtSM5_iqJRERPsfg";  // Replace with your actual token
                headers.put("Authorization", "Bearer " + token);  // Use the passed token here
                return headers;
            }

            @Override
            protected Response<String> parseNetworkResponse(NetworkResponse response) {
                byte[] pdfData = response.data;

                if (pdfData != null && pdfData.length > 0) {
                    // Create a temporary file in cache
                    try {
                        File tempFile = File.createTempFile("temp", ".pdf", getCacheDir());

                        // Write the PDF data to the temporary file
                        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
                            fos.write(pdfData);
                            fos.flush();

                            // Now, view the PDF by passing the file URI to an Intent
                            runOnUiThread(() -> {
                                gatepass_progressBar.setVisibility(View.GONE);
                                gatepass_btn.setVisibility(View.VISIBLE);
                                opengatePDF(tempFile);
                            });

                        } catch (IOException e) {
                            e.printStackTrace();

                            runOnUiThread(() -> {
                                Toast.makeText(Gate_Pass_Act.this, "Error writing PDF to file", Toast.LENGTH_SHORT).show();
                                gatepass_progressBar.setVisibility(View.GONE);
                                gatepass_btn.setVisibility(View.VISIBLE);
                            });
                        }

                    } catch (IOException e) {
                        e.printStackTrace();
                        Toast.makeText(Gate_Pass_Act.this, "Error creating temp file", Toast.LENGTH_SHORT).show();
                        gatepass_progressBar.setVisibility(View.GONE);
                        gatepass_btn.setVisibility(View.VISIBLE);
                    }
                } else {
                    Toast.makeText(Gate_Pass_Act.this, "No data received", Toast.LENGTH_SHORT).show();
                }

                return super.parseNetworkResponse(response);
            }
        };

        // Set the retry policy to increase timeout
        int socketTimeout = 120 * 1000; // 60 seconds timeout
        DefaultRetryPolicy retryPolicy = new DefaultRetryPolicy(
                socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);
        pdfRequest.setRetryPolicy(retryPolicy);

        // Add the request to the Volley queue
        queue.add(pdfRequest);
    }

    private void opengatePDF(File pdfFile) {
        // Generate URI from the temporary file using FileProvider
        Uri pdfUri = FileProvider.getUriForFile(this, "com.technos.salesperson.fileprovider", pdfFile);

        // Create intent to open the PDF
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(pdfUri, "application/pdf");
        intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);  // Grant permission to the receiving app

        try {
            startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "No PDF viewer app found", Toast.LENGTH_SHORT).show();
            gatepass_progressBar.setVisibility(View.GONE);
            gatepass_btn.setVisibility(View.VISIBLE);
        }
    }

    private void fetchInvoiceSuggestions(String token) {

        Toast.makeText(Gate_Pass_Act.this, "Fetching Data, please wait...", Toast.LENGTH_LONG).show();

        // Show ProgressBar (loading)
        ProgressBar progressBar = findViewById(R.id.gatepass_progressBar);
        progressBar.setVisibility(View.VISIBLE);

        // Disable the UI elements while fetching
       // shipment_box.setEnabled(false);

        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
        String spid = sharedPreferences.getString("SPID", null);

        String API_URL = BASE_URL_6 + invoice_2 + "?" +
                "&strdbnm=" + selectedOrgId +
                "&spid=" + spid;

        // String API_URL = "http://172.16.1.106/WebSalesappApi/api/Reportapi/GETTCINVOICE?strdbnm=AGDATA&spid=0005";
        Log.i("invoice fetch",API_URL);

        // Create a request
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, API_URL, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        try {
                            // Extract invoice suggestions from the response
                            String[] invoices = new String[response.length()];
                            for (int i = 0; i < response.length(); i++) {
                                invoices[i] = response.getString(i);
                            }

                            // Create an ArrayAdapter
                            ArrayAdapter<String> adapter = new ArrayAdapter<>(Gate_Pass_Act.this,
                                    android.R.layout.simple_dropdown_item_1line, invoices);

                            // Set the adapter to AutoCompleteTextViews
                            shipment_box.setAdapter(adapter);

                        } catch (JSONException e) {
                            e.printStackTrace();
                        } finally {

                            // Hide ProgressBar
                            gatepass_progressBar.setVisibility(View.GONE);
                            // Re-enable the UI elements
                            shipment_box.setEnabled(true);
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(com.android.volley.VolleyError error) {
                        // Handle error here
                    }
                }) {

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                // Replace token with the actual value
                // String token = "KVjSNNsKAReVtf8jHzT_0HW9Sf-z54lrIi7ob44ecxfBU9qjoHxrJu775qudkgSabQr7Mu-l2rdwP1jV3-7DM4T7ER4_4t6ecLBfi25HIka1Fp69BU2EOXFOA7voJ4jG5sXJymdBR9FxRdpa9XpYT3_syzoQJmugItJOMGnajUTUJ-BezxzglRwi2V3cqnS5RCDS-ux5_Auf5Lb7qa3E0VUcaxbXK3gPh2i_TouNOobWYXIV5qf_ANHJuXBJMssUQ7agtE8ICCMsqPhR0g7G1dj3gn3zPkI_c9ahuIDtiPPDgz1HKwtqth5r8aC9EzwokK-kdLgtSM5_iqJRERPsfg";  // Replace with your actual token
                headers.put("Authorization", "Bearer " + token);
                headers.put("Content-Type", "application/json");
                headers.put("Accept", "application/json");

                Log.d("API_HEADERS", "Authorization: Bearer " + token);
                return headers;
            }
        };

        // Set the retry policy for the request
        request.setRetryPolicy(new DefaultRetryPolicy(
                700000,  // Timeout in milliseconds
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Add the request to the Volley request queue
        Volley.newRequestQueue(this).add(request);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();

        Intent intent = getIntent();

        // Retrieve the menuItems list
        menuItems = intent.getParcelableArrayListExtra("menuItems");

        //String token = getIntent().getStringExtra("TOKEN");
        // String spid = getIntent().getStringExtra("SPID");
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);

        //ArrayList<MenuItem> menuItems = getIntent().getParcelableArrayListExtra("menuItems");
        Set<String> availableModules = (Set<String>) getIntent().getSerializableExtra("AVAILABLE_MODULES");

        // When back is pressed, navigate to MainActivity and pass availableModules
        Intent mainIntent = new Intent(getApplicationContext(), Main_Menu.class);

        mainIntent.putExtra("TOKEN", token);
        mainIntent.putExtra("SPID", spid);
        mainIntent.putExtra("selectedOrgId", selectedOrgId);

        mainIntent.putParcelableArrayListExtra("menuItems", menuItems);
        if (availableModules != null) {
            mainIntent.putExtra("AVAILABLE_MODULES", new HashSet<>(availableModules));
        }

        // Start MainActivity
        startActivity(mainIntent);
        finish();
    }

}