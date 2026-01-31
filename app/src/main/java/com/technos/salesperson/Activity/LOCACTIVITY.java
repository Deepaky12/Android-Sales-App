package com.technos.salesperson.Activity;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.technos.salesperson.Adapter.Item;
import com.technos.salesperson.Adapter.MyExceptionHandler;
import com.technos.salesperson.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class LOCACTIVITY extends AppCompatActivity {

    Button draw_btn;

//    private ArrayAdapter<Item> adapt;
//    private boolean isDataFetched = false;
//    private AutoCompleteTextView product_box;
//    private List<Item> itemList; // List to store Item objects (ITEMNO and ITEM_NAME)
//    private String selectedItemNo; // Variable to store the selected ITEMNO
//    Spinner umo_box;
//    TextView stck_avl;
private String spid;
    private String token;
    private String selectedOrgId;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_locactivity);

        Thread.setDefaultUncaughtExceptionHandler(new MyExceptionHandler(this));
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);

        // Log the retrieved values to confirm
        Log.d("SharedPrefs", "SPID: " + spid);
        Log.d("SharedPrefs", "TOKEN: " + token);
        Log.d("SharedPrefs", "selectedOrgId: " + selectedOrgId);

        draw_btn = findViewById(R.id.draw_btn);

        draw_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Force a NullPointerException
                String crash = null;
                crash.length();  // 💥 This will crash the app

                // OR you can also do this:
                // throw new RuntimeException("Manual Crash Test");

                // If you're using Firebase Crashlytics:
                // FirebaseCrashlytics.getInstance().recordException(new RuntimeException("Test Crash"));
            }
        });

