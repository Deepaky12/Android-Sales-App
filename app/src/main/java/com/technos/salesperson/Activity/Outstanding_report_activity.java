package com.technos.salesperson.Activity;

import static com.airbnb.lottie.L.TAG;
import static com.technos.salesperson.Adapter.ApiConstants.BASE_URL_6;
import static com.technos.salesperson.Adapter.ApiConstants.outstnding_report;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ActivityNotFoundException;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Filter;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.FileProvider;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.technos.salesperson.Adapter.Agent;
import com.technos.salesperson.Adapter.ApiConstants;
import com.technos.salesperson.Adapter.ByteRequest;
import com.technos.salesperson.Adapter.CashEntry_GET;
import com.technos.salesperson.Adapter.Customer;
import com.technos.salesperson.Adapter.CustomerGroup;
import com.technos.salesperson.Adapter.GlobalData;
import com.technos.salesperson.Adapter.MenuItem;
import com.technos.salesperson.Adapter.MyExceptionHandler;
import com.technos.salesperson.Adapter.PendingOrder;
import com.technos.salesperson.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Outstanding_report_activity extends BaseActivity {
    private static final String CHANNEL_ID = "Outstanding_report_channel";
    private static final int PERMISSION_REQUEST_CODE = 123;  // Define the permission request code
    private ImageView arrow;
    private AutoCompleteTextView customer_grp;
    private List<CustomerGroup> customerGroupsList;
    private AutoCompleteTextView agentNameAutoComplete;
    private AutoCompleteTextView cust_id_box;
    List<Customer> customerLists = new ArrayList<>();
    private List<Agent> agentList;
    private List<PendingOrder> orders; // List to store Order objects
    private List<String> customerIds;
    private String selectedIdCust;
    String selectedName;
    private List<CashEntry_GET> customerList;
    private String selectedAgentCode;
    private Button btn;
    private Button btnViewPdf;
    private EditText due_days_box;
    private ProgressBar progressBar;
    private List<Agent> filteredAgentList;
    private ArrayAdapter<String> nameAdapter;
    private List<String> names = new ArrayList<>();
    private RequestQueue requestQueue;
    private ArrayList<MenuItem> menuItems;

    @SuppressLint({"MissingInflatedId", "RestrictedApi"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_outstanding_report);

        Thread.setDefaultUncaughtExceptionHandler(new MyExceptionHandler(this));

        menuItems = getIntent().getParcelableArrayListExtra("menuItems");

        arrow = findViewById(R.id.arrow);
        btn = findViewById(R.id.btn);
        due_days_box = findViewById(R.id.due_days_box);
        progressBar = findViewById(R.id.progressBar);
        customer_grp = findViewById(R.id.customer_grp);
        btnViewPdf = findViewById(R.id.btnViewPdf);

        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
       // String selectedCompanyName = sharedPreferences.getString("selectedCompanyName", null);

       // String spid = getIntent().getStringExtra("SPID");

        // Log the value to verify it's being passed correctly
        Log.d("Fetching SPID", spid);

// Find the AutoCompleteTextView by its ID
        AutoCompleteTextView agentNameAutoComplete = findViewById(R.id.agentNameAutoComplete);

// Set the SPID value in the AutoCompleteTextView
        if (spid != null) {
            agentNameAutoComplete.setText(spid);
        }

        // FOR PENDING ORDER
        cust_id_box = findViewById(R.id.cust_id_box);
        orders = new ArrayList<>();
        customerIds = new ArrayList<>();

        customerList = new ArrayList<>();

        nameAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, names);
        cust_id_box.setAdapter(nameAdapter);
        cust_id_box.setThreshold(1);  // Start suggesting after 1 character

        fetchCustomerSuggestions(spid);

        cust_id_box.setOnItemClickListener((parent, view, position, id) -> {
            String selectedInfo = (String) parent.getItemAtPosition(position);
            Log.d(TAG, "Selected customer: " + selectedInfo);

            boolean customerFound = false;

            // Split the selected text to get IDCUST and NAMECUST
            String[] selectedParts = selectedInfo.split(" - ");
            selectedIdCust = selectedParts[0].trim();  // Extract IDCUST
            selectedName = selectedParts[1].trim();    // Extract NAMECUST

            // Loop through the customer list to find the selected customer
            for (CashEntry_GET customer : customerList) {
                String displayText = customer.getIdCust() + " - " + customer.getNameCust();
                Log.d(TAG, "Checking customer: " + displayText);

                // If a match is found, set the selected customer data
                if (displayText.trim().equals(selectedInfo.trim())) {
                    selectedIdCust = customer.getIdCust().trim();
                    selectedName = customer.getNameCust().trim();
                    Log.d(TAG, "Customer found: ID=" + selectedIdCust + ", Name=" + selectedName);
                    customerFound = true;
                    break;
                }
            }

            // If no customer was found, log an error
            if (!customerFound) {
                Log.e(TAG, "No matching customer found for selection: " + selectedInfo);
                selectedIdCust = null;  // Clear selectedIdCust if no matching customer found
            }

            // Set the customer box to show only IDCUST, not IDCUST - NAMECUST
            cust_id_box.setText(selectedIdCust);

            Log.d(TAG, "CUSTID after customer selection: " + selectedIdCust);
        });

        // Set OnClickListener for the button
        btnViewPdf.setOnClickListener(v -> {


            if (customer_grp == null || customer_grp.getText().toString().trim().isEmpty()) {
                Toast.makeText(Outstanding_report_activity.this, "Please select Customer Group from the suggestion", Toast.LENGTH_LONG).show();
                return; // Prevent further action if From Date is not selected
            }

            if (agentNameAutoComplete == null || agentNameAutoComplete.getText().toString().trim().isEmpty()) {
                Toast.makeText(Outstanding_report_activity.this, "Agent Code is mandatory", Toast.LENGTH_LONG).show();
                return; // Prevent further action if From Date is not selected
            }

            if (cust_id_box == null || cust_id_box.getText().toString().trim().isEmpty()) {
                Toast.makeText(Outstanding_report_activity.this, "Please select CustomerId from the suggestion", Toast.LENGTH_LONG).show();
                return; // Prevent further action if From Date is not selected
            }

            if (due_days_box == null || due_days_box.getText().toString().trim().isEmpty()) {
                Toast.makeText(Outstanding_report_activity.this, "Please enter Due Days", Toast.LENGTH_LONG).show();
                return; // Prevent further action if From Date is not selected
            }

            String duedays = due_days_box.getText().toString().trim();
            String cust_grp = customer_grp.getText().toString().trim();
            String custid = cust_id_box.getText().toString().trim();
            //String selectedCompanyName = GlobalData.getInstance().getSelectedCompanyName();
          //  String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
            String agntcode = agentNameAutoComplete.getText().toString().trim();

            RadioGroup radioGroup = findViewById(R.id.radioGroupWithDetail);
            int selectedRadioId = radioGroup.getCheckedRadioButtonId();
            RadioButton selectedRadioButton = findViewById(selectedRadioId);
            String strWithDetail = selectedRadioButton.getText().toString();

         //   String spids = getIntent().getStringExtra("SPID");
            Log.d("fwtching spid", spid);
            String selectedId = getIntent().getStringExtra("selectedOrgId");
            String selectedCompanyName = sharedPreferences.getString("selectedCompanyName", null);

            String pdfUrl = BASE_URL_6 + outstnding_report + "?" +
                    "stcustid=" + custid +
                    "&strovrduedays=" + duedays +
                    "&stragncd=" + agntcode +
                    "&strcugrp=" + cust_grp +
                    "&strcurtype=" + strWithDetail +
                    "&strcompnm=" + selectedCompanyName +
                    "&strdbnm=" + selectedOrgId;

//                    "stcustid=" + "TY01" +
//                    "&strovrduedays=" + "0" +
//                    "&stragncd=" + "0041" +
//                    "&strcugrp=" + "CONSUM" +
//                    "&strcurtype=" + "Functional Currency" +
//                    "&strcompnm=" + "AGARWAL FASTNERS PRIVATE LIMITED" +
//                    "&strdbnm=" + "AGDATA";

            Log.d("URL_DEBUG", "Fetching PDF with URL: " + pdfUrl);
            // PDF URL
           // String pdfUrl = "http://172.16.1.110/WebSalesappApi/api/Reportapi/GetLedgerReportinpdf?strWITHDETAIL=N&strCUIR=AF02&strInvfrmdt=01/01/2024&strInvtodt=01/01/2025&strcompnm=APLTDT&strdbnm=BHI&stragncd=0000";

            try {
                // Create an Intent to open the PDF
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(Uri.parse(pdfUrl), "application/pdf");
                intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(Outstanding_report_activity.this, "Error opening PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        createNotificationChannel();

        customer_grp.setThreshold(1); // Trigger filtering after 1 character

        // FOR CUST GROUP
        // Make sure this exists in your XML layout
        customerGroupsList = new ArrayList<>();
        ArrayAdapter<CustomerGroup> customerGroupAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, customerGroupsList);
        customer_grp.setAdapter(customerGroupAdapter);
        fetchCustomerGroups(customerGroupAdapter);

        // FOR AGENT CODE
       // agentNameAutoComplete = findViewById(R.id.agentNameAutoComplete); // Assuming this is the AutoCompleteTextView
//        agentList = new ArrayList<>();
//        ArrayAdapter<Agent> agentAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, agentList);
//        agentNameAutoComplete.setAdapter(agentAdapter);
//
//        // Handle selection from agent AutoCompleteTextView
//        agentNameAutoComplete.setOnItemClickListener((parent, view, position, id) -> {
//            // Check if the list is empty before proceeding
//            if (agentList.isEmpty()) {
//                Toast.makeText(Outstanding_report_activity.this, "No agents available", Toast.LENGTH_LONG).show();
//                return;
//            }
//
//            // Get the selected agent
//            Agent selectedAgent = (Agent) parent.getItemAtPosition(position);
//            // Store the CODESLSP in the selectedAgentCode variable
//            selectedAgentCode = selectedAgent.getCodeSlsp();
//            // Optionally, show a message or use the selected agent code
//            // Toast.makeText(Outstanding_report_activity.this, "Selected Agent Code: " + selectedAgentCode, Toast.LENGTH_LONG).show();
//        });
//
//        // Add a TextWatcher to filter suggestions as the user types
//        agentNameAutoComplete.addTextChangedListener(new android.text.TextWatcher() {
//            @Override
//            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
//            }
//
//            @Override
//            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
//                // Filter agent list based on input
//                String query = charSequence.toString().trim().toLowerCase();
//                filterAgentSuggestions(query, agentAdapter);
//            }
//
//            @Override
//            public void afterTextChanged(android.text.Editable editable) {
//            }
//        });

       // fetchAgentData();

        // Handle arrow click to close the activity
        arrow.setOnClickListener(v -> finish());

        btn.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("RestrictedApi")
            @Override
            public void onClick(View v) {

                if (customer_grp == null || customer_grp.getText().toString().trim().isEmpty()) {
                    Toast.makeText(Outstanding_report_activity.this, "Please select Customer Group from the suggestion", Toast.LENGTH_LONG).show();
                    return; // Prevent further action if From Date is not selected
                }

                if (agentNameAutoComplete == null || agentNameAutoComplete.getText().toString().trim().isEmpty()) {
                    Toast.makeText(Outstanding_report_activity.this, "Agent Code is mandatory", Toast.LENGTH_LONG).show();
                    return; // Prevent further action if From Date is not selected
                }

                if (cust_id_box == null || cust_id_box.getText().toString().trim().isEmpty()) {
                    Toast.makeText(Outstanding_report_activity.this, "Please select CustomerId from the suggestion", Toast.LENGTH_LONG).show();
                    return; // Prevent further action if From Date is not selected
                }

                if (due_days_box == null || due_days_box.getText().toString().trim().isEmpty()) {
                    Toast.makeText(Outstanding_report_activity.this, "Please enter Due Days", Toast.LENGTH_LONG).show();
                    return; // Prevent further action if From Date is not selected
                }

                // Hide the Button and Show ProgressBar
                Log.d(TAG, "Setting btnFetchPdf visibility to INVISIBLE and ProgressBar invisibility to VISIBLE");
                btn.setVisibility(View.INVISIBLE);  // Make the button invisible
                progressBar.setVisibility(View.VISIBLE);   // Show ProgressBar
                fetchAndSavePdf();
            }
        });


    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            String channelId = "PDF_DOWNLOAD_CHANNEL";
            CharSequence name = "PDF Download Notifications";
            String description = "Notifications for PDF downloads";
            int importance = NotificationManager.IMPORTANCE_HIGH;

            NotificationChannel channel = new NotificationChannel(channelId, name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    @SuppressLint("RestrictedApi")
    private void fetchAndSavePdf() {

        // Show progress bar when fetching PDF
        Log.d(TAG, "Fetching PDF...");

        // Check for network connectivity
        if (!isNetworkConnected()) {
            Toast.makeText(this, "No internet connection", Toast.LENGTH_LONG).show();
            btn.setVisibility(View.VISIBLE);  // Show the button again
            progressBar.setVisibility(View.GONE);  // Hide the ProgressBar
            return;
        }

        AutoCompleteTextView agentNameAutoComplete = findViewById(R.id.agentNameAutoComplete);

        String agntcode = agentNameAutoComplete.getText().toString().trim();
        String duedays = due_days_box.getText().toString().trim();
        String cust_grp = customer_grp.getText().toString().trim();
        String custid = cust_id_box.getText().toString().trim();
       // String selectedCompanyName = GlobalData.getInstance().getSelectedCompanyName();
       // String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();

        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
        String selectedCompanyName = sharedPreferences.getString("selectedCompanyName", null);

        RadioGroup radioGroup = findViewById(R.id.radioGroupWithDetail);
        int selectedRadioId = radioGroup.getCheckedRadioButtonId();
        RadioButton selectedRadioButton = findViewById(selectedRadioId);
        String strWithDetail = selectedRadioButton.getText().toString();

       // String spid = getIntent().getStringExtra("SPID");
        Log.d("fwtching spid", spid);
        String selectedId = getIntent().getStringExtra("selectedOrgId");
        String urlWithParams = BASE_URL_6 + outstnding_report + "?" +
                "stcustid=" + custid +
                "&strovrduedays=" + duedays +
                "&stragncd=" + agntcode +
                "&strcugrp=" + cust_grp +
                "&strcurtype=" + strWithDetail +
                "&strcompnm=" + selectedCompanyName +
                "&strdbnm=" + selectedOrgId;

//                "stcustid=" + "TY01" +
//                "&strovrduedays=" + "0" +
//                "&stragncd=" + "0041" +
//                "&strcugrp=" + "CONSUM" +
//                "&strcurtype=" + "Functional Currency" +
//                "&strcompnm=" + "AGARWAL FASTNERS PRIVATE LIMITED" +
//                "&strdbnm=" + "AGDATA";

//        String urlWithParams = BASE_URL_6 + outstnding_report + "?" +
//                "stcustid=" + "MP05" +
//                "&strovrduedays=" + duedays +
//                "&stragncd=" + "SP0018" +
//                "&strcugrp=" + "RETAIL" +
//                "&strcurtype=" + strWithDetail +
//                "&strcompnm=" + selectedCompanyName +
//                "&strdbnm=" + selectedOrgId;

        // Log the URL to verify
        Log.d("URL_DEBUG", "Fetching PDF with URL: " + urlWithParams);

        // Make the network request
        RequestQueue requestQueue = Volley.newRequestQueue(this);

        ByteRequest byteRequest = new ByteRequest(Request.Method.GET, urlWithParams,
                response -> {
                    Log.d("API_RESPONSE", "PDF received, saving to storage");

                    // Save the PDF to external storage
                    File pdfFile = savePdfToStorage(response);
                    if (pdfFile != null) {
                        openPdf(pdfFile);
                        showNotification(pdfFile.getAbsolutePath());
                        Log.d("NotificationDebug", "showNotification() called with path: " + pdfFile);

                    }

                    // After operation is complete, show the button again and hide the progress bar
                    Log.d(TAG, "Setting btnFetchPdf visibility to VISIBLE and ProgressBar visibility to GONE");
                    btn.setVisibility(View.VISIBLE);  // Show the button again
                    progressBar.setVisibility(View.GONE);    // Hide the ProgressBar

                    clearFormFields();
                },

                error -> {
                    // Improved error handling
                    handleVolleyError(error);

                    // Reset the UI elements after an error
                    Log.d(TAG, "Setting btnFetchPdf visibility to VISIBLE and ProgressBar visibility to GONE due to error");
                    btn.setVisibility(View.VISIBLE);  // Show the button again
                    progressBar.setVisibility(View.GONE);  // Hide the ProgressBar
                }) {

            @Override
            public RetryPolicy getRetryPolicy() {
                int socketTimeout = 600000; // 30 seconds (in milliseconds)
                int maxRetries = 3; // Retry 3 times in total (including the first attempt)
                float backoffMultiplier = 1.0f; // No backoff multiplier (no increase in time between retries)

                return new DefaultRetryPolicy(
                        socketTimeout,            // Socket timeout (in milliseconds)
                        maxRetries,               // Max retries (including the first attempt)
                        backoffMultiplier         // Backoff multiplier
                );
            }
        };

        requestQueue.add(byteRequest);
    }

    private boolean isNetworkConnected() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        return activeNetwork != null && activeNetwork.isConnectedOrConnecting();
    }

    private void handleVolleyError(VolleyError error) {
        if (error.networkResponse != null) {
            int statusCode = error.networkResponse.statusCode;
            String errorMsg = new String(error.networkResponse.data);
            Log.e("API_ERROR", "Error Code: " + statusCode + ", Message: " + errorMsg);

            AlertDialog.Builder builde = new AlertDialog.Builder(Outstanding_report_activity.this);
            builde.setMessage("API_ERROR: Error Code: " + statusCode + ", Message: " + errorMsg) // Concatenate the strings properly
                    .setCancelable(false)  // User cannot dismiss the dialog by tapping outside
                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            // Close the dialog when the user clicks OK
                            dialog.dismiss();
                        }
                    });

// Create and show the alert dialog
            AlertDialog aler = builde.create();
            aler.show();
            btn.setVisibility(View.VISIBLE);  // Show the button again
            progressBar.setVisibility(View.GONE);  // Hide the ProgressBar

            // Handle specific errors
            if (statusCode == 500) {
                // Custom error message for 500 Internal Server Error
                //Toast.makeText(Outstanding_report_activity.this, "Error generating report: Load report failed (500 Internal Server Error).", Toast.LENGTH_LONG).show();
                AlertDialog.Builder builder = new AlertDialog.Builder(Outstanding_report_activity.this);
                builder.setMessage("Error generating report: Load report failed (500 Internal Server Error).") // Close the string properly
                        .setCancelable(false)  // User cannot dismiss the dialog by tapping outside
                        .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int id) {
                                // Close the dialog when the user clicks OK
                                dialog.dismiss();
                            }
                        });

