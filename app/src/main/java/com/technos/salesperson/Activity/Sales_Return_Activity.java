package com.technos.salesperson.Activity;

import static androidx.constraintlayout.helper.widget.MotionEffect.TAG;

import static com.technos.salesperson.Adapter.ApiConstants.BASE_URL_6;
import static com.technos.salesperson.Adapter.ApiConstants.FETCHING_INV_SALES;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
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
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.airbnb.lottie.L;
import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.technos.salesperson.Adapter.ApiConstants;
import com.technos.salesperson.Adapter.CashEntry_GET;
import com.technos.salesperson.Adapter.GlobalData;
import com.technos.salesperson.Adapter.INVSales;
import com.technos.salesperson.Adapter.InvoiceAdapter;
import com.technos.salesperson.Adapter.Item;
import com.technos.salesperson.Adapter.ItemonInv;
import com.technos.salesperson.Adapter.MenuItem;
import com.technos.salesperson.Adapter.MyExceptionHandler;
import com.technos.salesperson.Adapter.ProductDetails;
import com.technos.salesperson.Adapter.SalesAdapter;
import com.technos.salesperson.Adapter.customer_loc;
import com.technos.salesperson.R;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.Style;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import javax.mail.*;
import javax.mail.internet.*;

public class Sales_Return_Activity extends BaseActivity{

    private ImageView arrow, add_image_Prdct, show_btn;
    private ProgressBar progressBar;
    private ArrayList<ProductDetails> productDetailsList; // Assuming this holds your product data
    private List<ItemonInv> itemLists = new ArrayList<>();
    private SalesAdapter salesAdapter;
    private RequestQueue requestQueue;
    //private static final String TOKEN = "YNqq6sjUZXpc47ytGeF5cjSFQ_acdP_OmuvfRAcaRxFunXUrySUC_ex4RncRRTVz-GUV0nPINzS_yxa2vOrDgpxdkYR5IvYr0iu-pgM32xdmO7pwZronhC1NfXBaUarxR9XGhP-ZnuuhO8pVD3GbFvg0URCQnAcq2-QdNLSe4bhlrVSjUC4U1FK-bB14sWRrY3Il1RqbrAmEYW1ERFf8bpLm9EH1kc8D_YdtflY-OSzGifeNvQXdqzx76-ajGsZEjAcsD7M_ExI-iwqvMKZ5IINsb11FMfdtwugA2Ty1bj-vGUBdfel3q9hFPoSMRkHrqf9c9_kMCJp9dc7VSU5n3A";
    private AutoCompleteTextView product_box, customerBox,customer_loc_box ;
    private List<String> names = new ArrayList<>();
    private ArrayList<ProductDetails> salesList;
    private static final int REQUEST_CODE_ADD_PRODUCT = 1;
    private Spinner invoiceBox;
    private EditText qty_box, date_box,returned_by;
    private String email1; // Variable to store EMAIL1
    private String email2; // Variable to store EMAIL2
    private Spinner spinner_one;
    private ArrayAdapter<String> adapters;
    private ArrayList<INVSales> invsale;

    //private ArrayList<ProductDetails> salesList = new ArrayList<>();
    private List<String> customerName = new ArrayList<>();
    private List<Item> itemList; // List to store Item objects (ITEMNO and ITEM_NAME)
    private String selectedItemNo;
    private ArrayAdapter<String> nameAdapter;
    private View overlayView;
    String selectedStreet;
    String selectedName;
    private Button btn,btns;
    private String selectedIdCust;
    private TextView no_of_product,item_no;
    private List<CashEntry_GET> customerList = new ArrayList<>();
    private String token;  // Variable to hold the token
    private String location;  // Variable to hold the loc
    private ArrayList<String> suggestionsList = new ArrayList<>();
    private ArrayList<String> allLocationsList = new ArrayList<>(); // This will hold all the data
    private ArrayAdapter<String> locadapters;
    private ArrayList<ItemonInv> productLists = new ArrayList<>();
    private ArrayAdapter<String> adaptrs;
    private ArrayList<String> productDescList = new ArrayList<>();
    private List<customer_loc> customerLocList = new ArrayList<>();
    private ArrayAdapter<customer_loc> adapterss;
    private ArrayList<MenuItem> menuItems;

    @SuppressLint({"MissingInflatedId", "WrongViewCast", "RestrictedApi"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sales_return);

        Thread.setDefaultUncaughtExceptionHandler(new MyExceptionHandler(this));
        menuItems = getIntent().getParcelableArrayListExtra("menuItems");

        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
        String selectedCompanyName = sharedPreferences.getString("selectedCompanyName", null);

        // Initialize views
        arrow = findViewById(R.id.arrow);
        add_image_Prdct = findViewById(R.id.add_image_Prdct);
        show_btn = findViewById(R.id.show_btn);
        progressBar = findViewById(R.id.progressBar);
        btn = findViewById(R.id.btn);
        no_of_product = findViewById(R.id.no_of_product);

        // Input fields
        product_box = findViewById(R.id.product_box);
        spinner_one = findViewById(R.id.spinner_one);
        qty_box = findViewById(R.id.qty_box);
        date_box = findViewById(R.id.date_box);
        invoiceBox = findViewById(R.id.invoice_box);
        customerBox = findViewById(R.id.customerBox);
        returned_by = findViewById(R.id.returned_by);
        item_no = findViewById(R.id.item_no);
        customer_loc_box = findViewById(R.id.customer_loc_box);
//                btns = findViewById(R.id.btns);
//
//               btns.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                // Force a NullPointerException
//                String crash = null;
//                crash.length();  // 💥 This will crash the app
//
//                // OR you can also do this:
//                // throw new RuntimeException("Manual Crash Test");
//
//                // If you're using Firebase Crashlytics:
//                // FirebaseCrashlytics.getInstance().recordException(new RuntimeException("Test Crash"));
//            }
//        });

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

        arrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

      //  token = getIntent().getStringExtra("TOKEN");

        if (token != null && !token.isEmpty()) {
            // Token is valid, proceed with your logic
            Log.d("SecondActivity", "Received Token: " + token);
        } else {
            // Handle the case where token is missing
            Toast.makeText(this, "No token received", Toast.LENGTH_LONG).show();
        }

        itemList = new ArrayList<>();
        invsale = new ArrayList<>();

        salesList = new ArrayList<>();

        adapters = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, customerName);
        customerBox.setAdapter(adapters);
        customerBox.setThreshold(1);

        productDetailsList = new ArrayList<>();
        salesAdapter = new SalesAdapter(productDetailsList);

        updateProductCount();

        // Fetch customer data from the API to populate the spinner
        disableUserInteractions();

     //   String spid = getIntent().getStringExtra("SPID");
        fetchCustomerSuggestions(spid);

        customer_loc_box.setThreshold(1); // Trigger filtering after 1 character

