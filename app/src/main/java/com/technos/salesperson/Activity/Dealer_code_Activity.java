package com.technos.salesperson.Activity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.util.Patterns;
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

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.constraintlayout.helper.widget.MotionEffect;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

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
import com.technos.salesperson.Adapter.BrandItem;
import com.technos.salesperson.Adapter.CashEntry_GET;
import com.technos.salesperson.Adapter.GlobalData;
import com.technos.salesperson.Adapter.MenuItem;
import com.technos.salesperson.Adapter.MyExceptionHandler;
import com.technos.salesperson.Adapter.customer_loc;
import com.technos.salesperson.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Dealer_code_Activity extends BaseActivity {

    private static final String TAG = "Dealer_code_Activity";
    private EditText customerBox,customer_box, working_box,entry_box,gst_no_box,email1,email2, partners_mob_no,create_date,company_box, address_box, address2_box, city_box, pincode_box, telephone_box, whtsapp_box, email_box, adhr_no, pans_no, turnover_box, reference_box, refmob_no_box, partner_box, part_mob_box, part_address2_box, part_address_box;
    private Button btn, cancel_button;
    // Hardcoded token stored in a constant (no quotes)
   // private static final String TOKEN = "7PelBiGQL_n-Lp3riMjaBauyhcdm7imdCXNlFMvvtePQk8oRfCM1voBoRQpzqI-0od53YyuH7Pd0fSCxW60E6-vd9dBEIeOHJoTw1LiklPFEcKiWlLRxEA9uBnG81Q4vWesXA33p5AaF-qkCPcE7ib94D6aB-n0x_gKfgDwhPROY3Nly1AfK73j9OKLlqtjwEnoyGnIG0lWfQ6tdKrVkA2k6-d9-Dttrpmcs-yIkZkU8oYEdoKWP2Ea_IX1a2Icb7MDe0MIHvPswXrc3Uaqdqpp6qbv8INrTtqbwZzeG-SU5b3FXWgIRdwME4o4SojHuhXn0xQOL0kRvui6s81z6_w";
    private Spinner spinner_one, type_firm,spinner_box, spinner,shop_type,type_cust;
    private ImageView captured_image_view;
    private AutoCompleteTextView customer_loc_box;
    private RequestQueue requestQueue;
    private ImageView arrow;
    private ArrayList<Uri>[] imageLists; // Array of ArrayLists for different image slots
    private ImageView[] imageViews;
    private ImageView[] addCustImages;
    private ImageView[] previewButtons; // Preview buttons for each image slot
    private TextView[] texts;
    private List<CashEntry_GET> customerList = new ArrayList<>();
    private List<customer_loc> customerloc = new ArrayList<>();
    private ArrayAdapter<String> nameAdapter, locationAdapter;
    private List<String> names = new ArrayList<>();
    private String selectedIdCust;
    private ArrayAdapter<String> adapters;
    String selectedName;
    private View overlayView;
    private List<String> customerName = new ArrayList<>();
    private static final int CAMERA_REQUEST = 1;
    private static final int GALLERY_REQUEST = 2;
    private static final int PERMISSION_REQUEST_CODE = 100;
    private Uri photoURI;
    private int currentImageSlot = -1; // Track which image slot is currently being used
    private String token;  // Variable to hold the token
    private ArrayList<String> suggestionsList = new ArrayList<>();
    private ArrayList<String> allLocationsList = new ArrayList<>(); // This will hold all the data
    private ArrayAdapter<String> locadapters;
    private AutoCompleteTextView brand_box,category_box;
    private ImageView add__brand, show_btn;
    private TextView show_id;
    private List<BrandItem> selectedItems = new ArrayList<>();
    private boolean isTextWatcherEnabled = true;

    // Variables to store selected IDs
    private String selectedBrandId = "";
    private String selectedBrandDesc = "";
    private String selectedCategory = "";
    private boolean isItemSelected = false;
    private String location;
    ProgressBar progressBar;
    private ArrayList<MenuItem> menuItems;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dealer_code);

        Thread.setDefaultUncaughtExceptionHandler(new MyExceptionHandler(this));
        menuItems = getIntent().getParcelableArrayListExtra("menuItems");

        arrow = findViewById(R.id.arrow);
        btn = findViewById(R.id.btn);
        //customer_box = findViewById(R.id.customer_box);
        customerBox = findViewById(R.id.customerBox);
       // spinner_one = findViewById(R.id.spinner_one);
       // progressBar = findViewById(R.id.progressBar);
        company_box = findViewById(R.id.company_box);
        address_box = findViewById(R.id.address_box);
        address2_box = findViewById(R.id.address2_box);
        city_box = findViewById(R.id.city_box);
        pincode_box = findViewById(R.id.pincode_box);
        telephone_box = findViewById(R.id.telephone_box);
        whtsapp_box = findViewById(R.id.whtsapp_box);
        pans_no = findViewById(R.id.pans_no);
        adhr_no = findViewById(R.id.adhr_no);
        turnover_box = findViewById(R.id.turnover_box);
        brand_box = findViewById(R.id.brand_box);
        category_box = findViewById(R.id.category_box);
        add__brand = findViewById(R.id.add__brand);
        show_btn = findViewById(R.id.show_btn);
        show_id = findViewById(R.id.show_id);
        entry_box = findViewById(R.id.entry_box);
        progressBar = findViewById(R.id.progressBar);

        reference_box = findViewById(R.id.reference_box);
        refmob_no_box = findViewById(R.id.refmob_no_box);
        partner_box = findViewById(R.id.partner_box);
        part_address_box = findViewById(R.id.part_address_box);
        part_address2_box = findViewById(R.id.part_address2_box);
        cancel_button = findViewById(R.id.cancel_button);
        captured_image_view = findViewById(R.id.captured_image_view);
        //customer_loc_box = findViewById(R.id.customer_loc_box);

        type_firm = findViewById(R.id.type_firm);
        shop_type = findViewById(R.id.shop_type);
        type_cust = findViewById(R.id.type_cust);
        gst_no_box = findViewById(R.id.gst_no_box);
        email1 = findViewById(R.id.email1);
        email2 = findViewById(R.id.email2);
        partners_mob_no = findViewById(R.id.partners_mob_no);

        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
        //create_date = findViewById(R.id.create_date);

//        adapters = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, customerName);
//        customerBox.setAdapter(adapters);
//        customerBox.setThreshold(1);

       // Toast.makeText(this, "Fetching customer data, please wait...", Toast.LENGTH_LONG).show();

        setCurrentDate();
        setupSpinners();

        btn = findViewById(R.id. btn);

       // token = getIntent().getStringExtra("TOKEN");

        if (token != null && !token.isEmpty()) {
            // Token is valid, proceed with your logic
            Log.d("SecondActivity", "Received Token: " + token);
        } else {
            // Handle the case where token is missing
            Toast.makeText(this, "No token received", Toast.LENGTH_LONG).show();
        }

        cancel_button.setOnClickListener(v -> {
            captured_image_view.setVisibility(View.GONE); // Hide the image view
            cancel_button.setVisibility(View.GONE); // Hide the cancel button
        });

        arrow.setOnClickListener(v -> finish());

        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Proceed with the logic after button click
                btn.setVisibility(View.GONE);  // Hide the button
                progressBar.setVisibility(View.VISIBLE);  // Show the progress bar

                // Optional: Simulate some background work (e.g., network request)
                uploaddealer(token);
            }
        });

//        btn.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                btn.setVisibility(View.GONE);  // Hide the button
//                progressBar.setVisibility(View.VISIBLE);  // Show the progress bar
//
//                uploaddealer(token);
//                //validateInputs();
//                // Call your method and pass the token
////                if (token != null && !token.isEmpty()) {
////                    uploaddealer(token);  // Pass the token to your API method
////                } else {
////                    Toast.makeText(Dealer_code_Activity.this, "Token is missing!", Toast.LENGTH_LONG).show();
////                }
//            }
//        });

       // disableUserInteractions();
        //fetchCustomerSuggestions();
        // Fetch brands from the first API
        fetchBrandsFromAPI();

        // Fetch categories from the second API
        fetchCategoriesFromAPI();