// Create and show the alert dialog
                AlertDialog alert = builder.create();
                alert.show();
                btn.setVisibility(View.VISIBLE);  // Show the button again
                progressBar.setVisibility(View.GONE);  // Hide the ProgressBar
            } else {
                // Display generic error message
               // Toast.makeText(Outstanding_report_activity.this, "Error " + statusCode + ": " + errorMsg, Toast.LENGTH_LONG).show();
                AlertDialog.Builder builder = new AlertDialog.Builder(Outstanding_report_activity.this);
                builder.setMessage("Error " + statusCode + ": " + errorMsg) // Close the string properly
                        .setCancelable(false)  // User cannot dismiss the dialog by tapping outside
                        .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int id) {
                                // Close the dialog when the user clicks OK
                                dialog.dismiss();
                            }
                        });

// Create and show the alert dialog
                AlertDialog alert = builder.create();
                alert.show();
                btn.setVisibility(View.VISIBLE);  // Show the button again
                progressBar.setVisibility(View.GONE);  // Hide the ProgressBar

            }
        } else {
            Log.e("API_ERROR", "Unknown error occurred: " + error.getMessage());
            if (error instanceof TimeoutError) {
                Toast.makeText(Outstanding_report_activity.this, "Request timed out. Please try again.", Toast.LENGTH_LONG).show();
            } else if (error instanceof NoConnectionError) {
                //Toast.makeText(Outstanding_report_activity.this, "No internet connection", Toast.LENGTH_LONG).show();
                AlertDialog.Builder builder = new AlertDialog.Builder(Outstanding_report_activity.this);
                builder.setMessage("No internet connection") // Close the string properly
                        .setCancelable(false)  // User cannot dismiss the dialog by tapping outside
                        .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int id) {
                                // Close the dialog when the user clicks OK
                                dialog.dismiss();
                            }
                        });