        // Set an item click listener for AutoCompleteTextView
        customer_loc_box.setOnItemClickListener((parent, view, position, id) -> {
            customer_loc selectedLoc = (customer_loc) parent.getItemAtPosition(position);
            location = selectedLoc.getLocation();
            // Optionally show a toast to confirm selection
            //Toast.makeText(LOCACTIVITY.this, "Selected Location: " + location, Toast.LENGTH_LONG).show();
        });

        // Fetch all location data when the activity is created
        fetchLocationData();

        customerBox.setOnItemClickListener((parent, view, position, id) -> {
            // Get the selected customer info
            String selectedInfo = (String) parent.getItemAtPosition(position);
            Log.d(L.TAG, "Selected customer: " + selectedInfo);

            boolean customerFound = false;

            // Disable user interactions while fetching invoices
            disableUserInteractions();

            // Show a Toast to inform the user that invoices are being fetched

            AlertDialog.Builder builders = new AlertDialog.Builder(this);
            builders.setMessage("Fetching invoices for selected customer, please wait...")
                    .setCancelable(false) // User cannot dismiss the dialog by tapping outside of it
                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            // This will close the dialog when the user clicks OK
                            dialog.dismiss();
                        }
                    });

            // Show the AlertDialog
            AlertDialog alerts = builders.create();
            alerts.show();

            // Loop through the customer list to find the selected customer
            for (CashEntry_GET customer : customerList) {
                String displayText = String.format("ID: %s, Name: %s", customer.getIdCust(), customer.getNameCust());
                Log.d(L.TAG, "Checking customer: " + displayText);

                // If a match is found, set the selected customer data
                if (displayText.trim().equals(selectedInfo.trim())) {
                    selectedIdCust = customer.getIdCust().trim();
                    selectedName = customer.getNameCust().trim();
                    //    selectedStreet = customer.getLocation().trim();
                    Log.d(L.TAG, "Customer found: ID=" + selectedIdCust + ", Name=" + selectedName);

                    fetchEmailsForSelectedCustomer(selectedName);

                    // Fetch invoices for the selected customer
                    fetchInvoices(selectedIdCust);  // This call will handle the blocking of UI while fetching invoices
                    customerFound = true;
                    break;
                }
            }

            // If no customer was found, log an error and clear the selected customer data
            if (!customerFound) {
                Log.e(L.TAG, "No matching customer found for selection: " + selectedInfo);
                selectedIdCust = null;  // Clear selectedIdCust if no matching customer found
            }

            // Log the customer ID after selection
            Log.d(L.TAG, "CUSTID after customer selection: " + selectedIdCust);
        });


        // Set input types
        qty_box.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);

        // Initialize spinner with options
        List<String> spinnerItems = new ArrayList<>();
        spinnerItems.add("Discount");
        spinnerItems.add("Sales Return Transaction");
        spinnerItems.add("Dead on Arrival");
        spinnerItems.add("Representative");
        spinnerItems.add("Sales Support Unit");

//        spinnerItems.add("DISC");
//        spinnerItems.add("SRT");
//        spinnerItems.add("DOA");
//        spinnerItems.add("REP");
//        spinnerItems.add("SSU");

        ArrayAdapter<String> sa = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, spinnerItems);
        spinner_one.setAdapter(sa);

        // Add product button click listener
        add_image_Prdct.setOnClickListener(v -> {
            // Collect the data from input fields
            String product = product_box.getText().toString();
            String invoice = invoiceBox.getSelectedItem().toString();  // Get the selected IDINVC from the Spinner
            String date = date_box.getText().toString();
            String spinnerSelection = spinner_one.getSelectedItem().toString(); // Get selected item from spinner_one
            String itemno = item_no.getText().toString().trim();

            BigDecimal qty = BigDecimal.ZERO;

            // Parse the quantity as BigDecimal
            try {
                qty = new BigDecimal(qty_box.getText().toString());
            } catch (NumberFormatException e) {
                Toast.makeText(Sales_Return_Activity.this, "Invalid Quantity", Toast.LENGTH_LONG).show();
                return; // Exit if quantity is invalid
            }

            // Create a ProductDetails object with the collected data
            ProductDetails productDetails = new ProductDetails(product, invoice, date, qty, spinnerSelection,itemno);

            // Add the product details to the sales list
            salesList.add(productDetails);

            int totalProducts = salesList.size();
            no_of_product.setText("No. of products: " + totalProducts);

            // Clear the input fields after adding the product details
            product_box.setText("");  // Clear product input field
            invoiceBox.setSelection(0);  // Reset the Spinner to the first item (optional)
            date_box.setText("");     // Clear date input field
            qty_box.setText("");      // Clear quantity input field
            spinner_one.setSelection(0); // Reset spinner_one to the first item (optional)
            item_no.setText(""); // Clear the itemNo TextView
        });

// Show button listener to handle showing the product list
        show_btn.setOnClickListener(v -> {
            // Pass the list of products to Add_Product_Activity
            Intent intent = new Intent(Sales_Return_Activity.this, Add_Product_Activity.class);
            intent.putParcelableArrayListExtra("productList", salesList); // Pass the list
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivityForResult(intent, REQUEST_CODE_ADD_PRODUCT);
        });

        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Call your method and pass the token
                btn.setVisibility(View.GONE);  // Hide the button
                progressBar.setVisibility(View.VISIBLE);  // Show the progress bar

                makeAPIRequest(token);
//                if (token != null && !token.isEmpty()) {
//                    makeAPIRequest(token);  // Pass the token to your API method
//                } else {
//                    Toast.makeText(Sales_Return_Activity.this, "Token is missing!", Toast.LENGTH_LONG).show();
//                }
            }
        });

        invoiceBox.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Log.d("Invoice Selection", "Selected position: " + position);

                if (selectedIdCust == null) {
                    Toast.makeText(Sales_Return_Activity.this, "Please select a customer first!", Toast.LENGTH_LONG).show();
                    return;
                }

                if (position > 0) {
                    // Get the selected invoice object by position
                    INVSales selectedInvoice = invsale.get(position - 1);  // Adjust index if needed

                    // Use invoice.getIdInvC() to get the invoice ID (invnum)
                    String selectedInvoiceId = selectedInvoice.getIdInvC(); // Getting the invoice ID

                    AlertDialog.Builder builder = new AlertDialog.Builder(Sales_Return_Activity.this);
                    builder.setMessage("Fetching Items as per the selected invoice, please wait...")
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
                    // Fetch the items for the selected invoice or descriptions
                    disableUserInteractions();
                    fetchInvoiceItems(selectedInvoiceId);

                    // Set the date_box with the invoice date (assuming 'getInvDate' returns the date)
                    String invoiceDate = selectedInvoice.getInvDate();  // Assuming `getInvDate` returns a date string
                    date_box.setText(invoiceDate);  // Display the date in the date_box
                } else {
                    // If no invoice is selected, clear the item number and date box
                    item_no.setText("");
                    date_box.setText("");
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing when nothing is selected
            }
        });

        adaptrs = new ArrayAdapter<String>(this, android.R.layout.simple_dropdown_item_1line, productDescList) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                // Get the item for the current position
                String itemDesc = getItem(position);

                // Create a TextView to display only the description
                TextView textView = (TextView) super.getView(position, convertView, parent);
                textView.setText(itemDesc.split(" - ")[1]); // Set description only in the product_box

                return textView;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                // Get the item for the current position
                String itemDesc = getItem(position);

                // Create a TextView to display the item and description (item - description)
                TextView textView = new TextView(Sales_Return_Activity.this);
                textView.setText(itemDesc); // In dropdown show both item and description (item - desc)
                return textView;
            }
        };


        product_box.setThreshold(1);

        adaptrs = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, productDescList);
        // Set up the AutoCompleteTextView for descriptions
        product_box.setAdapter(adaptrs);

        product_box.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
                fetchInvoiceItems(charSequence.toString());