//        product_box = findViewById(R.id.product_box);
//        umo_box = findViewById(R.id.umo_box);
//        stck_avl = findViewById(R.id.stck_avl);
//
//        itemList = new ArrayList<>();
//        product_box.setThreshold(1);
//
//        product_box.addTextChangedListener(new TextWatcher() {
//            @Override
//            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
//                // No action needed before text is changed
//            }
//
//            @Override
//            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
//                // Trigger the search as soon as the user types one character or clears the input
//                filterItemList(charSequence.toString());
//            }
//
//            @Override
//            public void afterTextChanged(Editable editable) {
//                // No action needed after text is changed
//            }
//        });
//
//
//        // Set up an item click listener to capture the selected item
//        product_box.setOnItemClickListener((parent, view, position, id) -> {
//            Item selectedItem = itemList.get(position);  // Get the selected item from the list
//            selectedItemNo = selectedItem.getItemNo();  // Get the itemNo
//            String selectedItemName = selectedItem.getItemName();  // Get the itemName
//
//            Log.d("SelectedItem", "Selected Item: " + selectedItemName + " (ItemNo: " + selectedItemNo + ")");
//
//
//            // Display selected item in the product_box (the item name only, not the item number)
//            product_box.setText(selectedItemName);
//            fetchItemUOM(selectedItemNo);
//            fetchStockAvailability(selectedItemNo);
//
//            Toast.makeText(this, "Selected Item No: " + selectedItemNo, Toast.LENGTH_LONG).show();
//        });
//
//        fetchItemNames();
//
//    }
//
//    private void fetchStockAvailability(String selectedItemNo) {
//        String url = "http://114.143.151.6:1100/WebSalesappApi/api/Reportapi/GetSelectedItemStock";
//        String location = "P"; // Your predefined location
//        String dbName = "AGDATA"; // Your predefined database name
//
//        // Construct the final URL with query parameters
//        url += "?frmitemno=" + selectedItemNo + "&toitemno=" + selectedItemNo + "&strloc=" + location + "&strdbnm=" + dbName;
//
//        Log.d("FetchStockURL", "Request URL: " + url);
//
//        // Create a request using Volley
//        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
//                response -> {
//                    try {
//                        if (response.length() > 0) {
//                            // Extract the first object from the response
//                            JSONObject stockData = response.getJSONObject(0);
//                            double stockAvailable = stockData.getDouble("STOCKAVAL");
//
//                            // Set the stock availability in the appropriate view or variable
//                            TextView stockTextView = findViewById(R.id.stck_avl); // Replace with your actual TextView ID
//                            stockTextView.setText(String.valueOf(stockAvailable));
//
//                            Log.d("StockAvailability", "STOCKAVAL: " + stockAvailable);
//                        } else {
//                            Toast.makeText(this, "No stock data found for the selected item.", Toast.LENGTH_SHORT).show();
//                        }
//                    } catch (JSONException e) {
//                        e.printStackTrace();
//                        Toast.makeText(this, "Error parsing stock data.", Toast.LENGTH_SHORT).show();
//                    }
//                },
//                error -> {
//                    error.printStackTrace();
//                    Toast.makeText(this, "Error fetching stock availability: " + error.getMessage(), Toast.LENGTH_SHORT).show();
//                });
//
//        // Add the request to the Volley request queue
//        Volley.newRequestQueue(this).add(jsonArrayRequest);
//    }
//
//    private void fetchItemNames() {
//        String url = "http://114.143.151.6:1100/WebSalesappApi/api/ApltOrdall/GETITEMLIST?strdbnm=AGDATA";
//        Log.d("FetchData", "Fetching item data from URL: " + url);  // Log the API request URL
//
//        RequestQueue requestQueue = Volley.newRequestQueue(this);
//        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
//                new Response.Listener<JSONArray>() {
//                    @Override
//                    public void onResponse(JSONArray response) {
//                        // Parse the response and update the item list
//                        try {
//                            for (int i = 0; i < response.length(); i++) {
//                                JSONObject itemJson = response.getJSONObject(i);
//
//                                String itemNo = itemJson.getString("ITEMNO").trim();
//                                String itemName = itemJson.getString("ITEM_NAME").trim();
//
//                                Item item = new Item(itemNo, itemName);
//                                itemList.add(item);
//
//                            }
//
//                            // After fetching the items, set the adapter
//                            adapt = new ArrayAdapter<>(LOCACTIVITY.this, android.R.layout.simple_dropdown_item_1line, itemList);
//                            product_box.setAdapter(adapt);
//                        } catch (JSONException e) {
//                            e.printStackTrace();
//                            Toast.makeText(LOCACTIVITY.this, "Error parsing data", Toast.LENGTH_SHORT).show();
//                        }
//                    }
//                },
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        if (error instanceof TimeoutError) {
//                            Toast.makeText(LOCACTIVITY.this, "Request timeout, please try again", Toast.LENGTH_SHORT).show();
//                        } else if (error instanceof NoConnectionError) {
//                            Toast.makeText(LOCACTIVITY.this, "No internet connection", Toast.LENGTH_SHORT).show();
//                        } else {
//                            Toast.makeText(LOCACTIVITY.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
//                        }
//                    }
//                });
//
//        // Set a retry policy to handle slow network responses
//        request.setRetryPolicy(new DefaultRetryPolicy(
//                900000,  // Timeout in milliseconds
//                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,  // Max retries
//                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
//
//        requestQueue.add(request);
//    }
//
//
//    private void filterItemList ( final String query){
//            new Thread(new Runnable() {
//                @Override
//                public void run() {
//                    final List<Item> filteredList = new ArrayList<>();
//
//                    for (Item item : itemList) {
//                        // Check if either ITEM_NAME or ITEMNO contains the query (case insensitive)
//                        if (item.getItemName().toLowerCase().contains(query.toLowerCase()) ||
//                                item.getItemNo().toLowerCase().contains(query.toLowerCase())) {
//                            filteredList.add(item);
//                        }
//                    }
//
//                    // Run UI update on the main thread
//                    runOnUiThread(new Runnable() {
//                        @Override
//                        public void run() {
//                            adapt = new ArrayAdapter<>(LOCACTIVITY.this, android.R.layout.simple_dropdown_item_1line, filteredList);
//                            product_box.setAdapter(adapt);
//                        }
//                    });
//                }
//            }).start();
//        }
//    private void fetchItemUOM(String itemNo) {
//        String url = "http://114.143.151.6:1100/WebSalesappApi/api/ApltOrdall/GETITEMUOMLIST?itemno=" + itemNo + "&strdbnm=AGDATA";
//
//        Log.d("FetchUOM", "Fetching UOM data for ITEMNO: " + itemNo + " from URL: " + url);  // Log the API request URL
//
//        RequestQueue requestQueue = Volley.newRequestQueue(this);
//        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
//                new Response.Listener<JSONArray>() {
//                    @Override
//                    public void onResponse(JSONArray response) {
//                        try {
//                            List<String> uomList = new ArrayList<>();
//                            String defaultUOM = "NOS"; // Default value to check for
//
//                            for (int i = 0; i < response.length(); i++) {
//                                JSONObject uomJson = response.getJSONObject(i);
//
//                                String uom = uomJson.getString("UOM").trim();
//                                uomList.add(uom);
//
//                                // Check if the STOCKUNIT is "NOS" and set it as the default if present
//                                if (uomJson.getString("STOCKUNIT").equals("NOS")) {
//                                    defaultUOM = "NOS";
//                                }
//                            }
//
//                            // Set up the adapter for the spinner
//                            ArrayAdapter<String> uomAdapter = new ArrayAdapter<>(LOCACTIVITY.this, android.R.layout.simple_spinner_item, uomList);
//                            uomAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
//                            umo_box.setAdapter(uomAdapter);
//
//                            // Set the default UOM to "NOS" if found, otherwise select the first item
//                            int defaultPosition = uomList.indexOf(defaultUOM);
//                            if (defaultPosition != -1) {
//                                umo_box.setSelection(defaultPosition);
//                            } else {
//                                umo_box.setSelection(0); // Default to the first item if "NOS" is not available
//                            }
//
//                            Log.d("FetchUOM", "UOM data fetched and spinner updated.");
//
//                        } catch (JSONException e) {
//                            e.printStackTrace();
//                            Toast.makeText(LOCACTIVITY.this, "Error parsing UOM data", Toast.LENGTH_SHORT).show();
//                        }
//                    }
//                },
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        if (error instanceof TimeoutError) {
//                            Toast.makeText(LOCACTIVITY.this, "Request timeout, please try again", Toast.LENGTH_SHORT).show();
//                        } else if (error instanceof NoConnectionError) {
//                            Toast.makeText(LOCACTIVITY.this, "No internet connection", Toast.LENGTH_SHORT).show();
//                        } else {
//                            Toast.makeText(LOCACTIVITY.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
//                        }
//                    }
//                });
//
//        // Set a retry policy to handle slow network responses
//        request.setRetryPolicy(new DefaultRetryPolicy(
//                900000,  // Timeout in milliseconds
//                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,  // Max retries
//                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
//
//        requestQueue.add(request);
    }
    }

