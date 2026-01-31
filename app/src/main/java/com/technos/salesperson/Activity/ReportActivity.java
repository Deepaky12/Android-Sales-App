package com.technos.salesperson.Activity;

import static com.airbnb.lottie.L.TAG;
import static com.technos.salesperson.Adapter.ApiConstants.BASE_URL_6;
import static com.technos.salesperson.Adapter.ApiConstants.fetching_stocks;
import static com.technos.salesperson.Adapter.ApiConstants.generatingstockpdf;
import static com.technos.salesperson.Adapter.ApiConstants.ppcloc;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.RectShape;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkResponse;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.technos.salesperson.Adapter.ApiConstants;
import com.technos.salesperson.Adapter.ByteRequest;
import com.technos.salesperson.Adapter.GlobalData;
import com.technos.salesperson.Adapter.ItemStock;
import com.technos.salesperson.Adapter.ItemStockAdapter;
import com.technos.salesperson.Adapter.MenuItem;
import com.technos.salesperson.Adapter.MyExceptionHandler;
import com.technos.salesperson.Adapter.Pending_Item_No;
import com.technos.salesperson.Adapter.customer_loc;
import com.technos.salesperson.ONLINEQC.Production_Dashboard;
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

public class ReportActivity extends BaseActivity {

    private ImageView arrow;
    private Spinner loc_spinner;
    private List<String> locationList = new ArrayList<>();

    // Declare list to hold only LOCATION values
    private List<String> locationDescList = new ArrayList<>();  //store the location

    // Declare list to hold LOCDESC values
    private List<String> locationFullDescList = new ArrayList<>(); // store the locdesc
    private String savedLocation = "";
    private String savedLocationDesc = "";
    private AutoCompleteTextView form_item_no, to_item_no;
    private List<Pending_Item_No> itemList = new ArrayList<>();
    private ArrayAdapter<String> itemAdapter;

    // Variables to hold selected ITEMNOs for both fields
    private String selectedFormItemNo = ""; // Default value 00000
    private String selectedToItemNo = "";   // Default value ZZZZZ
    private View overlayView;

    // LOCATION

    private String location; // Variable to store the selected loc
    private AutoCompleteTextView customer_loc_box;
    private List<customer_loc> customerLocList = new ArrayList<>();
    private ArrayAdapter<customer_loc> adapterss;
    private Button btn, btns, reset,btnViewPdf;
    private RecyclerView recyclerView;
    private ItemStockAdapter itemStockAdapter;
    private List<ItemStock> itemStockList = new ArrayList<>();
    private ProgressBar progressBar,progressBars ;
    private List<ItemStock> itemStockListFull = new ArrayList<>();
    private EditText etFilter;  // EditText for filtering
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable filterRunnable;
    private TableLayout tableLayout;
    private boolean isDataFetched = false;
    private File pdfFile;  // Declare pdfFile globally to access it throughout the activity
    private ArrayList<MenuItem> menuItems;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        Thread.setDefaultUncaughtExceptionHandler(new MyExceptionHandler(this));
        menuItems = getIntent().getParcelableArrayListExtra("menuItems");

        arrow =findViewById(R.id.arrow);
        //customer_loc_box =findViewById(R.id.customer_loc_box);
        form_item_no =findViewById(R.id.form_item_no);
        to_item_no =findViewById(R.id.to_item_no);
        btn =findViewById(R.id.btn);
        progressBar =findViewById(R.id.progressBar);
        btns =findViewById(R.id.btns);
        progressBars =findViewById(R.id.progressBars);
        reset =findViewById(R.id.reset);
       // etFilter = findViewById(R.id.et_filter);
       // recyclerView = findViewById(R.id.recyclerView);
        tableLayout = findViewById(R.id.tableLayout);
        btnViewPdf = findViewById(R.id.btnViewPdf);
        loc_spinner = findViewById(R.id.loc_spinner);  // Initialize Spinner

        // Trigger the API call to fetch data when the activity starts
        if (!isDataFetched) {
            fetchLocationData();
        }

        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
        String selectedCompanyName = sharedPreferences.getString("selectedCompanyName", null);
        Log.d("Location Selection", "cmny name in stock: " + selectedCompanyName);