//                if (charSequence.length() > 1) { // Only search after 2 characters
//                     // Trigger fetch based on user input
//                }
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });

        product_box.setOnItemClickListener((parent, view, position, id) -> {
            String selectedDesc = product_box.getText().toString();
            // Split to get the item part from "item - description"
            String selectedItem = selectedDesc.split(" - ")[0];

            for (ItemonInv product : productLists) {
                if (product.getItem().equalsIgnoreCase(selectedItem)) {
                    item_no.setText(product.getItem());  // Set item number in item_no TextView
                    break;
                }
            }
        });


    }

    private void fetchEmailsForSelectedCustomer(String nameCust) {
      //  String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
        String selectedId = getIntent().getStringExtra("selectedOrgId");
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);

        // Construct the full URL with the orgId as a query parameter
        String url = ApiConstants.BASE_URL_6 + ApiConstants.FOR_EMAIL1_EMAIL2 + "?strdbnm=" + selectedOrgId;
      //  String url = "http://172.16.1.110/WebApltechnoApiWithAuth/api/ApltArRcptall/GETARCUS";

        @SuppressLint("RestrictedApi") JsonArrayRequest emailRequest = new JsonArrayRequest(
                Request.Method.GET, url, null,
                response -> {
                    try {
                        boolean emailFound = false;

                        // Iterate through the response to find matching NAMECUST
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject customerObject = response.getJSONObject(i);
                            String apiNameCust = customerObject.getString("NAMECUST").trim();

                            // Check if NAMECUST matches the selected customer name
                            if (apiNameCust.equals(nameCust)) {
                                email1 = customerObject.getString("EMAIL1").trim();
                                email2 = customerObject.getString("EMAIL2").trim();

                                // Log the fetched emails for debugging purposes
                                Log.d(TAG, "Email1: " + email1);
                                Log.d(TAG, "Email2: " + email2);
                                emailFound = true;
                                break;
                            }
                        }

                        if (!emailFound) {
                            runOnUiThread(() -> {
                               // Toast.makeText(Sales_Return_Activity.this, "No emails found for the selected customer.", Toast.LENGTH_LONG).show();
                            });
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        runOnUiThread(() -> {
                            Toast.makeText(Sales_Return_Activity.this, "Error parsing email data.", Toast.LENGTH_LONG).show();
                        });
                    }
                },
                error -> {
                    Log.e(TAG, "Error fetching email data: ", error);
                    runOnUiThread(() -> {
                       // Toast.makeText(Sales_Return_Activity.this, "Error fetching email data.", Toast.LENGTH_LONG).show();
                    });
                }
        );

        // Set a retry policy and add the request to the queue
        emailRequest.setRetryPolicy(new DefaultRetryPolicy(
                60000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));
        requestQueue.add(emailRequest);
    }

    private void fetchInvoiceItems(String invnum) {
        // Get the selected organization ID
       // String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
        String selectedId = getIntent().getStringExtra("selectedOrgId");
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);

        // Construct the URL using the base URL, endpoint, and dynamic parameters
        String url = BASE_URL_6 + FETCHING_INV_SALES + "?invnum=" + invnum + "&strdbnm=" + selectedOrgId;

        Log.d("Invoice Fetch", "Fetching invoice details for search term: " + invnum);

        // Create a Volley request queue
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        try {
                            ArrayList<String> descList = new ArrayList<>();
                            // Parse the response
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject productJson = response.getJSONObject(i);
                                String desc = productJson.getString("DESC").trim(); // Trim spaces
                                String item = productJson.getString("ITEM").trim();

                                // Create a Product object and add it to the list
                                ItemonInv product = new ItemonInv();
                                product.setDesc(desc);
                                product.setItem(item);

                                productLists.add(product);
                                // Format both item and desc into one string for the suggestions
                                String suggestion = item + " - " + desc;
                                descList.add(suggestion); // Add item-desc string to suggestion list
                                enableUserInteractions();
                            }

                            // Add the new descriptions to the adapter, keeping existing suggestions intact
                            for (String desc : descList) {
                                if (!productDescList.contains(desc)) {
                                    productDescList.add(desc);  // Add new description if not already present
                                }
                            }
                            enableUserInteractions();

                            // Update the adapter with the new descriptions
                            adaptrs.notifyDataSetChanged();  // Notify the adapter that data has changed
                            enableUserInteractions();

                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(Sales_Return_Activity.this, "Error fetching invoice details", Toast.LENGTH_LONG).show();
                            enableUserInteractions();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                    }
                });

        // Add the request to the Volley request queue
        Volley.newRequestQueue(this).add(jsonArrayRequest);
    }

    @SuppressLint("RestrictedApi")
    private void fetchInvoices(String idCust) {
        // Construct the full URL using the base URL and endpoint from ApiConstants
       // String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
        String selectedId = getIntent().getStringExtra("selectedOrgId");
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);

        String url = BASE_URL_6 + ApiConstants.GET_INVOICES_BY_CUST_ID_ENDPOINT
                + "?idCust=" + idCust.trim()
                + "&strdbnm=" + selectedOrgId;

        Log.d("TAG", "Fetching invoices for customer ID: " + idCust.trim());

        // Log the selectedOrgId to verify its value
        Log.d(L.TAG, "Fetching Pending Invoices with selectedOrgId: " + selectedOrgId);

        // Disable user interactions while fetching invoices
        disableUserInteractions();

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET, url, null,
                response -> {
                    Log.d("TAG", "API response: " + response.toString());

                    try {
                        List<String> invoiceIds = new ArrayList<>(); // To store unique invoice IDs
                        invoiceIds.add("Select INV"); // Default blank entry

                        // Parse the response and sum up the outSamt for all invoices
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject invoiceObject = response.getJSONObject(i);
                            Log.d("TAG", "Processing invoice: " + invoiceObject.toString());

                            try {
                                String idInvC = invoiceObject.getString("IDINVC").trim();
                                String invDate = invoiceObject.getString("INVDATE").trim();

                                // Add the invoice ID to the list
                                invoiceIds.add(idInvC);  // Add ID to the list

                                // Optionally create an INVSales object if needed
                                INVSales invoice = new INVSales(idInvC, invDate);
                                invsale.add(invoice);  // Add to sales list for further use
                            } catch (JSONException e) {
                                Log.e("TAG", "Error parsing invoice fields: " + e.getMessage());
                            }
                        }

                        // Check if there are no invoices in the list
                        if (invoiceIds.size() == 1) { // Only the blank entry is there
                            runOnUiThread(() -> {
                                // Show a Toast message indicating no pending invoices
                                Toast.makeText(Sales_Return_Activity.this, "No pending invoices for the selected customer.", Toast.LENGTH_LONG).show();
                            });
                        }

                        // Update the UI with all fetched invoices and the total sum
                        runOnUiThread(() -> {
                            // Update the invoice box with the list of invoices
                            ArrayAdapter<String> invoiceAdapter = new ArrayAdapter<>(this,
                                    android.R.layout.simple_dropdown_item_1line, invoiceIds);
                            invoiceBox.setAdapter(invoiceAdapter);
                            invoiceBox.setVisibility(View.VISIBLE); // Show the invoiceBox
                        });

                    } catch (Exception e) {
                        Log.e("TAG", "Error processing API response: " + e.getMessage());
                    } finally {
                        // Hide the progress bar once done
                        runOnUiThread(() -> {
                            //progressBars.setVisibility(View.GONE);
                            // Re-enable user interactions after fetching invoices
                            enableUserInteractions();
                        });
                    }
                },
                error -> {
                    Log.e("TAG", "fetchInvoices: Error fetching data", error);
                    Toast.makeText(this, "Error fetching invoice data", Toast.LENGTH_LONG).show();
                    // Hide the progress bar on error
                    runOnUiThread(() -> {
                        // progressBars.setVisibility(View.GONE);
                        // Re-enable user interactions in case of error
                        enableUserInteractions();
                    });
                }
        );

        // Add the request to the Volley request queue
        RequestQueue requestQueue = Volley.newRequestQueue(this);
        jsonArrayRequest.setRetryPolicy(new DefaultRetryPolicy(
                60000, // Timeout in milliseconds (60 seconds)
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));
        requestQueue.add(jsonArrayRequest);
    }

