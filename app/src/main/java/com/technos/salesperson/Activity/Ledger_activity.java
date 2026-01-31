package com.technos.salesperson.Activity;

import static com.airbnb.lottie.L.TAG;
import static com.technos.salesperson.Adapter.ApiConstants.BASE_URL_6;
import static com.technos.salesperson.Adapter.ApiConstants.ledger_report;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.Notification;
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
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.FileProvider;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.RetryPolicy;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.technos.salesperson.Adapter.ApiConstants;
import com.technos.salesperson.Adapter.ByteRequest;
import com.technos.salesperson.Adapter.CashEntry_GET;
import com.technos.salesperson.Adapter.GlobalData;
import com.technos.salesperson.Adapter.MenuItem;
import com.technos.salesperson.Adapter.MyExceptionHandler;
import com.technos.salesperson.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class Ledger_activity extends BaseActivity {

    //private static final String API_URL = "http://172.16.1.110/WebAplAllApiWithReport/api/Reportapi/GetLedgerReportinpdf";
    private static final String CHANNEL_ID = "ledger_report_channel";
    private static final int PERMISSION_REQUEST_CODE = 123;  // Define the permission request code
    private EditText etStartDate, etEndDate;
    private ArrayAdapter<String> nameAdapter;
    private List<String> names = new ArrayList<>();
    private View overlayView;
    private RequestQueue requestQueue;
    private String strInvfrmdt, strInvtodt;
    private AutoCompleteTextView customerBox,agentNameAutoComplete;
    private ArrayAdapter<String> adapters;
    private List<String> customerName = new ArrayList<>();
    private String selectedIdCust;
    String selectedName;
    private List<CashEntry_GET> customerList;
    private Button btnFetchPdf,btnViewPdf;
    private ProgressBar progressBar;  // Declare the ProgressBar
    private ImageView arrow;
    private File pdfFile;
    private ArrayList<MenuItem> menuItems;

    @SuppressLint({"MissingInflatedId", "RestrictedApi"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ledger);

        Thread.setDefaultUncaughtExceptionHandler(new MyExceptionHandler(this));

        menuItems = getIntent().getParcelableArrayListExtra("menuItems");

        btnFetchPdf = findViewById(R.id.btn);
        etStartDate = findViewById(R.id.etStartDate);
        etEndDate = findViewById(R.id.etEndDate);
        customerBox = findViewById(R.id.customer_box);
        progressBar = findViewById(R.id.progressBar);
       // agentNameAutoComplete = findViewById(R.id.agentNameAutoComplete);
        arrow = findViewById(R.id.arrow);
        btnViewPdf = findViewById(R.id.btnViewPdf);

        AutoCompleteTextView agentNameAutoComplete = findViewById(R.id.agentNameAutoComplete);

        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);

        // Get the 'SPID' value from the Intent
       // String spid = getIntent().getStringExtra("SPID");

// Set the SPID value in the AutoCompleteTextView
        if (spid != null) {
            agentNameAutoComplete.setText(spid);
        }

        btnViewPdf.setOnClickListener(v -> {

            if (etStartDate == null || etStartDate.getText().toString().trim().isEmpty()) {
                Toast.makeText(Ledger_activity.this, "Please select From Date", Toast.LENGTH_LONG).show();
                return; // Prevent further action if From Date is not selected
            }

            if (etEndDate == null || etEndDate.getText().toString().trim().isEmpty()) {
                Toast.makeText(Ledger_activity.this, "Please select To Date", Toast.LENGTH_LONG).show();
                return; // Prevent further action if Start Date is not selected
            }

            if (customerBox == null || customerBox.getText().toString().trim().isEmpty()){
                Toast.makeText(Ledger_activity.this, "Please select a customer name from the suggestion", Toast.LENGTH_LONG).show();
                return; // Prevent fetching PDF if no customer is selected
            }

            if (agentNameAutoComplete == null || agentNameAutoComplete.getText().toString().trim().isEmpty()) {
                Toast.makeText(Ledger_activity.this, "Agent Code is mandatory", Toast.LENGTH_LONG).show();
                return; // Prevent further action if From Date is not selected
            }

         //   String selectedCompanyName = GlobalData.getInstance().getSelectedCompanyName();
            //String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
            String agntcode = agentNameAutoComplete.getText().toString().trim();
            String custid = customerBox.getText().toString().trim();
           // String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);

            RadioGroup radioGroup = findViewById(R.id.radioGroupWithDetail);
            int selectedRadioId = radioGroup.getCheckedRadioButtonId();
            RadioButton selectedRadioButton = findViewById(selectedRadioId);
            String strWithDetail = selectedRadioButton.getText().toString(); // "Y" or "N"
            String selectedId = getIntent().getStringExtra("selectedOrgId");
            String selectedCompanyName = getIntent().getStringExtra("selectedCompanyName");
            // PDF URL
         //   String pdfUrl = "http://172.16.1.110/WebSalesappApi/api/Reportapi/GetLedgerReportinpdf?strWITHDETAIL=N&strCUIR=AF02&strInvfrmdt=01/01/2024&strInvtodt=01/01/2025&strcompnm=APLTDT&strdbnm=BHI&stragncd=0000";

            String pdfUrl = BASE_URL_6 + ledger_report + "?" +
                    "strWITHDETAIL=" + strWithDetail +
                    "&strCUIR=" + custid +
                    "&strInvfrmdt=" + strInvfrmdt +
                    "&strInvtodt=" + strInvtodt +
                    "&stragncd=" + agntcode +
                    "&strcompnm=" + selectedCompanyName +
                    "&strdbnm=" + selectedOrgId;

            Log.i("PDF_URL", "Generated PDF URL: " + pdfUrl);

            // Error log example (if you wanted to log an error)
            Log.e("PDF_URL", "Error generating PDF URL!" + pdfUrl);

            try {
                // Create an Intent to open the PDF
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(Uri.parse(pdfUrl), "application/pdf");
                intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(Ledger_activity.this, "Error opening PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        setDefaultDate(etStartDate, true);  // true for Start Date
        setDefaultDate(etEndDate, false);   // false for End Date

// Log the value to verify it's being passed correctly
        Log.d("Fetching SPID", spid);

// Find the AutoCompleteTextView by its ID

        arrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        customerList = new ArrayList<>();

        // Create an ArrayAdapter for the customer suggestions
        nameAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, names);
        customerBox.setAdapter(nameAdapter);
        customerBox.setThreshold(1);  // Start suggesting after 1 character

        fetchCustomerSuggestions(spid);

        // Show a toast indicating that data is being fetched
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("Fetching customer data, please wait...")
                .setCancelable(false) // User cannot dismiss the dialog by tapping outside of it
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        // This will close the dialog when the user clicks OK
                        dialog.dismiss();
                    }
                });

        // Show the AlertDialog
        AlertDialog alert = builder.create();
        alert.show();

        customerBox.setOnItemClickListener((parent, view, position, id) -> {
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
            customerBox.setText(selectedIdCust);

            Log.d(TAG, "CUSTID after customer selection: " + selectedIdCust);
        });


        etStartDate.setOnClickListener(v -> showDatePickerDialog(true));
        etEndDate.setOnClickListener(v -> showDatePickerDialog(false));

       // btnFetchPdf.setOnClickListener(v -> fetchAndSavePdf());

        btnFetchPdf.setOnClickListener(v -> {
            // Validate if "From Date", "To Date", and "Customer" are selected
            if (etStartDate == null || etStartDate.getText().toString().trim().isEmpty()) {
                Toast.makeText(Ledger_activity.this, "Please select From Date", Toast.LENGTH_LONG).show();
                return; // Prevent further action if From Date is not selected
            }

            if (etEndDate == null || etEndDate.getText().toString().trim().isEmpty()) {
                Toast.makeText(Ledger_activity.this, "Please select To Date", Toast.LENGTH_LONG).show();
                return; // Prevent further action if Start Date is not selected
            }

            if (customerBox == null || customerBox.getText().toString().trim().isEmpty()){
                Toast.makeText(Ledger_activity.this, "Please select a customer name from the suggestion", Toast.LENGTH_LONG).show();
                return; // Prevent fetching PDF if no customer is selected
            }

            if (agentNameAutoComplete == null || agentNameAutoComplete.getText().toString().trim().isEmpty()) {
                Toast.makeText(Ledger_activity.this, "Agent Code is mandatory", Toast.LENGTH_LONG).show();
                return; // Prevent further action if From Date is not selected
            }

            // Hide the Button and Show ProgressBar
            Log.d(TAG, "Setting btnFetchPdf visibility to INVISIBLE and ProgressBar visibility to VISIBLE");
            btnFetchPdf.setVisibility(View.INVISIBLE);  // Make the button invisible
            progressBar.setVisibility(View.VISIBLE);   // Show ProgressBar

            // Proceed with fetching the PDF (after validation)
            fetchAndSavePdf();
        });

    }

    private void disableUserInteractions() {
        // If the overlay already exists, don't add another one
        if (overlayView == null) {
            // Create a new view that covers the entire screen to block user interaction
            overlayView = new View(this);
            overlayView.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            overlayView.setBackgroundColor(Color.parseColor("#80000000")); // Semi-transparent black

            // This will block all touches
            overlayView.setOnTouchListener((v, event) -> true);  // Consume touch events to prevent any interaction

            // Add the overlay view to the root view (it covers the entire screen)
            ViewGroup rootView = findViewById(android.R.id.content); // Get the root view of the activity
            if (rootView != null) {
                rootView.addView(overlayView); // Add overlay to the root view
            }
        }
    }

    private void setDefaultDate(EditText editText, boolean isStartDate) {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        String currentDate = sdf.format(calendar.getTime());
        editText.setText(currentDate);

        // Initialize the dates when the activity is first created
        if (isStartDate) {
            strInvfrmdt = currentDate;  // Set default start date
        } else {
            strInvtodt = currentDate;  // Set default end date
        }
    }

    private void showDatePickerDialog(boolean isStartDate) {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year1, month1, dayOfMonth1) -> {
            // Format the selected date
            Calendar selectedDate = Calendar.getInstance();
            selectedDate.set(year1, month1, dayOfMonth1);

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            String formattedDate = sdf.format(selectedDate.getTime());

            if (isStartDate) {
                etStartDate.setText(formattedDate);
                strInvfrmdt = formattedDate;  // Update the start date
            } else {
                etEndDate.setText(formattedDate);
                strInvtodt = formattedDate;  // Update the end date
            }
        }, year, month, dayOfMonth);

        // Show the DatePickerDialog
        datePickerDialog.show();
    }

    @SuppressLint("RestrictedApi")
    private void fetchCustomerSuggestions(String spid) {
        disableUserInteractions();

        String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
        String selectedId = getIntent().getStringExtra("selectedOrgId");
        String url = ApiConstants.BASE_URL_6 + ApiConstants.GET_CUSTOMERS_PAYMENT + "?strdbnm=" + selectedId;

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
//
//                                // Combine IDCUST and NAMECUST for display in the dropdown
                                String displayText = idCust + " - " + nameCust;
//
//                                // Store the customer data
                                CashEntry_GET customer = new CashEntry_GET(idCust, nameCust);
                                customerList.add(customer);
                                names.add(displayText);
//
//                            }
                        }

                        // Update the UI once all data has been processed
                        runOnUiThread(() -> {
                            nameAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, names);
                            customerBox.setAdapter(nameAdapter);
                            Log.d(TAG, "fetchCustomerData: Data set successfully");

                            // Re-enable UI interactions after the API is done
                            enableUserInteractions();
                        });


                    } catch (JSONException e) {
                        e.printStackTrace();
                        runOnUiThread(() -> {
                            Toast.makeText(Ledger_activity.this, "Error parsing customer data", Toast.LENGTH_LONG).show();
                            enableUserInteractions();
                        });
                    }
                },
                error -> {
                    Log.e(TAG, "fetchCustomerData: Error fetching data", error);
                    runOnUiThread(() -> {
                        Toast.makeText(Ledger_activity.this, "Error fetching customer data", Toast.LENGTH_LONG).show();
                        enableUserInteractions();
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

    private void enableUserInteractions() {
        // Remove the overlay view from the layout to allow user interaction again
        if (overlayView != null) {
            ((ViewGroup) findViewById(android.R.id.content)).removeView(overlayView);
            overlayView = null;  // Reset the reference to null to indicate the overlay is removed
        }
    }

    @SuppressLint("RestrictedApi")
    private void fetchAndSavePdf() {
        // Show progress bar when fetching PDF
        Log.d(TAG, "Fetching PDF...");
        progressBar.setVisibility(View.VISIBLE);  // Ensure the ProgressBar is shown during network request

        AutoCompleteTextView agentNameAutoComplete = findViewById(R.id.agentNameAutoComplete);

        //String selectedCompanyName = GlobalData.getInstance().getSelectedCompanyName();
        //String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
        String agntcode = agentNameAutoComplete.getText().toString().trim();
        String custid = customerBox.getText().toString().trim();

        RadioGroup radioGroup = findViewById(R.id.radioGroupWithDetail);
        int selectedRadioId = radioGroup.getCheckedRadioButtonId();
        RadioButton selectedRadioButton = findViewById(selectedRadioId);
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
        String selectedCompanyName = sharedPreferences.getString("selectedCompanyName", null);
        String strWithDetail = selectedRadioButton.getText().toString(); // "Y" or "N"

//        String urlWithParams = "http://114.143.151.6:1100/WebAplAllApiWithReport/api/Reportapi/GetLedgerReportinpdf?" +
//                "strWITHDETAIL=" + strWithDetail +
//                "&strCUIR=" + selectedIdCust +
//                "&strInvfrmdt=" + strInvfrmdt +
//                "&strInvtodt=" + strInvtodt +
//                "&strcompnm=B H STEEL INDUSTRIES" +
//                "&strdbnm=BHI";
        //String selectedId = getIntent().getStringExtra("selectedOrgId");
        String urlWithParams = BASE_URL_6 + ledger_report + "?" +
                "strWITHDETAIL=" + strWithDetail +
                "&strCUIR=" + custid +
                "&strInvfrmdt=" + strInvfrmdt +
                "&strInvtodt=" + strInvtodt +
                "&stragncd=" + agntcode +
                "&strcompnm=" + selectedCompanyName +
                "&strdbnm=" + selectedOrgId;

        Log.d("API_URL", "Fetching PDF with URL: " + urlWithParams);

        RequestQueue requestQueue = Volley.newRequestQueue(this);

        ByteRequest byteRequest = new ByteRequest(Request.Method.GET, urlWithParams,
                response -> {
                    Log.d("API_RESPONSE", "PDF received, saving to storage");

                    // Save the PDF to external storage
                    File pdfFile = savePdfToStorage(response);
                    if (pdfFile != null) {
                        openPdf(pdfFile);
                        showNotification(pdfFile.getAbsolutePath());
                    }

                    // After operation is complete, show the button again and hide the progress bar
                    Log.d(TAG, "Setting btnFetchPdf visibility to VISIBLE and ProgressBar visibility to GONE");
                    btnFetchPdf.setVisibility(View.VISIBLE);  // Show the button again
                    progressBar.setVisibility(View.GONE);    // Hide the ProgressBar

                    clearFormFields();
                },

                error -> {
                    if (error.networkResponse != null) {
                        int statusCode = error.networkResponse.statusCode;
                        String errorMsg = new String(error.networkResponse.data);
                        Log.e("API_ERROR", "Error Code: " + statusCode + ", Message: " + errorMsg);
                        //Toast.makeText(Ledger_activity.this, "Error " + statusCode + ": " + errorMsg, Toast.LENGTH_LONG).show();
                        AlertDialog.Builder builde = new AlertDialog.Builder(Ledger_activity.this);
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
                        btnFetchPdf.setVisibility(View.VISIBLE);  // Show the button again
                        progressBar.setVisibility(View.GONE);     // Hide the ProgressBar

                    } else {
                        Log.e("API_ERROR", "Unknown error occurred", error);
                        //Toast.makeText(Ledger_activity.this, "Unknown error occurred", Toast.LENGTH_LONG).show();
                        AlertDialog.Builder builde = new AlertDialog.Builder(Ledger_activity.this);
                        builde.setMessage("Unknown error occurred") // Concatenate the strings properly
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
                        btnFetchPdf.setVisibility(View.VISIBLE);  // Show the button again
                        progressBar.setVisibility(View.GONE);     // Hide the ProgressBar

                    }

                    // In case of an error, show the button again and hide the progress bar
                    Log.d(TAG, "Setting btnFetchPdf visibility to VISIBLE and ProgressBar visibility to GONE due to error");
                    btnFetchPdf.setVisibility(View.VISIBLE);  // Show the button again
                    progressBar.setVisibility(View.GONE);     // Hide the ProgressBar
                });

        byteRequest.setRetryPolicy(new DefaultRetryPolicy(
                300000, // Timeout in milliseconds (e.g., 30 seconds)
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES, // Number of retries
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); // Backoff multiplier

        requestQueue.add(byteRequest);
    }

    @SuppressLint("RestrictedApi")
    private void clearFormFields() {
        // Reset the EditText fields

       // etStartDate.setText("");
       // etEndDate.setText("");

        // Reset the AutoCompleteTextView for customer selection
        customerBox.setText("");

        // Reset the selected customer ID
        selectedIdCust = null;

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
            contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, "Ledger_Report_" + System.currentTimeMillis() + ".pdf");
            contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
            contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/LedgerReports");

            Uri uri = getContentResolver().insert(MediaStore.Files.getContentUri("external"), contentValues);
            try (OutputStream outputStream = getContentResolver().openOutputStream(uri)) {
                if (outputStream != null) {
                    outputStream.write(pdfData);
                    // Successfully saved the PDF, show the toast on the main thread
                    runOnUiThread(() -> {
                        //Toast.makeText(this, "PDF Download successfully!", Toast.LENGTH_LONG).show();
                        AlertDialog.Builder builder = new AlertDialog.Builder(Ledger_activity.this);
                        builder.setMessage("PDF Download successfully in your File Manager") // Close the string properly
                                .setCancelable(false)  // User cannot dismiss the dialog by tapping outside
                                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog, int id) {
                                        // Close the dialog when the user clicks OK
                                        dialog.dismiss();
                                    }
                                });

                        btnFetchPdf.setVisibility(View.VISIBLE);  // Show the button again
                        progressBar.setVisibility(View.GONE);  // Hide the ProgressBar4
                       // btnViewPdf.setVisibility(View.VISIBLE);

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
                    AlertDialog.Builder builder = new AlertDialog.Builder(Ledger_activity.this);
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
                    btnFetchPdf.setVisibility(View.VISIBLE);  // Show the button again
                    progressBar.setVisibility(View.GONE);     // Hide the ProgressBar
                });
            }

            // Notify the system about the new file
            sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, Uri.parse(uri.toString())));

        } else {
            // For Android 9 and below, use traditional file API
            File directory = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "LedgerReports");
            if (!directory.exists()) {
                if (!directory.mkdirs()) {
                    //Toast.makeText(this, "Failed to create directory for saving PDF", Toast.LENGTH_LONG).show();
                    AlertDialog.Builder builder = new AlertDialog.Builder(Ledger_activity.this);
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
                    btnFetchPdf.setVisibility(View.VISIBLE);  // Show the button again
                    progressBar.setVisibility(View.GONE);     // Hide the ProgressBar

                    return null;
                }
            }

            String fileName = "Ledger_Report_" + System.currentTimeMillis() + ".pdf";
            pdfFile = new File(directory, fileName);

            try (FileOutputStream fos = new FileOutputStream(pdfFile)) {
                fos.write(pdfData);
                // Successfully saved the PDF, show the toast on the main thread
                runOnUiThread(() -> {
                    //Toast.makeText(this, "PDF saved as " + fileName, Toast.LENGTH_LONG).show();
                    AlertDialog.Builder builder = new AlertDialog.Builder(Ledger_activity.this);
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
                    btnFetchPdf.setVisibility(View.VISIBLE);  // Show the button again
                    progressBar.setVisibility(View.GONE);     // Hide the ProgressBar
                });
                sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, Uri.fromFile(pdfFile)));
            } catch (IOException e) {
                Log.e("SAVE_PDF_ERROR", "Error saving PDF: " + e.getMessage());
                AlertDialog.Builder builder = new AlertDialog.Builder(Ledger_activity.this);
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
                btnFetchPdf.setVisibility(View.VISIBLE);  // Show the button again
                progressBar.setVisibility(View.GONE);     // Hide the ProgressBar
                // Show error message on the main thread
                runOnUiThread(() -> {
                   // Toast.makeText(this, "Error saving the PDF file", Toast.LENGTH_LONG).show();
                    AlertDialog.Builder builders = new AlertDialog.Builder(Ledger_activity.this);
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
                    btnFetchPdf.setVisibility(View.VISIBLE);  // Show the button again
                    progressBar.setVisibility(View.GONE);     // Hide the ProgressBar
                });
            }
        }

        return pdfFile;
    }

    private void openPdf(File pdfFile) {

        if (pdfFile == null) {
            Toast.makeText(this, "PDF file is null.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Uri pdfUri = FileProvider.getUriForFile(this, "com.example.salesperson.fileprovider", pdfFile);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(pdfUri, "application/pdf");
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_GRANT_READ_URI_PERMISSION);

            // Check if an app is available to handle the Intent
            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
                //Toast.makeText(this, "No app available to view PDF files.", Toast.LENGTH_LONG).show();
                AlertDialog.Builder builder = new AlertDialog.Builder(Ledger_activity.this);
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
                btnFetchPdf.setVisibility(View.VISIBLE);  // Show the button again
                progressBar.setVisibility(View.GONE);     // Hide the ProgressBar
            }
        } catch (ActivityNotFoundException e) {
            Log.e("OPEN_PDF_ERROR", "No application found to open PDF: " + e.getMessage());
           // Toast.makeText(this, "Unable to open the PDF file. Install a PDF viewer.", Toast.LENGTH_LONG).show();
            AlertDialog.Builder builder = new AlertDialog.Builder(Ledger_activity.this);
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
            btnFetchPdf.setVisibility(View.VISIBLE);  // Show the button again
            progressBar.setVisibility(View.GONE);     // Hide the ProgressBar
        } catch (Exception e) {
            Log.e("OPEN_PDF_ERROR", "Error opening PDF: " + e.getMessage());
            btnFetchPdf.setVisibility(View.VISIBLE);  // Show the button again
            progressBar.setVisibility(View.GONE);     // Hide the ProgressBar
        }
    }

    private void showNotification(String pdfFilePath) {
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Ledger Report Notifications", NotificationManager.IMPORTANCE_DEFAULT);
            notificationManager.createNotificationChannel(channel);
        }

        // Create an Intent to open the PDF when the notification is clicked
        File pdfFile = new File(pdfFilePath);

        // Use FileProvider to get the Uri
        Uri pdfUri = FileProvider.getUriForFile(this, "com.example.salesperson.fileprovider", pdfFile);

        // Create the intent for opening the PDF
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(pdfUri, "application/pdf");
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);  // Grant permission to read the file

        // Create a PendingIntent for the notification
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);

        Notification notification = new Notification.Builder(this, CHANNEL_ID)
                .setContentTitle("Ledger_Report (PDF_Downloaded_")
                .setSmallIcon(R.drawable.download) // Replace with your own icon
                .setAutoCancel(true)
                .setContentIntent(pendingIntent) // Set the PendingIntent for the notification click action
                .build();

        // Show the notification
        notificationManager.notify(1, notification);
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






