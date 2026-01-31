package com.technos.salesperson.Activity;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.technos.salesperson.Adapter.ApiConstants;
import com.technos.salesperson.Adapter.CashEntry_GET;
import com.technos.salesperson.Adapter.GlobalData;
import com.technos.salesperson.Adapter.Item;
import com.technos.salesperson.Adapter.MenuItem;
import com.technos.salesperson.Adapter.MyExceptionHandler;
import com.technos.salesperson.Adapter.Order_ProductAdapter;
import com.technos.salesperson.Adapter.Orderdata;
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

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.Multipart;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;

public class Order_Entry_Activity extends BaseActivity {
    private EditText date_box, shipment_box, per_box_two, discount_box, discount_box_two, sale_box, shop_order_person_box, order_box, color_box, qty_box, dealer_box;
    private Button btn,btns;
    private List<String> spinnerItems;
    private List<String> names = new ArrayList<>();
    //private static final String TOKEN = "7PelBiGQL_n-Lp3riMjaBauyhcdm7imdCXNlFMvvtePQk8oRfCM1voBoRQpzqI-0od53YyuH7Pd0fSCxW60E6-vd9dBEIeOHJoTw1LiklPFEcKiWlLRxEA9uBnG81Q4vWesXA33p5AaF-qkCPcE7ib94D6aB-n0x_gKfgDwhPROY3Nly1AfK73j9OKLlqtjwEnoyGnIG0lWfQ6tdKrVkA2k6-d9-Dttrpmcs-yIkZkU8oYEdoKWP2Ea_IX1a2Icb7MDe0MIHvPswXrc3Uaqdqpp6qbv8INrTtqbwZzeG-SU5b3FXWgIRdwME4o4SojHuhXn0xQOL0kRvui6s81z6_w";
    private List<CashEntry_GET> customerList = new ArrayList<>();
    private Spinner uomSpinner, spinner_two;
    private String email1; // Variable to store EMAIL1
    private String email2; // Variable to store EMAIL2
    private AutoCompleteTextView customerBox, product_box, customer_loc_box, loc_box;
    private ImageView arrow, add_image, show_btn;
    private TextView add, no_of_product;
    private ProgressBar progressBar;
    private CardView add_product;
    private ArrayAdapter<String> nameAdapter, locationAdapter;
    private String selectedIdCust;
    private static final String TAG = "OrderEntryActivity";
    private List<String> locations = new ArrayList<>();
    private RequestQueue requestQueue;
    private List<String> productNames = new ArrayList<>();
    private ArrayAdapter<String> adapters;
    private Spinner spinner_one, umo_box;
    private List<String> customerName = new ArrayList<>();
    private List<Orderdata> orderList = new ArrayList<>();
    String selectedStreet;
    String selectedName;
    private View overlayView;
    private boolean isItemSelected = false;
    private boolean isTextWatcherEnabled = true;
    private ArrayAdapter<String> adapter;
    private static final long DEBOUNCE_DELAY = 300; // Delay for debounce (in milliseconds)
    private Handler handler = new Handler(Looper.getMainLooper());
    private Order_ProductAdapter adap;
    private Runnable fetchRunnable;
    private static final int REQUEST_CODE_ADD_PRODUCT = 1;
    private TextView discounts, per, item_no,stck_avl,shop_oder_person;
    private List<Item> itemList; // List to store Item objects (ITEMNO and ITEM_NAME)
    private String selectedItemNo; // Variable to store the selected ITEMNO
    private String location; // Variable to store the selected loc
    private String desloc; // Variable to store the selected loc
    List<String> discountTypes = new ArrayList<>();
    private ArrayList<String> suggestionsList = new ArrayList<>();
    private ArrayList<String> allLocationsList = new ArrayList<>(); // This will hold all the data
    private ArrayAdapter<String> locadapters;
    BigDecimal invDiscPers = BigDecimal.ZERO;
    BigDecimal invDiscAmt = BigDecimal.ZERO;
    private List<customer_loc> customerLocList = new ArrayList<>();
    private ArrayAdapter<customer_loc> adapterss;
    private ArrayAdapter<Item> adapt;

    // String selectedDiscountType = "";
    private LinearLayout rootView;  // Reference to the root view of your layout
    private boolean isDataFetched = false;
    private int currentPage = 1; // Pagination for fetching data in chunks
    private boolean isLoading = false; // Flag to check if data is already loading
    private ArrayList<MenuItem> menuItems;
    RadioGroup radioGroup;

    // private static final String BASE_URL = "http://172.16.1.75:8080/api/fetchproduct"; // Replace with your actual URL

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_entry);

        Thread.setDefaultUncaughtExceptionHandler(new MyExceptionHandler(this));

        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
        String selectedCompanyName = sharedPreferences.getString("selectedCompanyName", null);


        // Log the retrieved values to confirm
        Log.d("SharedPrefs", "SPID: " + spid);
        Log.d("SharedPrefs", "TOKEN: " + token);
        Log.d("SharedPrefs", "selectedOrgId: " + selectedOrgId);

        menuItems = getIntent().getParcelableArrayListExtra("menuItems");

        //date_box = findViewById(R.id.date_box);
        arrow = findViewById(R.id.arrow);
        btn = findViewById(R.id.btn);
        customerBox = findViewById(R.id.customer_box);
        // loc_box = findViewById(R.id.loc_box);
        shop_order_person_box = findViewById(R.id.shop_order_person_box);
        //order_box = findViewById(R.id.order_box);
        product_box = findViewById(R.id.product_box);
        qty_box = findViewById(R.id.qty_box);
        progressBar = findViewById(R.id.progressBar);
        // add_product = findViewById(R.id.add_product);
        add_image = findViewById(R.id.add_image);
        //add = findViewById(R.id.add);
        spinner_one = findViewById(R.id.spinner_one);
        umo_box = findViewById(R.id.umo_box);
        discount_box_two = findViewById(R.id.discount_box_two);
        no_of_product = findViewById(R.id.no_of_product);
        spinner_two = findViewById(R.id.spinner_two);
        show_btn = findViewById(R.id.show_btn);
        discount_box = findViewById(R.id.discount_box);
        per_box_two = findViewById(R.id.per_box_two);
        discounts = findViewById(R.id.discounts);
        per = findViewById(R.id.per);
        item_no = findViewById(R.id.item_no);
        customer_loc_box = findViewById(R.id.customer_loc_box);
        rootView = findViewById(R.id.root_view);
        stck_avl = findViewById(R.id.stck_avl);
        shop_oder_person = findViewById(R.id.shop_oder_person);
        radioGroup = findViewById(R.id.radioGroup);
       // btns = findViewById(R.id.btns);

//        btns.setOnClickListener(new View.OnClickListener() {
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
        builder.setMessage("Fetching customer data and Items, please wait...")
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
         //init();

       // String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();

        if (selectedOrgId != null && (selectedOrgId.contains("APLTDT") || selectedOrgId.contains("BHI"))) {
            // Show the views
            shop_oder_person.setVisibility(View.VISIBLE);
            shop_order_person_box.setVisibility(View.VISIBLE);
        }

        arrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        adapters = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, customerName);
        customerBox.setAdapter(adapters);
        customerBox.setThreshold(1);

        customerList = new ArrayList<>();
        orderList = new ArrayList<>();

        // Set the threshold for AutoCompleteTextView to show suggestions after 1 character
        customer_loc_box.setThreshold(1); // Trigger filtering after 1 character

        // Set an item click listener for AutoCompleteTextView
        customer_loc_box.setOnItemClickListener((parent, view, position, id) -> {
            customer_loc selectedLoc = (customer_loc) parent.getItemAtPosition(position);
            location = selectedLoc.getLocation();
            desloc = selectedLoc.getDescription();
            // Optionally show a toast to confirm selection
            //Toast.makeText(LOCACTIVITY.this, "Selected Location: " + location, Toast.LENGTH_LONG).show();
        });