//    private void filterItemList(String query) {
//        List<Item> filteredList = new ArrayList<>();
//
//        for (Item item : itemList) {
//            // Check if the item name contains the query (case insensitive)
//            if (item.getItemName().toLowerCase().contains(query.toLowerCase())) {
//                filteredList.add(item);
//            }
//        }
//
//        // Create a new adapter with the filtered list and update AutoCompleteTextView
//        ArrayAdapter<Item> adapter = new ArrayAdapter<>(Sales_Return_Activity.this, android.R.layout.simple_dropdown_item_1line, filteredList);
//        product_box.setAdapter(adapter);
//    }

    @SuppressLint("RestrictedApi")
    private void fetchLocationData() {
     //   String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
        String selectedId = getIntent().getStringExtra("selectedOrgId");
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);

        String url = ApiConstants.BASE_URL_6 + ApiConstants.GET_LOC + "?strdbnm=" + selectedOrgId;

        // Create a request queue
        RequestQueue requestQueue = Volley.newRequestQueue(this);

        // Create the request
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        // Parse the response and populate the list
                        try {
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject locObject = response.getJSONObject(i);
                                String location = locObject.getString("LOCATION").trim(); // Trim to remove any excess spaces
                                String description = locObject.getString("DESC").trim();

                                // Create a new customer_loc object and add it to the list
                                customer_loc customerLocation = new customer_loc(location, description);
                                customerLocList.add(customerLocation);
                            }

                            // Set the adapterss to the AutoCompleteTextView
                            adapterss = new ArrayAdapter<>(Sales_Return_Activity.this, android.R.layout.simple_dropdown_item_1line, customerLocList);
                            customer_loc_box.setAdapter(adapterss);

                            // Now that the adapter is set, add the TextWatcher
                            customer_loc_box.addTextChangedListener(new TextWatcher() {
                                @Override
                                public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {}

                                @Override
                                public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
                                    // Trigger filtering after the first character (length > 0)
                                    if (charSequence.length() >= 1) {
                                        adapterss.getFilter().filter(charSequence.toString());
                                    } else {
                                        // If the input is empty, reset the suggestions (can also be removed if you want to keep suggestions even for empty input)
                                        adapterss.getFilter().filter("");
                                    }
                                }

                                @Override
                                public void afterTextChanged(Editable editable) {}
                            });


                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(Sales_Return_Activity.this, "Error parsing the response.", Toast.LENGTH_LONG).show();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
                Toast.makeText(Sales_Return_Activity.this, "Error fetching location data.", Toast.LENGTH_LONG).show();
            }
        });

        // Add the request to the queue
        requestQueue.add(jsonArrayRequest);
    }