// Create and show the alert dialog
                AlertDialog alert = builder.create();
                alert.show();
                btn.setVisibility(View.VISIBLE);  // Show the button again
                progressBar.setVisibility(View.GONE);  // Hide the ProgressBar

            } else {
               // Toast.makeText(Outstanding_report_activity.this, "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                AlertDialog.Builder builder = new AlertDialog.Builder(Outstanding_report_activity.this);
                builder.setMessage("Error: " + error.getMessage()) // Close the string properly
                        .setCancelable(false)  // User cannot dismiss the dialog by tapping outside
                        .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int id) {
                                // Close the dialog when the user clicks OK
                                dialog.dismiss();
                            }
                        });

// Create and show the alert dialog
                AlertDialog alert = builder.create();
                alert.show();
                btn.setVisibility(View.VISIBLE);  // Show the button again
                progressBar.setVisibility(View.GONE);  // Hide the ProgressBar

            }
        }

    }

    @SuppressLint("RestrictedApi")
    private void clearFormFields() {
        // Reset the EditText fields
        customer_grp.setText("");
      //  agentNameAutoComplete.setText("");

        // Reset the AutoCompleteTextView for customer selection
        cust_id_box.setText("");
        due_days_box.setText("");

        // Reset the selected customer ID
        //selectedIdCust = null;

        // Reset the radio button (optional, based on your requirement)
//        RadioGroup radioGroup = findViewById(R.id.radioGroupWithDetail);
//        radioGroup.clearCheck();

        // Optionally reset any other fields as needed
        Log.d(TAG, "Form fields cleared after PDF download");
    }

    private File savePdfToStorage(byte[] pdfData) {
        File pdfFile = null;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // For Android 10 and above, use MediaStore to save PDF
            ContentValues contentValues = new ContentValues();
            contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, "Outstanding_Report_" + System.currentTimeMillis() + ".pdf");
            contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
            contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/OutstandingReports");

            Uri uri = getContentResolver().insert(MediaStore.Files.getContentUri("external"), contentValues);
            try (OutputStream outputStream = getContentResolver().openOutputStream(uri)) {
                if (outputStream != null) {
                    outputStream.write(pdfData);
                    // Successfully saved the PDF, show the toast on the main thread
                    runOnUiThread(() -> {
                        //Toast.makeText(this, "PDF Download successfully!", Toast.LENGTH_LONG).show();
                        AlertDialog.Builder builder = new AlertDialog.Builder(Outstanding_report_activity.this);
                        builder.setMessage("PDF Download successfully in your File Manager") // Close the string properly
                                .setCancelable(false)  // User cannot dismiss the dialog by tapping outside
                                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog, int id) {
                                        // Close the dialog when the user clicks OK
                                        dialog.dismiss();
                                    }
                                });

// Create and show the alert dialog
                        AlertDialog alert = builder.create();
                        alert.show();

                    });
                }
            } catch (IOException e) {
                Log.e("SAVE_PDF_ERROR", "Error saving PDF using MediaStore: " + e.getMessage());
                // Show error message on the main thread
                runOnUiThread(() -> {
                   // Toast.makeText(this, "Error saving the PDF file", Toast.LENGTH_LONG).show();
                    AlertDialog.Builder builder = new AlertDialog.Builder(Outstanding_report_activity.this);
                    builder.setMessage("Error saving the PDF file") // Close the string properly
                            .setCancelable(false)  // User cannot dismiss the dialog by tapping outside
                            .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int id) {
                                    // Close the dialog when the user clicks OK
                                    dialog.dismiss();
                                }
                            });

