package com.technos.salesperson.ONLINEQC;

import static com.technos.salesperson.Adapter.ApiConstants.BASE_URL_1;
//import static com.technos.salesperson.Adapter.ApiConstants.BASE_URL_2;
import static com.technos.salesperson.Adapter.ApiConstants.PRODDASH_OG;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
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
import com.technos.salesperson.Adapter.ApiConstants;
import com.technos.salesperson.Adapter.MenuItem;
import com.technos.salesperson.Adapter.MyExceptionHandler;
import com.technos.salesperson.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ProdEntryAct extends AppCompatActivity {

    private Spinner loc_spinner;  // Spinner instead of AutoCompleteTextView
    // Declare list to hold LOCATION descriptions
    private List<String> locationList = new ArrayList<>();

    // Declare list to hold only LOCATION values
    private List<String> locationDescList = new ArrayList<>();  //store the location

    // Declare list to hold LOCDESC values
    private List<String> locationFullDescList = new ArrayList<>(); // store the locdesc
    private ArrayAdapter<String> adapter;
    private TableLayout tableLayout;
    private Set<String> displayedJobCardNos = new HashSet<>(); // Set to track displayed job card numbers
    private Button refresh, clear,draw_btn,save_btn;
    private ImageView arrow;
    private ProgressBar progressBar;
    Spinner departmentSpinner;
    // Declare variables to store the selected LOCATION and LOCDESC
    private String savedLocation = "";
    private String savedLocationDesc = "";

    // Variables to store the selected department code and description
    String selectedDepartmentCode = "";
    String selectedDepartmentDesc = "";
    // Flag to prevent multiple API calls
    private boolean isDataFetched = false;
    private EditText searchEditText;
    private List<JSONObject> allRows = new ArrayList<>();  // To store all the fetched data for later search
    private List<JSONObject> allData = new ArrayList<>();
    private EditText typeOfProductionEditText;
    private Handler handler = new Handler();
    private Runnable filterRunnable;
    ArrayList<MenuItem> menuItems;
    private EditText prod_type_box, jbcard_no_box,partyid_box,item_id_box,party_order_box;
    ProgressBar progressBar_refresh;
    String token = "gVhQZQvFjmo09x12uS1U0YgMkLPH5Owso1hDYaGf-EfFYukfKRYzsno76_Nrfq_DQhiOJasRDdvdUHEYiaAVOlX9CQkcUCxcPZbe70EUsTLRQc0dyITh7PWpDR8A1UMbVECcFhw2EeK0vBAZi_kPcVns0QFTmKlgoXNV88-No53PiOBaQrwTTSf1f6g7MzurXO0QJcsg02mg1kZyeVVZNHwiyYRAbuYu8l_Dy0Yau9YOZEL1P7MEWCUWAKY3n0QNdQR9p1CsVAUoSPrtH5w_VNqtIDPS1LtlP8g9ha_r4UWeZ29qW9dYFECnL43uI9wjKx-FcfFdDAZSFTi_k2OR1A";

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_prod_entry);

        Thread.setDefaultUncaughtExceptionHandler(new MyExceptionHandler(this));

        Intent intent = getIntent();
        menuItems = getIntent().getParcelableArrayListExtra("menuItems");

        // Retrieve the menuItems list
        //menuItems = intent.getParcelableArrayListExtra("menuItems");

        refresh = findViewById(R.id.refresh);
        clear = findViewById(R.id.clear);
        arrow = findViewById(R.id.arrow);
        progressBar = findViewById(R.id.progressBar);
        draw_btn = findViewById(R.id.draw_btn);
        // save_btn = findViewById(R.id.save_btn);
        tableLayout = findViewById(R.id.tableLayout);
        // Find the Spinner in your layout
        Spinner departmentSpinner = findViewById(R.id.department_text);
        loc_spinner = findViewById(R.id.loc_spinner);  // Initialize Spinner
        searchEditText = findViewById(R.id.searchEditText);
        prod_type_box = findViewById(R.id.prod_type_box);  // Initialize Spinner
        jbcard_no_box = findViewById(R.id.jbcard_no_box);  // Initialize Spinner
        partyid_box = findViewById(R.id.partyid_box);  // Initialize Spinner
        item_id_box = findViewById(R.id.item_id_box);  // Initialize Spinner
        progressBar_refresh = findViewById(R.id.progressBar_refresh);  // Initialize Spinner
        typeOfProductionEditText = findViewById(R.id.typeOfProductionEditText);  // EditText for production type filter

        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedCompanyName = sharedPreferences.getString("selectedCompanyName", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
        String spname = sharedPreferences.getString("SPNAME", null);

        setupTypeWatchers();

        // Add TextWatcher for Item No filter
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
                // Not needed in this case
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
                String itemNoQuery = searchEditText.getText().toString().trim();
                String prodTypeQuery = typeOfProductionEditText.getText().toString().trim();
                //filterData(itemNoQuery, prodTypeQuery); // Call filter method with both queries
                // setupTypeWatchers(); // Call filter method with both queries
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });

        // Add TextWatcher for Type of Production filter
        typeOfProductionEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
                // Not needed in this case
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
                String itemNoQuery = searchEditText.getText().toString().trim();
                String prodTypeQuery = typeOfProductionEditText.getText().toString().trim();
                //filterData(itemNoQuery, prodTypeQuery); // Call filter method with both queries
                //  setupTypeWatchers();
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });


        // Trigger the API call to fetch data when the activity starts
        if (!isDataFetched) {
            fetchLocationData();
        }

        // initLocText();