//    private void filterLocations(String query) {
//        suggestionsList.clear();
//
//        // Iterate through all locations and filter based on the query
//        for (String location : allLocationsList) {
//            if (location.toLowerCase().contains(query.toLowerCase())) {
//                suggestionsList.add(location);
//            }
//        }
//
//        // Notify the adapter that the data has changed
//        locadapters.notifyDataSetChanged();
//    }

    private void updateProductCount() {
        //no_of_product.setText(String.valueOf(salesList.size()));
         int totalProducts = salesList.size();
         no_of_product.setText("No. of products: " + totalProducts);//Update the product count
    }

    private void makeAPIRequest(String token) {

        if (location == null || location.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Please select proper location from the suggestion", Toast.LENGTH_LONG).show();
            return;  // Exit early if no location is selected or if it's empty
        }

        if (salesList.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Please select at least one product", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;  // Exit early if no products are selected
        }

        String customerName = customerBox.getText().toString().trim();
        if (customerName.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Please select a customer", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }

        String locs = customer_loc_box.getText().toString().trim();
        if (locs.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Please select a Location", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }

        String returne_dby = returned_by.getText().toString().trim();
        if (returne_dby.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Please select a Returned by", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }
       // String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();

        // Show the progress bar or loading state (optional)
        progressBar.setVisibility(View.VISIBLE);

        // Create the parameters for the request as a JSON object
        JSONObject jsonParams = new JSONObject();

        try {
            // Parse amount fields

            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
            // Get the current date and time in the required format
            String currentDate = dateFormat.format(new Date());

            SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
            String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
           // String token = sharedPreferences.getString("TOKEN", null);
            String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);

            //   String spid = getIntent().getStringExtra("SPID");
            String returnedby = returned_by.getText().toString().trim();
            String loc = customer_loc_box.getText().toString().trim();
           // String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();

            jsonParams.put("ENTRYNO", -111);  // Set ENTRYNO to 0
            jsonParams.put("SRTNNO", " ");  // Example placeholder value
            jsonParams.put("CUSTID", selectedIdCust.trim());
            jsonParams.put("NAMECUST", selectedName.trim());
            jsonParams.put("LOCATION", location);
            jsonParams.put("RETURNEDBY", returnedby);
            jsonParams.put("CREATEDBY", spid);
            jsonParams.put("CREATEDDATE", currentDate);
            //jsonParams.put("strdbnm", selectedOrgId);
           // jsonParams.put("strdbnm", "APLTDT");

            // Create the 'SLDTL' array
            JSONArray sldtlArray = new JSONArray();

            // Loop through the salesList and add invoice details to the 'SLDTL' array
            for (int i = 0; i < salesList.size(); i++) {
                ProductDetails invoice = salesList.get(i);

                // Get the invoice number and ensure it's in the correct format
                String invNo = invoice.getInvoice();
                String productname = invoice.getProduct();
                String remark = invoice.getSpinnerOne();
                String itemno = invoice.getItemno();

                //String remark = spinner_one.getSelectedItem().toString();

                Log.d("makeApiRequest", "Processing invoice ID: " + invNo);

                // Remove backslashes (escape character for backslash)
                invNo = invNo.replaceAll("\"", "");
                invNo = invNo.trim();  // Remove any leading or trailing spaces

                Log.d("makeApiRequest", "Processed INVNO: " + invNo);  // Log after cleaning

                // Get other invoice details
                BigDecimal qty = invoice.getQuantity();

                // Format the invoice date for the server (ensure the date is valid)
                String formattedDate = InvoiceAdapter.formatDateForServer(invoice.getDate());
                if (formattedDate.isEmpty()) {
                    // Log.e("makeApiRequest", "Invalid date for invoice: " + invNo);
                    continue;  // Skip this invoice if the date is invalid
                }

                //  Log.d("makeApiRequest", "Formatted Invoice Date (String): " + formattedDate);

// Convert the formatted date (yyyyMMdd) string to a long (decimal value)
                long dateAsDecimal = 0;
                try {
                    dateAsDecimal = Long.parseLong(formattedDate);  // Parse the string as a long (decimal)
                } catch (NumberFormatException e) {
                    Log.e("makeApiRequest", "Error converting date string to decimal: " + formattedDate, e);
                    continue;  // Skip if there is an error
                }

// Log the decimal date representation
                Log.d("makeApiRequest", "Formatted Invoice Date (Decimal): " + dateAsDecimal);

// Create the JSON object for this invoice
                JSONObject sldtl = new JSONObject();
                try {

                   // String remark = spinner_one.getSelectedItem().toString();

                    sldtl.put("ENTRYNO", -111);  // Set ENTRYNO to -111
                    sldtl.put("SRNO", i + 1);  // Set SRNO as the index + 1
                    sldtl.put("INVNO", invNo);  // Sending the correctly formatted invoice number
                    sldtl.put("INVDATE", dateAsDecimal);  // Send the date as a decimal (long value)
                    sldtl.put("ITEMNO", itemno);  // Assuming this is a field from your data
                    sldtl.put("ITEMDESC", productname);  // The product description
                    sldtl.put("QTY", qty);  // Quantity
                    sldtl.put("REMARK", remark);  // Remark from the spinner

                    Log.d("makeApiRequest", "Formatted Invoice Date (decimal): " + dateAsDecimal);
                } catch (JSONException e) {
                    Log.e("makeApiRequest", "Error creating JSON object: " + e.getMessage());
                }
                // Add the invoice object to the array
                sldtlArray.put(sldtl);
            }

            // Add the 'SLDTL' array to the final parameters
            jsonParams.put("SLDTL", sldtlArray);

            // Log the final JSON payload before sending
            Log.d("makeApiRequest", "Sending JSON data to API: " + jsonParams.toString());

        } catch (JSONException e) {
            Log.e("makeApiRequest", "Failed to construct JSON payload: " + e.getMessage(), e);
            progressBar.setVisibility(View.GONE);
            return;  // Exit early if the JSON construction fails
        }

        // Configure timeout and retry policy
        int timeoutMs = 300000;
        RetryPolicy retryPolicy = new DefaultRetryPolicy(
                timeoutMs,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        );
        //String selectedId = getIntent().getStringExtra("selectedOrgId");
        Context context = getApplicationContext();
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
       //String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        // String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
        String selectedCompanyName = sharedPreferences.getString("selectedCompanyName", null);
        // Make the API request
        StringRequest stringRequest = new StringRequest(Request.Method.POST,
                ApiConstants.BASE_URL_6 + ApiConstants.SALES_ENDPOINT + "?strdbnm=" + selectedOrgId,  // Combine base URL and endpoint
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        progressBar.setVisibility(View.GONE);

                        Log.d("makeApiRequest", "Response From API: " + response);

                        AlertDialog.Builder builder = new AlertDialog.Builder(Sales_Return_Activity.this);
                        builder.setMessage("API Response: " + response) // Show the API response in the message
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

                        if (response != null && response.contains("Sales Return Entry Successfully Saved")) {

                            // Extract the sales return entry number using regular expressions
                            String salesReturnNumber = extractSalesReturnNumber(response);

                                    Intent intent = getIntent();
                                    Set<String> availableModules = (Set<String>) intent.getSerializableExtra("AVAILABLE_MODULES");
                                   // String token = intent.getStringExtra("TOKEN");
                                  //  String spid = intent.getStringExtra("SPID");
                            SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
                            String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
                           // String token = sharedPreferences.getString("TOKEN", null);
                            String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);


                            if (!salesReturnNumber.isEmpty()) {
                                        
                                        Log.d("makeApiRequest", "Sales Return Number: " + salesReturnNumber);
                                        Intent nextintent = new Intent(Sales_Return_Activity.this, Sales_return_Submitted_Activity.class);
                                        nextintent.putExtra("SALES_RETURN_NUMBER", salesReturnNumber);
                                        nextintent.putExtra("AVAILABLE_MODULES", new HashSet<>(availableModules));
                                        nextintent.putExtra("TOKEN", token);
                                        intent.putParcelableArrayListExtra("menuItems", menuItems);
                                        intent.putExtra("selectedOrgId", selectedOrgId);
                                        nextintent.putExtra("SPID", spid);
                                        nextintent.putExtra("selectedCompanyName", selectedCompanyName);
                                        startActivity(nextintent);

                                        customerBox.setText("");
                                        customer_loc_box.setText("");
                                        returned_by.setText("");
                                        salesList.clear(); // Clears the list

                                        new Sales_Return_Activity.SendEmailTask(salesReturnNumber).execute();

                                    } else {
                                        // If order number or entry number is invalid, show a message and do not proceed
                                       // Toast.makeText(getApplicationContext(), "Not found sales return number. Please try again.", Toast.LENGTH_LONG).show();
                                        AlertDialog.Builder builders = new AlertDialog.Builder(Sales_Return_Activity.this);
                                        builders.setMessage("Not found sales return number. Please try again.")
                                                .setCancelable(false) // User cannot dismiss the dialog by tapping outside of it
                                                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                                    public void onClick(DialogInterface dialog, int id) {
                                                        // This will close the dialog when the user clicks OK
                                                        dialog.dismiss();
                                                    }
                                                });

                                        // Show the AlertDialog
                                        AlertDialog alerts = builders.create();
                                        alerts.show();
                                        resetUIToButton();
                                    }

                            } else if (response != null && response.contains("Error !!!")) {
                                // Handle error response
                                Toast.makeText(getApplicationContext(), "Error: " + response, Toast.LENGTH_LONG).show();
                            AlertDialog.Builder builders = new AlertDialog.Builder(Sales_Return_Activity.this);
                            builders.setMessage("Error: " + response)
                                    .setCancelable(false) // User cannot dismiss the dialog by tapping outside of it
                                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog, int id) {
                                            // This will close the dialog when the user clicks OK
                                            dialog.dismiss();
                                        }
                                    });

                            // Show the AlertDialog
                            AlertDialog alerts = builders.create();
                            alerts.show();
                            resetUIToButton();
                            } else {
                                // In case of an unexpected response
                                Toast.makeText(getApplicationContext(), "Unexpected response: " + response, Toast.LENGTH_LONG).show();
                            AlertDialog.Builder builders = new AlertDialog.Builder(Sales_Return_Activity.this);
                            builders.setMessage("Unexpected response: " + response)
                                    .setCancelable(false) // User cannot dismiss the dialog by tapping outside of it
                                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog, int id) {
                                            // This will close the dialog when the user clicks OK
                                            dialog.dismiss();
                                        }
                                    });

                            // Show the AlertDialog
                            AlertDialog alerts = builders.create();
                            alerts.show();
                            resetUIToButton();
                            }
                        }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

                        progressBar.setVisibility(View.GONE);
                        if (error.networkResponse != null) {
                            Log.e("makeApiRequest", "Status Code: " + error.networkResponse.statusCode);
                            Log.e("makeApiRequest", "Response Body: " + new String(error.networkResponse.data));
                            resetUIToButton();
                        } else {
                            Log.e("makeApiRequest", "No network response available.");
                            resetUIToButton();
                           // Toast.makeText(getApplicationContext(), "Upload failed: " + error.getMessage(), Toast.LENGTH_LONG).show();
                            AlertDialog.Builder builders = new AlertDialog.Builder(Sales_Return_Activity.this);
                            builders.setMessage("Upload failed: " + error.getMessage())
                                    .setCancelable(false) // User cannot dismiss the dialog by tapping outside of it
                                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog, int id) {
                                            // This will close the dialog when the user clicks OK
                                            dialog.dismiss();
                                        }
                                    });

                            // Show the AlertDialog
                            AlertDialog alerts = builders.create();
                            alerts.show();
                        }
                    }
                }) {

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();

                if (token != null && !token.trim().isEmpty()) {
                    // Trim any extra spaces or quotes from the token (if applicable)
                    String trimmedToken = token.trim();  // Trim spaces

                    // Optional: If the token has extra quotes, remove them
                    if (trimmedToken.startsWith("\"") && trimmedToken.endsWith("\"")) {
                        trimmedToken = trimmedToken.substring(1, trimmedToken.length() - 1);  // Remove surrounding quotes
                    }

                    // Add the Authorization header with Bearer token
                    headers.put("Authorization", "Bearer " + trimmedToken);

                    // Log the token for debugging purposes (avoid logging sensitive information in production)
                    Log.d("makeApiRequest", "Using Token: " + trimmedToken);
                } else {
                    // Handle the case where the token is invalid (for example, token is null or empty)
                    Log.w("makeApiRequest", "Token is null or empty.");
                }
//                if (TOKEN != null && !TOKEN.trim().isEmpty()) {
//                    headers.put("Authorization", "Bearer " + TOKEN);  // No additional quotes here, just the token
//                    Log.d("makeApiRequest", "Using Token: " + TOKEN);
//                }

                // Add content type header for JSON request
                headers.put("Content-Type", "application/json");

                return headers;
            }

            @Override
            public byte[] getBody() throws AuthFailureError {
                // Return the body as bytes if you need to send JSON parameters in the body
                return jsonParams.toString().getBytes(StandardCharsets.UTF_8);  // Convert the JSON to bytes
            }
        };