// Create and show the alert dialog
                    AlertDialog alert = builder.create();
                    alert.show();
                    btn.setVisibility(View.VISIBLE);  // Show the button again
                    progressBar.setVisibility(View.GONE);  // Hide the ProgressBar

                });
            }

            // Notify the system about the new file
            sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, Uri.parse(uri.toString())));

        } else {
            // For Android 9 and below, use traditional file API
            File directory = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "LedgerReports");
            if (!directory.exists()) {
                if (!directory.mkdirs()) {
                   // Toast.makeText(this, "Failed to create directory for saving PDF", Toast.LENGTH_LONG).show();
                    AlertDialog.Builder builder = new AlertDialog.Builder(Outstanding_report_activity.this);
                    builder.setMessage("Failed to create directory for saving PDF") // Close the string properly
                            .setCancelable(false)  // User cannot dismiss the dialog by tapping outside
                            .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int id) {
                                    // Close the dialog when the user clicks OK
                                    dialog.dismiss();
                                }
                            });

// Create and show the alert dialog
                    AlertDialog alert = builder.create();
                    alert.show();
                    btn.setVisibility(View.VISIBLE);  // Show the button again
                    progressBar.setVisibility(View.GONE);  // Hide the ProgressBar

                    return null;
                }
            }

            String fileName = "Outstanding_Report_" + System.currentTimeMillis() + ".pdf";
            pdfFile = new File(directory, fileName);

            try (FileOutputStream fos = new FileOutputStream(pdfFile)) {
                fos.write(pdfData);
                // Successfully saved the PDF, show the toast on the main thread
                runOnUiThread(() -> {
                   // Toast.makeText(this, "PDF saved as " + fileName, Toast.LENGTH_LONG).show();
                    AlertDialog.Builder builder = new AlertDialog.Builder(Outstanding_report_activity.this);
                    builder.setMessage("PDF saved as " + fileName) // Close the string properly
                            .setCancelable(false)  // User cannot dismiss the dialog by tapping outside
                            .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int id) {
                                    // Close the dialog when the user clicks OK
                                    dialog.dismiss();
                                }
                            });