// Department codes and descriptions in a Map
        Map<String, List<String>> departmentMap = new HashMap<>();
        departmentMap.put("BF", Arrays.asList("Bolt/Screw Forging"));
        departmentMap.put("SC", Arrays.asList("Screw Forging"));
        departmentMap.put("NF", Arrays.asList("Nut Forging"));
        departmentMap.put("TT", Arrays.asList("TAPPING","THREADING"));  // Multiple values for TT
        //departmentMap.put("TH", Arrays.asList("THREADING"));  // Multiple values for TT
        departmentMap.put("WD", Arrays.asList("Wire Draw"));
        departmentMap.put("AND", Arrays.asList("Annealing"));

// Create an ArrayAdapter using the department codes and descriptions
        List<String> departmentList = new ArrayList<>();
        for (Map.Entry<String, List<String>> entry : departmentMap.entrySet()) {
            String key = entry.getKey();
            List<String> values = entry.getValue();

            for (String value : values) {
                departmentList.add(key + " - " + value);
            }
        }

// Create an adapter for the spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, departmentList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

// Set the adapter to the Spinner
        departmentSpinner.setAdapter(adapter);

// Set a listener for when an item is selected in the spinner
        departmentSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                String selectedItem = (String) parentView.getItemAtPosition(position);

                // Split the selected item to extract the department code and description
                String[] selectedParts = selectedItem.split(" - ");
                if (selectedParts.length == 2) {
                    selectedDepartmentCode = selectedParts[0];  // Department code (e.g., "BF")
                    selectedDepartmentDesc = selectedParts[1];  // Department description (e.g., "Business Finance")
                }

                // Optionally, show the selected code and description
                Log.d("Selected Department", "Code: " + selectedDepartmentCode + ", Description: " + selectedDepartmentDesc);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parentView) {
                // Handle the case when no item is selected
            }
        });


//        save_btn.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                proceedWithSelectedItems();
//            }
//        });

        // String token = getIntent().getStringExtra("TOKEN");
        int dockey = getIntent().getIntExtra("DOCKEY", -1);  // Default to -1 if no DOCKEY is found
        // String spid = getIntent().getStringExtra("SPID");

        // Now you have the TOKEN, DOCKEY, and SPID, you can use them as needed
        Log.d("QCDetailActivity", "TOKEN: " + token);
        Log.d("QCDetailActivity", "DOCKEY: " + dockey);
        Log.d("QCDetailActivity", "SPID: " + spid);

        draw_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (savedLocation == null || savedLocation.isEmpty()) {
                    Toast.makeText(getApplicationContext(), "Please select a location first.", Toast.LENGTH_SHORT).show();
                    return; // Stop further execution
                }

                Spinner departmentSpinner = findViewById(R.id.department_text);

                // Get the selected item from the spinner (this will be something like "NF - Nut forging")
                String selectedItem = departmentSpinner.getSelectedItem().toString();
                String location = loc_spinner.getSelectedItem().toString();

                SharedPreferences sharedPreference = getSharedPreferences("AppPrefs", MODE_PRIVATE);
                String isoDocNum = sharedPreference.getString("ISO_DOC_NUM", null);  // Default value is null if not found


                // Split the string to get the department code and description
                String[] parts = selectedItem.split(" - ");
                String selectedCode = parts[0];  // For example "NF"
                String selectedDescription = parts[1];  // For example "Nut forging"

                // Clear the table layout before refreshing
                // tableLayout.removeAllViews();

                String jbcard = jbcard_no_box.getText().toString().trim();
                String prtyid = partyid_box.getText().toString().trim();
                String prodtype = prod_type_box.getText().toString().trim();
                String itemid = item_id_box.getText().toString().trim();
