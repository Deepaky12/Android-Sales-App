package com.technos.salesperson.Activity;

import static com.technos.salesperson.Adapter.ApiConstants.BASE_URL_6;
import static com.technos.salesperson.Adapter.ApiConstants.batchwise_no;
import static com.technos.salesperson.Adapter.ApiConstants.batchwise_pdf;
import static com.technos.salesperson.Adapter.ApiConstants.custinvoicewise_pdf;
import static com.technos.salesperson.Adapter.ApiConstants.customerfortc;
import static com.technos.salesperson.Adapter.ApiConstants.custpartlist;
import static com.technos.salesperson.Adapter.ApiConstants.invoice_2;
import static com.technos.salesperson.Adapter.ApiConstants.invoicewise_pdf;
import static com.technos.salesperson.Adapter.ApiConstants.ledger_report;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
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
import com.bumptech.glide.Priority;
import com.technos.salesperson.Adapter.InputStreamVolleyRequest;
import com.technos.salesperson.Adapter.MenuItem;
import com.technos.salesperson.Adapter.MyExceptionHandler;
import com.technos.salesperson.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class TC_ACTIVITY extends AppCompatActivity {

    private RadioGroup radioGroup;
    private LinearLayout layoutOption1, layoutOption2, layoutOption3;
    private ImageView arrow;
    private AutoCompleteTextView batch_box;
    private ProgressBar progressBar, progressBars,finalcust_progressBar,batch_progressBar,invoice_progressBar,cust_progressBar,custinv_progressBar;
    private Button batch_btn, invoice_btn,custwise_btn;
    private AutoCompleteTextView invoice1Box, invoice2Box,cust_name_box,invoicecust1_box,invoicecust2_box;
    private ArrayList<MenuItem> menuItems;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tc);

        radioGroup = findViewById(R.id.radioGroup);
        layoutOption1 = findViewById(R.id.layoutOption1);
        layoutOption2 = findViewById(R.id.layoutOption2);
        layoutOption3 = findViewById(R.id.layoutOption3);
        arrow = findViewById(R.id.arrow);
        batch_box = findViewById(R.id.batch_box);
        progressBar = findViewById(R.id.progressBar);
        batch_btn = findViewById(R.id.batch_btn);
        progressBars = findViewById(R.id.progressBars);
        invoice_btn = findViewById(R.id.invoice_btn);
        batch_progressBar = findViewById(R.id.batch_progressBar);
        invoice_progressBar = findViewById(R.id.invoice_progressBar);
        cust_name_box = findViewById(R.id.cust_name_box);
        cust_progressBar = findViewById(R.id.cust_progressBar);
        invoicecust2_box = findViewById(R.id.invoicecust2_box);
        invoicecust1_box = findViewById(R.id.invoicecust1_box);
        custinv_progressBar = findViewById(R.id.custinv_progressBar);
        custwise_btn = findViewById(R.id.custwise_btn);
        finalcust_progressBar = findViewById(R.id.finalcust_progressBar);

        invoice1Box = findViewById(R.id.invoice1_box);
        invoice2Box = findViewById(R.id.invoice2_box);

        // Call the API and populate AutoCompleteTextViews

        Thread.setDefaultUncaughtExceptionHandler(new MyExceptionHandler(this));
        menuItems = getIntent().getParcelableArrayListExtra("menuItems");

        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);

        batch_box.setThreshold(1);
        invoice1Box.setThreshold(1);
        invoice2Box.setThreshold(1);
        cust_name_box.setThreshold(1);
        invoicecust1_box.setThreshold(1);
        invoicecust2_box.setThreshold(1);

        // Set default radio button selection to Option 1
        radioGroup.check(R.id.radioButton1);

        fetchBatchData(token);

        arrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        batch_btn.setOnClickListener(v -> {

            String strBatchNo = batch_box.getText().toString().trim();

            if (strBatchNo.isEmpty()) {
                Toast.makeText(TC_ACTIVITY.this, "Please select From Date", Toast.LENGTH_LONG).show();
                return;
            }

            batch_progressBar.setVisibility(View.VISIBLE);
            batch_btn.setVisibility(View.GONE);

            String pdfUrl = BASE_URL_6 + batchwise_pdf + "?" +
                    "strbatchno=" + strBatchNo +
                    "&strdbnm=" + selectedOrgId;

            fetchbatchpdf(pdfUrl, token);

        });

        invoice_btn.setOnClickListener(v -> {

            String inv1 = invoice1Box.getText().toString().trim();
            String inv2 = invoice2Box.getText().toString().trim();

            if (inv1.isEmpty()) {
                Toast.makeText(TC_ACTIVITY.this, "Please select From INV", Toast.LENGTH_LONG).show();
                return;
            }
            if (inv2.isEmpty()) {
                Toast.makeText(TC_ACTIVITY.this, "Please select To INV", Toast.LENGTH_LONG).show();
                return;
            }

            invoice_progressBar.setVisibility(View.VISIBLE);
            invoice_btn.setVisibility(View.GONE);

            String pdfUrl = BASE_URL_6 + invoicewise_pdf + "?" +
                    "strfrminv=" + inv1 +
                    "&strtoinv=" + inv2 +
                    "&strdbnm=" + selectedOrgId;

            Log.i("invoicefetchpdf", pdfUrl);

//            String pdfUrl = BASE_URL_6 + invoicewise_pdf + "?" +
//                    "strfrminv=" + "26/004000" +
//                    "&strtoinv=" + "26/004000" +
//                    "&strdbnm=" + "AGDATA";

            fetchinvoicepdf(pdfUrl, token);

        });

        custwise_btn.setOnClickListener(v -> {

            String inv1 = invoicecust1_box.getText().toString().trim();
            String inv2 = invoicecust2_box.getText().toString().trim();
            String customer = cust_name_box.getText().toString().trim();

            if (customer.isEmpty()) {
                Toast.makeText(TC_ACTIVITY.this, "Please select Customer ID", Toast.LENGTH_LONG).show();
                return;
            }
            if (inv1.isEmpty()) {
                Toast.makeText(TC_ACTIVITY.this, "Please select From INV", Toast.LENGTH_LONG).show();
                return;
            }
            if (inv2.isEmpty()) {
                Toast.makeText(TC_ACTIVITY.this, "Please select To INV", Toast.LENGTH_LONG).show();
                return;
            }

            finalcust_progressBar.setVisibility(View.VISIBLE);
            custwise_btn.setVisibility(View.GONE);

            String pdfUrl = BASE_URL_6 + custinvoicewise_pdf + "?" +
                    "strfrminv=" + inv1 +
                    "&strtoinv=" + inv2 +
                    "&strdbnm=" + selectedOrgId;


//            String pdfUrl = BASE_URL_6 + invoicewise_pdf + "?" +
//                    "strfrminv=" + "26/004000" +
//                    "&strtoinv=" + "26/004000" +
//                    "&strdbnm=" + "AGDATA";

            Log.i("invoicefetchpdf", pdfUrl);

            fetchcustomerinvoicepdf(pdfUrl, token);

        });

        // By default, make Option 1's layout visible
        layoutOption1.setVisibility(View.VISIBLE);

        // Set a listener for radio group
        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                // Hide all layouts initially
                layoutOption1.setVisibility(View.GONE);
                layoutOption2.setVisibility(View.GONE);
                layoutOption3.setVisibility(View.GONE);

                // Show the selected layout based on radio button
                if (checkedId == R.id.radioButton1) {
                    layoutOption1.setVisibility(View.VISIBLE);
                } else if (checkedId == R.id.radioButton2) {
                    layoutOption2.setVisibility(View.VISIBLE);
                    fetchInvoiceSuggestions(token);
                } else if (checkedId == R.id.radioButton3) {
                    layoutOption3.setVisibility(View.VISIBLE);
                    fetchCustomerData();
                    //fetchcustInvoiceSuggestions(token);
                }
            }
        });