// Create and show the alert dialog
                    AlertDialog alert = builder.create();
                    alert.show();

                });
                sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, Uri.fromFile(pdfFile)));
            } catch (IOException e) {
                Log.e("SAVE_PDF_ERROR", "Error saving PDF: " + e.getMessage());
                AlertDialog.Builder builder = new AlertDialog.Builder(Outstanding_report_activity.this);
                builder.setMessage("Error saving PDF: " + e.getMessage()) // Close the string properly
                        .setCancelable(false)  // User cannot dismiss the dialog by tapping outside
                        .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int id) {
                                // Close the dialog when the user clicks OK
                                dialog.dismiss();
                            }
                        });

// Create and show the alert dialog
                AlertDialog alert = builder.create();
                alert.show();
                btn.setVisibility(View.VISIBLE);  // Show the button again
                progressBar.setVisibility(View.GONE);  // Hide the ProgressBar

                // Show error message on the main thread
                runOnUiThread(() -> {
                    //Toast.makeText(this, "Error saving the PDF file", Toast.LENGTH_LONG).show();
                    AlertDialog.Builder builders = new AlertDialog.Builder(Outstanding_report_activity.this);
                    builders.setMessage("Error saving the PDF file") // Close the string properly
                            .setCancelable(false)  // User cannot dismiss the dialog by tapping outside
                            .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int id) {
                                    // Close the dialog when the user clicks OK
                                    dialog.dismiss();
                                }
                            });