//        locadapters = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, suggestionsList);
//
//        // Set up the adapter for AutoCompleteTextView
//        customer_loc_box.setAdapter(locadapters);
//
//        // Set the minimum characters before showing suggestions
//        customer_loc_box.setThreshold(1); // Start showing suggestions after 1 character is typed

//        customer_loc_box.addTextChangedListener(new TextWatcher() {
//            @Override
//            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
//                // No action needed here
//            }
//
//            @Override
//            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
//                // Only filter data if the user has typed something
//                if (!TextUtils.isEmpty(charSequence)) {
//                    filterLocations(charSequence.toString()); // Filter the list based on the user input
//                } else {
//                    // If there's no input, clear the suggestions
//                    suggestionsList.clear();
//                    locadapters.notifyDataSetChanged();
//                }
//            }
//
//            @Override
//            public void afterTextChanged(Editable editable) {
//                // No action needed here
//            }
//        });

//        customer_loc_box.setOnItemClickListener((parent, view, position, id) -> {
//            // Get the selected customer info as a String
//            String selectedloc = (String) parent.getItemAtPosition(position);
//            Log.d(TAG, "Selected loc: " + selectedloc);
//
//            // Extract location from the selected loc (before " - ")
//            location = selectedloc.split(" - ")[0]; // This will give "M" from "M - MALAD"
//
//            // Log the extracted location
//            Log.d(TAG, "Location stored: " + location);
//        });

        // Fetch all location data when the activity is created
        //fetchLocationData();

//        customerBox.setOnItemClickListener((parent, view, position, id) -> {
//            // Get the selected customer info
//            String selectedInfo = (String) parent.getItemAtPosition(position);
//            Log.d(TAG, "Selected customer: " + selectedInfo);
//
//            boolean customerFound = false;
//
//            // Disable user interactions while fetching invoices
//            disableUserInteractions();
//
//            // Loop through the customer list to find the selected customer
//            for (CashEntry_GET customer : customerList) {
//                // Instead of comparing the formatted string, compare the idCust
//                String displayText = String.format("ID: %s, Name: %s", customer.getIdCust(), customer.getNameCust());
//
//                Log.d(TAG, "Checking customer: " + displayText);
//
//                // If a match is found, set the selected customer data
//                if (displayText.trim().equals(selectedInfo.trim())) {
//                    selectedIdCust = customer.getIdCust().trim();
//                    selectedName = customer.getNameCust().trim();
//                    //selectedStreet = customer.getLocation().trim();
//                    customerFound = true;  // Mark that the customer was found
//                    Log.d(TAG, "Customer found: ID=" + selectedIdCust + ", Name=" + selectedName);
//                    break;  // No need to continue searching once we find a match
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


        //  Initialize imageLists
        imageLists = new ArrayList[8];
        for (int i = 0; i < imageLists.length; i++) {
            imageLists[i] = new ArrayList<>();
        }

        // Initialize imageViews, addCustImages, texts, and previewButtons arrays
        imageViews = new ImageView[] {
                findViewById(R.id.imageView), // imageLists[0] → AADHAR FRONT
                findViewById(R.id.imageView2), // imageLists[1] → AADHAR BACK
                findViewById(R.id.imageView3), // imageLists[2] → PANCARD IMAGE
                findViewById(R.id.imageView4), // imageLists[3] → GST IMAGE
                findViewById(R.id.imageView5), // imageLists[4] → VISIT CARD
                findViewById(R.id.imageView6), // imageLists[5] → SHOP DOCUMENT
                findViewById(R.id.imageView7), // imageLists[6] → PARTNER DOCUMENT
                findViewById(R.id.imageView8)  // imageLists[7] → GUMASTA DOCUMENT
        };

        addCustImages = new ImageView[]{
                findViewById(R.id.add_cust_image),
                findViewById(R.id.add_cust_image2),
                findViewById(R.id.add_cust_image3),
                findViewById(R.id.add_cust_image4),
                findViewById(R.id.add_cust_image5),
                findViewById(R.id.add_cust_image6),
                findViewById(R.id.add_cust_image7),
                findViewById(R.id.add_cust_image8)
        };

        texts = new TextView[]{
                findViewById(R.id.texts),
                findViewById(R.id.texts_2),
                findViewById(R.id.texts_3),
                findViewById(R.id.texts_4),
                findViewById(R.id.texts_5),
                findViewById(R.id.texts_6),
                findViewById(R.id.texts_7),
                findViewById(R.id.texts_8)
        };

        previewButtons = new ImageView[]{
                findViewById(R.id.preview_photo),
                findViewById(R.id.preview_photo2),
                findViewById(R.id.preview_photo3),
                findViewById(R.id.preview_photo4),
                findViewById(R.id.preview_photo5),
                findViewById(R.id.preview_photo6),
                findViewById(R.id.preview_photo7),
                findViewById(R.id.preview_photo8)
        };

        // Set click listeners for each imageView to open the camera or gallery
        for (int i = 0; i < imageViews.length; i++) {
            final int index = i; // Capture current index
            imageViews[i].setOnClickListener(v -> {
                currentImageSlot = index; // Set current image slot
                checkPermissionsAndShowOptions();
            });
        }

        // Set click listeners for addCustImages to add the selected image
        for (int i = 0; i < addCustImages.length; i++) {
            final int index = i; // Capture current index
            addCustImages[i].setOnClickListener(v -> {
                if (currentImageSlot == index && !imageLists[currentImageSlot].isEmpty()) {
                    // User confirms adding image
                    Toast.makeText(this, "Image added successfully", Toast.LENGTH_LONG).show();
                    texts[currentImageSlot].setText(""); // Clear the image name text
                    imageViews[currentImageSlot].setImageResource(R.drawable.photo); // Reset image view to default
                    currentImageSlot = -1; // Reset the current image slot
                } else {
                    Toast.makeText(this, "Select an image first", Toast.LENGTH_LONG).show();
                }
            });
        }

        // Set click listeners for previewButtons to show all images for the respective slot
        for (int i = 0; i < previewButtons.length; i++) {
            final int index = i; // Capture current index
            previewButtons[i].setOnClickListener(v -> {
                if (!imageLists[index].isEmpty()) {
                    showImagePreview(index); // Show images for the respective slot
                } else {
                    Toast.makeText(this, "No images added for this slot", Toast.LENGTH_LONG).show();
                }
            });

            brand_box.setThreshold(1);

            // Set listener for brand_box (AutoCompleteTextView)
            brand_box.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parentView, View view, int position, long id) {
                    // Ensure the position is within the valid range of the list
                    if (position >= 0 && position < parentView.getCount()) {
                        selectedBrandDesc = (String) parentView.getItemAtPosition(position);
                        selectedBrandId = brandIdMap.get(selectedBrandDesc);  // Get the BRANDID from the map
                        show_id.setText(selectedBrandId);  // Display selected brand in show_id TextView
                    } else {
                        // Log or handle the error when the position is out of bounds
                        Log.e("ItemClickError", "Clicked position is out of bounds: " + position);
                    }
                }
            });


            category_box.setThreshold(1);

            // Add OnItemClickListener for category_box
            category_box.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parentView, View view, int position, long id) {
                    if (position >= 0 && position < parentView.getCount()) {
                        selectedCategory = (String) parentView.getItemAtPosition(position);
                    } else {
                        Log.e("ItemClick", "Invalid position clicked: " + position);
                    }
                }
            });

            // Click handler for "add__brand" button
            add__brand.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Retrieve the input text from the fields
                    String brandbox = brand_box.getText().toString().trim();
                    String catbox = category_box.getText().toString().trim();  // Category input
                    String showid = show_id.getText().toString().trim(); // Show ID input

                    // Check if any required field is empty
                    if (brandbox.isEmpty() || catbox.isEmpty() || showid.isEmpty()) {
                        // Show a toast message if any required field is empty
                        Toast.makeText(Dealer_code_Activity.this, "Please fill all the inputs", Toast.LENGTH_LONG).show();
                        return;  // Exit if any field is empty
                    }

                    // Create a new BrandItem object using the input data
                    BrandItem newProduct = new BrandItem(brandbox, catbox, showid);

                    // Add the new product to the list of selected items
                    selectedItems.add(newProduct);

                    // Optionally, show a toast or confirmation message to the user
                    Toast.makeText(Dealer_code_Activity.this, "Brand added: " + showid, Toast.LENGTH_LONG).show();

                    // Clear all the input fields after adding the product
                    brand_box.setText("");        // Clear the brand box field
                    category_box.setText("");     // Clear the category field
                    show_id.setText("");          // Clear the show ID field

                    // After clearing, re-enable TextWatcher and reset flags if necessary
                    setTextWatcherEnabled(true);  // Enable any TextWatchers again (if needed)
                    isItemSelected = false;      // Reset the item selected flag for further operations
                }
            });