        // Set OnClickListener for the button
        btnViewPdf.setOnClickListener(v -> {

            if (form_item_no == null || form_item_no.getText().toString().trim().isEmpty()) {
                Toast.makeText(ReportActivity.this, "Please select From Item No from the suggestion", Toast.LENGTH_LONG).show();

                // If validation fails, hide ProgressBar and show the button
                progressBars.setVisibility(View.GONE);
                btns.setVisibility(View.VISIBLE);

                return; // Prevent further action if From Item No is not selected
            }

            if (to_item_no == null || to_item_no.getText().toString().trim().isEmpty()) {
                Toast.makeText(ReportActivity.this, "Please select To Item No from the suggestion", Toast.LENGTH_LONG).show();

                // If validation fails, hide ProgressBar and show the button
                progressBars.setVisibility(View.GONE);
                btns.setVisibility(View.VISIBLE);

                return; // Prevent further action if To Item No is not selected
            }

//            if (savedLocation == null || savedLocation.isEmpty()) {
//                Toast.makeText(getApplicationContext(), "Please select proper location from the suggestion", Toast.LENGTH_LONG).show();
//                progressBars.setVisibility(View.GONE);
//                btns.setVisibility(View.VISIBLE);
//
//                return;  // Exit early if no location is selected or if it's empty
//            }

           // String selectedCompanyName = GlobalData.getInstance().getSelectedCompanyName();
           // String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
            String fitemno = form_item_no.getText().toString().trim();
            String titemno = to_item_no.getText().toString().trim();
          //  String selectedId = getIntent().getStringExtra("selectedOrgId");

            String pdfUrl = BASE_URL_6 + generatingstockpdf + "?" +
                    "frmitemno=" + fitemno +
                    "&toitemno=" + titemno +
                    "&strloc=" + savedLocation +
                    "&strcompnm=" + selectedCompanyName +
                    "&strdbnm=" + selectedOrgId;

            Log.i("PDF_URL", "Generated PDF URL: " + pdfUrl);

            // PDF URL
            //String pdfUrl = "http://172.16.1.110/WebSalesappApi/api/Reportapi/GetLedgerReportinpdf?strWITHDETAIL=N&strCUIR=AF02&strInvfrmdt=01/01/2024&strInvtodt=01/01/2025&strcompnm=APLTDT&strdbnm=BHI&stragncd=0000";

            try {
                // Create an Intent to open the PDF
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(Uri.parse(pdfUrl), "application/pdf");
                intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(ReportActivity.this, "Error opening PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

//        Drawable drawable = ContextCompat.getDrawable(this, R.drawable.search);
//// Set the size of the drawable
//        drawable.setBounds(0, 0, 55, 55); // width = 50dp, height = 50dp
//// Set the drawable as the start drawable of the EditText
//        etFilter.setCompoundDrawablesRelative(drawable, null, null, null);


        reset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Clear the form fields
                form_item_no.setText("");
                to_item_no.setText("");
                loc_spinner.setSelection(0); // Select first/default item

                // Clear the table (remove all rows)
                clearTable();

                // Optionally, you can also disable/enable buttons here or reset any other UI elements
            }
        });

//        btnViewPdf.setOnClickListener(v -> {
//            // Check if the PDF file exists before trying to open it
//            if (pdfFile.exists()) {
//                openPdf(pdfFile);  // Use the same `openPdf` method to view the file
//            } else {
//                // Show an error if the file doesn't exist for some reason
//                Toast.makeText(ReportActivity.this, "PDF file not found.", Toast.LENGTH_SHORT).show();
//            }
//        });

        form_item_no.setThreshold(1);
        to_item_no.setThreshold(1);

      //  recyclerView = findViewById(R.id.recyclerView);  // RecyclerView for displaying items
      //  recyclerView.setLayoutManager(new LinearLayoutManager(this));

//        // Set a TextWatcher on the EditText for filtering
//        etFilter.addTextChangedListener(new TextWatcher() {
//            @Override
//            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {}
//
//            @Override
//            public void onTextChanged(CharSequence query, int start, int before, int count) {
//                // Remove the previous filter operation from the handler
//                handler.removeCallbacks(filterRunnable);
//
//                // Add the new filter operation with a delay of 300 milliseconds
//                filterRunnable = new Runnable() {
//                    @Override
//                    public void run() {
//                        // Perform the filtering after the delay
//                        filterLists(query.toString());
//                    }
//                };
//                handler.postDelayed(filterRunnable, 300);
//            }
//
//            @Override
//            public void afterTextChanged(Editable editable) {}
//        });

        arrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        setupRecyclerView();

        btns.setOnClickListener(v -> {
            // Check if the fields are empty and show Toast messages
            if (form_item_no == null || form_item_no.getText().toString().trim().isEmpty()) {
                Toast.makeText(ReportActivity.this, "Please select From Item No from the suggestion", Toast.LENGTH_LONG).show();

                // If validation fails, hide ProgressBar and show the button
                progressBars.setVisibility(View.GONE);
                btns.setVisibility(View.VISIBLE);

                return; // Prevent further action if From Item No is not selected
            }

            if (to_item_no == null || to_item_no.getText().toString().trim().isEmpty()) {
                Toast.makeText(ReportActivity.this, "Please select To Item No from the suggestion", Toast.LENGTH_LONG).show();

                // If validation fails, hide ProgressBar and show the button
                progressBars.setVisibility(View.GONE);
                btns.setVisibility(View.VISIBLE);

                return; // Prevent further action if To Item No is not selected
            }

//            if (savedLocation == null || savedLocation.isEmpty()) {
//                Toast.makeText(getApplicationContext(), "Please select proper location from the suggestion", Toast.LENGTH_LONG).show();
//                progressBars.setVisibility(View.GONE);
//                btns.setVisibility(View.VISIBLE);
//
//                return;  // Exit early if no location is selected or if it's empty
//
//            }

            // Show the ProgressBar and hide the button as before
            progressBars.setVisibility(View.VISIBLE);
            btns.setVisibility(View.GONE);

            // Fetch the selected item stock data
            fetchStockData(progressBars, btn, btns);
        });

        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                btn.setVisibility(View.INVISIBLE);  // Make the button invisible
                progressBar.setVisibility(View.VISIBLE);   // Show ProgressBar

                fetchAndSavePdf();
            }
        });

        // Set the threshold for AutoCompleteTextView to show suggestions after 1 character