// Create and show the alert dialog
                    AlertDialog alerts = builders.create();
                    alerts.show();
                    btn.setVisibility(View.VISIBLE);  // Show the button again
                    progressBar.setVisibility(View.GONE);  // Hide the ProgressBar

                });
            }
        }

        return pdfFile;
    }

    private void openPdf(File pdfFile) {
        try {
            Uri pdfUri = FileProvider.getUriForFile(this, "com.example.salesperson.fileprovider", pdfFile);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(pdfUri, "application/pdf");
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_GRANT_READ_URI_PERMISSION);

            // Check if an app is available to handle the Intent
            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
              //  Toast.makeText(this, "No app available to view PDF files.", Toast.LENGTH_LONG).show();
                AlertDialog.Builder builder = new AlertDialog.Builder(Outstanding_report_activity.this);
                builder.setMessage("No app available to view PDF files.") // Close the string properly
                        .setCancelable(false)  // User cannot dismiss the dialog by tapping outside
                        .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int id) {
                                // Close the dialog when the user clicks OK
                                dialog.dismiss();
                            }
                        });

// Create and show the alert dialog
                AlertDialog alert = builder.create();
                alert.show();
                btn.setVisibility(View.VISIBLE);  // Show the button again
                progressBar.setVisibility(View.GONE);  // Hide the ProgressBar
            }
        } catch (ActivityNotFoundException e) {
            Log.e("OPEN_PDF_ERROR", "No application found to open PDF: " + e.getMessage());
           // Toast.makeText(this, "Unable to open the PDF file. Install a PDF viewer.", Toast.LENGTH_LONG).show();
            AlertDialog.Builder builder = new AlertDialog.Builder(Outstanding_report_activity.this);
            builder.setMessage("Unable to open the PDF file. Install a PDF viewer.") // Close the string properly
                    .setCancelable(false)  // User cannot dismiss the dialog by tapping outside
                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            // Close the dialog when the user clicks OK
                            dialog.dismiss();
                        }
                    });

// Create and show the alert dialog
            AlertDialog alert = builder.create();
            alert.show();
            btn.setVisibility(View.VISIBLE);  // Show the button again
            progressBar.setVisibility(View.GONE);  // Hide the ProgressBar

        } catch (Exception e) {
            Log.e("OPEN_PDF_ERROR", "Error opening PDF: " + e.getMessage());
            btn.setVisibility(View.VISIBLE);  // Show the button again
            progressBar.setVisibility(View.GONE);  // Hide the ProgressBar
        }
    }

    private void showNotification(String pdfFilePath) {
        // Create an Intent to open the PDF
        File pdfFile = new File(pdfFilePath);
        Uri pdfUri = FileProvider.getUriForFile(this, "com.example.salesperson.fileprovider", pdfFile);

        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(pdfUri, "application/pdf");
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_GRANT_READ_URI_PERMISSION);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Create the notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "PDF_DOWNLOAD_CHANNEL")
                .setSmallIcon(R.drawable.download) // Replace with your app's icon
                .setContentTitle("PDF Downloaded")
                .setContentText("Tap to open the downloaded PDF")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true); // Dismiss notification on click

        // Show the notification
        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        notificationManager.notify(1, builder.build());
    }


