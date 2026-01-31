package com.technos.salesperson.ONLINEQC;

import static com.technos.salesperson.Adapter.ApiConstants.BASE_URL_6;
import static com.technos.salesperson.Adapter.ApiConstants.DISPATCHDASHBOARD;
import static com.technos.salesperson.Adapter.ApiConstants.FLOORDASHBOARD;
import static com.technos.salesperson.Adapter.ApiConstants.ppcloc;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.util.Pair;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.technos.salesperson.Activity.Main_Menu;
import com.technos.salesperson.Adapter.MenuItem;
import com.technos.salesperson.Adapter.MyExceptionHandler;
import com.technos.salesperson.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Floor_Dash_Act extends AppCompatActivity {

    private Spinner loc_spinner;  // Spinner instead of AutoCompleteTextView
    private Button draw_btn;
    private ProgressBar progressBar,progressBar_refresh;
    private List<JSONObject> allData = new ArrayList<>();
    private Set<String> displayedJobCardNos = new HashSet<>();
    private Button refresh, clear;
    private TableLayout tableLayout;
    private List<String> locationList = new ArrayList<>();

    // Declare list to hold only LOCATION values
    private List<String> locationDescList = new ArrayList<>();  //store the location

    // Declare list to hold LOCDESC values
    private List<String> locationFullDescList = new ArrayList<>(); // store the locdesc
    private String savedLocation = "";
    private boolean isDataFetched = false;
    private String savedLocationDesc = "";
    private ArrayList<MenuItem> menuItems;
    private List<Pair<TableRow, JSONObject>> rowData = new ArrayList<>();
    private EditText customer_box,itemid_box,qcbatch_box;
    private ImageView arrow;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_floor_dash);


        Thread.setDefaultUncaughtExceptionHandler(new MyExceptionHandler(this));
        menuItems = getIntent().getParcelableArrayListExtra("menuItems");

        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
        String selectedCompanyName = sharedPreferences.getString("selectedCompanyName", null);
        Log.d("Location Selection", "cmny name in stock: " + selectedCompanyName);

        draw_btn = findViewById(R.id.draw_btn);
        progressBar = findViewById(R.id.progressBar);
        tableLayout = findViewById(R.id.tableLayout);
        refresh = findViewById(R.id.refresh);
        clear = findViewById(R.id.clear);
        loc_spinner = findViewById(R.id.loc_spinner);  // Initialize Spinner
        customer_box = findViewById(R.id.customer_box);  // Initialize Spinner
        itemid_box = findViewById(R.id.itemid_box);  // Initialize Spinner
        qcbatch_box = findViewById(R.id.qcbatch_box);  // Initialize Spinner
        progressBar_refresh = findViewById(R.id.progressBar_refresh);  // Initialize Spinner
        arrow = findViewById(R.id.arrow);  // Initialize Spinner

        arrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Trigger the API call to fetch data when the activity starts
        if (!isDataFetched) {
            fetchLocationData();
        }

        refresh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Clear the table layout before refreshing
              //  tableLayout.removeAllViews();


                String qcbatch = qcbatch_box.getText().toString().trim();
                String cust = customer_box.getText().toString().trim();
                String itemid = itemid_box.getText().toString().trim();

                refresh.setVisibility(View.INVISIBLE);
                progressBar_refresh.setVisibility(View.VISIBLE); // Corrected this line

                String url = BASE_URL_6 + FLOORDASHBOARD + "?" +
                        "strloc=" + savedLocation +
                        "&stritm=" + (itemid.isEmpty() ? "%25%25" : itemid) +
                        "&strparty=" + (cust.isEmpty() ? "%25%25" : cust) +
                        "&strprdtyp=%25%25" +
                        "&strbtchno=" + (qcbatch.isEmpty() ? "%25%25" : qcbatch) +
                        "&strPLT=%25%25" +
                        "&strPLT1=%25%25" +
                        "&strPLT2=%25%25" +
                        "&strPLT3=%25%25";

                fetchProductionData(url,token); // This function fetches and updates the data
            }
        });