//        customer_loc_box.setThreshold(1); // Trigger filtering after 1 character
//
//        // Set an item click listener for AutoCompleteTextView
//        customer_loc_box.setOnItemClickListener((parent, view, position, id) -> {
//            customer_loc selectedLoc = (customer_loc) parent.getItemAtPosition(position);
//            location = selectedLoc.getLocation();
//            // Optionally show a toast to confirm selection
//            //Toast.makeText(LOCACTIVITY.this, "Selected Location: " + location, Toast.LENGTH_LONG).show();
//        });

// Fetch all location data when the activity is created
        fetchLocationData();
        fetchItemData();

    }

    private void clearTable() {
        // Clear all rows from the TableLayout except the header row
        tableLayout.removeAllViews();

        // If you want to keep the header, you can add it back manually
        //addHeaderRow();  // This will add the header back to the table
    }

    private void filterLists(final String query) {
        // Clear the existing list to avoid adding duplicates
        List<ItemStock> filteredList = new ArrayList<>();

        String searchQuery = query.trim().toLowerCase();

        if (searchQuery.isEmpty()) {
            // If query is empty, show all items
            filteredList.addAll(itemStockListFull);
        } else {
            // Filtering logic to run in background thread
            new Thread(new Runnable() {
                @Override
                public void run() {
                    // Loop through the full list and match items based on query
                    for (ItemStock itemStock : itemStockListFull) {
                        String itemNo = itemStock.getItemNo().toLowerCase();
                        String description = itemStock.getDescription().toLowerCase();

                        // Check if either the itemNo or description starts with the query text
                        if (itemNo.startsWith(searchQuery) || description.startsWith(searchQuery)) {
                            filteredList.add(itemStock);
                        }
                    }

                    // Update the RecyclerView on the main thread after filtering
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            // Update the RecyclerView with the filtered list
                            itemStockList.clear();
                            itemStockList.addAll(filteredList);
                            itemStockAdapter.notifyDataSetChanged();
                        }
                    });
                }
            }).start();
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

       // String selectedCompanyName = GlobalData.getInstance().getSelectedCompanyName();
      //  String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
        String fitemno = form_item_no.getText().toString().trim();
        String titemno = to_item_no.getText().toString().trim();
       // String selectedId = getIntent().getStringExtra("selectedOrgId");

        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
        String selectedCompanyName = sharedPreferences.getString("selectedCompanyName", null);

        String urlWithParams = BASE_URL_6 + generatingstockpdf + "?" +
                "frmitemno=" + fitemno +
                "&toitemno=" + titemno +
                "&strloc=" + savedLocation +
                "&strcompnm=" + selectedCompanyName +
                "&strdbnm=" + selectedOrgId;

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
                        //showNotification(pdfFile.getAbsolutePath());
                    }

                    // After operation is complete, show the button again and hide the progress bar
                    Log.d(TAG, "Setting btnFetchPdf visibility to VISIBLE and ProgressBar visibility to GONE");
                    btn.setVisibility(View.VISIBLE);  // Show the button again
                    progressBar.setVisibility(View.GONE);    // Hide the ProgressBar