//        // Add text watcher to AutoCompleteTextView
//        customer_loc_box.addTextChangedListener(new TextWatcher() {
//            @Override
//            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {}
//
//            @Override
//            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
//                // Trigger filtering after the first character
//                if (charSequence.length() > 0) {
//                    adapterss.getFilter().filter(charSequence.toString());
//                } else {
//                    // If the input is empty, reset the suggestions
//                    adapterss.getFilter().filter("");
//                }
//            }
//
//            @Override
//            public void afterTextChanged(Editable editable) {}
//        });

// Fetch all location data when the activity is created
        fetchLocationData();

        itemList = new ArrayList<>();
        product_box.setThreshold(1); // Start filtering after typing one character

        // TextWatcher for handling user input in AutoCompleteTextView
        product_box.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
                // No action needed before text is changed
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
                // Trigger the search as soon as the user types one character or clears the input
                filterItemList(charSequence.toString());
            }

            @Override
            public void afterTextChanged(Editable editable) {
                // No action needed after text is changed
            }
        });

        product_box.setOnItemClickListener((parent, view, position, id) -> {
            // Get the selected item
            Item selectedItem = adapt.getItem(position);  // Use the adapter to get the item at the selected position

            if (selectedItem != null) {
                selectedItemNo = selectedItem.getItemNo();  // Get the itemNo
                String selectedItemName = selectedItem.getItemName();  // Get the itemName

                // Display selected item in the product_box (the item name only, not the item number)
                product_box.setText(selectedItemName);  // Show item name in the text box
                item_no.setText(selectedItemNo);  // Optionally, show item number in another TextView or keep it hidden
                fetchItemUOM(selectedItemNo);
                fetchStockAvailability(selectedItemNo);

                Log.d("SelectedItem", "Selected Item: " + selectedItemName + " (ItemNo: " + selectedItemNo + ")");
                Toast.makeText(Order_Entry_Activity.this, "Selected Item No: " + selectedItemNo, Toast.LENGTH_LONG).show();
            }
        });

        // Fetch item names from the server
        fetchItemNames();

        // Disable UI interactions (for example, using a transparent overlay)
        disableUserInteractions();

       // String spid = getIntent().getStringExtra("SPID");
        String selectedId = getIntent().getStringExtra("selectedOrgId");

        fetchCustomerSuggestions(spid);

        customerBox.setOnItemClickListener((parent, view, position, id) -> {
            // Get the selected customer info
            String selectedInfo = (String) parent.getItemAtPosition(position);
            Log.d(TAG, "Selected customer: " + selectedInfo);

            boolean customerFound = false;

            // Disable user interactions while fetching invoices
            disableUserInteractions();

            // Loop through the customer list to find the selected customer
            for (CashEntry_GET customer : customerList) {
                // Instead of comparing the formatted string, compare the idCust
                String displayText = String.format("ID: %s, Name: %s", customer.getIdCust(), customer.getNameCust());

                Log.d(TAG, "Checking customer: " + displayText);

                // If a match is found, set the selected customer data
                if (displayText.trim().equals(selectedInfo.trim())) {
                    selectedIdCust = customer.getIdCust().trim();
                    selectedName = customer.getNameCust().trim();
                    //selectedStreet = customer.getLocation().trim();

                    fetchEmailsForSelectedCustomer(selectedName);

                    customerFound = true;  // Mark that the customer was found
                    Log.d(TAG, "Customer found: ID=" + selectedIdCust + ", Name=" + selectedName);
                    break;  // No need to continue searching once we find a match
                }
            }
            // If no customer was found, log an error and clear the selected customer data
            if (!customerFound) {
                Log.e(TAG, "No matching customer found for selection: " + selectedInfo);
                selectedIdCust = null;  // Clear selectedIdCust if no matching customer found
            }

            // Log the customer ID after selection
            Log.d(TAG, "CUSTID after customer selection: " + selectedIdCust);
        });

        spinner_one.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                // Get the selected discount type
                String selectedDiscountType = parentView.getItemAtPosition(position).toString();

                // Add the selected discount type to the list (if it's not already there)
                if (!discountTypes.contains(selectedDiscountType)) {
                    discountTypes.add(selectedDiscountType);
                }

                // Handle enabling/disabling input fields and color changes
                if ("Percentage".equals(selectedDiscountType)) {
                    discount_box_two.setEnabled(false);
                    per_box_two.setEnabled(true);
                    discounts.setTextColor(getResources().getColor(R.color.grey));  // Set to gray
                    per.setTextColor(getResources().getColor(R.color.black));       // Set to black
                } else if ("Amount".equals(selectedDiscountType)) {
                    per_box_two.setEnabled(false);
                    discount_box_two.setEnabled(true);
                    per.setTextColor(getResources().getColor(R.color.grey));  // Set to gray
                    discounts.setTextColor(getResources().getColor(R.color.black)); // Set to black
                } else {
                    per_box_two.setEnabled(true);
                    discount_box_two.setEnabled(true);
                    per.setTextColor(getResources().getColor(R.color.black));  // Set to black
                    discounts.setTextColor(getResources().getColor(R.color.black)); // Set to black
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parentView) {
                // Optionally handle the case when nothing is selected
            }
        });

        setupspinner();
        setupspinnerfirst();

        //setCurrentDate();
       // String token = getIntent().getStringExtra("TOKEN");  // Get the token

        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                btn.setVisibility(View.GONE);  // Hide the button
                progressBar.setVisibility(View.VISIBLE);  // Show the progress bar

                makeorderentryrequest(token);
            }
        });

        // When user clicks add_image (add product to list)
        add_image.setOnClickListener(v -> {
            // Get user input from the views
            String productName = product_box.getText().toString().trim();
            String discountString = discount_box_two.getText().toString().trim();  // Discount input
            String qtyString = qty_box.getText().toString().trim();
            String percentageString = per_box_two.getText().toString().trim();  // Percentage input (new)
            String itemno = item_no.getText().toString().trim();  // Item number input (new)

            String discountTypes = spinner_one.getSelectedItem().toString();
            if (discountTypes.equals("--Select Discount Type--")) {
                Toast.makeText(this, "Please select a valid discount type", Toast.LENGTH_LONG).show();
                return;  // Exit if no valid discount type is selected
            }

            // Check if any field is empty (with additional logic for enabling discount box)
            if (productName.isEmpty() || qtyString.isEmpty() ||
                    (spinner_one.getSelectedItem().toString().equals("Percentage") && percentageString.isEmpty()) ||
                    (spinner_one.getSelectedItem().toString().equals("Amount") && discountString.isEmpty() && discount_box_two.isEnabled())) {

                // Show a toast if any required field is empty
                Toast.makeText(this, "Please fill all the inputs and select a valid discount type", Toast.LENGTH_LONG).show();
                return;  // Exit if any field is empty
            }

//            // Check if the spinner (UOM) is not blank (assuming the first item is blank or default)
//            int selectedPosition = umo_box.getSelectedItemPosition();
//
//// Ensure the spinner is populated and the UOM has been correctly selected
//            if (selectedPosition == 0 || umo_box.getSelectedItem() == null || umo_box.getSelectedItem().toString().trim().isEmpty()) {
//                Toast.makeText(this, "UOM is compulsory", Toast.LENGTH_SHORT).show();
//                return;  // Exit if UOM is not selected or if selection is empty
//            }

            // Parse the quantity from qty_box and handle invalid input
            BigDecimal qty = BigDecimal.ZERO;  // Initialize to zero
            try {
                qty = new BigDecimal(qtyString);
            } catch (NumberFormatException e) {
                // Show a toast or handle invalid quantity input
                Toast.makeText(this, "Invalid quantity", Toast.LENGTH_LONG).show();
                return;  // Exit if quantity is invalid
            }

            // Validate that per_box_two is a valid decimal number if it's for percentage
            BigDecimal percentage = BigDecimal.ZERO;  // Default to 0 if invalid
            if (spinner_one.getSelectedItem().toString().equals("Percentage")) {
                try {
                    percentage = new BigDecimal(percentageString);

                    // If the user enters an integer, append .0 to make it a decimal
                    if (percentageString.matches("^\\d+$")) {
                        percentage = new BigDecimal(percentageString + ".0");
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Invalid percentage", Toast.LENGTH_LONG).show();
                    return;  // Exit if percentage is invalid
                }
            }

            // Handle discount based on whether the discount_box_two is enabled or not
            BigDecimal discount = BigDecimal.ZERO;  // Default to 0 if invalid

            // Get discount type from spinner_one
            String discountType = spinner_one.getSelectedItem().toString();
            String uom = umo_box.getSelectedItem().toString();

            // Create a new Orderdata object with the user input
            Orderdata newProduct = new Orderdata(uom, qty, discountType, productName, discount, percentage, itemno);  // Pass BigDecimal discount and percentage

            // Add the new product to the list
            orderList.add(newProduct);

            // Optionally, show a toast or confirmation message to the user
            Toast.makeText(this, "Product added: " + productName, Toast.LENGTH_LONG).show();

            // Update the TextView to show the total number of products
            int totalProducts = orderList.size();
            no_of_product.setText("No. of products: " + totalProducts); // Update TextView with the total count of products

            // Clear all the fields after adding the product
            product_box.setText("");        // Clear the product name field
            discount_box_two.setText("");  // Clear the discount field
            qty_box.setText("");           // Clear the quantity field
            per_box_two.setText("");       // Clear the percentage field (new)
            spinner_one.setSelection(0);   // Reset the discount type spinner (optional, set to the first item)
            item_no.setText("");    // Reset the discount type spinner (optional, set to the first item)

            // Reset the UOM spinner to a blank or default value
            ArrayAdapter<String> emptyAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new String[]{""});
            emptyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            umo_box.setAdapter(emptyAdapter);  // Clear the UOM spinner

            // Optionally reset the selection if needed
            umo_box.setSelection(0); // This is now redundant, as we reset the adapter to an empty array

            // After clearing, re-enable TextWatcher and reset the necessary flags
            setTextWatcherEnabled(true);  // Ensure the TextWatcher is enabled
            isItemSelected = false;  // Reset the item selected flag
        });