// OnClickListener for Clear Button
        clear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Clear all data structures

                // Loop through the TableLayout and remove all rows except the header
                int childCount = tableLayout.getChildCount();

                // Loop through the TableLayout and remove rows (skip header)
                for (int i = 1; i < childCount; i++) {  // Start from 1 to skip the header row
                    View child = tableLayout.getChildAt(1);  // Always get the second row (dynamic rows)
                    if (child instanceof TableRow) {
                        tableLayout.removeViewAt(1);  // Always remove the first dynamic row
                        i--;  // Adjust the index after removing a row
                        childCount--;  // Adjust child count
                    }
                }

            }
        });


        draw_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (savedLocation == null || savedLocation.isEmpty()) {
                    Toast.makeText(getApplicationContext(), "Please select a location first.", Toast.LENGTH_SHORT).show();
                    return; // Stop further execution
                }

                String qcbatch = qcbatch_box.getText().toString().trim();
                String cust = customer_box.getText().toString().trim();
                String itemid = itemid_box.getText().toString().trim();

                draw_btn.setVisibility(View.INVISIBLE);
                progressBar.setVisibility(View.VISIBLE); // Corrected this line

                String url = BASE_URL_6 + FLOORDASHBOARD + "?" +
                        "strloc=" + savedLocation +
                        "&stritm=" + (itemid.isEmpty() ? "%25%25" : itemid) +
                        "&strparty=" + (cust.isEmpty() ? "%25%25" : cust) +
                        "&strprdtyp=%25%25" +
                        "&strbtchno=" + (qcbatch.isEmpty() ? "%25%25" : qcbatch) +
                        "&strPLT=%25%25" +
                        "&strPLT1=%25%25" +
                        "&strPLT2=%25%25" +
                        "&strPLT3=%25%25";

                fetchProductionData(url,token);
            }
        });
    }

    private void fetchProductionData(String url,String token) {

        RequestQueue queue = Volley.newRequestQueue(this);
        // Define timeout settings
        int socketTimeout = 700000; // seconds
        RetryPolicy policy = new DefaultRetryPolicy(
                socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        );

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        try {

                            clearDataRows();

                            allData.clear(); // Clear previous data
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject obj = response.getJSONObject(i);
                                //allData.add(obj); // Add fetched data to the list

//                                String shinnum = obj.getString("SHINUMBER").trim();
//                                String party_name = obj.getString("BILNAME").trim();
//                                String date = obj.getString("SHIDATE").trim();
//
//                                double dateDouble = obj.getDouble("SHIDATE");
                              //  int dateInt = (int) dateDouble;
                                String formattedDate = "";

//                                try {
//                                    String dateStr = String.valueOf(dateInt); // "20250524"
//                                    DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
//                                    LocalDate localDate = LocalDate.parse(dateStr, inputFormatter);
//                                    DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
//                                    formattedDate = localDate.format(outputFormatter);
//                                } catch (Exception e) {
//                                    formattedDate = "Invalid Date"; // fallback in case of parse error
//                                }

//                                if (!displayedJobCardNos.contains(shinnum)) {
//                                    addJobCardHeader(shinnum, party_name, formattedDate);
//                                    displayedJobCardNos.add(shinnum);
//                                }

                                addTableRow(obj);

                                //searchEditText.setVisibility(View.VISIBLE);
                                // typeOfProductionEditText.setVisibility(View.VISIBLE);
                                draw_btn.setVisibility(View.VISIBLE);
                                progressBar.setVisibility(View.GONE);

                                refresh.setVisibility(View.VISIBLE);
                                progressBar_refresh.setVisibility(View.INVISIBLE); // Corrected this line

                            }
                        } catch (JSONException e) {
                            e.printStackTrace();


                            draw_btn.setVisibility(View.VISIBLE);
                            progressBar.setVisibility(View.GONE);

                            refresh.setVisibility(View.VISIBLE);
                            progressBar_refresh.setVisibility(View.INVISIBLE); // Corrected this line
                        } finally {
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                        // Hide the progress bar in case of error
                        draw_btn.setVisibility(View.VISIBLE);
                        progressBar.setVisibility(View.GONE);

                        refresh.setVisibility(View.VISIBLE);
                        progressBar_refresh.setVisibility(View.INVISIBLE); // Corrected this line
                        Toast.makeText(Floor_Dash_Act.this, "Error fetching data", Toast.LENGTH_SHORT).show();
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
        jsonArrayRequest.setRetryPolicy(new DefaultRetryPolicy(
                700000,  // Timeout in milliseconds
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Add the request to the Volley request queue
        Volley.newRequestQueue(this).add(jsonArrayRequest);
    }

    private void addTableRow(JSONObject obj) throws JSONException {
        TableRow row = new TableRow(this);
        row.setTag("data_row"); // Tagging for later removal
        row.setBackgroundResource(R.drawable.row_border);

        // String jobCardNo = obj.getString("WSIssueNo").trim();
        String batchno = obj.getString("BatchNo").trim();
        String itemno = obj.getString("ItemNo").trim();
        String itemdesc = obj.getString("ItemDesc").trim();
        String packid = obj.getString("PackMaster_ID").trim();
        String packdesc = obj.getString("Pack_desc").trim();
        String scanqty = obj.getString("PackScanQty").trim();
        String dispatchqty = obj.getString("DispatchQty").trim();
        String rackqty = obj.getString("RackQty").trim();
        String pendqty = obj.getString("ScanPendQty").trim();
        String boxqty = obj.getString("BoxQty").trim();
        String scandate = obj.getString("SCANDATE").trim();
        String custname = obj.getString("CUSTNAME").trim();
        String otr = obj.getString("QTYPEROTR").trim();
        String remark = obj.getString("Remark").trim();

        // Add the rest of the data to the other columns
        addTextViewToRow(row, batchno);
        addTextViewToRow(row, itemno);
        addTextViewToRow(row, itemdesc);
        addTextViewToRow(row, packid);
        addTextViewToRow(row, packdesc);
        addTextViewToRow(row, scanqty);
        addTextViewToRow(row, dispatchqty);
        addTextViewToRow(row, rackqty);
        addTextViewToRow(row, pendqty);
        addTextViewToRow(row, boxqty);
        addTextViewToRow(row, scandate);
        addTextViewToRow(row, custname);
        addTextViewToRow(row, otr);
        addTextViewToRow(row, remark);

        // Add the row to the TableLayout
        tableLayout.addView(row);
    }

    private void addTextViewToRow(TableRow row, String value) {
        TextView textView = new TextView(this);
        textView.setText(value);
        textView.setPadding(8, 8, 8, 8);

        // Use wrap_content for width so that the column adapts to the content
        TableRow.LayoutParams params = new TableRow.LayoutParams(
                TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.WRAP_CONTENT);
        textView.setLayoutParams(params);

        row.addView(textView);
    }

    private void clearDataRows() {
        for (int i = tableLayout.getChildCount() - 1; i >= 0; i--) {
            View view = tableLayout.getChildAt(i);
            Object tag = view.getTag();
            if (tag != null && (tag.equals("data_row"))) {
                tableLayout.removeViewAt(i);
            }
        }
        displayedJobCardNos.clear(); // Clear header tracking
    }

    private void addJobCardHeader(String shinnum, String party_name, String date) {

        // Create a LinearLayout for the header
        LinearLayout headerLayout = new LinearLayout(this);
        headerLayout.setOrientation(LinearLayout.HORIZONTAL);
        headerLayout.setPadding(8, 8, 8, 8); // Add some padding for better readability

        // Create a TextView for the header text
        TextView headerText = new TextView(this);
        headerText.setText("S.N.: " + shinnum + " | Party: " + party_name + " | Dt: " + date);
        headerText.setPadding(8, 8, 8, 8);
        headerText.setTextSize(16); // Increase text size for visibility
        headerText.setBackgroundColor(getResources().getColor(R.color.header_bg_color)); // Optional: Set background color for header

        // Add the header text to the LinearLayout
        headerLayout.addView(headerText);

        // Add the header layout to the TableLayout
        tableLayout.addView(headerLayout);

        // Add a horizontal line separator below the header
        View separator = new View(this);
        separator.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.MATCH_PARENT, 2)); // Set height of the line
        separator.setBackgroundColor(getResources().getColor(R.color.separator_color)); // Set color for separator (e.g., gray)

        // Add the separator below the header
        tableLayout.addView(separator);
    }

    private void fetchLocationData() {
        // String url = "http://172.16.1.106/WebSalesappApi/api/OnlineQcapi/Getppcloc";

        String url = BASE_URL_6 + ppcloc;
        Log.d("API Request", "Calling API with URL: " + url);

        // Mark that data is being fetched
        isDataFetched = true;

        // Set custom timeout for the request (in milliseconds)
        int timeoutMs = 200000; // seconds timeout for this request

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
                        Toast.makeText(Floor_Dash_Act.this, "Error fetching data", Toast.LENGTH_SHORT).show();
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
        if (availableModules != null) {
            mainIntent.putExtra("AVAILABLE_MODULES", new HashSet<>(availableModules));
        }

        // Start MainActivity
        startActivity(mainIntent);
        finish();
    }
}