//    private void showNotification(String pdfFilePath) {
//        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
//
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//            NotificationChannel channel = new NotificationChannel(
//                    CHANNEL_ID,
//                    "Outstanding Report Notifications",
//                    NotificationManager.IMPORTANCE_DEFAULT
//            );
//            channel.setDescription("Notifications for downloaded Outstanding Reports");
//            notificationManager.createNotificationChannel(channel);
//        }
//
//        File pdfFile = new File(pdfFilePath);
//        Uri pdfUri = FileProvider.getUriForFile(this, "com.example.salesperson.fileprovider", pdfFile);
//        Intent intent = new Intent(Intent.ACTION_VIEW);
//        intent.setDataAndType(pdfUri, "application/pdf");
//        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_GRANT_READ_URI_PERMISSION);
//
//        PendingIntent pendingIntent = PendingIntent.getActivity(
//                this,
//                0,
//                intent,
//                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
//        );
//
//        Notification notification = new Notification.Builder(this, CHANNEL_ID)
//                .setContentTitle("Outstanding Report Downloaded")
//                .setContentText("Tap to open the PDF")
//                .setSmallIcon(R.drawable.download)
//                .setContentIntent(pendingIntent)
//                .setAutoCancel(true)
//                .build();
//
//        notificationManager.notify(1, notification);
//    }

    @SuppressLint("RestrictedApi")
    private void fetchCustomerSuggestions(String spid) {

        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
      //  String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);

       // String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
        String selectedId = getIntent().getStringExtra("selectedOrgId");
        String url = ApiConstants.BASE_URL_6 + ApiConstants.GET_CUSTOMERS_PAYMENT + "?strdbnm=" + selectedOrgId;

        Log.d(TAG, "Fetching customer data with selectedOrgId: " + selectedOrgId);

        @SuppressLint("RestrictedApi") JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET, url, null,
                response -> {
                    names.clear();
                    customerList.clear();
                    Log.d(TAG, "fetchCustomerData: API response received");

                    try {
                        // Parse the response
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject customerObject = response.getJSONObject(i);
                            String idCust = customerObject.getString("IDCUST").trim();
                            String nameCust = customerObject.getString("NAMECUST").trim();

                            // Extract the five CODESLSP fields
//                            String codeSlsp1 = customerObject.getString("CODESLSP1").trim();
//                            String codeSlsp2 = customerObject.getString("CODESLSP2").trim();
//                            String codeSlsp3 = customerObject.getString("CODESLSP3").trim();
//                            String codeSlsp4 = customerObject.getString("CODESLSP4").trim();
//                            String codeSlsp5 = customerObject.getString("CODESLSP5").trim();
//
//                            // Check if the spid matches any of the CODESLSP fields
//                            if (spid.equals(codeSlsp1) || spid.equals(codeSlsp2) || spid.equals(codeSlsp3)
//                                    || spid.equals(codeSlsp4) || spid.equals(codeSlsp5)) {
                     //   }
                                // Combine IDCUST and NAMECUST for display in the dropdown
                                String displayText = idCust + " - " + nameCust;
////
////                                // Store the customer data
                                CashEntry_GET customer = new CashEntry_GET(idCust, nameCust);
                                customerList.add(customer);
                                names.add(displayText);
                        }

                        // Update the UI with the fetched data
                        runOnUiThread(() -> nameAdapter.notifyDataSetChanged());
                       // enableUserInteractions();

                    } catch (JSONException e) {
                        e.printStackTrace();
                        runOnUiThread(() -> {
                            Toast.makeText(Outstanding_report_activity.this, "Error parsing customer data", Toast.LENGTH_LONG).show();
                            //enableUserInteractions();
                        });
                    }
                },
                error -> {
                    Log.e(TAG, "fetchCustomerData: Error fetching data", error);
                    runOnUiThread(() -> {
                        Toast.makeText(Outstanding_report_activity.this, "Error fetching customer data", Toast.LENGTH_LONG).show();

                    });
                }
        ) {
            @Override
            public RetryPolicy getRetryPolicy() {
                return new DefaultRetryPolicy(
                        60000, // Timeout in milliseconds
                        DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                        DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);
            }
        };

        // Add the request to the request queue
        requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(jsonArrayRequest);
    }

    private void fetchAgentData() {
        String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
        String selectedId = getIntent().getStringExtra("selectedOrgId");
        //String url = "http://172.16.1.110/WebSalesappApi/api/reportapi/GETPENDORD?strdbnm=APLTDT";
        String url = BASE_URL_6 + ApiConstants.fetch_agent + "?strdbnm=" + selectedId;
        //String url = "http://114.143.151.6:1100/WebSalesappApi/api/reportapi/GETAGENTALL?strdbnm=APLTDT";

        // Create the request to fetch the agents
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        agentList = new ArrayList<>();

                        try {
                            // Parse the response and create Agent objects
                            for (int i = 0; i < response.length(); i++) {
                                String codeSlsp = response.getJSONObject(i).getString("CODESLSP");
                                String nameEmpl = response.getJSONObject(i).getString("NAMEEMPL");

                                // Create an Agent object and add it to the list
                                agentList.add(new Agent(codeSlsp, nameEmpl));
                            }

                            // Set up the AutoCompleteTextView adapter with the agent list
                            setUpAutoCompleteTextView();

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(Outstanding_report_activity.this, "Error parsing response", Toast.LENGTH_LONG).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        if (error instanceof com.android.volley.NetworkError || error instanceof com.android.volley.NoConnectionError) {
                            Toast.makeText(Outstanding_report_activity.this, "Network Error!", Toast.LENGTH_LONG).show();
                        } else if (error instanceof com.android.volley.ServerError) {
                            Toast.makeText(Outstanding_report_activity.this, "Server Error!", Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(Outstanding_report_activity.this, "Unknown Error!", Toast.LENGTH_LONG).show();
                        }
                    }
                });

        // Set timeout for the request
        jsonArrayRequest.setRetryPolicy(new DefaultRetryPolicy(
                50000, // Timeout in milliseconds
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Add the request to the queue
        Volley.newRequestQueue(this).add(jsonArrayRequest);
    }

    private void setUpAutoCompleteTextView() {
        // Initialize the filtered list as a copy of the original agent list
        filteredAgentList = new ArrayList<>(agentList);

        // Create an ArrayAdapter to handle the Agent objects
        ArrayAdapter<Agent> agentArrayAdapter = new ArrayAdapter<Agent>(this, android.R.layout.simple_dropdown_item_1line, filteredAgentList) {
            @Override
            public Filter getFilter() {
                return new Filter() {
                    @Override
                    protected FilterResults performFiltering(CharSequence constraint) {
                        FilterResults filterResults = new FilterResults();

                        // If there is no input, show all agents
                        if (constraint == null || constraint.length() == 0) {
                            filterResults.values = agentList;
                            filterResults.count = agentList.size();
                        } else {
                            List<Agent> filteredList = new ArrayList<>();

                            // Loop through the agent list and add matching agents
                            for (Agent agent : agentList) {
                                if (agent.getNameEmpl().toLowerCase().contains(constraint.toString().toLowerCase())) {
                                    filteredList.add(agent);
                                }
                            }

                            filterResults.values = filteredList;
                            filterResults.count = filteredList.size();
                        }
                        return filterResults;
                    }

                    @Override
                    protected void publishResults(CharSequence constraint, FilterResults results) {
                        // Update the adapter with the filtered list
                        if (results != null && results.count > 0) {
                            filteredAgentList.clear();
                            filteredAgentList.addAll((List<Agent>) results.values);
                            notifyDataSetChanged();
                        } else {
                            notifyDataSetInvalidated();
                        }
                    }
                };
            }
        };

        // Set the adapter to the AutoCompleteTextView
//        agentNameAutoComplete.setAdapter(agentArrayAdapter);
//
//        // Set the threshold for displaying suggestions (1 character)
//        agentNameAutoComplete.setThreshold(1);
//
//        // Handle item selection
//        agentNameAutoComplete.setOnItemClickListener((parent, view, position, id) -> {
//            // When an item is selected, do something with the selected agent
//            Agent selectedAgent = (Agent) parent.getItemAtPosition(position);
//            Toast.makeText(Outstanding_report_activity.this, "Selected: " + selectedAgent.getNameEmpl(), Toast.LENGTH_LONG).show();
//        });
    }
    private void fetchCustomerGroups(final ArrayAdapter<CustomerGroup> customerGroupAdapter) {

        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
      //  String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
        String selectedId = getIntent().getStringExtra("selectedOrgId");
        // API URL for customer groups
       // String apiUrl = "http://172.16.1.110/WebSalesappApi/api/reportapi/GETCUSTGRPLIST?strdbnm=AGDATA";
        String url = BASE_URL_6 + ApiConstants.get_cust_grp + "?strdbnm=" + selectedOrgId;

        Log.d("customer group fetching","group fetching" + url);

        // Create a JsonArrayRequest to fetch the data from the API
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        try {
                            // Clear the previous data in the list
                            customerGroupsList.clear();

                            // Loop through the response and extract 'idgrp' and 'grpnm'
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject jsonObject = response.getJSONObject(i);
                                String idgrp = jsonObject.getString("idgrp").trim();
                                String grpnm = jsonObject.getString("grpnm").trim();

                                // Create a CustomerGroup object and add it to the list
                                customerGroupsList.add(new CustomerGroup(idgrp, grpnm));
                            }

                            // Notify the adapter that the data has changed
                            customerGroupAdapter.notifyDataSetChanged();

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(Outstanding_report_activity.this, "Error parsing response", Toast.LENGTH_LONG).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Handle error if request fails
                        Toast.makeText(Outstanding_report_activity.this, "Error fetching data", Toast.LENGTH_LONG).show();
                    }
                });

        // Add the request to the Volley request queue
        Volley.newRequestQueue(this).add(jsonArrayRequest);
    }

