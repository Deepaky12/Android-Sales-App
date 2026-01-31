package com.technos.salesperson.Activity;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.technos.salesperson.Adapter.OrderCustomer;
import com.technos.salesperson.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class PDFVIEW_ACT extends AppCompatActivity {

    private AutoCompleteTextView autoCompleteTextView;
    private RequestQueue requestQueue;
    private ArrayList<OrderCustomer> orderCustomers;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pdfview);

        // Initialize AutoCompleteTextView, RequestQueue, and OrderCustomer list
        autoCompleteTextView = findViewById(R.id.autoCompleteTextView);
        requestQueue = Volley.newRequestQueue(this);
        orderCustomers = new ArrayList<>();

        // Log for debugging purposes
        Log.d("PDFVIEW_ACT", "Activity Created. Initializing API call...");

        // Call the function to fetch order numbers from the API
        fetchOrderNumbers();
    }

    private void fetchOrderNumbers() {
        // Define the API URL
        String url = "http://172.16.1.110/WebSalesappApi/api/reportapi/GETPENDORD?strdbnm=BHI";

        Log.d("PDFVIEW_ACT", "Fetching order numbers from URL: " + url);

        // Create a JsonArrayRequest to get the data
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        // Log the API response
                        Log.d("PDFVIEW_ACT", "API Response: " + response.toString());

                        // Parse the response and extract 'ordno' and 'custid'
                        for (int i = 0; i < response.length(); i++) {
                            try {
                                JSONObject orderObject = response.getJSONObject(i);
                                String ordno = orderObject.getString("ordno");
                                String custid = orderObject.getString("custid");

                                // Log order details
                                Log.d("PDFVIEW_ACT", "Order " + (i + 1) + ": ordno=" + ordno + ", custid=" + custid);

                                // Add OrderCustomer object to the list
                                orderCustomers.add(new OrderCustomer(ordno, custid));
                            } catch (JSONException e) {
                                Log.e("PDFVIEW_ACT", "JSON parsing error: " + e.getMessage());
                            }
                        }

                        // Check if we received any data
                        if (orderCustomers.isEmpty()) {
                            Log.d("PDFVIEW_ACT", "No orders received from the API.");
                            Toast.makeText(PDFVIEW_ACT.this, "No orders found.", Toast.LENGTH_SHORT).show();
                        }

                        // Set up the adapter for AutoCompleteTextView with order numbers
                        ArrayList<String> orderNumbers = new ArrayList<>();
                        for (OrderCustomer order : orderCustomers) {
                            orderNumbers.add(order.getOrdno());
                        }

                        ArrayAdapter<String> adapter = new ArrayAdapter<>(PDFVIEW_ACT.this, android.R.layout.simple_dropdown_item_1line, orderNumbers);
                        autoCompleteTextView.setAdapter(adapter);

                        Log.d("PDFVIEW_ACT", "AutoCompleteTextView populated with order numbers.");
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Handle the error response
                        Log.e("PDFVIEW_ACT", "Error fetching data: " + error.getMessage());
                        Toast.makeText(PDFVIEW_ACT.this, "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });

        // Optionally, you can set a retry policy if needed
        jsonArrayRequest.setRetryPolicy(new DefaultRetryPolicy(
                DefaultRetryPolicy.DEFAULT_TIMEOUT_MS,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        // Add the request to the request queue
        requestQueue.add(jsonArrayRequest);
    }
}