//                String part_order = party_order_box.getText().toString().trim();

                draw_btn.setVisibility(View.INVISIBLE);
                progressBar.setVisibility(View.VISIBLE); // Corrected this line

                String url = BASE_URL_1 + PRODDASH_OG + "?" +
                 //       String url = "http://172.16.1.106/WebSalesappApi/api/OnlineQcapi/" + PRODDASH_OG + "?" +
                        "stlclmn1=White" +
                        "&stlclmn2=23FF11CD11" +
                        "&stlclmn3=Yellow" +
                        "&strloc=" + savedLocation +
                        "&strdept=" + selectedCode +
                        "&strjbcrd=" + (jbcard.isEmpty() ? "%25%25" : jbcard) +
                        "&stritm=" + (itemid.isEmpty() ? "%25%25" : itemid) +
                        "&strparty=" + (prtyid.isEmpty() ? "%25%25" : prtyid) +
                        "&strprdtyp=" + (prodtype.isEmpty() ? "%25%25" : prodtype);


                fetchProductionData(url);
                Log.d("print","proddashog :" + url);
            }
        });

        arrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

// OnClickListener for Refresh Button
        refresh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Spinner departmentSpinner = findViewById(R.id.department_text);

                // Get the selected item from the spinner (this will be something like "NF - Nut forging")
                String selectedItem = departmentSpinner.getSelectedItem().toString();
                String location = loc_spinner.getSelectedItem().toString();

                SharedPreferences sharedPreference = getSharedPreferences("AppPrefs", MODE_PRIVATE);
                String isoDocNum = sharedPreference.getString("ISO_DOC_NUM", null);  // Default value is null if not found


                // Split the string to get the department code and description
                String[] parts = selectedItem.split(" - ");
                String selectedCode = parts[0];  // For example "NF"
                String selectedDescription = parts[1];  // For example "Nut forging"

                // Clear the table layout before refreshing
                // tableLayout.removeAllViews();

                String jbcard = jbcard_no_box.getText().toString().trim();
                String prtyid = partyid_box.getText().toString().trim();
                String prodtype = prod_type_box.getText().toString().trim();
                String itemid = item_id_box.getText().toString().trim();
                // String part_order = party_order_box.getText().toString().trim();

                refresh.setVisibility(View.INVISIBLE);
                progressBar_refresh.setVisibility(View.VISIBLE); // Corrected this line

                String url = BASE_URL_1 + PRODDASH_OG + "?" +
                        "stlclmn1=White" +
                        "&stlclmn2=23FF11CD11" +
                        "&stlclmn3=Yellow" +
                        "&strloc=" + savedLocation +
                        "&strdept=" + selectedCode +
                        "&strjbcrd=" + (jbcard.isEmpty() ? "%25%25" : jbcard) +
                        "&stritm=" + (itemid.isEmpty() ? "%25%25" : itemid) +
                        "&strparty=" + (prtyid.isEmpty() ? "%25%25" : prtyid) +
                        "&strprdtyp=" + (prodtype.isEmpty() ? "%25%25" : prodtype);


                fetchProductionData(url);
            }
        });