// When the user clicks viewListButton, go to OrderAdd_Product_activity
        show_btn.setOnClickListener(v -> {
            // Pass the list of products to the next activity
            Intent intent = new Intent(Order_Entry_Activity.this, OrderAdd_Product_activity.class);
            intent.putParcelableArrayListExtra("PRODUCT_LIST", new ArrayList<>(orderList));
            startActivityForResult(intent, REQUEST_CODE_ADD_PRODUCT);
        });

    }

    private void fetchStockAvailability(String selectedItemNo) {
      //  String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);

        String selectedId = getIntent().getStringExtra("selectedOrgId");
        String url = ApiConstants.BASE_URL_6 + ApiConstants.fetching_stocks + "?frmitemno=" + selectedItemNo + "&toitemno=" + selectedItemNo + "&strloc=" + location + "&strdbnm=" + selectedOrgId;

        Log.d("FetchStockURL", "Request URL: " + url);

        // Create a request using Volley
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.length() > 0) {
                            // Extract the first object from the response
                            JSONObject stockData = response.getJSONObject(0);
                            double stockAvailable = stockData.getDouble("STOCKAVAL");

                            int stockAvailableInt = (int) Math.floor(stockAvailable);

                            // Set the stock availability in the appropriate view or variable
                            TextView stockTextView = findViewById(R.id.stck_avl); // Replace with your actual TextView ID
                            stockTextView.setText("Stock Avl: " + stockAvailableInt);

                            Log.d("StockAvailability", "STOCKAVAL: " + stockAvailable);
                        } else {
                            Toast.makeText(this, "No stock data found for the selected item.", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing stock data.", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, "Error fetching stock availability: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                });

        // Add the request to the Volley request queue
        Volley.newRequestQueue(this).add(jsonArrayRequest);
    }

    private void fetchEmailsForSelectedCustomer(String nameCust) {
       // String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
        String selectedId = getIntent().getStringExtra("selectedOrgId");
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);

        // Construct the full URL with the orgId as a query parameter
        String url = ApiConstants.BASE_URL_6 + ApiConstants.FOR_EMAIL1_EMAIL2 + "?strdbnm=" + selectedOrgId;
        // String url = "http://172.16.1.110/WebApltechnoApiWithAuth/api/ApltArRcptall/GETARCUS";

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
                               // Toast.makeText(Order_Entry_Activity.this, "No emails found for the selected customer.", Toast.LENGTH_LONG).show();
                            });
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        runOnUiThread(() -> {
                            Toast.makeText(Order_Entry_Activity.this, "Error parsing email data.", Toast.LENGTH_LONG).show();
                        });
                    }
                },
                error -> {
                    Log.e(TAG, "Error fetching email data: ", error);
                    runOnUiThread(() -> {
                        //  Toast.makeText(Order_Entry_Activity.this, "Error fetching email data.", Toast.LENGTH_LONG).show();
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

    private void fetchItemNames() {
      //  String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
//        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
//        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
       // String selectedId = getIntent().getStringExtra("selectedOrgId");
        String url = ApiConstants.BASE_URL_6 + ApiConstants.GET_ITEM_MASTER_ENDPOINT + "?strdbnm=" + selectedOrgId;
        Log.d("FetchData", "Fetching item data from URL: " + url);  // Log the API request URL

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        disableScreen();
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        // Parse the response and update the item list
                        try {
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject itemJson = response.getJSONObject(i);

                                String itemNo = itemJson.getString("ITEMNO").trim();
                                String itemName = itemJson.getString("ITEM_NAME").trim();

                                Item item = new Item(itemNo, itemName);
                                itemList.add(item);

                            }

                            // After fetching the items, set the adapter
                            adapt = new ArrayAdapter<>(Order_Entry_Activity.this, android.R.layout.simple_dropdown_item_1line, itemList);
                            product_box.setAdapter(adapt);
                         enableScreen();
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(Order_Entry_Activity.this, "Error parsing data", Toast.LENGTH_SHORT).show();
                            enableScreen();
                        } finally {
                            enableScreen();  // Re-enable the screen
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        if (error instanceof TimeoutError) {
                            Toast.makeText(Order_Entry_Activity.this, "Request timeout, please try again", Toast.LENGTH_SHORT).show();
                            enableScreen();
                        } else if (error instanceof NoConnectionError) {
                            Toast.makeText(Order_Entry_Activity.this, "No internet connection", Toast.LENGTH_SHORT).show();
                            enableScreen();
                        } else {
                            Toast.makeText(Order_Entry_Activity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                            enableScreen();
                        }
                    }
                });

        // Set a retry policy to handle slow network responses
        request.setRetryPolicy(new DefaultRetryPolicy(
                900000,  // Timeout in milliseconds
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,  // Max retries
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        requestQueue.add(request);
    }

    // Function to filter the item list based on the user input
    private void filterItemList(final String query) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                final List<Item> filteredList = new ArrayList<>();

                for (Item item : itemList) {
                    // Check if either ITEM_NAME or ITEMNO contains the query (case insensitive)
                    if (item.getItemName().toLowerCase().contains(query.toLowerCase())) {
                        filteredList.add(item); // Match only based on ITEM_NAME
                    } else if (item.getItemNo().toLowerCase().contains(query.toLowerCase())) {
                        filteredList.add(item); // Also allow filtering by ITEMNO
                    }
                }

                // Update the AutoCompleteTextView adapter on the main thread
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        // Only update the adapter if the filtered list is different
                        adapt = new ArrayAdapter<>(Order_Entry_Activity.this, android.R.layout.simple_dropdown_item_1line, filteredList);
                        product_box.setAdapter(adapt);
                    }
                });
            }
        }).start();
    }

    private void init() {
        // Initialize views
//        discount_box = findViewById(R.id.discount_box);
//        rootView = findViewById(R.id.root_view);  // Assuming root view is the top-level layout

        // Listen for text changes in discount box to trigger screen disabling
        discount_box.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
                // No need to handle before text changes
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
                if (charSequence.length() > 0) {
                    AlertDialog.Builder builders = new AlertDialog.Builder(Order_Entry_Activity.this);
                    builders.setMessage("Fetching items, please wait...")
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

                    disableScreen();  // Disable the UI elements once the user starts typing
                    fetchItemNames();  // Fetch data after user input
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {
                // You can perform other actions here if needed
            }
        });
    }

    private void disableScreen() {
        // Disable the entire UI by making it not clickable and dimming it
        rootView.setAlpha(0.5f);  // Dim the screen to indicate it is disabled
        rootView.setClickable(false);  // Disables any interaction with UI elements

        // Disable all the UI components (if any specific components should stay enabled, you can adjust)
        for (int i = 0; i < rootView.getChildCount(); i++) {
            View child = rootView.getChildAt(i);
            if (child instanceof ViewGroup) {
                disableChildViews((ViewGroup) child);
            } else {
                child.setEnabled(false);  // Disable individual components
            }
        }
    }

    private void disableChildViews(ViewGroup viewGroup) {
        for (int i = 0; i < viewGroup.getChildCount(); i++) {
            View child = viewGroup.getChildAt(i);
            child.setEnabled(false);  // Disable all child views (buttons, input fields, etc.)
            if (child instanceof ViewGroup) {
                disableChildViews((ViewGroup) child);  // Recursively disable nested views
            }
        }
    }

    private void enableScreen() {
        // Enable the UI and reset opacity
        rootView.setAlpha(1.0f);  // Restore the screen opacity
        rootView.setClickable(true);  // Re-enable interaction with the root view

        // Re-enable all the UI components
        for (int i = 0; i < rootView.getChildCount(); i++) {
            View child = rootView.getChildAt(i);
            if (child instanceof ViewGroup) {
                enableChildViews((ViewGroup) child);
            } else {
                child.setEnabled(true);  // Re-enable individual components
            }
        }
    }

    private void enableChildViews(ViewGroup viewGroup) {
        for (int i = 0; i < viewGroup.getChildCount(); i++) {
            View child = viewGroup.getChildAt(i);
            child.setEnabled(true);  // Re-enable child views
            if (child instanceof ViewGroup) {
                enableChildViews((ViewGroup) child);  // Recursively re-enable nested views
            }
        }
    }

    private void fetchLocationData() {
       // String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);

        String selectedId = getIntent().getStringExtra("selectedOrgId");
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
                            adapterss = new ArrayAdapter<>(Order_Entry_Activity.this, android.R.layout.simple_dropdown_item_1line, customerLocList);
                            customer_loc_box.setAdapter(adapterss);

                            // Now that the adapter is set, add the TextWatcher
                            customer_loc_box.addTextChangedListener(new TextWatcher() {
                                @Override
                                public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
                                }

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
                                public void afterTextChanged(Editable editable) {
                                }
                            });


                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(Order_Entry_Activity.this, "Error parsing the response.", Toast.LENGTH_LONG).show();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
                Toast.makeText(Order_Entry_Activity.this, "Error fetching location data.", Toast.LENGTH_LONG).show();
            }
        });

        // Add the request to the queue
        requestQueue.add(jsonArrayRequest);
    }