//                    form_item_no.setText("");
//                    to_item_no.setText("");
//                    customer_loc_box.setText("");
                },

                error -> {
                    // Handle error
                    handleVolleyError(error);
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

            AlertDialog.Builder builde = new AlertDialog.Builder(ReportActivity.this);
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
                AlertDialog.Builder builder = new AlertDialog.Builder(ReportActivity.this);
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
                AlertDialog.Builder builder = new AlertDialog.Builder(ReportActivity.this);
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
                Toast.makeText(ReportActivity.this, "Request timed out. Please try again.", Toast.LENGTH_LONG).show();
            } else if (error instanceof NoConnectionError) {
                // Toast.makeText(Pending_order_activity.this, "No internet connection", Toast.LENGTH_LONG).show();
                AlertDialog.Builder builder = new AlertDialog.Builder(ReportActivity.this);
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
                AlertDialog.Builder builder = new AlertDialog.Builder(ReportActivity.this);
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

    private File savePdfToStorage(byte[] pdfData) {
        File pdfFile = null;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // For Android 10 and above, use MediaStore to save PDF
            ContentValues contentValues = new ContentValues();
            contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, "Stock_Report_" + System.currentTimeMillis() + ".pdf");
            contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
            contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/StockReports");

            Uri uri = getContentResolver().insert(MediaStore.Files.getContentUri("external"), contentValues);
            try (OutputStream outputStream = getContentResolver().openOutputStream(uri)) {
                if (outputStream != null) {
                    outputStream.write(pdfData);
                    // Successfully saved the PDF, show the toast on the main thread
                    runOnUiThread(() -> {
                        //Toast.makeText(this, "PDF Download successfully!", Toast.LENGTH_LONG).show();
                        AlertDialog.Builder builder = new AlertDialog.Builder(ReportActivity.this);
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
                        btn.setVisibility(View.VISIBLE);  // Show the button again
                        progressBar.setVisibility(View.GONE);  // Hide the ProgressBar4

                        // Show the "View PDF" button now that the PDF is saved
                       // btnViewPdf.setVisibility(View.VISIBLE);  // Make the "View PDF" button visible
                    });
                }
            } catch (IOException e) {
                Log.e("SAVE_PDF_ERROR", "Error saving PDF using MediaStore: " + e.getMessage());
                // Show error message on the main thread
                runOnUiThread(() -> {
                    // Toast.makeText(this, "Error saving the PDF file", Toast.LENGTH_LONG).show();
                    AlertDialog.Builder builder = new AlertDialog.Builder(ReportActivity.this);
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
            File directory = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "StockReports");
            if (!directory.exists()) {
                if (!directory.mkdirs()) {
                    // Toast.makeText(this, "Failed to create directory for saving PDF", Toast.LENGTH_LONG).show();
                    AlertDialog.Builder builder = new AlertDialog.Builder(ReportActivity.this);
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

            String fileName = "Stock_Report_" + System.currentTimeMillis() + ".pdf";
            pdfFile = new File(directory, fileName);

            try (FileOutputStream fos = new FileOutputStream(pdfFile)) {
                fos.write(pdfData);
                // Successfully saved the PDF, show the toast on the main thread
                runOnUiThread(() -> {
                    //Toast.makeText(this, "PDF saved as " + fileName, Toast.LENGTH_LONG).show();
                    AlertDialog.Builder builder = new AlertDialog.Builder(ReportActivity.this);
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
                    btn.setVisibility(View.VISIBLE);  // Show the button again
                    progressBar.setVisibility(View.GONE);  // Hide the ProgressBar
                });
                sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, Uri.fromFile(pdfFile)));
            } catch (IOException e) {
                Log.e("SAVE_PDF_ERROR", "Error saving PDF: " + e.getMessage());
                AlertDialog.Builder builder = new AlertDialog.Builder(ReportActivity.this);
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
                    AlertDialog.Builder builders = new AlertDialog.Builder(ReportActivity.this);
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
                // Toast.makeText(this, "No app available to view PDF files.", Toast.LENGTH_LONG).show();
                AlertDialog.Builder builder = new AlertDialog.Builder(ReportActivity.this);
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
            //Toast.makeText(this, "Unable to open the PDF file. Install a PDF viewer.", Toast.LENGTH_LONG).show();
            AlertDialog.Builder builder = new AlertDialog.Builder(ReportActivity.this);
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
        }
    }

    private void fetchStockData(final ProgressBar progressBars, final Button btn, final Button btns) {
        //String selectedId = getIntent().getStringExtra("selectedOrgId");
        //String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
        String selectedCompanyName = sharedPreferences.getString("selectedCompanyName", null);
        String fitemno = form_item_no.getText().toString().trim();
        String titemno = to_item_no.getText().toString().trim();

        String url = BASE_URL_6 + fetching_stocks + "?" +
                "frmitemno=" + fitemno +
                "&toitemno=" + titemno +
                "&strloc=" + savedLocation +
                "&strdbnm=" + selectedOrgId;

        Log.d("Location Selection", "Stock data url: " + url);

        // Create a request queue
        RequestQueue requestQueue = Volley.newRequestQueue(this);

        // Show progress bar while loading
        progressBars.setVisibility(View.VISIBLE);
        btn.setEnabled(false);  // Disable the button during request
        btns.setEnabled(false); // Disable the second button during request as well

        // Create a JSON object request
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {
                // Hide the progress bar after response is received
                progressBars.setVisibility(View.GONE);

                // Ensure buttons are both enabled and visible
                btn.setEnabled(true);
                btns.setEnabled(true);

                btn.setVisibility(View.VISIBLE); // Make sure the button is visible
                btns.setVisibility(View.VISIBLE); // Ensure the second button is visible

                // Add the header row after receiving the response
                addHeaderRow();

                // Parse the response and populate the table with data rows
                for (int i = 0; i < response.length(); i++) {
                    try {
                        JSONObject item = response.getJSONObject(i);

                        String itemNo = item.getString("ITEMNO");
                        String desc = item.getString("DESC");
                        String location = item.getString("LOCATION");
                        double stockInHand = item.getDouble("STOCKINHAND");
                        double stockAvailable = item.getDouble("STOCKAVAL");
                        double qtyCommit = item.getDouble("QTYCOMMIT");

                        // Add data to the table
                        addDataToTable(itemNo, desc, location, stockInHand, stockAvailable, qtyCommit);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                // Hide the progress bar if error occurs
                progressBars.setVisibility(View.GONE);

                // Ensure both buttons are enabled and visible
                btn.setEnabled(true);
                btns.setEnabled(true);

                btn.setVisibility(View.VISIBLE); // Ensure the button is visible
                btns.setVisibility(View.VISIBLE); // Ensure the second button is visible

                // Show error message
              //  Toast.makeText(ReportActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                AlertDialog.Builder builder = new AlertDialog.Builder(ReportActivity.this);
                builder.setMessage("Error: " + error.getMessage())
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
            }
        });

        // Add the request to the request queue
        requestQueue.add(jsonArrayRequest);
    }



    private void addHeaderRow() {
        // Create the header row only once after the response
        TableRow headerRow = new TableRow(this);

        // Column headers
        String[] headers = {"ITEMNO", "DESC", "LOCATION", "STOCKINHAND", "STOCKAVAL", "QTYCOMMIT"};

        // Set the header background color (use a light blue color or any other color with good contrast)
        int headerBackgroundColor = Color.parseColor("#ADD8E6");  // Light Blue color code

        for (String header : headers) {
            TextView headerText = new TextView(this);
            headerText.setText(header);
            headerText.setTextColor(Color.BLACK);  // Set header text color to black
            headerText.setTextSize(16);  // Set a custom text size for the header
            headerText.setTypeface(null, Typeface.BOLD);  // Make header text bold
            headerText.setPadding(16, 16, 16, 16);
            headerText.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);

            // Create a LayerDrawable that combines the background color and the border
            Drawable[] layers = new Drawable[2];

            // Layer 1: Background color
            ShapeDrawable backgroundDrawable = new ShapeDrawable(new RectShape());
            backgroundDrawable.getPaint().setColor(headerBackgroundColor);  // Set the background color
            layers[0] = backgroundDrawable;

            // Layer 2: Border (Use your existing border drawable)
            Drawable borderDrawable = getResources().getDrawable(R.drawable.table_border);
            layers[1] = borderDrawable;

            // Create a LayerDrawable and set it as the background of the TextView
            LayerDrawable layerDrawable = new LayerDrawable(layers);
            headerText.setBackground(layerDrawable);  // Apply both the background and the border

            // Add the header cell to the header row
            headerRow.addView(headerText);
        }

        // Add the header row to the TableLayout
        tableLayout.addView(headerRow);
    }


    private void addDataToTable(String itemNo, String desc, String location, double stockInHand, double stockAvailable, double qtyCommit) {
        // Create a new TableRow for each item
        TableRow tableRow = new TableRow(this);

        // Set layout parameters for the TableRow
        TableRow.LayoutParams rowParams = new TableRow.LayoutParams(
                TableRow.LayoutParams.MATCH_PARENT, TableRow.LayoutParams.WRAP_CONTENT);
        tableRow.setLayoutParams(rowParams);

        // Adding data to each column
        addColumnToRow(tableRow, itemNo);
        addColumnToRow(tableRow, desc);
        addColumnToRow(tableRow, location);
        addColumnToRow(tableRow, String.valueOf(stockInHand));
        addColumnToRow(tableRow, String.valueOf(stockAvailable));
        addColumnToRow(tableRow, String.valueOf(qtyCommit));

        // Add the row to the TableLayout for data rows
        tableLayout.addView(tableRow);
    }

    private void addColumnToRow(TableRow tableRow, String data) {
        TextView textView = new TextView(this);
        textView.setText(data);
        textView.setPadding(16, 16, 16, 16);
        textView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        textView.setBackgroundResource(R.drawable.table_border); // Apply border drawable to each cell
        tableRow.addView(textView);
    }


    // Call this method after initializing your RecyclerView
    private void setupRecyclerView() {
//        itemStockAdapter = new ItemStockAdapter(itemStockList);
//        recyclerView.setLayoutManager(new LinearLayoutManager(this));
//        recyclerView.setAdapter(itemStockAdapter);
    }

    private void fetchLocationData() {
        //String url = "http://114.143.151.6:901/WebSalesappApi/api/OnlineQcapi/Getppcloc";
        //String url = "http://172.16.1.106/WebSalesappApi/api/OnlineQcapi/Getppcloc";
        String url = BASE_URL_6 + ppcloc;
        Log.d("API Request", "Calling API with URL: " + url);

        // Mark that data is being fetched
        isDataFetched = true;

        // Set custom timeout for the request (in milliseconds)
        int timeoutMs = 500000; // seconds timeout for this request

        // Create a JsonArrayRequest with custom timeout
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        Log.d("API Response", "Received data: " + response.toString()); // Log response
                        parseLocationData(response);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Log the error details for debugging
                        Log.e("API Error", "Error: " + error.toString());
                        Toast.makeText(ReportActivity.this, "Error fetching data", Toast.LENGTH_SHORT).show();
                        isDataFetched = false; // Reset flag if API call fails
                    }
                }) {
            @Override
            public com.android.volley.Response<JSONArray> parseNetworkResponse(NetworkResponse response) {
                // Optionally, you can handle network responses manually if you need more control.
                return super.parseNetworkResponse(response);
            }
        };

        // Set timeouts for the request
        request.setRetryPolicy(new DefaultRetryPolicy(timeoutMs, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Add the request to the queue
        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }

    private void parseLocationData(JSONArray response) {
        try {
            locationList.clear();
            locationDescList.clear();
            locationFullDescList.clear();

            // Log the response data for debugging
            Log.d("Location Data", "Parsing response: " + response.toString());

            for (int i = 0; i < response.length(); i++) {
                JSONObject obj = response.getJSONObject(i);
                String location = obj.getString("LOCATION");
                String locDesc = obj.getString("LOCDESC");

                // Combine LOCATION and LOCDESC for display
                locationList.add(location + " - " + locDesc);

                // Store LOCATION and LOCDESC separately for later use
                locationDescList.add(location);  // Store LOCATION
                locationFullDescList.add(locDesc);  // Store LOCDESC
            }

            // Log the parsed data
            Log.d("Location Data", "Parsed data: " + locationList);

            // Setup the Spinner with the location data
            setupSpinner();

        } catch (JSONException e) {
            Log.e("JSON Parsing Error", "Error parsing JSON response: " + e.getMessage());
            e.printStackTrace();
            isDataFetched = false; // Reset flag if parsing fails
        }
    }

    private void setupSpinner() {
        // Create an ArrayAdapter for the Spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, locationList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        // Set the adapter to the Spinner
        loc_spinner.setAdapter(adapter);

        // Set the listener for selection
        loc_spinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parentView, View selectedItemView, int position, long id) {
                // Only process if there's a valid selection
                if (position >= 0 && position < locationList.size()) {
                    String selected = (String) parentView.getItemAtPosition(position);
                    int index = locationList.indexOf(selected);

                    if (index >= 0) {
                        // Save selected LOCATION and LOCDESC
                        savedLocation = locationDescList.get(index);
                        savedLocationDesc = locationFullDescList.get(index);

                        // Log the selected location and its description
                        Log.d("Location Selection", "Selected Location: " + savedLocation);
                        Log.d("Location Selection", "Selected Location Description: " + savedLocationDesc);
                    }
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parentView) {
                // Handle the case where nothing is selected, e.g., reset saved values
                savedLocation = "";
                savedLocationDesc = "";
            }
        });

    }

        private void fetchItemData() {
           // String selectedId = getIntent().getStringExtra("selectedOrgId");
            SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
            String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
            String token = sharedPreferences.getString("TOKEN", null);
            String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
            String selectedCompanyName = sharedPreferences.getString("selectedCompanyName", null);
        // Show a Toast message to inform the user that we are fetching items
        //Toast.makeText(Pending_order_activity.this, "Fetching items, please wait...", Toast.LENGTH_LONG).show();

        // Show a toast indicating that data is being fetched
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("Fetching items, please wait...")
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

        disableUserInteractions();

      //  String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
        String url = ApiConstants.BASE_URL_6 + ApiConstants.GET_ITEM_MASTER_ENDPOINT + "?strdbnm=" + selectedOrgId;

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        try {
                            itemList.clear();  // Clear any existing data
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject item = response.getJSONObject(i);
                                String itemNo = item.getString("ITEMNO").trim();
                                String itemName = item.getString("ITEM_NAME").trim();

                                // Add item to the list
                                itemList.add(new Pending_Item_No(itemNo, itemName));
                            }

                            // Set up the AutoCompleteTextView adapter after data is fetched
                            setupAutoCompleteAdapter();
                            enableUserInteractions();
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(ReportActivity.this, "Error parsing data", Toast.LENGTH_LONG).show();
                            enableUserInteractions();
                        } finally {
                            // Hide the overlay and re-enable the UI after fetching is complete

                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Handle error gracefully
                        Toast.makeText(ReportActivity.this, "Error fetching data", Toast.LENGTH_LONG).show();
                        enableUserInteractions();
                        // Hide the overlay and re-enable the UI if an error occurs

                    }
                });

        // Set retry policy for the request
        RetryPolicy retryPolicy = new DefaultRetryPolicy(5000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);
        request.setRetryPolicy(retryPolicy);

        // Add the request to the Volley request queue
        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(request);
    }

    private void enableUserInteractions() {
        if (overlayView != null) {
            overlayView.setVisibility(View.GONE); // Hide the overlay
        }

        // Re-enable UI components like customerBox
        form_item_no.setEnabled(true);
        to_item_no.setEnabled(true);
    }

    private void disableUserInteractions() {
        if (overlayView == null) {
            // Create a new view that covers the entire screen to block user interaction
            overlayView = new View(this);
            overlayView.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            overlayView.setBackgroundColor(Color.parseColor("#80000000")); // Semi-transparent black

            // This will block all touches
            overlayView.setOnTouchListener((v, event) -> true);  // Consume touch events to prevent any interaction

            // Add the overlay view to the root view (it covers the entire screen)
            ((ViewGroup) findViewById(android.R.id.content)).addView(overlayView);
        }
    }



    private void setupAutoCompleteAdapter() {
        List<String> suggestions = new ArrayList<>();
        for (Pending_Item_No item : itemList) {
            // Add both ITEMNO and ITEMNAME to the suggestions list
            suggestions.add(item.getItemNo() + " - " + item.getItemName());
        }

        // Create and set the ArrayAdapter for the AutoCompleteTextView
        itemAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_dropdown_item_1line, suggestions) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                // Display only the ITEMNO in the text box
                String suggestion = getItem(position);
                String itemNo = getItemNoFromString(suggestion);
                return super.getView(position, convertView, parent);
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                // Show both ITEMNO and ITEMNAME in the dropdown
                String suggestion = getItem(position);
                String itemNo = getItemNoFromString(suggestion);
                String itemName = getItemNameByItemNo(itemNo);
                return super.getDropDownView(position, convertView, parent);
            }
        };

        form_item_no.setAdapter(itemAdapter);
        to_item_no.setAdapter(itemAdapter);

        // Set default values in AutoCompleteTextViews
        form_item_no.setText(selectedFormItemNo, false);
        to_item_no.setText(selectedToItemNo, false);

        // Set item click listener for form_item_no
        form_item_no.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String selectedText = parent.getItemAtPosition(position).toString().trim();
                selectedFormItemNo = getItemNoFromString(selectedText);  // Extract ITEMNO for form_item_no
                form_item_no.setText(selectedFormItemNo);  // Set only ITEMNO in the field
                String itemName = getItemNameByItemNo(selectedFormItemNo); // Fetch the corresponding ITEM_NAME
                Toast.makeText(ReportActivity.this, "Selected Form Item No: " + selectedFormItemNo + " - " + itemName, Toast.LENGTH_LONG).show();
            }
        });

        // Set item click listener for to_item_no
        to_item_no.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String selectedText = parent.getItemAtPosition(position).toString().trim();
                selectedToItemNo = getItemNoFromString(selectedText);  // Extract ITEMNO for to_item_no
                to_item_no.setText(selectedToItemNo);  // Set only ITEMNO in the field
                String itemName = getItemNameByItemNo(selectedToItemNo); // Fetch the corresponding ITEM_NAME
                Toast.makeText(ReportActivity.this, "Selected To Item No: " + selectedToItemNo + " - " + itemName, Toast.LENGTH_LONG).show();
            }
        });
    }

    private String getItemNoFromString(String suggestion) {
        // Extract ITEMNO from the suggestion (it's separated by ' - ')
        if (suggestion.contains(" - ")) {
            return suggestion.split(" - ")[0].trim();  // ITEMNO
        }
        return suggestion.trim();
    }

    // Helper method to get the item name by ITEMNO
    private String getItemNameByItemNo(String itemNo) {
        for (Pending_Item_No item : itemList) {
            if (item.getItemNo().equals(itemNo)) {
                return item.getItemName();  // Return the correct ITEM_NAME
            }
        }
        return "";  // Return empty if not found
    }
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
       // String spid = getIntent().getStringExtra("SPID");
        //ArrayList<MenuItem> menuItems = getIntent().getParcelableArrayListExtra("menuItems");
        Set<String> availableModules = (Set<String>) getIntent().getSerializableExtra("AVAILABLE_MODULES");

        // When back is pressed, navigate to MainActivity and pass availableModules
        Intent mainIntent = new Intent(getApplicationContext(), Main_Menu.class);

        mainIntent.putExtra("TOKEN", token);
        mainIntent.putExtra("SPID", spid);
        mainIntent.putExtra("selectedOrgId", selectedOrgId);
        mainIntent.putExtra("selectedCompanyName", selectedCompanyName);
        mainIntent.putParcelableArrayListExtra("menuItems", menuItems);

        Log.e("MenuDebug", "Main_Menu going to main menu"+ menuItems);
//        if (availableModules != null) {
//            mainIntent.putExtra("AVAILABLE_MODULES", new HashSet<>(availableModules));
//        }

        // Start MainActivity
        startActivity(mainIntent);
        finish();
    }

}