// OnClickListener for Clear Button
        clear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Clear the table layout
                tableLayout.removeAllViews();
            }
        });

        //fetchLocationData();
    }

    private void filterData(String itemNoQuery, String prodTypeQuery) {
        // Clear the table before adding filtered data
        tableLayout.removeAllViews();

        // Add headers back if needed
        new Thread(new Runnable() {
            @Override
            public void run() {
                List<JSONObject> filteredData = new ArrayList<>();

                // Filter the data in the background based on both Item No and Type of Production
                for (int i = 0; i < allData.size(); i++) {
                    try {
                        JSONObject obj = allData.get(i);
                        String itemNo = obj.getString("ITEMNO").trim();
                        String prodType = obj.getString("ProdTypeDesc").trim();

                        // If query matches ItemNo or Type of Production, add the row to the filtered list
                        if (itemNo.contains(itemNoQuery) && prodType.contains(prodTypeQuery)) {
                            filteredData.add(obj);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }

                // Now update the UI on the main thread with the filtered data
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        // Re-add the rows to the table for the filtered data
                        for (JSONObject obj : filteredData) {
                            try {
                                String jobCardNo = obj.getString("WSIssueNo").trim();
                                String date = obj.getString("WSIssueDt").trim();
                                String productionType = obj.getString("ProdTypeDesc").trim();
                                String custid = obj.getString("CUSTID").trim();
                                String ordno = obj.getString("PONO").trim();

                                // Add the job card header if it hasn't been added yet
                                if (!displayedJobCardNos.contains(jobCardNo)) {
                                    addJobCardHeader(jobCardNo, date, productionType,custid,ordno);
                                    displayedJobCardNos.add(jobCardNo);
                                }

                                addTableRow(obj); // Add filtered row to the table
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        }
                    }
                });
            }
        }).start();
    }

    private void fetchLocationData() {
        //String url = "http://114.143.151.6:901/WebSalesappApi/api/OnlineQcapi/Getppcloc";
         //String url = "http://172.16.1.106/WebSalesappApi/api/OnlineQcapi/Getppcloc";
        String url = ApiConstants.BASE_URL_1 + ApiConstants.ppclocs;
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
                        Toast.makeText(ProdEntryAct.this, "Error fetching location data", Toast.LENGTH_SHORT).show();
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

    private void proceedWithSelectedItems(String uom,String jobCardNo, String itemNo, String itemDesc,String process, String issueQty, String specialReq,String prod_type,String prodtypeuid,String grpid,String formattedDate,String process_desc,String process_no,String wsissid) {

//        try {
//            SharedPreferences sharedPreferenc = getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE);
//            String savedResponse = sharedPreferenc.getString("productionData", null);
//
//            JSONObject proddata = new JSONObject(savedResponse);
//            String ploc = proddata.optString("PLOCATION", "No value found");
//            String plocdesc = proddata.optString("PLOCDESC", "No value found");
//        } catch (JSONException e) {
//            e.printStackTrace();  // Handle the exception here
//        }

        // Get the department spinner
        Spinner departmentSpinner = findViewById(R.id.department_text);

        // Get the selected item from the spinner (this will be something like "NF - Nut forging")
        String selectedItem = departmentSpinner.getSelectedItem().toString();
        String location = loc_spinner.getSelectedItem().toString();

        // Split the string to get the department code and description
        String[] parts = selectedItem.split(" - ");
        String selectedCode = parts[0];  // For example "NF"
        String selectedDescription = parts[1];  // For example "Nut forging"

        // Get the token, spid, and dockey from the intent (assuming they're passed from the previous activity)
        //  String token = getIntent().getStringExtra("TOKEN");
        //  String spid = getIntent().getStringExtra("SPID");
        int dockey = getIntent().getIntExtra("DOCKEY", -1);

        // Create lists to store the selected items and their details
        ArrayList<String> selectedItems = new ArrayList<>();
        ArrayList<String> selectedItemDetails = new ArrayList<>();

        // Adding item number, special requirement, and details about the selected item
        selectedItems.add(itemNo);
        selectedItems.add(specialReq);
        selectedItemDetails.add(itemDesc + " - " + issueQty + " | Job Card No: " + jobCardNo);

        ArrayList<String> locationLists = new ArrayList<>();
        locationLists.add(savedLocation);

        // Log the items being passed (for debugging purposes)
        Log.d("ProceedWithSelectedItems", "Selected Item No: " + itemNo);
        Log.d("ProceedWithSelectedItems", "Selected Item Desc: " + itemDesc);
        Log.d("ProceedWithSelectedItems", "Selected Item Issue Qty: " + issueQty);
        Log.d("ProceedWithSelectedItems", "Selected Job Card No: " + jobCardNo);
        Log.d("ProceedWithSelectedItems", "Selected Department Code: " + selectedCode);
        Log.d("ProceedWithSelectedItems", "Selected Department Description: " + selectedDescription);

        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);

        // Passing data via Intent to the next Activity (Bolt_Screw_Activity)
        Intent intent = new Intent(ProdEntryAct.this, Prod_Entry_Save_Act.class);
        // intent.putExtra("ITEM_NO", "0933BH021220");  // BF
        //  intent.putExtra("ITEM_NO", "09340206"); // SC
        intent.putExtra("ITEM_NO", itemNo); // NF
        intent.putExtra("ITEM_DESC", itemDesc);
        intent.putExtra("ISSUE_QTY", issueQty);
        intent.putExtra("JOB_CARD_NO", jobCardNo);  // PROD DASH API  (passss)
        intent.putExtra("TOKEN", token);
        intent.putExtra("DOCKEY", dockey);
        intent.putExtra("SPID", spid);
        intent.putExtra("PUOM", uom);
        intent.putStringArrayListExtra("LOC", locationLists);
        intent.putExtra("SPECIAL REQUIREMENT", specialReq);
        intent.putExtra("SELECTED_DEPARTMENT_CODE", selectedCode); // Pass the department code
        intent.putExtra("SELECTED_DEPARTMENT_DESC", selectedDescription); // Pass the department description  (passs)
        intent.putExtra("PROCESS", process); // Pass the department description    (passss)
        // intent.putExtra("PROCESS", "FG"); // Pass the department description
        intent.putExtra("DEPTID", selectedDepartmentCode); // Pass the department description
        intent.putExtra("DEPTDESC", selectedDepartmentDesc); // Pass the department description
        //intent.putExtra("DEPTID", ); // Pass the department description
        intent.putExtra("PRODTYPE", prod_type); // Pass the department description
        intent.putExtra("PRODTYPEUID", prodtypeuid); // Pass the department description
        intent.putExtra("GRPID", grpid); // Pass the department description     (passss)
        intent.putExtra("PLOCDESC", process_desc); // Pass the department description     (passss)
        intent.putExtra("ISSUEDATE", formattedDate); // Pass the department description     (passss)
        intent.putExtra("PROCESS_NO", process_no); // Pass the department description     (passss)
        intent.putExtra("WSIssueID", wsissid); // Pass the department description     (passss)
        intent.putExtra("LOCATION", savedLocation); // Pass the department description     (passss)
        intent.putExtra("PLOCATION", savedLocation); // Pass the department description     (passss)
        intent.putParcelableArrayListExtra("menuItems", menuItems);

        Log.d("SendIntent", "Sending prod to bolt: " + menuItems);

        // Log the extras that are being passed to the next activity
        Log.d("IntentExtras", "ITEM_NO: " + itemNo);
        Log.d("IntentExtras", "ITEM_DESC: " + itemDesc);
        Log.d("IntentExtras", "ISSUE_QTY: " + issueQty);
        Log.d("IntentExtras", "JOB_CARD_NO: " + jobCardNo);
        Log.d("IntentExtras", "TOKEN: " + token);
        Log.d("IntentExtras", "DOCKEY: " + dockey);
        Log.d("IntentExtras", "SPID: " + spid);
        Log.d("IntentExtras", "SPECIAL REQUIREMENT: " + specialReq);
        Log.d("IntentExtras", "SELECTED_DEPARTMENT_CODE: " + selectedCode);
        Log.d("IntentExtras", "SELECTED_DEPARTMENT_DESC: " + selectedDescription);
        Log.d("IntentExtras", "LOCATION SENDING: " + savedLocation);
        Log.d("IntentExtras", "dept id: " + selectedDepartmentCode);
        Log.d("IntentExtras", "dept desc: " + selectedDepartmentDesc);
        Log.d("IntentExtras", "wissueid: " + wsissid);
        Log.d("IntentExtras", "prod type: " + prod_type);
        Log.d("IntentExtras", "prod type uid: " + prodtypeuid);
        Log.d("IntentExtras", "process_no: " + process_no);


        // Start the new Activity
        startActivity(intent);
    }

    private void fetchProductionData(String url) {
        RequestQueue queue = Volley.newRequestQueue(this);
        // Define timeout settings
        int socketTimeout = 6000000; // seconds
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

                            saveResponseToSharedPreferences(response);
                            allData.clear(); // Clear previous data
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject obj = response.getJSONObject(i);
                                allData.add(obj); // Add fetched data to the list

                                String jobCardNo = obj.getString("WSIssueNo").trim();
                                String dateString = obj.getString("WSIssueDt").trim();
                                String productionType = obj.getString("ProdTypeDesc").trim();
                                String custid = obj.getString("CUSTID").trim();
                                String ordno = obj.getString("PONO").trim();
                                String wsissid = obj.getString("WSIssueID").trim();

                                if (!displayedJobCardNos.contains(jobCardNo)) {
                                    // Parse the original date string
                                    SimpleDateFormat originalFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
                                    SimpleDateFormat targetFormat = new SimpleDateFormat("dd/MM/yyyy");

                                    try {
                                        Date dates = originalFormat.parse(dateString);
                                        String formattedDate = targetFormat.format(dates); // Converts to "14/04/2021"

                                        // Call the method with formatted date
                                        addJobCardHeader(jobCardNo, formattedDate, productionType, custid, ordno);
                                    } catch (Exception e) {
                                        e.printStackTrace(); // Handle parsing exception if any
                                    }

                                    displayedJobCardNos.add(jobCardNo);
                                }

                                addTableRow(obj);

                                searchEditText.setVisibility(View.VISIBLE);
                                // typeOfProductionEditText.setVisibility(View.VISIBLE);
                                draw_btn.setVisibility(View.VISIBLE);
                                progressBar.setVisibility(View.GONE);

                            }
                        } catch (JSONException e) {
                            e.printStackTrace();


                            draw_btn.setVisibility(View.VISIBLE);
                            progressBar.setVisibility(View.GONE);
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
                        Toast.makeText(ProdEntryAct.this, "Error fetching data", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        // Set retry policy
        jsonArrayRequest.setRetryPolicy(policy);

        // Add request to queue
        queue.add(jsonArrayRequest);
    }

    private void saveResponseToSharedPreferences(JSONArray response) {
        SharedPreferences sharedPreferences = getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        // Convert the response to string and save it
        editor.putString("productionData", response.toString());
        editor.apply(); // Commit changes asynchronously
    }

//    private void addTableRow(JSONObject obj) throws JSONException {
//        TableRow row = new TableRow(this);
//        row.setBackgroundResource(R.drawable.row_border);
//
//        String jobCardNo = obj.getString("WSIssueNo").trim();
//        String itemNo = obj.getString("ITEMNO").trim();
//        String itemDesc = obj.getString("ITEMDESC").trim();
//        String prod_type = obj.getString("ProdTypeUID").trim();
//        String process = obj.getString("PLOCATION").trim();
//        String issueQty = obj.getString("WSIssueQty").trim();
//        String prodQty = obj.getString("WSProdQty").trim();
//        String shortCloseQty = obj.getString("ShortClosedQty").trim();
//        String balanceQty = obj.getString("BalQty").trim();
//        String uom = obj.getString("PUOM").trim();
//        String specialReq = obj.getString("SpecialReq").trim();
//
//        // Create the checkbox and align it properly in the first column
//        LinearLayout checkboxLayout = new LinearLayout(this);
//        checkboxLayout.setOrientation(LinearLayout.HORIZONTAL);
//
//        // Add the checkbox
//        CheckBox checkBox = new CheckBox(this);
//        checkBox.setTag(itemNo);
//        checkboxLayout.addView(checkBox);
//
//        // Add the checkboxLayout to the first column (select item column)
//        row.addView(checkboxLayout);
//
//        // Set an OnCheckedChangeListener to trigger the method when checkbox is clicked
//        checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
//            @Override
//            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
//                // Call proceedWithSelectedItems method when the checkbox is checked/unchecked
//                proceedWithSelectedItems(jobCardNo, itemNo, itemDesc,process, issueQty, specialReq,prod_type);
//            }
//        });
//
//        // Add the rest of the data to the other columns
//        addTextViewToRow(row, itemNo);
//        addTextViewToRow(row, itemDesc);
//        addTextViewToRow(row, process);
//        addTextViewToRow(row, issueQty);
//        addTextViewToRow(row, prodQty);
//        addTextViewToRow(row, shortCloseQty);
//        addTextViewToRow(row, balanceQty);
//        addTextViewToRow(row, uom);
//        addTextViewToRow(row, specialReq);
//
//        // Add the row to the TableLayout
//        tableLayout.addView(row);
//    }

    private void addTableRow(JSONObject obj) throws JSONException {
        TableRow row = new TableRow(this);
        row.setTag("data_row"); // Tagging for later removal
        row.setBackgroundResource(R.drawable.row_border);
        row.setClickable(true); // Make the row clickable
        row.setFocusable(true);

        String jobCardNo = obj.getString("WSIssueNo").trim();
        String itemNo = obj.getString("ITEMNO").trim();
        String itemDesc = obj.getString("ITEMDESC").trim();
        String prod_type = obj.getString("ProdTypeID").trim();
        String prod_typeuid = obj.getString("ProdTypeUID").trim();
        String process = obj.getString("PLOCATION").trim();
        String issueQty = obj.getString("WSIssueQty").trim();
        String prodQty = obj.getString("WSProdQty").trim();
        String shortCloseQty = obj.getString("ShortClosedQty").trim();
        String balanceQty = obj.getString("BalQty").trim();
        String uom = obj.getString("PUOM").trim();
        String specialReq = obj.getString("SpecialReq").trim();
        String grpid = obj.getString("GrpUID").trim();
        String dateString = obj.getString("WSIssueDt").trim();
        String process_desc = obj.getString("PLOCDESC").trim();
        String process_no = obj.getString("PFSubID").trim();
        String wsissid = obj.getString("WSIssueID").trim();

        // Parse the original date string
            SimpleDateFormat originalFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
            SimpleDateFormat targetFormat = new SimpleDateFormat("dd/MM/yyyy");

            try {
                Date date = originalFormat.parse(dateString);
                String formattedDate = targetFormat.format(date); // Converts to "14/04/2021"

        // Set an OnClickListener on the entire row
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                proceedWithSelectedItems(uom,jobCardNo, itemNo, itemDesc, process, issueQty, specialReq, prod_type,prod_typeuid,grpid,formattedDate,process_desc,process_no,wsissid);
            }
        });

        // Add the rest of the data to the columns
        addTextViewToRow(row, itemNo);
        addTextViewToRow(row, itemDesc);
        addTextViewToRow(row, process);
        addTextViewToRow(row, issueQty);
        addTextViewToRow(row, prodQty);
        addTextViewToRow(row, shortCloseQty);
        addTextViewToRow(row, balanceQty);
        addTextViewToRow(row, uom);
        addTextViewToRow(row, specialReq);

        // Add the row to the TableLayout
        tableLayout.addView(row);

            } catch (Exception e) {
                e.printStackTrace(); // Handle parsing exception if any
            }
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

    private void addJobCardHeader(String jobCardNo, String date, String productionType,String custid, String ordno) {
        // Create a LinearLayout for the header
        LinearLayout headerLayout = new LinearLayout(this);
        headerLayout.setOrientation(LinearLayout.HORIZONTAL);
        headerLayout.setPadding(8, 8, 8, 8); // Add some padding for better readability
        headerLayout.setTag("job_card_header"); // 🔸 Tag the header layout

        // Create a TextView for the header text
        TextView headerText = new TextView(this);
        headerText.setText("Job Card No: " + jobCardNo + " | Date: " + date + " | Type of Production: " + productionType + " | Customer ID: " + custid + " | Order No: " + ordno);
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

    private void clearDataRows() {
        for (int i = tableLayout.getChildCount() - 1; i >= 0; i--) {
            View view = tableLayout.getChildAt(i);
            Object tag = view.getTag();
            if (tag != null && (tag.equals("data_row") || tag.equals("job_card_header"))) {
                tableLayout.removeViewAt(i);
            }
        }
        displayedJobCardNos.clear(); // Clear header tracking
    }

    private void setupTypeWatchers() {
        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (filterRunnable != null) {
                    handler.removeCallbacks(filterRunnable);
                }

                filterRunnable = new Runnable() {
                    @Override
                    public void run() {
                        String itemNoQuery = searchEditText.getText().toString().trim();
                        String prodTypeQuery = typeOfProductionEditText.getText().toString().trim();
                        filterData(itemNoQuery, prodTypeQuery);
                    }
                };

                handler.postDelayed(filterRunnable, 400); // 400ms delay
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        };

        searchEditText.addTextChangedListener(watcher);
        typeOfProductionEditText.addTextChangedListener(watcher);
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
        //  String token = getIntent().getStringExtra("TOKEN");
        //  String spid = getIntent().getStringExtra("SPID");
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