//    // Filter locations based on the user's input
//    private void filterLocations(String query) {
//        ArrayList<String> filteredList = new ArrayList<>();
//
//        // Perform case-insensitive matching for the query
//        for (String suggestion : allLocationsList) {
//            Log.d(TAG, "Checking suggestion: " + suggestion);  // Log the suggestion being checked
//
//            // If the query matches part of the suggestion (case-insensitive)
//            if (suggestion.toLowerCase().contains(query.toLowerCase())) {
//                filteredList.add(suggestion);
//            }
//        }
//
//        // Log the filtered list to check the results
//        Log.d(TAG, "Filtered List: " + filteredList);
//
//        // Clear the suggestions list and add the filtered data
//        suggestionsList.clear();
//        suggestionsList.addAll(filteredList);
//
//        // Notify the adapter to refresh the list
//        locadapters.notifyDataSetChanged();
//    }

    private void makeorderentryrequest(String token) {

        //String disctypes = spinner_one.getSelectedItem().toString();

        if (location == null || location.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Please select proper location from the suggestion", Toast.LENGTH_LONG).show();
            return;  // Exit early if no location is selected or if it's empty
        }
        btn.setVisibility(View.GONE);  // Hide the button
        progressBar.setVisibility(View.VISIBLE);  // Show the progress bar

        if (orderList.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Please select at least one product", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;  // Exit early if no products are selected
        }
        btn.setVisibility(View.GONE);  // Hide the button
        progressBar.setVisibility(View.VISIBLE);  // Show the progress bar

        String customerName = customerBox.getText().toString().trim();
        if (customerName.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Please select a customer", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }
        btn.setVisibility(View.GONE);  // Hide the button
        progressBar.setVisibility(View.VISIBLE);  // Show the progress bar

        String shoporder = shop_order_person_box.getText().toString().trim();
//        if (shoporder.isEmpty()) {
//            Toast.makeText(getApplicationContext(), "Please enter a name for the Shop Order Person.", Toast.LENGTH_LONG).show();
//            resetUIToButton();
//            return;
//        }
        btn.setVisibility(View.GONE);  // Hide the button
        progressBar.setVisibility(View.VISIBLE);  // Show the progress bar

        String loc = customer_loc_box.getText().toString().trim();
        if (loc.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Please enter a Customer Location.", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }
        btn.setVisibility(View.GONE);  // Hide the button
        progressBar.setVisibility(View.VISIBLE);  // Show the progress bar

//        String lctns = loc_box.getText().toString().trim();
//        if (lctns.isEmpty()) {
//            Toast.makeText(getApplicationContext(), "Please enter a location", Toast.LENGTH_LONG).show();
//            resetUIToButton();
//            return;
//        }

//        String selectedCustomer = spinner_two.getSelectedItem().toString().trim();
//        if (selectedCustomer.isEmpty()) {
//            Toast.makeText(getApplicationContext(), "Please select a Discount Type", Toast.LENGTH_LONG).show();
//            resetUIToButton();
//            return;
//        }
        btn.setVisibility(View.GONE);  // Hide the button
        progressBar.setVisibility(View.VISIBLE);  // Show the progress bar

        String discountbox = discount_box.getText().toString().trim();
        if (discountbox.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Please select a Discount", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }
        int selectedId = radioGroup.getCheckedRadioButtonId();
        RadioButton selectedRadioButton = findViewById(selectedId);
        String selectedCustomer = selectedRadioButton.getText().toString();

        btn.setVisibility(View.GONE);  // Hide the button
        progressBar.setVisibility(View.VISIBLE);  // Show the progress bar

        //String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
     //   String selectedIds = getIntent().getStringExtra("selectedOrgId");
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
       // String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
        String selectedCompanyName = sharedPreferences.getString("selectedCompanyName", null);

//        String shipment = shipment_box.getText().toString().trim();
//        if (shipment.isEmpty()) {
//            Toast.makeText(getApplicationContext(), "Please select a Shipment Date", Toast.LENGTH_LONG).show();
//            return;
//        }

        progressBar.setVisibility(View.VISIBLE);

        JSONObject jsonParams = new JSONObject();

        try {
            String discounttext = discount_box.getText().toString().trim().replace(",", "");
            BigDecimal discount = new BigDecimal(discounttext).setScale(2, BigDecimal.ROUND_HALF_UP);

            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
            // String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
            String currentDate = dateFormat.format(new Date());

           // String spid = getIntent().getStringExtra("SPID");
         //   SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
           // String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
//            String token = sharedPreferences.getString("TOKEN", null);
//            String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);

            // Construct ORDHDR1
            JSONArray ordHdr1Array = new JSONArray();
            JSONObject ordHdr1 = new JSONObject();
            ordHdr1.put("ENTRYNO", -111);
            ordHdr1.put("ORDNO", "");
            ordHdr1.put("ORDDATE", currentDate);
            ordHdr1.put("EXPDATE", currentDate);
            ordHdr1.put("CUSTID", selectedIdCust.trim());
            ordHdr1.put("NAMECUST", selectedName.trim());
            ordHdr1.put("LOCATION", location);
            // Check if shoporder is null or empty, and pass a space if true
            ordHdr1.put("ORDERBY", (shoporder != null && !shoporder.trim().isEmpty()) ? shoporder : " ");
            ordHdr1.put("DISCTYPE", selectedCustomer);
            ordHdr1.put("DISCOUNT", discountbox);
            ordHdr1.put("ORDLOCATION", desloc);
            ordHdr1.put("ACORDUNIQ", -111);
            ordHdr1.put("ACORDNO", "");
            ordHdr1.put("CREATEDBY", spid);
            ordHdr1.put("CREATEDDATE", currentDate);
            // ordHdr1.put("strdbnm", selectedOrgId);

            // Add ORDEDTL1 (Order Details)
            JSONArray orderDetailsArray = new JSONArray();
            // Store selected discount types globally
            BigDecimal disconts = BigDecimal.ZERO;  // Initialize the discount value globally

// Set the spinner listener once, outside the loop

            for (int i = 0; i < orderList.size(); i++) {
                Orderdata product = orderList.get(i);

                String productnames = product.getProductName();
                String uom = product.getUom();
                String remark = product.getRemark();

                BigDecimal qty = product.getReturnQuantity();
                String itemno = product.getItemNo();

                // Get the selected discount type from the spinner (already available globally)
                // String selectedDiscountType = spinner_one.getSelectedItem().toString();

                // Calculate the discount based on the selected discount type
                if ("Percentage".equals(remark)) {
                    // If the discount type is percentage, use the percentage value from the product
                    BigDecimal percentageValue = product.getPercentage();
                    Log.d("Discount", "Entered percentage value: " + percentageValue);
                    disconts = percentageValue;
                } else if ("Amount".equals(remark)) {
                    // If the discount type is amount, use the discount value from the product
                    BigDecimal amountValue = product.getDiscount();
                    Log.d("Discount", "Entered discount amount value: " + amountValue);
                    disconts = amountValue;
                }

                // Create the orderDetail JSONObject with the necessary fields
                JSONObject orderDetail = new JSONObject();
                try {
                    orderDetail.put("ENTRYNO", -111);
                    orderDetail.put("SRNO", i + 1);
                    orderDetail.put("ITEMNO", itemno);
                    orderDetail.put("ITEMDESC", productnames);
                    orderDetail.put("QTY", qty);
                    orderDetail.put("UOM", uom);

                    // Set the selected discount types in the orderDetail
                    orderDetail.put("DISCTYPE", remark);  // Add the list of selected discount types

                    // Set the calculated discount value in the orderDetail
                    orderDetail.put("DISCOUNT", disconts);

                } catch (JSONException e) {
                    e.printStackTrace(); // Handle JSON exception if necessary
                }

                // Add the orderDetail to the array
                orderDetailsArray.put(orderDetail);
            }
            ordHdr1.put("ORDEDTL1", orderDetailsArray);
            ordHdr1Array.put(ordHdr1);
            jsonParams.put("ORDHDR1", ordHdr1Array);

            Orderdata firstProduct = orderList.get(0);
            BigDecimal invDiscPer = firstProduct.getPercentage();

            String remark = firstProduct.getRemark();

            Date currentDates = new Date();
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            String formattedDate = sdf.format(currentDates);

            // Construct ORDHDR2
            JSONArray ordHdr2Array = new JSONArray();
            JSONObject ordHdr2 = new JSONObject();
            ordHdr2.put("INVDISCPER", invDiscPers);
            ordHdr2.put("REFERENCE", "");
            ordHdr2.put("ReportPath", "");
            ordHdr2.put("OrdNumber", "");
            ordHdr2.put("IDCUST", selectedIdCust);
            ordHdr2.put("NAMECUST", selectedName);
            ordHdr2.put("SNAMECUST", "");
            ordHdr2.put("EMAIL1", "");
            ordHdr2.put("TEXTSTRE1", "");
            ordHdr2.put("TEXTSTRE2", "");
            ordHdr2.put("TEXTSTRE3", "");
            ordHdr2.put("TEXTSTRE4", "");
            ordHdr2.put("NAMECITY", "");
            ordHdr2.put("CODESTTE", "");
            ordHdr2.put("CODEPSTL", "");
            ordHdr2.put("CODECTRY", "");
            ordHdr2.put("NAMECTAC", "");
            ordHdr2.put("STEXTSTRE1", "");
            ordHdr2.put("STEXTSTRE2", "");
            ordHdr2.put("STEXTSTRE3", "");
            ordHdr2.put("STEXTSTRE4", "");
            ordHdr2.put("SNAMECITY", "");
            ordHdr2.put("SCODESTTE", "");
            ordHdr2.put("SCODEPSTL", "");
            ordHdr2.put("SCODECTRY", "");
            ordHdr2.put("SNAMECTAC", "");
            ordHdr2.put("TEXTPHON1", "");
            ordHdr2.put("LOCATION", location);
            ordHdr2.put("PONUMBER", "");
            ordHdr2.put("ORDERREF", "");
            ordHdr2.put("ORDDATE", currentDate);
            ordHdr2.put("ORDCOMM", "");
            ordHdr2.put("ORDREMK", "");
            ordHdr2.put("ORDEMAIL", "");
            ordHdr2.put("PRIMSHIPTO", "");
            ordHdr2.put("RepError", "");
            ordHdr2.put("MinQtyOrder", true);
            ordHdr2.put("INVDISCAMT", invDiscAmt);
            ordHdr2.put("DISCTYPE", selectedCustomer);
            ordHdr2.put("EXPDATE", formattedDate.toString());

            // Add OrderLineItems
            JSONArray orderLineItemsArray = new JSONArray();
            for (int i = 0; i < orderList.size(); i++) {
                Orderdata product = orderList.get(i);

                String uom = product.getUom();
                BigDecimal qty = product.getReturnQuantity();
                String remarks = product.getRemark();
                String itemno = product.getItemNo();

                BigDecimal discount_box_two = product.getDiscount();
                BigDecimal per = product.getPercentage();

                JSONObject orderLineItem = new JSONObject();
                orderLineItem.put("ITEMNO", itemno);  // Assuming item number needs to be dynamic
                orderLineItem.put("STOCKUNIT", uom);
                orderLineItem.put("QUANTITY", qty);
                orderLineItem.put("LineDiscount", discount_box_two);
                orderLineItem.put("UnitPrice", 0);  // Static value, replace with actual if available
                orderLineItem.put("PRIUNTPRC", 0);
                orderLineItem.put("LineDiscprcnt", per);
                orderLineItem.put("LINEDISCTYPE", remarks);

                orderLineItemsArray.put(orderLineItem);
            }

            ordHdr2.put("OrderLineItems", orderLineItemsArray);
            ordHdr2Array.put(ordHdr2);
            jsonParams.put("ORDHDR2", ordHdr2Array);

            // Log the final JSON payload before sending
            Log.d("makeApiRequest", "Sending JSON data to API: " + jsonParams.toString());

        } catch (JSONException e) {
            Log.e("makeApiRequest", "Failed to construct JSON payload: " + e.getMessage(), e);
            progressBar.setVisibility(View.GONE);
            return;  // Exit early if the JSON construction fails
        }

        // Make the API request (using Volley)
        int timeoutMs = 300000;
        RetryPolicy retryPolicy = new DefaultRetryPolicy(
                timeoutMs,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        );

        Context context = getApplicationContext();
        StringRequest stringRequest = new StringRequest(Request.Method.POST,
                ApiConstants.BASE_URL_6 + ApiConstants.ORDER_ENDPOINT + "?strdbnm=" + selectedOrgId,  // Combine base URL and endpoint
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        progressBar.setVisibility(View.GONE);
                        // Handle success
                        Log.d("makeApiRequest", "Response From API: " + response);

                        AlertDialog.Builder builder = new AlertDialog.Builder(Order_Entry_Activity.this);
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

                        if (response != null && response.contains("Order Entry Saved")) {
                            // Extract order entry details
                            String orderDetails = response.split("In Accpac")[0].trim();

                            // Extract order number (within parentheses)
                            String orderNumber = orderDetails.substring(orderDetails.indexOf("(") + 1, orderDetails.indexOf(")"));

                            // Extract order entry number (after "O/E Order Entry :")
                            String orderEntryNumber = response.substring(response.indexOf("O/E Order Entry :") + "O/E Order Entry :".length()).trim();

                            // Log both order numbers (optional)
                            Log.d("Order Number", "Order created: " + orderNumber);
                            Log.d("Order Entry Number", "Order entry number: " + orderEntryNumber);

                            // Show success message with both values
                            if (!orderNumber.isEmpty() && !orderEntryNumber.isEmpty()) {
                                // Show success message with both values
                                Toast.makeText(getApplicationContext(), "Order saved successfully: " + orderNumber + " - Entry: " + orderEntryNumber, Toast.LENGTH_LONG).show();

                                Intent intent = getIntent();
                               // String token = intent.getStringExtra("TOKEN");
                              //  String spid = intent.getStringExtra("SPID");
                                Set<String> availableModules = (Set<String>) intent.getSerializableExtra("AVAILABLE_MODULES");

                                Intent nextintent = new Intent(Order_Entry_Activity.this, Order_Entry_Submitted_Activity.class);
                                nextintent.putExtra("ORDER_NUMBER", orderNumber);
                                nextintent.putExtra("ORDER_ENTRY_NUMBER", orderEntryNumber);
                                nextintent.putExtra("AVAILABLE_MODULES", new HashSet<>(availableModules));
                                intent.putParcelableArrayListExtra("menuItems", menuItems);
                                intent.putExtra("selectedOrgId", selectedId);
                                nextintent.putExtra("TOKEN", token);
                                nextintent.putExtra("SPID", spid);
                                nextintent.putExtra("selectedCompanyName", selectedCompanyName);
                                startActivity(nextintent);

                                customerBox.setText("");
                                customer_loc_box.setText("");
                                spinner_two.setSelection(0);
                                shop_order_person_box.setText("");
                                discount_box.setText("");
                               // loc_box.setText("");
                                orderList.clear(); // Clears the list

                                new SendEmailTask(orderNumber, orderEntryNumber).execute();

                            } else {
                                // If order number or entry number is invalid, show a message and do not proceed
                                // Toast.makeText(getApplicationContext(), "Not found order or entry number. Please try again.", Toast.LENGTH_LONG).show();
                                AlertDialog.Builder builders = new AlertDialog.Builder(Order_Entry_Activity.this);
                                builders.setMessage("Not found order or entry number. Please try again.")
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
                            //Toast.makeText(getApplicationContext(), "Error: " + response, Toast.LENGTH_LONG).show();
                            AlertDialog.Builder builders = new AlertDialog.Builder(Order_Entry_Activity.this);
                            builders.setMessage("Error: " + response) // Show the API response in the message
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
                            resetUIToButton();
                        } else {
                            // In case of an unexpected response
                            // Toast.makeText(getApplicationContext(), "Unexpected response: " + response, Toast.LENGTH_LONG).show();
                            AlertDialog.Builder builders = new AlertDialog.Builder(Order_Entry_Activity.this);
                            builders.setMessage("Unexpected response: " + response) // Show the API response in the message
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
                            resetUIToButton();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Handle error
                        resetUIToButton();

                        String errorMessage = error.getMessage() != null ? error.getMessage() : "Unknown error";
                        Toast.makeText(getApplicationContext(), "Error: " + errorMessage, Toast.LENGTH_LONG).show();
                        AlertDialog.Builder builders = new AlertDialog.Builder(Order_Entry_Activity.this);
                        builders.setMessage("Error: " + errorMessage) // Show the API response in the message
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
                    }
                }) {
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();

                // Set Authorization header if token is available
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

            @Override
            public String getBodyContentType() {
                return "application/json; charset=utf-8";
            }
        };

        stringRequest.setRetryPolicy(retryPolicy);

        RequestQueue requestQueue = Volley.newRequestQueue(context);
        requestQueue.add(stringRequest);
//        // Use getApplicationContext() to ensure context is not null
//        Volley.newRequestQueue(context).add(stringRequest);
    }

    private void resetUIToButton() {
        progressBar.setVisibility(View.GONE);  // Hide the progress bar
        btn.setVisibility(View.VISIBLE);  // Show the button again
    }

    private void setupspinnerfirst() {
        spinnerItems = new ArrayList<>();
        spinnerItems.add("Percntge");  // Keep "Percentag" as is
        spinnerItems.add("Amnt");       // Keep "Amnt" as is

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, spinnerItems);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner_two.setAdapter(adapter);

        // Set default selection
        spinner_two.setSelection(0);  // Default to first item ("Percentag")

        // Default values for invDiscPers and invDiscAmt
        invDiscPers = BigDecimal.ZERO;
        invDiscAmt = BigDecimal.ZERO;

        // Set up the spinner's item selection listener
        spinner_two.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                // Ensure this logs the selected item correctly
                String selectedType = spinner_two.getSelectedItem().toString();
                Log.d("Spinner Selection", "Selected Type: " + selectedType);

                // Get the discount value entered in the discount_box (if any)
                String discountValue = discount_box.getText().toString().trim();

                // Ensure that discountValue is not empty before processing
                if (!discountValue.isEmpty()) {
                    BigDecimal discount = new BigDecimal(discountValue);  // Parse the discount value

                    // Assign values based on the selected type
                    if ("Percntge".equals(selectedType)) {
                        // If "Percentag" is selected, assign to invDiscPers and reset invDiscAmt
                        invDiscPers = discount;
                        invDiscAmt = BigDecimal.ZERO; // Reset amount to zero
                    } else if ("Amnt".equals(selectedType)) {
                        // If "Amnt" is selected, assign to invDiscAmt and reset invDiscPers
                        invDiscAmt = discount;
                        invDiscPers = BigDecimal.ZERO; // Reset percentage to zero
                    }
                } else {
                    // If discount box is empty, reset both variables
                    invDiscPers = BigDecimal.ZERO;
                    invDiscAmt = BigDecimal.ZERO;
                }

                // Debug logs to check values after selection
                Log.d("Discount Values", "INVDISCPER: " + invDiscPers + ", INVDISCAMT: " + invDiscAmt);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parentView) {
                // Optional: Handle the case when nothing is selected
            }
        });

        // Add a TextWatcher to listen for changes in the discount_box
        discount_box.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
                // Not needed for this case
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
                // When the user is typing in the discount box, update values
                String discountValue = charSequence.toString().trim();

                // Check if the discount box value is not empty
                if (!discountValue.isEmpty()) {
                    BigDecimal discount = new BigDecimal(discountValue);  // Parse the discount value

                    // Get the selected type from the spinner
                    String selectedType = spinner_two.getSelectedItem().toString();

                    // Assign values based on the selected type
                    if ("Percntge".equals(selectedType)) {
                        // If "Percentag" is selected, assign to invDiscPers and reset invDiscAmt
                        invDiscPers = discount;
                        invDiscAmt = BigDecimal.ZERO; // Reset amount to zero
                    } else if ("Amnt".equals(selectedType)) {
                        // If "Amnt" is selected, assign to invDiscAmt and reset invDiscPers
                        invDiscAmt = discount;
                        invDiscPers = BigDecimal.ZERO; // Reset percentage to zero
                    }

                    // Debug logs to check values
                    Log.d("Discount Box Updated", "INVDISCPER: " + invDiscPers + ", INVDISCAMT: " + invDiscAmt);
                } else {
                    // If discount box is empty, reset both variables
                    invDiscPers = BigDecimal.ZERO;
                    invDiscAmt = BigDecimal.ZERO;
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {
                // Not needed for this case
            }
        });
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

    private void fetchCustomerSuggestions(String spid) {
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
//        String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
//        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
//        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
     //   String selectedId = getIntent().getStringExtra("selectedOrgId");

        // Construct the full URL with the orgId as a query parameter
        String url = ApiConstants.BASE_URL_6 + ApiConstants.GET_CUSTOMERS_PAYMENT + "?strdbnm=" + selectedOrgId;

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
                            Toast.makeText(Order_Entry_Activity.this, "Error parsing customer data", Toast.LENGTH_LONG).show();
                        });
                    }
                },
                error -> {
                    Log.e(TAG, "fetchCustomerData: Error fetching data", error);
                    runOnUiThread(() -> {
                        Toast.makeText(Order_Entry_Activity.this, "Error fetching customer data", Toast.LENGTH_LONG).show();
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

//    private void fetchUOMs() {
//        String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
//
//        // Construct the full URL with the orgId as a query parameter
//        String url = ApiConstants.BASE_URL_6 + ApiConstants.GET_ITEM_MASTER_UOM_ENDPOINT + "?strdbnm=" + selectedOrgId;
//
//        // Log the selectedOrgId to verify its value
//        Log.d(TAG, "Fetching UOM with selectedOrgId: " + selectedOrgId); // API URL to fetch UOMs
//
//        // Create a RequestQueue to handle network requests
//        RequestQueue queue = Volley.newRequestQueue(this);
//
//        // Make the network request to fetch UOMs from the API
//        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
//                new Response.Listener<JSONArray>() {
//                    @Override
//                    public void onResponse(JSONArray response) {
//                        List<String> uoms = new ArrayList<>();
//
//                        // Iterate through the response array to get each UOM
//                        for (int i = 0; i < response.length(); i++) {
//                            try {
//                                // Trim each UOM string to remove any extra whitespace
//                                String uom = response.getString(i).trim(); // Trim the UOM string
//                                uoms.add(uom);
//                            } catch (JSONException e) {
//                                // Handle JSON parsing errors gracefully
//                                Log.e("fetchUOMs", "Error parsing UOM at index " + i, e);
//                            }
//                        }
//
//                        // Once data is fetched, populate the spinner
//                        populateSpinner(uoms);
//                    }
//                }, new Response.ErrorListener() {
//            @Override
//            public void onErrorResponse(VolleyError error) {
//                // Show error message in case of failure
//                Log.e("fetchUOMs", "Error fetching UOMs", error);
//                Toast.makeText(Order_Entry_Activity.this, "Error fetching UOMs: " + error.getMessage(), Toast.LENGTH_LONG).show();
//            }
//        });
//
//        // Set the retry policy (optional but helpful for network issues)
//        jsonArrayRequest.setRetryPolicy(new DefaultRetryPolicy(
//                60000, // Timeout in milliseconds
//                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
//                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
//
//        // Add the request to the queue for execution
//        queue.add(jsonArrayRequest);
//    }

    private void fetchItemUOM(String itemNo) {
       // String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
//        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
//        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
      //  String selectedId = getIntent().getStringExtra("selectedOrgId");
        String url = ApiConstants.BASE_URL_6 + ApiConstants.getitemuom + "?itemno=" + itemNo + "&strdbnm=" + selectedOrgId;

        Log.d("FetchUOM", "Fetching UOM data for ITEMNO: " + itemNo + " from URL: " + url);  // Log the API request URL

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        try {
                            List<String> uomList = new ArrayList<>();
                            String defaultUOM = "NOS"; // Default value to check for

                            for (int i = 0; i < response.length(); i++) {
                                JSONObject uomJson = response.getJSONObject(i);

                                String uom = uomJson.getString("UOM").trim();
                                uomList.add(uom);

                                // Check if the STOCKUNIT is "NOS" and set it as the default if present
                                if (uomJson.getString("STOCKUNIT").equals("NOS")) {
                                    defaultUOM = "NOS";
                                }
                            }

                            // Set up the adapter for the spinner
                            ArrayAdapter<String> uomAdapter = new ArrayAdapter<>(Order_Entry_Activity.this, android.R.layout.simple_spinner_item, uomList);
                            uomAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            umo_box.setAdapter(uomAdapter);

                            // Set the default UOM to "NOS" if found, otherwise select the first item
                            int defaultPosition = uomList.indexOf(defaultUOM);
                            if (defaultPosition != -1) {
                                umo_box.setSelection(defaultPosition);
                            } else {
                                umo_box.setSelection(0); // Default to the first item if "NOS" is not available
                            }

                            Log.d("FetchUOM", "UOM data fetched and spinner updated.");

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(Order_Entry_Activity.this, "Error parsing UOM data", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        if (error instanceof TimeoutError) {
                            Toast.makeText(Order_Entry_Activity.this, "Request timeout, please try again", Toast.LENGTH_SHORT).show();
                        } else if (error instanceof NoConnectionError) {
                            Toast.makeText(Order_Entry_Activity.this, "No internet connection", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(Order_Entry_Activity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                });

        // Set a retry policy to handle slow network responses
        request.setRetryPolicy(new DefaultRetryPolicy(
                900000,  // Timeout in milliseconds
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,  // Max retries
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        requestQueue.add(request);
    }

//private void populateSpinner(List<String> uoms) {
//        if (uoms != null && !uoms.isEmpty()) {
//            // Initialize the ArrayAdapter for the spinner
//            ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
//                    android.R.layout.simple_spinner_item, uoms);
//            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
//
//            // Set the adapter to the spinner
//            umo_box.setAdapter(adapter);
//        } else {
//            // Handle case where no UOMs were fetched (optional)
//            Toast.makeText(Order_Entry_Activity.this, "No UOMs available", Toast.LENGTH_LONG).show();
//        }
//    }

    private void setupspinner() {
        spinnerItems = new ArrayList<>();

        // Add a blank item as the first item
        // Blank item
        spinnerItems.add("--Select Discount Type--");
        spinnerItems.add("Percentage");
        spinnerItems.add("Amount");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, spinnerItems);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner_one.setAdapter(adapter);
        spinner_one.setSelection(0);
    }

//    private void setCurrentDate() {
//        String currentDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
//        date_box.setText(currentDate);
//    }

    private void setTextWatcherEnabled(boolean enabled) {
        isTextWatcherEnabled = enabled;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_ADD_PRODUCT && resultCode == RESULT_OK) {
            // Get the updated order list from the result intent
            ArrayList<Orderdata> updatedOrderList = data.getParcelableArrayListExtra("UPDATED_PRODUCT_LIST");

            if (updatedOrderList != null) {
                // Update the orderList with the updated list received from OrderAdd_Product_activity
                orderList.clear();
                orderList.addAll(updatedOrderList);

                // Update the TextView with the new size of the orderList
                updateOrderListSize();
            } else {
                Toast.makeText(this, "Error receiving updated product list.", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void updateOrderListSize() {
        // Display the updated size of the orderList
        no_of_product.setText("No. of products: " + orderList.size());
    }

    private class SendEmailTask extends AsyncTask<Void, Void, Void> {
        private String orderNumber;
        private String orderEntryNumber;

        public SendEmailTask(String orderNumber, String orderEntryNumber) {
            this.orderNumber = orderNumber;
            this.orderEntryNumber = orderEntryNumber;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            try {
                // Prepare the email data
                File pdfFile = createPdfFile();  // Create the PDF file to attach

                String senderMail = GlobalData.getInstance().getEmailUser();
                String passwordSenderMail = GlobalData.getInstance().getEmailPswd();
                String receivermail = GlobalData.getInstance().getEmailAddr();
                // String receivermail = "andriod@apltechno.com";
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

                // Create email body
//                MimeBodyPart textPart = new MimeBodyPart();
//                textPart.setContent("Please find the attached PDF file with company details.", "text/plain; charset=UTF-8");

                StringBuilder emailContent = new StringBuilder();

                    emailContent.append("Please find the attached PDF file with order entry details.\n\n");

                    // Add additional space for better readability
                    //emailContent.append("\n\n");  // Add 2 new lines for extra space
                    // emailContent.append("Order Number: ").append(orderNumber).append("\n")
                    emailContent.append("Order Entry Number: ").append(orderEntryNumber).append("\n")
                            .append("Customer ID: ").append(selectedIdCust.trim()).append("\n")
                            .append("Customer Name: ").append(selectedName.trim());

                for (int i = 0; i < orderList.size(); i++) {
                    Orderdata product = orderList.get(i);

                    String productnames = product.getProductName();
                    String uom = product.getUom();
                    String itemno = product.getItemNo();
                    String remark = product.getRemark();

                    BigDecimal qty = product.getReturnQuantity();
                    //String disctype = spinner_one.getSelectedItem().toString();
                    BigDecimal disconts = BigDecimal.ZERO;

                    // Check the discount type selected
                    if ("Percentage".equals(remark)) {
                        // If the discount type is percentage, use the percentage value from the product
                        BigDecimal percentageValue = product.getPercentage();
                        Log.d("Discount", "Entered percentage value: " + percentageValue);
                        disconts = percentageValue;
                    } else if ("Amount".equals(remark)) {
                        // If the discount type is amount, use the discount value from the product
                        BigDecimal amountValue = product.getDiscount();
                        Log.d("Discount", "Entered discount amount value: " + amountValue);
                        disconts = amountValue;
                    }

                           emailContent .append("\n\n")
                            .append("SRNO: " + (i + 1) + "\n")
                            .append("ITEMNO: " + itemno + "\n")  // Assuming selectedItemNo is dynamically set
                            .append("ITEMDESC: " + productnames + "\n")
                            .append("QTY: " + qty + "\n")
                            .append("UOM: " + uom + "\n")
                            .append("DISCTYPE: " + remark + "\n")
                            .append("DISCOUNT: " + disconts + "\n\n");
                }

//                MimeBodyPart textPart = new MimeBodyPart();
//                StringBuilder emailContentBuilder = new StringBuilder();
//                emailContentBuilder.append("Please find the attached PDF file with order entry details.");
//                emailContentBuilder.append("\n\n");
//                // emailContentBuilder.append(emailContent); // Additional content if needed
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

            File file = new File(getExternalFilesDir(null), "Order_Entry.pdf");

            // Initialize PdfWriter (make sure to handle exceptions)
            PdfWriter writer = new PdfWriter(new FileOutputStream(file)); // Use FileOutputStream for the writer
            PdfDocument pdfDocument = new PdfDocument(writer); // Create a PdfDocument instance

            // Initialize the Document object (which is used to add content to the PDF)
            Document document = new Document(pdfDocument);

           // String loc = loc_box.getText().toString().trim();
            Style titleStyle = new Style().setBold().setFontSize(16);

            document.add(new Paragraph("Order Entry Details") .addStyle(titleStyle)
                    .setTextAlignment(TextAlignment.CENTER));
            document.add(new Paragraph("\n\n"));
            //document.add(new Paragraph("Order Number: " + orderNumber));
            document.add(new Paragraph("Order Entry Number: " + orderEntryNumber));
            document.add(new Paragraph("Customer ID: " + selectedIdCust.trim()));
            document.add(new Paragraph("Customer Name: " + selectedName.trim()));
            document.add(new Paragraph("Location: " + location));
            document.add(new Paragraph("\n\n"));

            Table invoiceTable = new Table(7);  // 7 columns for Invoice details
            invoiceTable.setWidth(100);  // This ensures the table will span the page width

            invoiceTable.addCell(new Cell().add(new Paragraph("SRNO").setBold()));
            invoiceTable.addCell(new Cell().add(new Paragraph("ITEMNO").setBold()));
            invoiceTable.addCell(new Cell().add(new Paragraph("ITEMDESC").setBold()));
            invoiceTable.addCell(new Cell().add(new Paragraph("QTY").setBold()));
            invoiceTable.addCell(new Cell().add(new Paragraph("UOM").setBold()));
            invoiceTable.addCell(new Cell().add(new Paragraph("DISCTYPE").setBold()));
            invoiceTable.addCell(new Cell().add(new Paragraph("DISCOUNT").setBold()));


            for (int i = 0; i < orderList.size(); i++) {
                Orderdata product = orderList.get(i);

                String productnames = product.getProductName();
                String uom = product.getUom();
                String itemno = product.getItemNo();
                String remark = product.getRemark();

                BigDecimal qty = product.getReturnQuantity();
                // String disctype = spinner_one.getSelectedItem().toString();
                BigDecimal disconts = BigDecimal.ZERO;

                // Check the discount type selected
                if ("Percentage".equals(remark)) {
                    // If the discount type is percentage, use the percentage value from the product
                    BigDecimal percentageValue = product.getPercentage();
                    Log.d("Discount", "Entered percentage value: " + percentageValue);
                    disconts = percentageValue;
                } else if ("Amount".equals(remark)) {
                    // If the discount type is amount, use the discount value from the product
                    BigDecimal amountValue = product.getDiscount();
                    Log.d("Discount", "Entered discount amount value: " + amountValue);
                    disconts = amountValue;
                }

                invoiceTable.addCell(new Cell().add(new Paragraph(String.valueOf(i + 1))));  // SRNO
                invoiceTable.addCell(new Cell().add(new Paragraph(itemno)));  // ITEMNO
                invoiceTable.addCell(new Cell().add(new Paragraph(productnames)));  // ITEMDESC
                invoiceTable.addCell(new Cell().add(new Paragraph(String.valueOf(qty))));  // QTY
                //invoiceTable.addCell(new Cell().add(new Paragraph(uom)));  // UOM
                invoiceTable.addCell(new Cell().add(new Paragraph(uom)));  // UOM
                invoiceTable.addCell(new Cell().add(new Paragraph(remark)));  // DISCTYPE
                invoiceTable.addCell(new Cell().add(new Paragraph(String.valueOf(disconts.doubleValue()))));  // DISCOUNT
            }

            // Add the invoice details table to the document
            document.add(invoiceTable);

            // Close the document to finalize the PDF
            document.close();  // This automatically saves the PDF

            return file;  // Return the generated PDF file
        }


        // FOR MULTIPLE RECEIVER (EMAIL)

//        String senderMail = GlobalData.getInstance().getEmailUser();
//        String passwordSenderMail = GlobalData.getInstance().getEmailPswd();
//
//        // Multiple recipients as an array
//        String[] recipientEmails = {"yogesh@aplhome.com", "anotherRecipient@example.com", "thirdRecipient@example.com"};
//
//        int port = GlobalData.getInstance().getEmailPort();
//        String host = GlobalData.getInstance().getEmailHost();
//
//        // Set up properties for the email server
//        Properties properties = new Properties();
//        properties.put("mail.smtp.host", host);
//        properties.put("mail.smtp.port", port);  // Use port 587 for STARTTLS
//        properties.put("mail.smtp.auth", "true");
//        properties.put("mail.smtp.starttls.enable", "true");  // Enable STARTTLS
//
//        // Set up email session with authentication
//        javax.mail.Session session = Session.getInstance(properties, new Authenticator() {
//            @Override
//            protected PasswordAuthentication getPasswordAuthentication() {
//                return new PasswordAuthentication(senderMail, passwordSenderMail);
//            }
//        });
//
//        try {
//            // Create email content
//            MimeMessage message = new MimeMessage(session);
//            message.setFrom(new InternetAddress(senderMail));  // Explicitly set the sender's address
//
//            // Add multiple recipients
//            for (String email : recipientEmails) {
//                message.addRecipient(Message.RecipientType.TO, new InternetAddress(email));
//            }
//
//            // Set the subject of the email
//            message.setSubject("Subject: Android App - PDF Data");
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = getIntent();

        // Retrieve the menuItems list
        menuItems = intent.getParcelableArrayListExtra("menuItems");
        String selectedId = getIntent().getStringExtra("selectedOrgId");


        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
       // String token = getIntent().getStringExtra("TOKEN");
       // String spid = getIntent().getStringExtra("SPID");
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