//    private void filterAgentSuggestions(String query, ArrayAdapter<Agent> agentAdapter) {
//        List<Agent> filteredList = new ArrayList<>();
//
//        // Loop through the agent list and filter based on both CODESLSP and NAMEEMPL
//        for (Agent agent : agentList) {
//            // Convert both CODESLSP and NAMEEMPL to lowercase for case-insensitive matching
//            if (agent.getCodeSlsp().toLowerCase().contains(query) ||
//                    agent.getNameEmpl().toLowerCase().contains(query)) {
//                filteredList.add(agent);
//            }
//        }
//
//        // Clear the adapter and update with the filtered list
//        agentAdapter.clear();
//        agentAdapter.addAll(filteredList);
//        agentAdapter.notifyDataSetChanged();
//    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();

        Intent intent = getIntent();

        // Retrieve the menuItems list
        menuItems = intent.getParcelableArrayListExtra("menuItems");
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
        String selectedCompanyName = sharedPreferences.getString("selectedCompanyName", null);

      //  String token = getIntent().getStringExtra("TOKEN");
      //  String spid = getIntent().getStringExtra("SPID");
        //ArrayList<MenuItem> menuItems = getIntent().getParcelableArrayListExtra("menuItems");
        Set<String> availableModules = (Set<String>) getIntent().getSerializableExtra("AVAILABLE_MODULES");

        // When back is pressed, navigate to MainActivity and pass availableModules
        Intent mainIntent = new Intent(getApplicationContext(), Main_Menu.class);

        mainIntent.putExtra("TOKEN", token);
        mainIntent.putExtra("SPID", spid);
        mainIntent.putExtra("selectedOrgId", selectedOrgId);
        mainIntent.putExtra("selectedCompanyName", selectedCompanyName);

        mainIntent.putParcelableArrayListExtra("menuItems", menuItems);
        if (availableModules != null) {
            mainIntent.putExtra("AVAILABLE_MODULES", new HashSet<>(availableModules));
        }

        // Start MainActivity
        startActivity(mainIntent);
        finish();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED &&
                    grantResults[1] == PackageManager.PERMISSION_GRANTED) {
                // Permissions granted, continue with the PDF download
                fetchAndSavePdf();  // Retry fetching the PDF
            } else {
                // Permissions denied
                Toast.makeText(this, "Permission denied. Cannot save PDF.", Toast.LENGTH_LONG).show();
            }
        }
    }
}


//GetItemStockinpdf
//
//
//http://localhost:63539/api/Reportapi/GetItemStockinpdf?frmitemno=00000&toitemno=zzzzz&strloc=P&strcompnm=APL TECHNO&strdbnm=APLTDT
//
//
//http://localhost:63539/api/Reportapi/GetSelectedItemStock?frmitemno=00000&toitemno=zzzzz&strloc=M&strdbnm=APLTDT