////////////////// ledger report with direct showing report////////////////////////////////





//package com.example.salesperson.Activity;
//
//import static com.airbnb.lottie.L.TAG;
//import static com.example.salesperson.Adapter.ApiConstants.BASE_URL_6;
//import static com.example.salesperson.Adapter.ApiConstants.ledger_report;
//
//import android.annotation.SuppressLint;
//import android.app.DatePickerDialog;
//import android.app.Notification;
//import android.app.NotificationChannel;
//import android.app.NotificationManager;
//import android.app.PendingIntent;
//import android.content.ActivityNotFoundException;
//import android.content.ContentValues;
//import android.content.Context;
//import android.content.DialogInterface;
//import android.content.Intent;
//import android.content.pm.PackageManager;
//import android.graphics.Color;
//import android.net.Uri;
//import android.os.Build;
//import android.os.Bundle;
//import android.os.Environment;
//import android.provider.MediaStore;
//import android.util.Log;
//import android.view.View;
//import android.view.ViewGroup;
//import android.widget.ArrayAdapter;
//import android.widget.AutoCompleteTextView;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.ImageView;
//import android.widget.ProgressBar;
//import android.widget.RadioButton;
//import android.widget.RadioGroup;
//import android.widget.Spinner;
//import android.widget.Toast;
//
//import androidx.annotation.NonNull;
//import androidx.appcompat.app.AlertDialog;
//import androidx.appcompat.app.AppCompatActivity;
//import androidx.core.content.FileProvider;
//
//import com.android.volley.DefaultRetryPolicy;
//import com.android.volley.Request;
//import com.android.volley.RequestQueue;
//import com.android.volley.Response;
//import com.android.volley.RetryPolicy;
//import com.android.volley.VolleyError;
//import com.android.volley.toolbox.JsonArrayRequest;
//import com.android.volley.toolbox.Volley;
//
//import com.example.salesperson.Adapter.ApiConstants;
//import com.example.salesperson.Adapter.ByteRequest;
//import com.example.salesperson.Adapter.CashEntry_GET;
//import com.example.salesperson.Adapter.GlobalData;
//import com.example.salesperson.R;
//
//import org.json.JSONArray;
//import org.json.JSONException;
//import org.json.JSONObject;
//
//import java.io.File;
//import java.io.FileInputStream;
//import java.io.FileOutputStream;
//import java.io.IOException;
//import java.io.OutputStream;
//import java.text.SimpleDateFormat;
//import java.util.ArrayList;
//import java.util.Calendar;
//import java.util.HashSet;
//import java.util.List;
//import java.util.Locale;
//import java.util.Set;
//
//public class Trial_Activity extends AppCompatActivity {
//
//    //private static final String API_URL = "http://172.16.1.110/WebAplAllApiWithReport/api/Reportapi/GetLedgerReportinpdf";
//    private static final String CHANNEL_ID = "ledger_report_channel";
//    private static final int PERMISSION_REQUEST_CODE = 123;  // Define the permission request code
//    private EditText etStartDate, etEndDate;
//    private ArrayAdapter<String> nameAdapter;
//    private List<String> names = new ArrayList<>();
//    private View overlayView;
//    private RequestQueue requestQueue;
//    private String strInvfrmdt, strInvtodt;
//    private AutoCompleteTextView customerBox;
//    private ArrayAdapter<String> adapters;
//    private List<String> customerName = new ArrayList<>();
//    private String selectedIdCust;
//    String selectedName;
//    private List<CashEntry_GET> customerList;
//    private Button btnFetchPdf;
//    private ProgressBar progressBar;  // Declare the ProgressBar
//    private ImageView arrow;
//
//    @SuppressLint({"MissingInflatedId", "RestrictedApi"})
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_trial);
//
//        btnFetchPdf = findViewById(R.id.btn);
//        etStartDate = findViewById(R.id.etStartDate);
//        etEndDate = findViewById(R.id.etEndDate);
//        customerBox = findViewById(R.id.customer_box);
//        progressBar = findViewById(R.id.progressBar);
//        arrow = findViewById(R.id.arrow);
//
//        setDefaultDate(etStartDate, true);  // true for Start Date
//        setDefaultDate(etEndDate, false);   // false for End Date
//
//        arrow.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                finish();
//            }
//        });
//
//        customerList = new ArrayList<>();
//
//        adapters = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, customerName);
//        customerBox.setAdapter(adapters);
//        customerBox.setThreshold(1);
//
//        fetchCustomerSuggestions();
//
//        // Show a toast indicating that data is being fetched
//        AlertDialog.Builder builder = new AlertDialog.Builder(this);
//        builder.setMessage("Fetching customer data, please wait...")
//                .setCancelable(false) // User cannot dismiss the dialog by tapping outside of it
//                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
//                    public void onClick(DialogInterface dialog, int id) {
//                        // This will close the dialog when the user clicks OK
//                        dialog.dismiss();
//                    }
//                });
//
//        // Show the AlertDialog
//        AlertDialog alert = builder.create();
//        alert.show();
//
//        // Customer selection logic
//        customerBox.setOnItemClickListener((parent, view, position, id) -> {
//            // Get the selected customer info
//            String selectedInfo = (String) parent.getItemAtPosition(position);
//            Log.d(TAG, "Selected customer: " + selectedInfo);
//
//            boolean customerFound = false;
//
//            // Disable user interactions while fetching invoices
//            // disableUserInteractions();
//
//            // Show a Toast to inform the user that invoices are being fetched
//            // Toast.makeText(Trial_Activity.this, "Fetching invoices for selected customer, please wait...", Toast.LENGTH_LONG).show();
//
//            // Loop through the customer list to find the selected customer
//            for (CashEntry_GET customer : customerList) {
//                String displayText = String.format(customer.getIdCust());
//                Log.d(TAG, "Checking customer: " + displayText);
//
//                // If a match is found, set the selected customer data
//                if (displayText.trim().equals(selectedInfo.trim())) {
//                    selectedIdCust = customer.getIdCust().trim();
//                    selectedName = customer.getNameCust().trim();
//                    //    selectedStreet = customer.getLocation().trim();
//                    Log.d(TAG, "Customer found: ID=" + selectedIdCust + ", Name=" + selectedName);
//
////                    fetchEmailsForSelectedCustomer(selectedName);
////
////                    // Fetch invoices for the selected customer
////                    fetchInvoices(selectedIdCust);  // This call will handle the blocking of UI while fetching invoices
//                    customerFound = true;
//                    break;
//                }
//            }
//
//            // If no customer was found, log an error and clear the selected customer data
//            if (!customerFound) {
//                Log.e(TAG, "No matching customer found for selection: " + selectedInfo);
//                selectedIdCust = null;  // Clear selectedIdCust if no matching customer found
//            }
//
//            // Log the customer ID after selection
//            Log.d(TAG, "CUSTID after customer selection: " + selectedIdCust);
//        });
//
//        etStartDate.setOnClickListener(v -> showDatePickerDialog(true));
//        etEndDate.setOnClickListener(v -> showDatePickerDialog(false));
//
//        // btnFetchPdf.setOnClickListener(v -> fetchAndSavePdf());
//
//        btnFetchPdf.setOnClickListener(v -> {
//            // Validate if "From Date", "To Date", and "Customer" are selected
//            if (etStartDate == null || etStartDate.getText().toString().trim().isEmpty()) {
//                Toast.makeText(Trial_Activity.this, "Please select From Date", Toast.LENGTH_LONG).show();
//                return; // Prevent further action if From Date is not selected
//            }
//
//            if (etEndDate == null || etEndDate.getText().toString().trim().isEmpty()) {
//                Toast.makeText(Trial_Activity.this, "Please select To Date", Toast.LENGTH_LONG).show();
//                return; // Prevent further action if Start Date is not selected
//            }
//
//            if (customerBox == null || customerBox.getText().toString().trim().isEmpty()){
//                Toast.makeText(Trial_Activity.this, "Please select a customer name", Toast.LENGTH_LONG).show();
//                return; // Prevent fetching PDF if no customer is selected
//            }
//
//            // Hide the Button and Show ProgressBar
//            Log.d(TAG, "Setting btnFetchPdf visibility to INVISIBLE and ProgressBar visibility to VISIBLE");
//            btnFetchPdf.setVisibility(View.INVISIBLE);  // Make the button invisible
//            progressBar.setVisibility(View.VISIBLE);   // Show ProgressBar
//
//            // Proceed with fetching the PDF (after validation)
//            fetchAndSavePdf();
//        });
//
//    }
//
//    private void disableUserInteractions() {
//        // If the overlay already exists, don't add another one
//        if (overlayView == null) {
//            // Create a new view that covers the entire screen to block user interaction
//            overlayView = new View(this);
//            overlayView.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
//            overlayView.setBackgroundColor(Color.parseColor("#80000000")); // Semi-transparent black
//
//            // This will block all touches
//            overlayView.setOnTouchListener((v, event) -> true);  // Consume touch events to prevent any interaction
//
//            // Add the overlay view to the root view (it covers the entire screen)
//            ViewGroup rootView = findViewById(android.R.id.content); // Get the root view of the activity
//            if (rootView != null) {
//                rootView.addView(overlayView); // Add overlay to the root view
//            }
//        }
//    }
//
//    private void setDefaultDate(EditText editText, boolean isStartDate) {
//        Calendar calendar = Calendar.getInstance();
//        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
//        String currentDate = sdf.format(calendar.getTime());
//        editText.setText(currentDate);
//
//        // Initialize the dates when the activity is first created
//        if (isStartDate) {
//            strInvfrmdt = currentDate;  // Set default start date
//        } else {
//            strInvtodt = currentDate;  // Set default end date
//        }
//    }
//
//    private void showDatePickerDialog(boolean isStartDate) {
//        Calendar calendar = Calendar.getInstance();
//        int year = calendar.get(Calendar.YEAR);
//        int month = calendar.get(Calendar.MONTH);
//        int dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);
//
//        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year1, month1, dayOfMonth1) -> {
//            // Format the selected date
//            Calendar selectedDate = Calendar.getInstance();
//            selectedDate.set(year1, month1, dayOfMonth1);
//
//            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
//            String formattedDate = sdf.format(selectedDate.getTime());
//
//            if (isStartDate) {
//                etStartDate.setText(formattedDate);
//                strInvfrmdt = formattedDate;  // Update the start date
//            } else {
//                etEndDate.setText(formattedDate);
//                strInvtodt = formattedDate;  // Update the end date
//            }
//        }, year, month, dayOfMonth);
//
//        // Show the DatePickerDialog
//        datePickerDialog.show();
//    }
//
//    @SuppressLint("RestrictedApi")
//    private void fetchCustomerSuggestions() {
//        // Disable user interactions before initiating the network call
//        disableUserInteractions();
//
//        String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
//
//        // Construct the full URL with the orgId as a query parameter
//        String url = ApiConstants.BASE_URL_6 + ApiConstants.GET_CUSTOMERS_PAYMENT + "?strdbnm="  + "APLTDT";
//
//        // Log the selectedOrgId to verify its value
//        Log.d(TAG, "Fetching customer data with selectedOrgId: " + selectedOrgId);
//
//        @SuppressLint("RestrictedApi") JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
//                Request.Method.GET, url, null,
//                response -> {
//                    names.clear();
//                    customerList.clear();
//                    Log.d(TAG, "fetchCustomerData: API response received");
//
//                    try {
//                        // Parse the response asynchronously
//                        for (int i = 0; i < response.length(); i++) {
//                            JSONObject customerObject = response.getJSONObject(i);
//
//                            // Extract and trim the values for IDCUST and NAMECUST
//                            String idCust = customerObject.getString("IDCUST").trim();  // Trim IDCUST
//                            String nameCust = customerObject.getString("NAMECUST").trim();  // Trim NAMECUST
//
//                            // Create a display text for dropdown
//                            String displayText = String.format(idCust);
//
//                            // Store only the necessary data
//                            CashEntry_GET customer = new CashEntry_GET(idCust, nameCust);
//                            customerList.add(customer);
//                            names.add(displayText);  // No need to trim displayText, as it is already clean
//                        }
//
//                        // Update the UI once all data has been processed
//                        runOnUiThread(() -> {
//                            nameAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, names);
//                            customerBox.setAdapter(nameAdapter);
//                            Log.d(TAG, "fetchCustomerData: Data set successfully");
//
//                            // Re-enable UI interactions after the API is done
//                            enableUserInteractions();
//                        });
//
//                    } catch (JSONException e) {
//                        e.printStackTrace();
//                        runOnUiThread(() -> {
//                            Toast.makeText(Trial_Activity.this, "Error parsing customer data", Toast.LENGTH_LONG).show();
//                            enableUserInteractions();
//                        });
//                    }
//                },
//                error -> {
//                    Log.e(TAG, "fetchCustomerData: Error fetching data", error);
//                    runOnUiThread(() -> {
//                        Toast.makeText(Trial_Activity.this, "Error fetching customer data", Toast.LENGTH_LONG).show();
//                        enableUserInteractions();
//                    });
//                }
//        ) {
//            @Override
//            public RetryPolicy getRetryPolicy() {
//                return new DefaultRetryPolicy(
//                        60000, // Timeout in milliseconds
//                        DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
//                        DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);
//            }
//        };
//
//        // Execute the request in a background thread
//        requestQueue = Volley.newRequestQueue(this);
//        requestQueue.add(jsonArrayRequest);
//    }
//
//
//    private void enableUserInteractions() {
//        // Remove the overlay view from the layout to allow user interaction again
//        if (overlayView != null) {
//            ((ViewGroup) findViewById(android.R.id.content)).removeView(overlayView);
//            overlayView = null;  // Reset the reference to null to indicate the overlay is removed
//        }
//    }
//
//    @SuppressLint("RestrictedApi")
//    private void fetchAndSavePdf() {
//        // Show progress bar when fetching PDF
//        Log.d(TAG, "Fetching PDF...");
//        progressBar.setVisibility(View.VISIBLE);
//
//        String selectedCompanyName = GlobalData.getInstance().getSelectedCompanyName();
//        String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
//        RadioGroup radioGroup = findViewById(R.id.radioGroupWithDetail);
//        int selectedRadioId = radioGroup.getCheckedRadioButtonId();
//        RadioButton selectedRadioButton = findViewById(selectedRadioId);
//        String strWithDetail = selectedRadioButton.getText().toString();
//
//        String urlWithParams = BASE_URL_6 + ledger_report + "?" +
//                "strWITHDETAIL=" + strWithDetail +
//                "&strCUIR=" + selectedIdCust +
//                "&strInvfrmdt=" + strInvfrmdt +
//                "&strInvtodt=" + strInvtodt +
//                "&strcompnm=" + "APL TECHNO" +
//                "&strdbnm=" + "APLTDT";
//
//        Log.d("API_URL", "Fetching PDF with URL: " + urlWithParams);
//
//        RequestQueue requestQueue = Volley.newRequestQueue(this);
//
//        ByteRequest byteRequest = new ByteRequest(Request.Method.GET, urlWithParams,
//                response -> {
//                    Log.d("API_RESPONSE", "PDF received, showing to user");
//
//                    customerBox.setText("");
//
//                    // Save the PDF to cache and show it to the user
//                    File pdfFile = savePdfToCache(response);
//                    if (pdfFile != null) {
//                        showPdfPreview(pdfFile); // Show PDF without checking for apps
//                    }
//
//                    progressBar.setVisibility(View.GONE);    // Hide the ProgressBar
//
//                },
//
//                error -> {
//                    Log.e("API_ERROR", "Error fetching PDF: " + error.getMessage());
//                    progressBar.setVisibility(View.GONE);
//                    showErrorDialog("Error fetching PDF. Please try again later.");
//                });
//
//        requestQueue.add(byteRequest);
//    }
//
//    private File savePdfToCache(byte[] pdfData) {
//        File pdfFile = null;
//
//        // Saving PDF to cache directory
//        File cacheDir = getCacheDir();
//        String fileName = "Ledger_Report_" + System.currentTimeMillis() + ".pdf";
//        pdfFile = new File(cacheDir, fileName);
//
//        try (FileOutputStream fos = new FileOutputStream(pdfFile)) {
//            fos.write(pdfData);
//        } catch (IOException e) {
//            Log.e("SAVE_PDF_ERROR", "Error saving PDF to cache: " + e.getMessage());
//            showErrorDialog("Error saving PDF to cache: " + e.getMessage());
//        }
//
//        return pdfFile;
//    }
//
//    private void showPdfPreview(File pdfFile) {
//        try {
//            Uri pdfUri = FileProvider.getUriForFile(this, "com.example.salesperson.fileprovider", pdfFile);
//            Intent intent = new Intent(Intent.ACTION_VIEW);
//            intent.setDataAndType(pdfUri, "application/pdf");
//            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_GRANT_READ_URI_PERMISSION);
//
//            // Directly open the PDF without checking for apps
//            startActivity(intent);  // Open the PDF without checking if an app is available
//        } catch (Exception e) {
//            Log.e("OPEN_PDF_ERROR", "Error opening PDF: " + e.getMessage());
//            showErrorDialog("Unable to open the PDF file. Please install a PDF viewer app.");
//        }
//    }
//
//    private void showErrorDialog(String message) {
//        AlertDialog.Builder builder = new AlertDialog.Builder(Trial_Activity.this);
//        builder.setMessage(message)
//                .setCancelable(false)
//                .setPositiveButton("OK", (dialog, id) -> dialog.dismiss());
//
//        AlertDialog alert = builder.create();
//        alert.show();
//    }
//
////    @Override
////    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
////        super.onActivityResult(requestCode, resultCode, data);
////
////        if (requestCode == 1 && resultCode == RESULT_OK) {
////            // User viewed the PDF, show the download dialog
////           // showDownloadDialog();
////        }
////    }
//
//    private void showDownloadDialog() {
//        AlertDialog.Builder builder = new AlertDialog.Builder(Trial_Activity.this);
//        builder.setMessage("Do you want to download this PDF?")
//                .setCancelable(false)
//                .setPositiveButton("Download", (dialog, id) -> {
//                    // User clicked "Download"
//                    // downloadPdf();
//                    dialog.dismiss();
//                })
//                .setNegativeButton("Cancel", (dialog, id) -> {
//                    // User clicked "Cancel"
//                    dialog.dismiss();
//                });
//
//        AlertDialog alert = builder.create();
//        alert.show();
//    }
//
//    private void downloadPdf() {
//        // Get the saved PDF file from the cache
//        File cacheDir = getCacheDir();
//        File pdfFile = new File(cacheDir, "Ledger_Report_" + System.currentTimeMillis() + ".pdf");
//
//        // Use your existing code to move the PDF to a permanent location
//        // For simplicity, we assume the user confirms the download.
//        File downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
//        if (!downloadDir.exists()) {
//            downloadDir.mkdirs();
//        }
//
//        File destinationFile = new File(downloadDir, pdfFile.getName());
//        try (FileInputStream fis = new FileInputStream(pdfFile);
//             FileOutputStream fos = new FileOutputStream(destinationFile)) {
//            byte[] buffer = new byte[1024];
//            int length;
//            while ((length = fis.read(buffer)) > 0) {
//                fos.write(buffer, 0, length);
//            }
//
//            showErrorDialog("PDF downloaded to: " + destinationFile.getAbsolutePath());
//            Log.d("PDF_DOWNLOAD", "PDF saved to " + destinationFile.getAbsolutePath());
//            clearFormFields(); // Clear form fields after download
//        } catch (IOException e) {
//            Log.e("PDF_DOWNLOAD_ERROR", "Error downloading PDF: " + e.getMessage());
//            showErrorDialog("Error downloading PDF. Please try again.");
//        }
//    }
//
//    @SuppressLint("RestrictedApi")
//    private void clearFormFields() {
//        // Reset the EditText fields
//        customerBox.setText("");
//
//        // Reset the selected customer ID
//        selectedIdCust = null;
//
//        // Optionally reset any other fields as needed
//        Log.d(TAG, "Form fields cleared after PDF download");
//    }
//
//    private void showNotification(String pdfFilePath) {
//        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
//
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Ledger Report Notifications", NotificationManager.IMPORTANCE_DEFAULT);
//            notificationManager.createNotificationChannel(channel);
//        }
//
//        // Create an Intent to open the PDF when the notification is clicked
//        File pdfFile = new File(pdfFilePath);
//
//        // Use FileProvider to get the Uri
//        Uri pdfUri = FileProvider.getUriForFile(this, "com.example.salesperson.fileprovider", pdfFile);
//
//        // Create the intent for opening the PDF
//        Intent intent = new Intent(Intent.ACTION_VIEW);
//        intent.setDataAndType(pdfUri, "application/pdf");
//        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);  // Grant permission to read the file
//
//        // Create a PendingIntent for the notification
//        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);
//
//        Notification notification = new Notification.Builder(this, CHANNEL_ID)
//                .setContentTitle("Ledger_Report (PDF_Downloaded_")
//                .setSmallIcon(R.drawable.download) // Replace with your own icon
//                .setAutoCancel(true)
//                .setContentIntent(pendingIntent) // Set the PendingIntent for the notification click action
//                .build();
//
//        // Show the notification
//        notificationManager.notify(1, notification);
//    }
//
//    @Override
//    public void onBackPressed() {
//        super.onBackPressed();
//
//        String token = getIntent().getStringExtra("TOKEN");
//        String spid = getIntent().getStringExtra("SPID");
//        Set<String> availableModules = (Set<String>) getIntent().getSerializableExtra("AVAILABLE_MODULES");
//
//        // When back is pressed, navigate to MainActivity and pass availableModules
//        Intent mainIntent = new Intent(getApplicationContext(), MainActivity.class);
//
//        mainIntent.putExtra("TOKEN", token);
//        mainIntent.putExtra("SPID", spid);
//        if (availableModules != null) {
//            mainIntent.putExtra("AVAILABLE_MODULES", new HashSet<>(availableModules));
//        }
//
//        // Start MainActivity
//        startActivity(mainIntent);
//        finish();
//    }
//    @Override
//    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
//        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
//
//        if (requestCode == PERMISSION_REQUEST_CODE) {
//            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED &&
//                    grantResults[1] == PackageManager.PERMISSION_GRANTED) {
//                // Permissions granted, continue with the PDF download
//                fetchAndSavePdf();  // Retry fetching the PDF
//            } else {
//                // Permissions denied
//                Toast.makeText(this, "Permission denied. Cannot save PDF.", Toast.LENGTH_LONG).show();
//            }
//        }
//    }
//}