// Click handler for "show_btn" to navigate to BRANDACTIVITY
            show_btn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Check if there are any items in the selectedItems list
                    if (!selectedItems.isEmpty()) {
                        // Create an Intent to navigate to BRANDACTIVITY
                        Intent intent = new Intent(Dealer_code_Activity.this, BRANDACTIVITY.class);

                        // Pass the selectedItems list to BRANDACTIVITY as an ArrayList
                        intent.putParcelableArrayListExtra("selectedItems", new ArrayList<>(selectedItems));

                        // Start the new activity
                        startActivity(intent);
                    } else {
                        // Show a toast if no items have been added to the list
                        Toast.makeText(Dealer_code_Activity.this, "No items to display. Please add items first.", Toast.LENGTH_LONG).show();
                    }
                }
            });


            // Add TextWatcher to start filtering after 2 characters for brand_box
            brand_box.addTextChangedListener(new android.text.TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) { }

                @Override
                public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
                    if (charSequence.length() >= 2) {
                        filterBrandSuggestions(charSequence.toString());
                    }
                }

                @Override
                public void afterTextChanged(android.text.Editable editable) { }
            });

            // Add TextWatcher to start filtering after 2 characters for category_box
            category_box.addTextChangedListener(new android.text.TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) { }

                @Override
                public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
                    if (charSequence.length() >= 2) {
                        filterCategorySuggestions(charSequence.toString());
                    }
                }

                @Override
                public void afterTextChanged(android.text.Editable editable) { }
            });


        }
    }

    private void setTextWatcherEnabled(boolean enabled) {
        isTextWatcherEnabled = enabled;
    }

    private Map<String, String> brandIdMap = new HashMap<>();
    private List<String> allBrandDescList = new ArrayList<>();

    // List to hold category data
    private List<String> allCategoriesList = new ArrayList<>();

    // Method to fetch brands from the first API using Volley
    private void fetchBrandsFromAPI() {
       // String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
        String selectedId = getIntent().getStringExtra("selectedOrgId");
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);

        // Construct the full URL with the orgId as a query parameter
        String url = ApiConstants.BASE_URL_6 + ApiConstants.GETBRAND_ENDPOINT + "?strdbnm=" + selectedOrgId;

        // Log the URL for debugging
        Log.d("URL", "Request URL: " + url);

        // Create a JsonArrayRequest to fetch brand data
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        Log.d(MotionEffect.TAG, "Response: " + response.toString());

                        List<String> brandDescList = new ArrayList<>();

                        try {
                            // Loop through the response to extract BRANDDESC and BRANDID
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject brand = response.getJSONObject(i);
                                String brandId = brand.getString("BRANDID").trim();  // Trim spaces
                                String brandDesc = brand.getString("BRANDDESC").trim();  // Trim spaces

                                // Map BRANDDESC to BRANDID
                                brandIdMap.put(brandDesc, brandId);

                                // Add BRANDDESC to the list
                                brandDescList.add(brandDesc);
                            }

                            // Store the complete list of BRANDDESC
                            allBrandDescList = brandDescList;

                            // Set up an ArrayAdapter for the AutoCompleteTextView
                            ArrayAdapter<String> adapter = new ArrayAdapter<>(Dealer_code_Activity.this,
                                    android.R.layout.simple_dropdown_item_1line, brandDescList);
                            brand_box.setAdapter(adapter);

                        } catch (JSONException e) {
                            // Log the error for debugging
                            e.printStackTrace();
                            Toast.makeText(Dealer_code_Activity.this, "Error parsing brand data", Toast.LENGTH_LONG).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Log the error response for debugging
                        Log.e("API Error", error.toString());
                        Toast.makeText(Dealer_code_Activity.this, "Error fetching brand data", Toast.LENGTH_LONG).show();
                    }
                });

        // Set retry policy (timeout and retry options)
        request.setRetryPolicy(new DefaultRetryPolicy(
                60000, // Timeout in milliseconds (60 seconds)
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Execute the request in a background thread
        requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(request);
    }

    // Method to fetch categories from the second API using Volley
    private void fetchCategoriesFromAPI() {

       // String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
        String selectedId = getIntent().getStringExtra("selectedOrgId");
        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);

        // Construct the full URL with the orgId as a query parameter
        String url = ApiConstants.BASE_URL_6 + ApiConstants.CALIST_ENDPOINT + "?strdbnm=" + selectedOrgId;

       // String url = "http://172.16.1.110/WebApltechnoApiWithAuth/api/ApltOrdall/GETCATLIST";

        RequestQueue requestQueue = Volley.newRequestQueue(this);

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        List<String> categoriesList = new ArrayList<>();

                        try {
                            for (int i = 0; i < response.length(); i++) {
                                String category = response.getString(i).trim();
                                categoriesList.add(category);
                            }

                            if (!categoriesList.isEmpty()) {
                                allCategoriesList = categoriesList;

                                ArrayAdapter<String> adapter = new ArrayAdapter<>(Dealer_code_Activity.this,
                                        android.R.layout.simple_dropdown_item_1line, categoriesList);
                                category_box.setAdapter(adapter);
                            } else {
                                Toast.makeText(Dealer_code_Activity.this, "No categories available", Toast.LENGTH_LONG).show();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(Dealer_code_Activity.this, "Error parsing category data", Toast.LENGTH_LONG).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(Dealer_code_Activity.this, "Error fetching category data", Toast.LENGTH_LONG).show();
                    }
                });

        // Set the retry policy for the request
        request.setRetryPolicy(new DefaultRetryPolicy(
                60000, // Timeout in milliseconds
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Execute the request in a background thread
        requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(request);

    }

    // Filter brand suggestions based on user input
    private void filterBrandSuggestions(String query) {
        List<String> filteredList = new ArrayList<>();
        for (String brandDesc : allBrandDescList) {
            if (brandDesc.toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(brandDesc);
            }
        }

        ArrayAdapter<String> filteredAdapter = new ArrayAdapter<>(Dealer_code_Activity.this,
                android.R.layout.simple_dropdown_item_1line, filteredList);
        brand_box.setAdapter(filteredAdapter);
    }

    // Filter category suggestions based on user input
    private void filterCategorySuggestions(String query) {
        List<String> filteredList = new ArrayList<>();
        for (String category : allCategoriesList) {
            if (category.toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(category);
            }
        }

        ArrayAdapter<String> filteredAdapter = new ArrayAdapter<>(Dealer_code_Activity.this,
                android.R.layout.simple_dropdown_item_1line, filteredList);
        category_box.setAdapter(filteredAdapter);
    }

    private void fetchLocationData() {
        String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();

        // Construct the full URL with the orgId as a query parameter
        String url = ApiConstants.BASE_URL_6 + ApiConstants.GET_LOC + "?strdbnm=" + "APLTDT";

        // Create a JsonArrayRequest to call the API
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        try {
                            // Log the full response
                            Log.d(MotionEffect.TAG, "Response: " + response.toString());

                            // Show a Toast message confirming the data has been fetched
                            // Toast.makeText(Order_Entry_Activity.this, "Data fetched successfully", Toast.LENGTH_LONG).show();

                            // Clear the previous suggestions and all locations list
                            allLocationsList.clear();

                            // Iterate over the response and add all locations to the list
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject locationData = response.getJSONObject(i);

                                // Extract LOCATION and DESC and concatenate them
                                String location = locationData.getString("LOCATION").trim();
                                String desc = locationData.getString("DESC").trim();

                                // Combine location and description
                                String suggestion = location + " - " + desc;

                                // Add the suggestion to the list
                                allLocationsList.add(suggestion);
                            }

                            // Initially, show all the suggestions
                            suggestionsList.clear();
                            suggestionsList.addAll(allLocationsList);
                            locadapters.notifyDataSetChanged();

                        } catch (Exception e) {
                            // Handle any parsing errors
                            Log.e(MotionEffect.TAG, "Error parsing data", e);  // Log the error
                            Toast.makeText(Dealer_code_Activity.this, "Error parsing data", Toast.LENGTH_LONG).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Handle any errors with the request
                        Log.e(MotionEffect.TAG, "Error fetching data", error);  // Log the error
                        Toast.makeText(Dealer_code_Activity.this, "Error fetching data", Toast.LENGTH_LONG).show();
                    }
                });

        // Set the retry policy for the request
        jsonArrayRequest.setRetryPolicy(new DefaultRetryPolicy(
                60000, // Timeout in milliseconds
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Execute the request in a background thread
        requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(jsonArrayRequest);
    }

    private void filterLocations(String query) {
        suggestionsList.clear();

        // Iterate through all locations and filter based on the query
        for (String location : allLocationsList) {
            if (location.toLowerCase().contains(query.toLowerCase())) {
                suggestionsList.add(location);
            }
        }

        // Notify the adapter that the data has changed
        locadapters.notifyDataSetChanged();
    }

    @SuppressLint("RestrictedApi")
    private void fetchCustomerSuggestions() {
//        String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
//
//        // Construct the full URL with the orgId as a query parameter
//        String url = ApiConstants.BASE_URL_6 + ApiConstants.GET_CUSTOMERS_PAYMENT + "?strdbnm=" + selectedOrgId;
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
//                            // Optionally extract IDGRP if needed
//                            // String idGrp = customerObject.getString("IDGRP").trim();  // IDGRP if required
//
//                            // Create a display text for dropdown
//                            String displayText = String.format("ID: %s, Name: %s", idCust, nameCust);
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
//                            Toast.makeText(Dealer_code_Activity.this, "Error parsing customer data", Toast.LENGTH_LONG).show();
//
//                            // Re-enable UI interactions after failure
//                        });
//                    }
//                },
//                error -> {
//                    Log.e(TAG, "fetchCustomerData: Error fetching data", error);
//                    runOnUiThread(() -> {
//                        Toast.makeText(Dealer_code_Activity.this, "Error fetching customer data", Toast.LENGTH_LONG).show();
//
//                        // Re-enable UI interactions after failure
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

    private void uploaddealer(String token) {

        Intent intent = getIntent();
        //int menuId = intent.getIntExtra("MENU_ID", -1); // -1 is the default value if not found
        String menuId = intent.getStringExtra("MENU_ID");

        if (selectedItems.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Please select at least one Brand", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;  // Exit early if no products are selected
        }
        String compny_box = company_box.getText().toString().trim();
        if (compny_box.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Please enter a company name", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }
        String entrybox = entry_box.getText().toString().trim();
        if (entrybox.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Please enter a Dealer id", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }
        String customerName = customerBox.getText().toString().trim();
        if (customerName.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Please select a customer", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }
        String addbox1 = address_box.getText().toString().trim();
        if (addbox1.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Please enter a address1", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }
        String cities = city_box.getText().toString().trim();
        if (cities.isEmpty()) {
            Toast.makeText(getApplicationContext(), "City is required", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }

        String pincodes = pincode_box.getText().toString().trim();
        if (pincodes.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Pincode is required", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }
        if (pincodes.length() != 6) {
            Toast.makeText(getApplicationContext(), "Pincode must be exactly 6 digits", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }

        String telebox = telephone_box.getText().toString().trim();
        if (telebox.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Telephone no. is required", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }
        String eml1 = email1.getText().toString().trim();
        if (eml1.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Email1 is required", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }
        String eml2 = email2.getText().toString().trim();
        if (eml2.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Email2 is required", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }
        String pan = pans_no.getText().toString().trim();
        if (pan.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Pan No. is required", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }

        String adhr = adhr_no.getText().toString().trim();
        if (adhr.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Aadhar No. is required", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }
        if (adhr.length() != 12) {
            Toast.makeText(getApplicationContext(), "Aadhar No. must be exactly 12 digits", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }

        String whtsapps = whtsapp_box.getText().toString().trim();
        if (whtsapps.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Whatsapp No. is required", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }
        if (whtsapps.length() != 10) {
            Toast.makeText(getApplicationContext(), "Whatsapp No. must be exactly 10 digits", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }

//        String wrking = working_box.getText().toString().trim();
//        if (wrking.isEmpty()) {
//            Toast.makeText(getApplicationContext(), "Working is required", Toast.LENGTH_LONG).show();
//            resetUIToButton();
//            return;
//        }
        String referbox = reference_box.getText().toString().trim();
        if (referbox.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Reference is required", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }

        String refrmob = refmob_no_box.getText().toString().trim();
        if (refrmob.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Reference Mobile No. is required", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }
        if (refrmob.length() != 10) {
            Toast.makeText(getApplicationContext(), "Mobile No. must be exactly 10 digits", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }

        String prtadd = part_address_box.getText().toString().trim();
        if (prtadd.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Partners Address is required", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }
        String prtadd2 = part_address2_box.getText().toString().trim();
        if (prtadd2.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Partners Address2 is required", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }
        String prtname = partner_box.getText().toString().trim();
        if (prtname.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Partners Name is required", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }
//        String email = email_box.getText().toString().trim();
//        if (email.isEmpty()) {
//            Toast.makeText(getApplicationContext(), "Email is required", Toast.LENGTH_LONG).show();
//            resetUIToButton();
//            return;
//        }
        String add2 = address2_box.getText().toString().trim();
        if (add2.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Address2 is required", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }
        String turnbox = turnover_box.getText().toString().trim();
        if (turnbox.isEmpty()) {
            Toast.makeText(getApplicationContext(), "Turnover is required", Toast.LENGTH_LONG).show();
            resetUIToButton();
            return;
        }
//        if (type_firm.getSelectedItem() == null || type_firm.getSelectedItemPosition() == 0) {
//            type_firm.requestFocus();
//            Toast.makeText(this, "Please select a option.", Toast.LENGTH_LONG).show();
//            return;
//        }
//        if (shop_type.getSelectedItem() == null || shop_type.getSelectedItemPosition() == 0) {
//            shop_type.requestFocus(); // Optionally set focus
//            Toast.makeText(this, "Please select a option.", Toast.LENGTH_LONG).show();
//            return;
//        }
//        if (type_cust.getSelectedItem() == null || type_cust.getSelectedItemPosition() == 0) {
//            type_cust.requestFocus(); // Optionally set focus
//            Toast.makeText(this, "Please select a option.", Toast.LENGTH_LONG).show();
//            return;
//        }

        //validateInputs();

        String cmpnybox = company_box.getText().toString().trim();
        String propbox = customerBox.getText().toString().trim();
        String aadhrno = adhr_no.getText().toString().trim();
        String panno = pans_no.getText().toString().trim();
        String email_one = email1.getText().toString().trim();
        String email_two = email2.getText().toString().trim();
        String addbox = address_box.getText().toString().trim();
        String addbox2 = address2_box.getText().toString().trim();
        String city = city_box.getText().toString().trim();
        String pincode = pincode_box.getText().toString().trim();
        String whtsapp = whtsapp_box.getText().toString().trim();
        String tele = telephone_box.getText().toString().trim();
        String refmob = refmob_no_box.getText().toString().trim();
        String partmob = partners_mob_no.getText().toString().trim();
        String firmtype = type_firm.getSelectedItem().toString();
        String turnover = turnover_box.getText().toString().trim();
        //String createdate = create_date.getText().toString().trim();
        String typeshop = shop_type.getSelectedItem().toString();
        String custtype = type_cust.getSelectedItem().toString();
        String refbox = reference_box.getText().toString().trim();
        String partbox = partner_box.getText().toString().trim();
        String partaddbox = part_address_box.getText().toString().trim();
        String partaddbox2 = part_address2_box.getText().toString().trim();
        String gstno = gst_no_box.getText().toString().trim();
        String dealer_id = entry_box.getText().toString().trim();

        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String selectedCompanyName = sharedPreferences.getString("selectedCompanyName", null);  // Default value is null if not found
       // String token = sharedPreferences.getString("TOKEN", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        // Get the current date and time in the required format
        String currentDate = dateFormat.format(new Date());
      //  String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
      //  String spid = getIntent().getStringExtra("SPID");

        progressBar.setVisibility(View.VISIBLE);

        // Create the main JSON object
        JSONObject mainJson = new JSONObject();
        try {
            // Add dealer information

            mainJson.put("DEALERID",dealer_id);
            mainJson.put("COMPANYNAME", cmpnybox);
            mainJson.put("PROPNAME", propbox);
            mainJson.put("EMAIL1", email_one);
            mainJson.put("EMAIL2", email_two);
            mainJson.put("ADD1", addbox);
            mainJson.put("ADD2", addbox2);
            mainJson.put("CITY", city);
            mainJson.put("PINCODE", pincode);
            mainJson.put("MOBNO",whtsapp);
            mainJson.put("TELNO", tele);
            mainJson.put("REFMOBNO",refmob);
            mainJson.put("PARTMOBNO", partmob);
            mainJson.put("FIRMTYPE", firmtype);
            mainJson.put("TURNOVER", turnover);
            mainJson.put("FIRMDATE", currentDate);
            mainJson.put("SHOPTYPE", typeshop);
            mainJson.put("CUSTTYPE", custtype);
            mainJson.put("REFERNAME", refbox);
            mainJson.put("PARTNAME", partbox);
            mainJson.put("PARTADD1", partaddbox);
            mainJson.put("PARTADD2",partaddbox2);
            // mainJson.put("ACCUSTID", "MP05");
            //mainJson.put("ACCUSTNAME", "MOBILE PLUS");
            mainJson.put("CREATEDBY", spid);
            mainJson.put("CREATEDDATE", currentDate);


//            mainJson.put("DEALERID",dealer_id);
//            mainJson.put("COMPANYNAME", "APL");
//            mainJson.put("PROPNAME", "MOBILE PLUS");
//            mainJson.put("EMAIL1", "apl@gmail.com");
//            mainJson.put("EMAIL2", "apl1@gmail.com");
//            mainJson.put("ADD1", "malad");
//            mainJson.put("ADD2", "vasai");
//            mainJson.put("CITY", "mumbai");
//            mainJson.put("PINCODE", "401404");
//            mainJson.put("MOBNO", "9856215478");
//            mainJson.put("TELNO", "123");
//            mainJson.put("REFMOBNO", "8562545784");
//            mainJson.put("PARTMOBNO", "7542456589");
//            mainJson.put("FIRMTYPE", "Prop");
//            mainJson.put("TURNOVER", "6235");
//            mainJson.put("FIRMDATE", "2024-12-03T04:13:26.384Z");
//            mainJson.put("SHOPTYPE", "Own");
//            mainJson.put("CUSTTYPE", "Dealer");
//            mainJson.put("REFERNAME", "Mahesh");
//            mainJson.put("PARTNAME", "Jignesh");
//            mainJson.put("PARTADD1", "Goregaon");
//            mainJson.put("PARTADD2", "Santacruz");
//           // mainJson.put("ACCUSTID", "MP05");
//            //mainJson.put("ACCUSTNAME", "MOBILE PLUS");
//            mainJson.put("CREATEDBY", "APL Techno");
//            mainJson.put("CREATEDDATE", "2024-12-03T04:13:26.384Z");
            //mainJson.put("strdbnm", selectedOrgId);



            // Add brand-related details (DELERDTL) as a JSONArray
//            JSONArray brandDetailsArray = new JSONArray();
//            JSONObject brandDetails = new JSONObject();
//
//            brandDetails.put("DEALERID", "DR00006");
//            brandDetails.put("SRNO", 1);
//            brandDetails.put("BRANDID", "BR00001");
//            brandDetails.put("BRANDDESC", "OKAY");
//            brandDetails.put("CATEGORY", "APL");
//            brandDetailsArray.put(brandDetails);
//            mainJson.put("DELERDTL", brandDetailsArray);

            JSONArray brandDetailsArray = new JSONArray();

            // Iterate over selectedItems list
            for (int i = 0; i < selectedItems.size(); i++) {
                BrandItem item = selectedItems.get(i);  // Get the current item from the list

                String brandId = item.getShowId();
                String braddesc = item.getBrand();
                String cat = item.getCategory();

                JSONObject brandDetails = new JSONObject();

                // Populate the JSON object with data from the BrandItem
                brandDetails.put("DEALERID", dealer_id);  // Static value for DEALERID
                brandDetails.put("SRNO", i + 1);           // Use the index i to set SRNO (starting from 1)
                brandDetails.put("BRANDID", brandId);
                brandDetails.put("BRANDDESC", braddesc);
                brandDetails.put("CATEGORY", cat);

                // Add the JSON object to the brandDetailsArray
                brandDetailsArray.put(brandDetails);
            }
            mainJson.put("DELERDTL", brandDetailsArray);

            // Add document-related details (DELERDTL1) as a JSONArray
//            JSONArray documentDetailsArray = new JSONArray();
//            JSONObject documentDetails = new JSONObject();
//
//            documentDetails.put("DEALERID", dealer_id);
//            documentDetails.put("DOCID", 1);

            JSONArray documentDetailsArray = new JSONArray();
            int docId = 1; // Initialize DOCID starting from 1

// Loop through the imageLists array (8 image types in total)
            for (int i = 0; i < imageLists.length; i++) {
                ArrayList<Uri> imageList = imageLists[i];

                // Check if there are images to process in the current imageList
                if (!imageList.isEmpty()) {
                    // Loop through each image in the current imageList
                    JSONObject documentDetails = new JSONObject();  // Document details for the entire imageList
                    documentDetails.put("DEALERID", dealer_id);
                    documentDetails.put("DOCID", docId); // Keep docId the same for all images in the current list
                    // documentDetails.put("AADHARNO", "111122223333");
                    documentDetails.put("AADHARNO", aadhrno);
                    // documentDetails.put("PANCARDNO", "ABCDE1234F");
                    documentDetails.put("PANCARDNO", panno);
                    // documentDetails.put("GSTNO", "27ABCDE1234FZ1");
                    documentDetails.put("GSTNO", gstno);

                    // Compress images based on the image type using the imageList and URI
                    for (int j = 0; j < imageList.size(); j++) {
                        switch (i) {
                            case 0: // AADHARFRONT
                                if (imageList.size() > 0) {
                                    Log.d("ImageCompression", "Compressing AADHARFRONT...");
                                    documentDetails.put("AADHARFRONT", convertImageToByteArray(imageList.get(j)));
                                    Log.d("ImageCompression", "Compression completed for AADHARFRONT");
                                } else {
                                    documentDetails.put("AADHARFRONT", null);
                                    Log.d("ImageCompression", "No image found for AADHARFRONT, setting to null");
                                }
                                break;

                            case 1: // AADHARBACK
                                if (imageList.size() > 0) {
                                    Log.d("ImageCompression", "Compressing AADHARBACK...");
                                    documentDetails.put("AADHARBACK", convertImageToByteArray(imageList.get(j)));
                                    Log.d("ImageCompression", "Compression completed for AADHARBACK");
                                } else {
                                    documentDetails.put("AADHARBACK", null);
                                    Log.d("ImageCompression", "No image found for AADHARBACK, setting to null");
                                }
                                break;

                            case 2: // PANCARDIMAGE
                                if (imageList.size() > 0) {
                                    Log.d("ImageCompression", "Compressing PANCARDIMAGE...");
                                    documentDetails.put("PANCARDIMAGE", convertImageToByteArray(imageList.get(j)));
                                    Log.d("ImageCompression", "Compression completed for PANCARDIMAGE");
                                } else {
                                    documentDetails.put("PANCARDIMAGE", null);
                                    Log.d("ImageCompression", "No image found for PANCARDIMAGE, setting to null");
                                }
                                break;

                            case 3: // GSTIMAGE
                                if (imageList.size() > 0) {
                                    Log.d("ImageCompression", "Compressing GSTIMAGE...");
                                    documentDetails.put("GSTIMAGE", convertImageToByteArray(imageList.get(j)));
                                    Log.d("ImageCompression", "Compression completed for GSTIMAGE");
                                } else {
                                    documentDetails.put("GSTIMAGE",null);
                                    Log.d("ImageCompression", "No image found for GSTIMAGE, setting to null");
                                }
                                break;

                            case 4: // VISITCARD
                                if (imageList.size() > 0) {
                                    Log.d("ImageCompression", "Compressing VISITCARD...");
                                    documentDetails.put("VISITCARD", convertImageToByteArray(imageList.get(j)));
                                    Log.d("ImageCompression", "Compression completed for VISITCARD");
                                } else {
                                    documentDetails.put("VISITCARD", null);
                                    Log.d("ImageCompression", "No image found for VISITCARD, setting to null");
                                }
                                break;

                            case 5: // SHOPDOC
                                if (imageList.size() > 0) {
                                    Log.d("ImageCompression", "Compressing SHOPDOC...");
                                    documentDetails.put("SHOPDOC", convertImageToByteArray(imageList.get(j)));
                                    Log.d("ImageCompression", "Compression completed for SHOPDOC");
                                } else {
                                    documentDetails.put("SHOPDOC", null);
                                    Log.d("ImageCompression", "No image found for SHOPDOC, setting to null");
                                }
                                break;

                            case 6: // PARTDOC
                                if (imageList.size() > 0) {
                                    Log.d("ImageCompression", "Compressing PARTDOC...");
                                    documentDetails.put("PARTDOC", convertImageToByteArray(imageList.get(j)));
                                    Log.d("ImageCompression", "Compression completed for PARTDOC");
                                } else {
                                    documentDetails.put("PARTDOC", null);
                                    Log.d("ImageCompression", "No image found for PARTDOC, setting to null");
                                }
                                break;

                            case 7: // GUMASTA
                                if (imageList.size() > 0) {
                                    Log.d("ImageCompression", "Compressing GUMASTA...");
                                    documentDetails.put("GUMASTA", convertImageToByteArray(imageList.get(j)));
                                    Log.d("ImageCompression", "Compression completed for GUMASTA");
                                } else {
                                    documentDetails.put("GUMASTA", null);
                                    Log.d("ImageCompression", "No image found for GUMASTA, setting to null");
                                }
                                break;
                }
                    }

                    // Add the documentDetails to the array for this imageList (this document type)
                    documentDetailsArray.put(documentDetails);
                    Log.d("ImageCompression", "Document details for docId " + docId + ": " + documentDetails.toString());

                    // Increment docId after processing all images of the current document type
                    docId++;
                }
            }

// Add the documentDetailsArray to the main JSON object
            mainJson.put("DELERDTL1", documentDetailsArray);

// Log the final JSON object being sent
            Log.d("makeApiRequest", "Sending JSON data to API: " + mainJson.toString());


        } catch (JSONException e) {
            Log.e("makeApiRequest", "Failed to construct JSON payload: " + e.getMessage(), e);
            //progressBar.setVisibility(View.GONE);
            return;  // Exit early if the JSON construction fails
        }

        // Configure timeout and retry policy
        int timeoutMs = 8000000;
        RetryPolicy retryPolicy = new DefaultRetryPolicy(
                timeoutMs,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        );
       // String selectedId = getIntent().getStringExtra("selectedOrgId");
        Context context = getApplicationContext();
        // Make the API request
        StringRequest stringRequest = new StringRequest(Request.Method.POST,
                ApiConstants.BASE_URL_6 + ApiConstants.DEALER_ENDPOINT + "?strdbnm=" + selectedOrgId, // Combine base URL and endpoint
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        progressBar.setVisibility(View.GONE);

                        Log.d("makeApiRequest", "Response From API: " + response);

                        AlertDialog.Builder builder = new AlertDialog.Builder(Dealer_code_Activity.this);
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

                        if (response != null && response.contains("Dealer Details Entry Successfully Saved")) {
                            // Log and show response

                            // Define a regular expression to match the entry number (e.g., DR0000X)

                            //String regex = ":(\\S+)";
                            String regex = ":(\\s*\\S+)";  // Allow optional whitespace after colon
                            Pattern pattern = Pattern.compile(regex);
                            Matcher matcher = pattern.matcher(response);

                            // Check if the response contains the entry number pattern
                            if (matcher.find()) {
                                // Extract the entry number from the match
                                String entryNumber = matcher.group(1).trim();

                                Intent intent = getIntent();
                                //String token = intent.getStringExtra("TOKEN");
                              //  String spid = intent.getStringExtra("SPID");

                                Set<String> availableModules = (Set<String>) intent.getSerializableExtra("AVAILABLE_MODULES");

                                // Check if the entry number is valid
                                if (!entryNumber.isEmpty()) {
                                    // Proceed to the next activity
                                    Intent nextintent = new Intent(Dealer_code_Activity.this, Dealer_Code_Submitted_Activity.class);
                                    nextintent.putExtra("entry_number", entryNumber); // Optionally pass the entry number to the next activity
                                    nextintent.putExtra("AVAILABLE_MODULES", new HashSet<>(availableModules));
                                    nextintent.putExtra("TOKEN", token);
                                    nextintent.putExtra("SPID", spid);
                                    intent.putExtra("MENU_ID", menuId); // Pass menu ID if needed
                                    intent.putExtra("selectedOrgId", selectedOrgId);
                                    intent.putExtra("selectedCompanyName", selectedCompanyName);
                                    intent.putParcelableArrayListExtra("menuItems", menuItems);
                                    startActivity(nextintent);

                                } else {
                                    // Show a toast if the entry number is empty
                                   // Toast.makeText(getApplicationContext(), "Dealer Entry number is empty.", Toast.LENGTH_LONG).show();
                                    // Show a toast indicating that data is being fetched
                                    AlertDialog.Builder builders = new AlertDialog.Builder(Dealer_code_Activity.this);
                                    builders.setMessage("Dealer Entry number is empty.")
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
                            } else {
                                // If no entry number is found, show an error message
                               // Toast.makeText(getApplicationContext(), "No Dealer entry number found in the response.", Toast.LENGTH_LONG).show();
                                AlertDialog.Builder builders = new AlertDialog.Builder(Dealer_code_Activity.this);
                                builders.setMessage("No Dealer entry number found in the response.")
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
                        } else {
                            Log.e("makeApiRequest", "Received empty response.");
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
                          //  Toast.makeText(getApplicationContext(), "Upload failed: " + error.getMessage(), Toast.LENGTH_LONG).show();
                            AlertDialog.Builder builder = new AlertDialog.Builder(Dealer_code_Activity.this);
                            builder.setMessage("Upload failed:  " + error.getMessage()) // Show the API response in the message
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
                        }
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
//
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
                return mainJson.toString().getBytes(StandardCharsets.UTF_8);  // Convert the JSON to bytes
            }
        };

        // Set retry policy to the request
        stringRequest.setRetryPolicy(retryPolicy);

        // Use getApplicationContext() to ensure context is not null
        Volley.newRequestQueue(context).add(stringRequest);
    }

    private void resetUIToButton() {
        progressBar.setVisibility(View.GONE);  // Hide the progress bar
        btn.setVisibility(View.VISIBLE);  // Show the button again
    }

    private JSONArray convertImageToByteArray(Uri imageUri) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        try {
            // Open InputStream for the image from the URI
            InputStream imageStream = getContentResolver().openInputStream(imageUri);
            Bitmap bitmap = BitmapFactory.decodeStream(imageStream);

            if (bitmap != null) {
                // Define the desired size in bytes (e.g., 8KB = 8 * 1024 bytes)
                int desiredSize = 8 * 1024;
                int quality = 80;  // Start with a medium quality

                // Optionally resize the image to reduce file size further
                int maxWidth = 800;  // Max width in pixels
                int maxHeight = 800; // Max height in pixels
                bitmap = resizeBitmap(bitmap, maxWidth, maxHeight);

                // Compress the image and reduce quality iteratively until target size is achieved
                while (true) {
                    byteArrayOutputStream.reset();  // Clear the output stream
                    bitmap.compress(Bitmap.CompressFormat.JPEG, quality, byteArrayOutputStream);
                    int currentSize = byteArrayOutputStream.size();

                    // Check if the current size is close to the target size
                    if (currentSize <= desiredSize || quality <= 10) {
                        break;  // Stop when we reach the target size or quality is too low
                    }

                    // Reduce the quality for the next iteration
                    quality -= 5;
                }

                bitmap.recycle();  // Free up memory
            }
            imageStream.close();
        } catch (IOException e) {
            Log.e("Image Error", "Error compressing image: " + e.getMessage());
            return null;
        }

        // Convert the byte array to a JSON array
        byte[] byteArray = byteArrayOutputStream.toByteArray();
        JSONArray jsonArray = new JSONArray();

        // Add each byte to the JSON array as an unsigned value
        for (byte b : byteArray) {
            jsonArray.put(b & 0xFF); // Mask the byte to ensure unsigned values (0-255)
        }

        return jsonArray;
    }

    // Method to resize the bitmap to a max width and height while maintaining the aspect ratio
    private Bitmap resizeBitmap(Bitmap original, int maxWidth, int maxHeight) {
        int width = original.getWidth();
        int height = original.getHeight();

        // Calculate the scaling factor
        float ratio = Math.min((float) maxWidth / width, (float) maxHeight / height);
        int newWidth = Math.round(ratio * width);
        int newHeight = Math.round(ratio * height);

        // Resize the bitmap
        return Bitmap.createScaledBitmap(original, newWidth, newHeight, true);
    }

    private boolean validateInputs() {

        boolean isvalid = true;

        String customerName = customerBox.getText().toString().trim();
        if (customerName.isEmpty()) {
            customerBox.setError("Customer name is required");
            isvalid = false;
        }
        if (address_box.getText().toString().trim().isEmpty()) {
            address_box.setError("Address 1 is required");
            isvalid = false;
        }
        if (city_box.getText().toString().trim().isEmpty()) {
            city_box.setError("City is required");
            isvalid = false;
        }
        if (pincode_box.getText().toString().trim().isEmpty()) {
            pincode_box.setError("Pincode is required");
            isvalid = false;
        }
        String pincode = pincode_box.getText().toString().trim();
        if (pincode.length() != 6 || !pincode.matches("\\d{6}")) {
            pincode_box.setError("Pincode must be 6 digits");
            isvalid = false;
        }
//        if (telephone_box.getText().toString().trim().isEmpty()) {
//            telephone_box.setError("Telephone number is required");
//            isvalid = false;
//        }
        String email = part_mob_box.getText().toString().trim();
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            part_mob_box.setError("Valid email is required");
            isvalid = false;
        }
        if (pans_no.getText().toString().trim().isEmpty()) {
            pans_no.setError("PAN number is required");
            isvalid = false;
        }
        if (adhr_no.getText().toString().trim().isEmpty()) {
            adhr_no.setError("Aadhar number is required");
            isvalid = false;
        }
        String adhar = adhr_no.getText().toString().trim();
        if (adhar.length() != 12 || !adhar.matches("\\d{12}")) {
            adhr_no.setError("Aadhar Number must be 12 digits");
            isvalid = false;
        }
        if (whtsapp_box.getText().toString().trim().isEmpty()) {
            whtsapp_box.setError("Whatsapp number is required");
            isvalid = false;
        }
        String whatsapp = whtsapp_box.getText().toString().trim();
        if (whatsapp.length() != 10 || !whatsapp.matches("\\d{10}")) {
            whtsapp_box.setError("Phone Number must be 10 digits");
            isvalid = false;
        }
//        if (working_box.getText().toString().trim().isEmpty()) {
//            working_box.setError("This field is required");
//            isvalid = false;
//        }
        if (reference_box.getText().toString().trim().isEmpty()) {
            reference_box.setError("This field is required");
            isvalid = false;
        }
        if (refmob_no_box.getText().toString().trim().isEmpty()) {
            refmob_no_box.setError("This field is required");
            isvalid = false;
        }
        if (part_address_box.getText().toString().trim().isEmpty()) {
            part_address_box.setError("This field is required");
            isvalid = false;
        }
        if (part_address2_box.getText().toString().trim().isEmpty()) {
            part_address2_box.setError("This field is required");
            isvalid = false;
        }
        if (partner_box.getText().toString().trim().isEmpty()) {
            partner_box.setError("This field is required");
            isvalid = false;
        }
        if (email_box.getText().toString().trim().isEmpty()) {
            email_box.setError("This field is required");
            isvalid = false;
        }
        if (brand_box.getText().toString().trim().isEmpty()) {
            brand_box.setError("This field is required");
            isvalid = false;
        }
        if (address2_box.getText().toString().trim().isEmpty()) {
            address2_box.setError("This field is required");
            isvalid = false;
        }
        if (turnover_box.getText().toString().trim().isEmpty()) {
            turnover_box.setError("This field is required");
            isvalid = false;
       }
       if (type_firm.getSelectedItem() == null || type_firm.getSelectedItemPosition() == 0) {
           type_firm.requestFocus();
           Toast.makeText(this, "Please select a option.", Toast.LENGTH_LONG).show();
           return false;
        }

        if (shop_type.getSelectedItem() == null || shop_type.getSelectedItemPosition() == 0) {
            shop_type.requestFocus(); // Optionally set focus
            Toast.makeText(this, "Please select a option.", Toast.LENGTH_LONG).show();
            return false;
        }
        if (type_cust.getSelectedItem() == null || type_cust.getSelectedItemPosition() == 0) {
            type_cust.requestFocus(); // Optionally set focus
            Toast.makeText(this, "Please select a option.", Toast.LENGTH_LONG).show();
            return false;
        }
        // Additional fields can be validated similarly...

        return isvalid;
    }

    private void setupSpinners() {
        String[] optionsOne = {"Proprietor", "Partner Ship","pvt.Ltd", "LLP", "Public Ltd.", "Government Firm"};
        String[] optionsBox = {"Own", "Rented"};
        String[] options = {"dealer"};

        ArrayAdapter<String> adapterOne = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, optionsOne);
        adapterOne.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        type_firm.setAdapter(adapterOne);

        ArrayAdapter<String> adapterBox = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, optionsBox);
        adapterBox.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        shop_type.setAdapter(adapterBox);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        type_cust.setAdapter(adapter);

    }

    private void setCurrentDate() {
//        String currentDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
//        working_box.setText(currentDate);

    }
    private void checkPermissionsAndShowOptions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA, Manifest.permission.READ_EXTERNAL_STORAGE},
                    PERMISSION_REQUEST_CODE);
        } else {
            showImageSourceOptions();
        }
    }

    private void showImageSourceOptions() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Image Source")
                .setItems(new CharSequence[]{"Camera", "Gallery"}, (dialog, which) -> {
                    if (which == 0) {
                        openCamera();
                    } else {
                        openGallery();
                    }
                })
                .show();
    }

    private void openCamera() {
        File photoFile;
        try {
            photoFile = File.createTempFile("camera_image", ".jpg", getExternalFilesDir(null));
            photoURI = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", photoFile);
            Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
            cameraIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            cameraIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);  // Optional, depending on your needs
            startActivityForResult(cameraIntent, CAMERA_REQUEST);
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to create file for camera image", Toast.LENGTH_LONG).show();
        }
    }

    private void openGallery() {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryIntent.setType("image/jpeg");  // Limiting to JPG files
        if (galleryIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(galleryIntent, GALLERY_REQUEST);
        } else {
            Toast.makeText(this, "No gallery app available", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && currentImageSlot != -1) {
            Uri selectedImage = null;

            if (requestCode == CAMERA_REQUEST && photoURI != null) {
                selectedImage = photoURI;
                texts[currentImageSlot].setText("Image Name: Camera Image");
                //Toast.makeText(this, "Camera image added!", Toast.LENGTH_LONG).show();
            } else if (requestCode == GALLERY_REQUEST && data != null) {
                selectedImage = data.getData();
                if (selectedImage != null) {
                    String imageName = getImageName(selectedImage);
                    texts[currentImageSlot].setText("Image Name: " + imageName);
                    //Toast.makeText(this, "Gallery image added!", Toast.LENGTH_LONG).show();
                }
            }

            if (selectedImage != null) {
                // Store the image URI in the list for the current image slot
                imageLists[currentImageSlot].add(selectedImage);
            }
        } else {
            Toast.makeText(this, "Data is null or image slot is invalid", Toast.LENGTH_LONG).show();
        }
    }

    private String getImageName(Uri uri) {
        String result = null;
        String[] projection = {MediaStore.Images.Media.DISPLAY_NAME};
        Cursor cursor = getContentResolver().query(uri, projection, null, null, null);
        if (cursor != null) {
            int nameIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME);
            cursor.moveToFirst();
            result = cursor.getString(nameIndex);
            cursor.close();
        }
        return result != null ? result : "Unknown Image";
    }

    private void showImagePreview(int index) {
        Intent intent = new Intent(this, ImageDealerActivity.class);
        intent.putParcelableArrayListExtra("images", imageLists[index]);
        intent.putExtra("currentIndex", 0); // Start from the first image
        startActivity(intent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                showImageSourceOptions();
            } else {
                Toast.makeText(this, "Permission denied", Toast.LENGTH_LONG).show();
            }
        }
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (requestQueue != null) {
            requestQueue.cancelAll(this);
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();

        Intent intent = getIntent();

        // Retrieve the menuItems list
        menuItems = intent.getParcelableArrayListExtra("menuItems");
       // String selectedId = getIntent().getStringExtra("selectedOrgId");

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



//[69675] NetworkUtility.shouldRetryException: Unexpected response code 500 for http://172.16.1.110/WebApltechnoApiWithAuth/api/Apltdlr/AddDealer/
//        2024-12-04 14:28:07.993 30896-30896 makeApiRequest          com.example.salesperson              E  Status Code: 500
//        2024-12-04 14:28:07.994 30896-30896 makeApiRequest          com.example.salesperson              E  Response Body: <!DOCTYPE html>
//                                                                                                    <html>
//                                                                                                        <head>
//<title>Runtime Error</title>
//                                                                                                            <meta name="viewport" content="width=device-width" />
//<style>
//body {font-family:"Verdana";font-weight:normal;font-size: .7em;color:black;}
//p {font-family:"Verdana";font-weight:normal;color:black;margin-top: -5px}
//b {font-family:"Verdana";font-weight:bold;color:black;margin-top: -5px}
//H1 { font-family:"Verdana";font-weight:normal;font-size:18pt;color:red }
//H2 { font-family:"Verdana";font-weight:normal;font-size:14pt;color:maroon }
//pre {font-family:"Consolas","Lucida Console",Monospace;font-size:11pt;margin:0;padding:0.5em;line-height:14pt}
//                                                                                                             .marker {font-weight: bold; color: black;text-decoration: none;}
//                                                                                                             .version {color: gray;}
//                                                                                                             .error {margin-bottom: 10px;}
//                                                                                                             .expandable { text-decoration:underline; font-weight:bold; color:navy; cursor:pointer; }
//@media screen and (max-width: 639px) {
//    pre { width: 440px; overflow: auto; white-space: pre-wrap; word-wrap: break-word; }
//}
//@media screen and (max-width: 479px) {
//    pre { width: 280px; }
//}
//                                                                                                            </style>
//                                                                                                        </head>
//
//                                                                                                        <body bgcolor="white">
//
//                                                                                                                <span><H1>Server Error in '/WebApltechnoApiWithAuth' Application.<hr width=100% size=1 color=silver></H1>
//
//                                                                                                                <h2> <i>Runtime Error</i> </h2></span>
//
//                                                                                                                <font face="Arial, Helvetica, Geneva, SunSans-Regular, sans-serif ">
//
//                                                                                                                <b> Description: </b>An application error occurred on the server. The current custom error settings for this application prevent the details of the application error from being viewed remotely (for security reasons). It could, however, be viewed by browsers running on the local server machine.
//                                                                                                                <br><br>
//
//                                                                                                                <b>Details:</b> To enable the details of this specific error message to be viewable on remote machines, please create a &lt;customErrors&gt; tag within a &quot;web.config&quot; configuration file located in the root directory of the current web application. This &lt;customErrors&gt; tag should then have its &quot;mode&quot; attribute set to &quot;Off&quot;.<br><br>
//
//                                                                                                                <table width=100% bgcolor="#ffffcc">
//                                                                                                                   <tr>
//                                                                                                                      <td>
//                                                                                                                          <code><pre>
//
//                                                                                                    &lt;!-- Web.Config Configuration File --&gt;
//
//                                                                                                    &lt;configuration&gt;
//                                                                                                        &lt;system.web&gt;
//                                                                                                            &lt;customErrors mode=&quot;Off&quot;/&gt;
//                                                                                                        &lt;/system.web&gt;
//                                                                                                    &lt;/configuration&gt;</pre>                      </code>
//
//                                                                                                                      </td>
//                                                                                                                   </tr>
//                                                                                                                </table>
//
//                                                                                                                <br>
//
//                                                                                                                <b>Notes:</b> The current error page you are seeing can be replaced by a custom error page by modifying the &quot;defaultRedirect&quot; attribute of the application&#39;s &lt;customErrors&gt; configuration tag to point to a custom error page URL.<br><br>
//
//                                                                                                                <table width=100% bgcolor="#ffffcc">
//                                                                                                                   <tr>
//                                                                                                                      <td>
//                                                                                                                          <code><pre>
//
//                                                                                                    &lt;!-- Web.Config Configuration File --&gt;
//
//                                                                                                    &lt;configuration&gt;
//                                                                                                        &lt;system.web&gt;
//                                                                                                            &lt;customErrors mode=&quot;RemoteOnly&quot; defaultRedirect=&quot;mycustompage.htm&quot;/&gt;
//                                                                                                        &lt;/system.web&gt;
//                                                                                                    &lt;/configuration&gt;</pre>                      </code>
//
//                                                                                                                      </td>
//                                                                                                                   </tr>
//                                                                                                                </table>
//
//                                                                                                                <br>
//
//                                                                                                                </font>
//
//                                                                                                        </body>
//                                                                                                    </html>
//
//



//http://localhost:63539/api/reportapi/GetArOutstandReportinpdf?stcustid=MP05&strovrduedays=0&stragncd=SP0018&strcugrp=RETAIL&strcurtype=Functional Currency&strcompnm=APL TECHNO&strdbnm=APLTDT