// Set retry policy to the request (make sure retryPolicy is defined somewhere)
        stringRequest.setRetryPolicy(retryPolicy);

// Use getApplicationContext() to ensure context is not null
        Volley.newRequestQueue(context).add(stringRequest);
    }

    private void resetUIToButton() {
        progressBar.setVisibility(View.GONE);  // Hide the progress bar
        btn.setVisibility(View.VISIBLE);  // Show the button again
    }

    private String extractSalesReturnNumber(String response) {
        // Define a regex pattern to match the "SRT/XXXXXX" format
        String pattern = "SRT/\\d{6}";
        Pattern r = Pattern.compile(pattern);
        Matcher m = r.matcher(response);

        if (m.find()) {
            // Return the matched sales return number
            return m.group(0);
        } else {
            // Return null if the number is not found
            return null;
        }
    }
    @SuppressLint("RestrictedApi")
    private void fetchCustomerSuggestions(String spid) {
        // Retrieve selectedOrgId from GlobalData
       // String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
        String selectedId = getIntent().getStringExtra("selectedOrgId");
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        //String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        // String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
        // Construct the full URL with the orgId as a query parameter
        String url = BASE_URL_6 + ApiConstants.GET_CUSTOMERS_PAYMENT + "?strdbnm=" + selectedOrgId;

        // Log the selectedOrgId to verify its value
        Log.d(TAG, "Fetching customer data with selectedOrgId: " + selectedOrgId);

        @SuppressLint("RestrictedApi") JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET, url, null,
                response -> {
                    names.clear();
                    customerList.clear();
                    Log.d(TAG, "fetchCustomerData: API response received");

                    try {
                        // Parse the response asynchronously
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject customerObject = response.getJSONObject(i);

                            // Extract and trim the values for IDCUST and NAMECUST
                            String idCust = customerObject.getString("IDCUST").trim();  // Trim IDCUST
                            String nameCust = customerObject.getString("NAMECUST").trim();  // Trim NAMECUST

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
//                                // If a match is found, create the display text for dropdown
                                String displayText = String.format("ID: %s, Name: %s", idCust, nameCust);
//
//                                // Store only the necessary data
                                CashEntry_GET customer = new CashEntry_GET(idCust, nameCust);
                                customerList.add(customer);
                                names.add(displayText);  // No need to trim displayText, as it is already clean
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
                            Toast.makeText(Sales_Return_Activity.this, "Error parsing customer data", Toast.LENGTH_LONG).show();
                        });
                    }
                },
                error -> {
                    Log.e(TAG, "fetchCustomerData: Error fetching data", error);
                    runOnUiThread(() -> {
                        Toast.makeText(Sales_Return_Activity.this, "Error fetching customer data", Toast.LENGTH_LONG).show();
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

        // Execute the request in a background thread
        requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(jsonArrayRequest);
    }

    private void enableUserInteractions() {
        if (overlayView != null) {
            overlayView.setVisibility(View.GONE); // Hide the overlay
        }

        // Re-enable UI components like customerBox
        customerBox.setEnabled(true);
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

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_ADD_PRODUCT && resultCode == Activity.RESULT_OK) {
            // Retrieve the updated product list
            ArrayList<ProductDetails> updatedProductList = data.getParcelableArrayListExtra("updatedProductList");

            if (updatedProductList != null) {
                salesList = updatedProductList;
                updateProductCount();  // Update the count with the new list
            }
        }
    }

    private class SendEmailTask extends AsyncTask<Void, Void, Void> {
        private String salesReturnNumber;

        public SendEmailTask(String salesReturnNumber) {

            this.salesReturnNumber = salesReturnNumber;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            try {
                // Prepare the email data
                File pdfFile = createPdfFile();  // Create the PDF file to attach

                String senderMail = GlobalData.getInstance().getEmailUser();
                String passwordSenderMail = GlobalData.getInstance().getEmailPswd();
                String receivermail = GlobalData.getInstance().getEmailAddr();
                String ccEmails = GlobalData.getInstance().getCcAddr();
                String bccEmails = GlobalData.getInstance().getBccAddr();

                String[] toEmails = receivermail.split(",");
                String[] ccEmailList = (ccEmails != null && !ccEmails.isEmpty()) ? ccEmails.split(",") : null;
                String[] bccEmailList = (bccEmails != null && !bccEmails.isEmpty()) ? bccEmails.split(",") : null;


                int port = GlobalData.getInstance().getEmailPort();

                String host = GlobalData.getInstance().getEmailHost();
                Properties properties = new Properties();
                properties.put("mail.smtp.host", host);
                properties.put("mail.smtp.port", port);  // Use port 587 for STARTTLS
                properties.put("mail.smtp.auth", "true");
                properties.put("mail.smtp.starttls.enable", "true");  // Enable STARTTLS

                // Set up email session with authentication
                javax.mail.Session session = Session.getInstance(properties, new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(senderMail, passwordSenderMail);
                    }
                });

                // Create email content
                MimeMessage message = new MimeMessage(session);
                message.setFrom(new InternetAddress(senderMail));  // Explicitly set the sender's address
                // message.addRecipient(Message.RecipientType.TO, new InternetAddress(receivermail));

                // Check if CC and BCC are available and add them if present
//                if (GlobalData.getInstance().getCcAddr() != null && !GlobalData.getInstance().getCcAddr().isEmpty()) {
//                    message.addRecipient(Message.RecipientType.CC, new InternetAddress(GlobalData.getInstance().getCcAddr()));
//                }
//
//                if (GlobalData.getInstance().getBccAddr() != null && !GlobalData.getInstance().getBccAddr().isEmpty()) {
//                    message.addRecipient(Message.RecipientType.BCC, new InternetAddress(GlobalData.getInstance().getBccAddr()));
//                }

                // Add recipients (TO)
                for (String toEmail : toEmails) {
                    message.addRecipient(Message.RecipientType.TO, new InternetAddress(toEmail.trim()));  // Trim to remove any spaces
                }

                if (email1 != null && !email1.isEmpty()) {
                    for (String bccEmail : email1.split(",")) {
                        message.addRecipient(Message.RecipientType.TO, new InternetAddress(bccEmail.trim()));
                    }
                } else {
                    // Show toast if email1 is empty
                    runOnUiThread(() -> {
                        //Toast.makeText(Cash_Entry_Activity.this, "Email1 is empty or not found.", Toast.LENGTH_LONG).show();
                    });
                }

// Now check email2 and add it as a TO recipient
                if (email2 != null && !email2.isEmpty()) {
                    for (String bccEmail : email2.split(",")) {
                        message.addRecipient(Message.RecipientType.TO, new InternetAddress(bccEmail.trim()));
                    }
                } else {
                    // Show toast if email2 is empty
                    runOnUiThread(() -> {
                        //Toast.makeText(Cash_Entry_Activity.this, "Email2 is empty or not found.", Toast.LENGTH_LONG).show();
                    });
                }

// If both emails are empty, show a message saying no emails found.
                if ((email1 == null || email1.isEmpty()) && (email2 == null || email2.isEmpty())) {
                    runOnUiThread(() -> {
                        //Toast.makeText(Cash_Entry_Activity.this, "No valid email addresses found.", Toast.LENGTH_LONG).show();
                    });
                }

// Add CC recipients if available (only if ccEmailList is not empty)
                if (ccEmailList != null && ccEmailList.length > 0) {
                    for (String ccEmail : ccEmailList) {
                        message.addRecipient(Message.RecipientType.CC, new InternetAddress(ccEmail.trim()));
                    }
                }

// Add BCC recipients if available (only if bccEmailList is not null and not empty)
                if (bccEmailList != null && bccEmailList.length > 0) {
                    for (String bccEmail : bccEmailList) {
                        message.addRecipient(Message.RecipientType.BCC, new InternetAddress(bccEmail.trim()));
                    }
                }

                message.setSubject("Android App - PDF Data");

                StringBuilder emailContent = new StringBuilder();

                String locs = customer_loc_box.getText().toString().trim();

                    emailContent.append("Please find the attached PDF file with sales return details.\n\n");
                    emailContent.append("Sales Return Number: ").append(salesReturnNumber).append("\n")
                            .append("Customer ID: ").append(selectedIdCust.trim()).append("\n")
                            .append("Customer Name: ").append(selectedName.trim()).append("\n")
                            .append("Customer Location: " + locs + "\n");

                for (int i = 0; i < salesList.size(); i++) {
                    ProductDetails invoice = salesList.get(i);

                    // Get the invoice number and ensure it's in the correct format
                    String invNo = invoice.getInvoice();
                    String productname = invoice.getProduct();
                    String remark = invoice.getSpinnerOne();
                    String itemno = invoice.getItemno();
                    String date = invoice.getDate();

                    //String remark = spinner_one.getSelectedItem().toString();

                    Log.d("makeApiRequest", "Processing invoice ID: " + invNo);

                    // Remove backslashes (escape character for backslash)
                    invNo = invNo.replaceAll("\"", "");
                    invNo = invNo.trim();  // Remove any leading or trailing spaces

                    Log.d("makeApiRequest", "Processed INVNO: " + invNo);  // Log after cleaning

                    // Get other invoice details
                    BigDecimal qty = invoice.getQuantity();

                    // Format the invoice date for the server (ensure the date is valid)
                    String formattedDate = InvoiceAdapter.formatDateForServer(invoice.getDate());
                    if (formattedDate.isEmpty()) {
                        // Log.e("makeApiRequest", "Invalid date for invoice: " + invNo);
                        continue;  // Skip this invoice if the date is invalid
                    }

                    //  Log.d("makeApiRequest", "Formatted Invoice Date (String): " + formattedDate);

// Convert the formatted date (yyyyMMdd) string to a long (decimal value)
                    long dateAsDecimal = 0;
                    try {
                        dateAsDecimal = Long.parseLong(formattedDate);  // Parse the string as a long (decimal)
                    } catch (NumberFormatException e) {
                        Log.e("makeApiRequest", "Error converting date string to decimal: " + formattedDate, e);
                        continue;  // Skip if there is an error
                    }

// Log the decimal date representation
                    Log.d("makeApiRequest", "Formatted Invoice Date (Decimal): " + dateAsDecimal);
                    emailContent .append("\n\n")
                            .append("SRNO: " + (i + 1) + "\n")
                            .append("INVNO: " + itemno + "\n")
                            .append("INVDATE: " + date + "\n")
                            .append("ITEMNO: " + itemno + "\n")
                            .append("ITEMDESC: " + productname + "\n")
                            .append("QTY: " + qty + "\n\n")
                            .append("REMARK: " + remark + "\n\n");
                }

                // Create email body
//                MimeBodyPart textPart = new MimeBodyPart();
//                StringBuilder emailContentBuilder = new StringBuilder();
//                emailContentBuilder.append("Please find the attached PDF file with sales return details.");
//                emailContentBuilder.append("\n\n");
//               // emailContentBuilder.append(emailContent); // Additional content if needed
//                textPart.setContent(emailContentBuilder.toString(), "text/plain; charset=UTF-8");

                MimeBodyPart textPart = new MimeBodyPart();
                textPart.setContent(emailContent.toString(), "text/plain; charset=UTF-8");

                // Attach the PDF file
                MimeBodyPart attachmentPart = new MimeBodyPart();
                attachmentPart.attachFile(pdfFile);

                // Create multipart message
                Multipart multipart = new MimeMultipart();
                multipart.addBodyPart(textPart);
                multipart.addBodyPart(attachmentPart);

                // Set the content of the message
                message.setContent(multipart);

                // Send the email
                Transport.send(message);
                Log.d("SendEmail", "Email sent successfully with the PDF attachment and invoice details.");

            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }

        private File createPdfFile() throws IOException {

            File file = new File(getExternalFilesDir(null), "Sales_Return.pdf");

            // Initialize PdfWriter
            PdfWriter writer = new PdfWriter(new FileOutputStream(file));
            PdfDocument pdfDocument = new PdfDocument(writer);

            // Initialize Document
            Document document = new Document(pdfDocument);

            // Set document margins and font size (optional)
            document.setMargins(30, 30, 30, 30);  // Custom margins
            document.setFontSize(8);  // Set font size for the entire document (optional)

            String loc = customer_loc_box.getText().toString().trim();
            Style titleStyle = new Style().setBold().setFontSize(16);

            document.add(new Paragraph("Sales Return Details").addStyle(titleStyle)
                    .setTextAlignment(TextAlignment.CENTER));
            document.add(new Paragraph("\n\n"));
            document.add(new Paragraph("Sales Return Number: " + salesReturnNumber));
            document.add(new Paragraph("Customer ID: " + selectedIdCust.trim()));
            document.add(new Paragraph("Customer Name: " + selectedName.trim()));
            document.add(new Paragraph("Location: " + loc));
            document.add(new Paragraph("\n\n"));

            // Create the invoice table with 7 columns
            Table invoiceTable = new Table(7);

            // Set the table width to 100% of the page width
            invoiceTable.setWidth(100);  // This ensures the table will span the page width

            // Add header row with bold text for each column title
            invoiceTable.addCell(new Cell().add(new Paragraph("SRNO").setBold()));
            invoiceTable.addCell(new Cell().add(new Paragraph("INVNO").setBold()));
            invoiceTable.addCell(new Cell().add(new Paragraph("INVDATE").setBold()));
            invoiceTable.addCell(new Cell().add(new Paragraph("ITEMNO").setBold()));
            invoiceTable.addCell(new Cell().add(new Paragraph("ITEMDESC").setBold()));
            invoiceTable.addCell(new Cell().add(new Paragraph("QTY").setBold()));
            invoiceTable.addCell(new Cell().add(new Paragraph("REMARK").setBold()));

            // Loop through the salesList to fill the table rows
            for (int i = 0; i < salesList.size(); i++) {
                ProductDetails invoice = salesList.get(i);

                // Extract invoice details
                String invNo = invoice.getInvoice().replaceAll("\"", "").trim();
                String productname = invoice.getProduct();
                String remark = invoice.getSpinnerOne();
                String itemno = invoice.getItemno();
                String date = invoice.getDate();
                BigDecimal qty = invoice.getQuantity();

                // Format date and handle potential errors
                String formattedDate = InvoiceAdapter.formatDateForServer(invoice.getDate());
                if (formattedDate.isEmpty()) {
                    continue;  // Skip this invoice if the date is invalid
                }

                long dateAsDecimal = 0;
                try {
                    dateAsDecimal = Long.parseLong(formattedDate);
                } catch (NumberFormatException e) {
                    continue;  // Skip if there is an error
                }

                // Add rows to the table
                invoiceTable.addCell(new Cell().add(new Paragraph(String.valueOf(i + 1))));  // SRNO
                invoiceTable.addCell(new Cell().add(new Paragraph(invNo)));  // INVNO
                invoiceTable.addCell(new Cell().add(new Paragraph(date)));  // INVDATE
                invoiceTable.addCell(new Cell().add(new Paragraph(itemno)));  // ITEMNO
                invoiceTable.addCell(new Cell().add(new Paragraph(productname)));  // ITEMDESC
                invoiceTable.addCell(new Cell().add(new Paragraph(String.valueOf(qty))));  // QTY
                invoiceTable.addCell(new Cell().add(new Paragraph(remark)));  // REMARK
            }

            // Add the table to the document
            document.add(invoiceTable);

            // Close the document to finalize the PDF
            document.close();

            return file;  // Return the generated PDF file
        }
    }
    @Override
    public void onBackPressed() {
        super.onBackPressed();

        Intent intent = getIntent();

        // Retrieve the menuItems list
        menuItems = intent.getParcelableArrayListExtra("menuItems");

      //  String token = getIntent().getStringExtra("TOKEN");
       // String spid = getIntent().getStringExtra("SPID");

        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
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