//        cust_name_box.setOnItemClickListener(new AdapterView.OnItemClickListener() {
//            @Override
//            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
//                // Now the user has selected a customer
//                String selectedCustomer = (String) parent.getItemAtPosition(position);
//
//                if (!selectedCustomer.isEmpty()) {
//                    fetchcustInvoiceSuggestions(token);
//                }
//            }
//        });

    }

    private void fetchcustomerinvoicepdf(String pdfUrl, String token) {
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
                        Toast.makeText(TC_ACTIVITY.this, "Error fetching PDF: " + error.toString(), Toast.LENGTH_SHORT).show();
                        finalcust_progressBar.setVisibility(View.GONE);
                        custwise_btn.setVisibility(View.VISIBLE);
                    }
                }) {

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
               // String token = "6LhVwWbMAizQKk8UAiToJSrLdEqa4-Obwvt_qHO-DRo_h28PfwjtL9mO01fpeWPGDzl2HVDqzP6wpfGwuNV6IUhfwSNbqeHJYr6cDRGGBCdS25F5YVbNRIyo_8Q895XeHvT4mElpb-fn5NIWVfskhKVIY0R0XLbUTq78bjeT0b2t3tqfgjwKHh-pzFt-zbBaAE3DNLSlGk4DILXJjHXnIn1G0Av1RiBTnTzt59PqV0gf0A-mTLduf1MgqqEA-hkaXAcVKUV1UduZg6eOYj60oU50UCWm97N6rt9ESG84i6AkBsLhslx-TJ_ewPSgRn0iY6WS18bbkdqMA75KE8yiCQ";  // Replace with your actual token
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
                                finalcust_progressBar.setVisibility(View.GONE);
                                custwise_btn.setVisibility(View.VISIBLE);
                                opencustinvPDF(tempFile);
                            });

                        } catch (IOException e) {
                            e.printStackTrace();

                            runOnUiThread(() -> {
                                Toast.makeText(TC_ACTIVITY.this, "Error writing PDF to file", Toast.LENGTH_SHORT).show();
                                finalcust_progressBar.setVisibility(View.GONE);
                                custwise_btn.setVisibility(View.VISIBLE);
                            });
                        }

                    } catch (IOException e) {
                        e.printStackTrace();
                        Toast.makeText(TC_ACTIVITY.this, "Error creating temp file", Toast.LENGTH_SHORT).show();
                        finalcust_progressBar.setVisibility(View.GONE);
                        custwise_btn.setVisibility(View.VISIBLE);
                    }
                } else {
                    Toast.makeText(TC_ACTIVITY.this, "No data received", Toast.LENGTH_SHORT).show();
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

    private void opencustinvPDF(File pdfFile) {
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
            finalcust_progressBar.setVisibility(View.GONE);
            custwise_btn.setVisibility(View.VISIBLE);
        }
}

    private void fetchcustInvoiceSuggestions(String token) {
     //   Toast.makeText(TC_ACTIVITY.this, "Fetching Customer Invoices, please wait...", Toast.LENGTH_LONG).show();

        // Show ProgressBar (loading)
        ProgressBar progressBar = findViewById(R.id.custinv_progressBar);
        progressBar.setVisibility(View.VISIBLE);

        // Disable the UI elements while fetching
        invoicecust1_box.setEnabled(false);
        invoicecust2_box.setEnabled(false);

        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
        String spid = sharedPreferences.getString("SPID", null);
        String selectedCustomerCode = cust_name_box.getText().toString().trim();  // Get the customer code entered by the user

        String API_URL = BASE_URL_6 + customerfortc + "?" +
                "&strdbnm=" + selectedOrgId +
                "&strparty=" + selectedCustomerCode;

       // String API_URL = "http://172.16.1.106/WebSalesappApi/api/Reportapi/GETTCSELPARTYINVLIST?strdbnm=AGDATA&strparty=AI29";
        Log.i("customer invoice fetch",API_URL);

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
                            ArrayAdapter<String> adapter = new ArrayAdapter<>(TC_ACTIVITY.this,
                                    android.R.layout.simple_dropdown_item_1line, invoices);

                            // Set the adapter to AutoCompleteTextViews
                            invoicecust1_box.setAdapter(adapter);
                            invoicecust2_box.setAdapter(adapter);

                        } catch (JSONException e) {
                            e.printStackTrace();
                        } finally {

                            // Hide ProgressBar
                            progressBar.setVisibility(View.GONE);
                            // Re-enable the UI elements
                            invoicecust1_box.setEnabled(true);
                            invoicecust2_box.setEnabled(true);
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
                // String token = "6LhVwWbMAizQKk8UAiToJSrLdEqa4-Obwvt_qHO-DRo_h28PfwjtL9mO01fpeWPGDzl2HVDqzP6wpfGwuNV6IUhfwSNbqeHJYr6cDRGGBCdS25F5YVbNRIyo_8Q895XeHvT4mElpb-fn5NIWVfskhKVIY0R0XLbUTq78bjeT0b2t3tqfgjwKHh-pzFt-zbBaAE3DNLSlGk4DILXJjHXnIn1G0Av1RiBTnTzt59PqV0gf0A-mTLduf1MgqqEA-hkaXAcVKUV1UduZg6eOYj60oU50UCWm97N6rt9ESG84i6AkBsLhslx-TJ_ewPSgRn0iY6WS18bbkdqMA75KE8yiCQ";  // Replace with your actual token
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

    private void fetchCustomerData() {
        Toast.makeText(TC_ACTIVITY.this, "Fetching Customer ID, please wait...", Toast.LENGTH_LONG).show();

        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);

        String url = BASE_URL_6 + custpartlist + "?" +
                "&strdbnm=" + selectedOrgId +
                "&spid=" + spid;

       // String url = "http://172.16.1.106/WebSalesappApi/api/Reportapi/GETTCPARTYLIST?strdbnm=AGDATA&spid=0005";

        cust_progressBar.setVisibility(View.VISIBLE);

        RequestQueue requestQueue = Volley.newRequestQueue(this);

        // Create a request
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        List<String> customerSuggestions = new ArrayList<>();

                        // Parse the JSON response
                        for (int i = 0; i < response.length(); i++) {
                            try {
                                JSONObject customer = response.getJSONObject(i);
                                String custCode = customer.getString("CUSTCODE");
                                String custName = customer.getString("CUSTNAME");

                                // You can combine both CUSTCODE and CUSTNAME in the suggestion
                                customerSuggestions.add(custCode + " - " + custName);

                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }

                        // Set up the adapter for AutoCompleteTextView
                        ArrayAdapter<String> adapter = new ArrayAdapter<>(TC_ACTIVITY.this,
                                android.R.layout.simple_dropdown_item_1line, customerSuggestions);
                        cust_name_box.setAdapter(adapter);

                        // Set up item click listener
                        cust_name_box.setOnItemClickListener((parent, view, position, id) -> {
                            String selectedItem = (String) parent.getItemAtPosition(position);
                            if (!TextUtils.isEmpty(selectedItem)) {
                                String selectedCustomerid = selectedItem.split(" - ")[0]; // Get only the CUSTNAME
                                cust_name_box.setText(selectedCustomerid);
                                fetchcustInvoiceSuggestions(token);
                            }
                        });

                        cust_progressBar.setVisibility(View.GONE);

                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(TC_ACTIVITY.this, "Error fetching data", Toast.LENGTH_SHORT).show();
                    }
                }) {

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                // Replace token with the actual value
                // String token = "6LhVwWbMAizQKk8UAiToJSrLdEqa4-Obwvt_qHO-DRo_h28PfwjtL9mO01fpeWPGDzl2HVDqzP6wpfGwuNV6IUhfwSNbqeHJYr6cDRGGBCdS25F5YVbNRIyo_8Q895XeHvT4mElpb-fn5NIWVfskhKVIY0R0XLbUTq78bjeT0b2t3tqfgjwKHh-pzFt-zbBaAE3DNLSlGk4DILXJjHXnIn1G0Av1RiBTnTzt59PqV0gf0A-mTLduf1MgqqEA-hkaXAcVKUV1UduZg6eOYj60oU50UCWm97N6rt9ESG84i6AkBsLhslx-TJ_ewPSgRn0iY6WS18bbkdqMA75KE8yiCQ";  // Replace with your actual token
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

    private void fetchinvoicepdf(String pdfUrl, String token) {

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
                        Toast.makeText(TC_ACTIVITY.this, "Error fetching PDF: " + error.toString(), Toast.LENGTH_SHORT).show();
                        invoice_progressBar.setVisibility(View.GONE);
                        invoice_btn.setVisibility(View.VISIBLE);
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
                                invoice_progressBar.setVisibility(View.GONE);
                                invoice_btn.setVisibility(View.VISIBLE);
                                openinvPDF(tempFile);
                            });

                        } catch (IOException e) {
                            e.printStackTrace();

                            runOnUiThread(() -> {
                                Toast.makeText(TC_ACTIVITY.this, "Error writing PDF to file", Toast.LENGTH_SHORT).show();
                                invoice_progressBar.setVisibility(View.GONE);
                                invoice_btn.setVisibility(View.VISIBLE);
                            });
                        }

                    } catch (IOException e) {
                        e.printStackTrace();
                        Toast.makeText(TC_ACTIVITY.this, "Error creating temp file", Toast.LENGTH_SHORT).show();
                        invoice_progressBar.setVisibility(View.GONE);
                        invoice_btn.setVisibility(View.VISIBLE);
                    }
                } else {
                    Toast.makeText(TC_ACTIVITY.this, "No data received", Toast.LENGTH_SHORT).show();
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

    private void openinvPDF(File pdfFile) {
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
            invoice_progressBar.setVisibility(View.GONE);
            invoice_btn.setVisibility(View.VISIBLE);
        }
    }

    private void fetchInvoiceSuggestions(String token) {

        Toast.makeText(TC_ACTIVITY.this, "Fetching Invoices, please wait...", Toast.LENGTH_LONG).show();

        // Show ProgressBar (loading)
        ProgressBar progressBar = findViewById(R.id.progressBars);
        progressBar.setVisibility(View.VISIBLE);

        // Disable the UI elements while fetching
        invoice1Box.setEnabled(false);
        invoice2Box.setEnabled(false);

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
                            ArrayAdapter<String> adapter = new ArrayAdapter<>(TC_ACTIVITY.this,
                                    android.R.layout.simple_dropdown_item_1line, invoices);

                            // Set the adapter to AutoCompleteTextViews
                            invoice1Box.setAdapter(adapter);
                            invoice2Box.setAdapter(adapter);

                        } catch (JSONException e) {
                            e.printStackTrace();
                        } finally {

                            // Hide ProgressBar
                            progressBars.setVisibility(View.GONE);
                            // Re-enable the UI elements
                            invoice1Box.setEnabled(true);
                            invoice2Box.setEnabled(true);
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

    private void fetchbatchpdf(String pdfUrl,String token) {
        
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
                        Toast.makeText(TC_ACTIVITY.this, "Error fetching PDF: " + error.toString(), Toast.LENGTH_SHORT).show();
                        batch_progressBar.setVisibility(View.GONE);
                        batch_btn.setVisibility(View.VISIBLE);
                    }
                }) {

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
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
                                batch_progressBar.setVisibility(View.GONE);
                                batch_btn.setVisibility(View.VISIBLE);
                                openPDF(tempFile);
                            });

                        } catch (IOException e) {
                            e.printStackTrace();

                            runOnUiThread(() -> {
                                Toast.makeText(TC_ACTIVITY.this, "Error writing PDF to file", Toast.LENGTH_SHORT).show();
                                batch_progressBar.setVisibility(View.GONE);
                                batch_btn.setVisibility(View.VISIBLE);
                            });
                        }

                    } catch (IOException e) {
                        e.printStackTrace();
                        Toast.makeText(TC_ACTIVITY.this, "Error creating temp file", Toast.LENGTH_SHORT).show();
                        batch_progressBar.setVisibility(View.GONE);
                        batch_btn.setVisibility(View.VISIBLE);
                    }
                } else {
                    Toast.makeText(TC_ACTIVITY.this, "No data received", Toast.LENGTH_SHORT).show();
                    batch_progressBar.setVisibility(View.GONE);
                    batch_btn.setVisibility(View.VISIBLE);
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

    private void openPDF(File pdfFile) {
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
            batch_progressBar.setVisibility(View.GONE);
            batch_btn.setVisibility(View.VISIBLE);
        }
    }

    private void fetchBatchData (String token) {
            // Show Toast indicating that data is being fetched
            Toast.makeText(TC_ACTIVITY.this, "Fetching Batch No. data, please wait...", Toast.LENGTH_LONG).show();

            // Show ProgressBar (loading)
            ProgressBar progressBar = findViewById(R.id.progressBar);
            progressBar.setVisibility(View.VISIBLE);

            // Disable the UI elements while fetching
            batch_box.setEnabled(false);
            SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
            String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);

            // Your API URL
            // String API_URL = "http://172.16.1.106/WebSalesappApi/api/Reportapi/GETTCQCBATCH?strdbnm=AGDATA";

            String API_URL = BASE_URL_6 + batchwise_no + "?" +
                    "&strdbnm=" + selectedOrgId;

            // Create a new JsonArrayRequest with headers
            JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, API_URL, null,
                    new Response.Listener<JSONArray>() {
                        @Override
                        public void onResponse(JSONArray response) {
                            try {
                                // Parse the response into a list of batch numbers
                                String[] batchNumbers = new String[response.length()];
                                for (int i = 0; i < response.length(); i++) {
                                    batchNumbers[i] = response.getString(i);
                                }

                                // Set up the AutoCompleteTextView adapter with the batch numbers
                                ArrayAdapter<String> adapter = new ArrayAdapter<>(TC_ACTIVITY.this, android.R.layout.simple_dropdown_item_1line, batchNumbers);
                                batch_box.setAdapter(adapter);

                                // Show a toast that data is successfully fetched
                                // Toast.makeText(TC_ACTIVITY.this, "Data fetched successfully", Toast.LENGTH_SHORT).show();

                            } catch (JSONException e) {
                                e.printStackTrace();
                                Toast.makeText(TC_ACTIVITY.this, "Error parsing data", Toast.LENGTH_SHORT).show();
                            } finally {
                                // Hide ProgressBar
                                progressBar.setVisibility(View.GONE);
                                // Re-enable the UI elements
                                batch_box.setEnabled(true);
                            }
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Log.e("VolleyError", error.toString());
                            Toast.makeText(TC_ACTIVITY.this, "Error fetching data", Toast.LENGTH_SHORT).show();
                        }
                    }) {

                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String, String> headers = new HashMap<>();
                    // Replace token with the actual value
                    //String token = "KVjSNNsKAReVtf8jHzT_0HW9Sf-z54lrIi7ob44ecxfBU9qjoHxrJu775qudkgSabQr7Mu-l2rdwP1jV3-7DM4T7ER4_4t6ecLBfi25HIka1Fp69BU2EOXFOA7voJ4jG5sXJymdBR9FxRdpa9XpYT3_syzoQJmugItJOMGnajUTUJ-BezxzglRwi2V3cqnS5RCDS-ux5_Auf5Lb7qa3E0VUcaxbXK3gPh2i_TouNOobWYXIV5qf_ANHJuXBJMssUQ7agtE8ICCMsqPhR0g7G1dj3gn3zPkI_c9ahuIDtiPPDgz1HKwtqth5r8aC9EzwokK-kdLgtSM5_iqJRERPsfg";  // Replace with your actual token
                    headers.put("Authorization", "Bearer " + token);
                    headers.put("Content-Type", "application/json");
                    headers.put("Accept", "application/json");

                    Log.d("API_HEADERS", "Authorization: Bearer " + token);
                    return headers;
                }
            };

            // Set the retry policy for the request
            jsonArrayRequest.setRetryPolicy(new DefaultRetryPolicy(
                    700000,  // Timeout in milliseconds
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

            // Add the request to the Volley request queue
            Volley.newRequestQueue(this).add(jsonArrayRequest);
        }

    @Override
    protected void onResume() {
        super.onResume();

        // Ensure UI is reset every time this screen becomes active again
        batch_progressBar.setVisibility(View.GONE);
        batch_btn.setVisibility(View.VISIBLE);

        invoice_progressBar.setVisibility(View.GONE);
        invoice_btn.setVisibility(View.VISIBLE);

        finalcust_progressBar.setVisibility(View.GONE);
        custwise_btn.setVisibility(View.VISIBLE);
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