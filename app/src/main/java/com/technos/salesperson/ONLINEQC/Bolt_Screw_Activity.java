package com.technos.salesperson.ONLINEQC;

import static com.itextpdf.svg.SvgConstants.Tags.VIEW;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.app.TimePickerDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.provider.MediaStore;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.StyleSpan;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkError;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.ImageRequest;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.technos.salesperson.Activity.Main_Menu;
import com.technos.salesperson.Activity.OnlineQC_show_report;
import com.technos.salesperson.Adapter.ApiConstants;
import com.technos.salesperson.Adapter.MenuItem;
import com.technos.salesperson.Adapter.MyExceptionHandler;
import com.technos.salesperson.Adapter.qcreportbytearrayrequest;
import com.technos.salesperson.OnilneQCAdapter.Bolt_Screw_Adapter;
import com.technos.salesperson.OnilneQCAdapter.Bolt_Screw_Observations;
import com.technos.salesperson.OnilneQCAdapter.Bolt_screw_class;
import com.technos.salesperson.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

//C:\Users\Administrator\AppData\Local\Android\Sdk

public class Bolt_Screw_Activity extends AppCompatActivity {

    private ImageView arrow,add_cust_image,imageView,preview_photo;
    private TextView deptid,process,forging_text,texts,special_req,Item_name_box, date_text,work_order_no_box,Item_box,current_time,rev_no,rev_date,certificate_no,select_time,entry_no_text,machine_descs;
    private EditText prod_type_box,task_id_box,task_desc_box,i_min,i_max,k_min,k_max,remark_box,time_box,qty_box,size_len_box,heat_no_box,standard_box;
    private ImageView addImageButton,invoiceButton;
    private static final int REQUEST_CODE_ADD_PRODUCT = 1;
    private ArrayList<Bolt_screw_class> boltscrewList;
    private ArrayList<Bolt_screw_class> productDetailsList;
    private Bolt_Screw_Adapter boltScrewAdapter;
    private int dockey;
    private String selectedMachineNo;
    private String selectedMachineDesc;
    private String selectedJobCardNo;
    private String selectedItemNo;
    private String selectedItemDesc;
    private AutoCompleteTextView machine_no,operator_name_box,marking_box;
    private ArrayList<Uri> imageList = new ArrayList<>();
    private TableLayout tableLayout;
    private String selectedTime;
    private AutoCompleteTextView grade_box;
    ArrayList<Bolt_screw_class> finalList = new ArrayList<>();
    private boolean isDataAdded = false; // To check if data is already added
   // private String apiUrl = "http://114.143.151.6:901/WebSalesappApi/api/OnlineQcapi/GETITEMDININSP?stritemno=S02402001440";
   // private String apiUrls = "http://114.143.151.6:901/WebSalesappApi/api/OnlineQCapi/AddOnQcBltScwFrg";
    private Button save_btn, update_btn,tap_btn;
    private List<Bolt_screw_class> existingRowsList = new ArrayList<>();
    private String forgedEntryId;
    private Handler handler = new Handler();
    private ImageView imageViews,add_new_entry;
    private ImageView cancelImage;
    private Uri photoURI;
    private static final int CAMERA_REQUEST = 1;
    private static final int GALLERY_REQUEST = 2;
    private static final int PERMISSION_REQUEST_CODE = 100;
    private static final int REQUEST_CODE = 101;

    // Use a single Uri for the image
    private Uri imageUri = null;
    private ProgressBar progressBar;
    private int serialCounter = 1; // Global serial number tracker
    private int globalSrNoCounter = 1;
    ArrayList<MenuItem> menuItems;
    private List<TableRow> dynamicRows = new ArrayList<>();

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bolt_screw);

        Thread.setDefaultUncaughtExceptionHandler(new MyExceptionHandler(this));

        arrow = findViewById(R.id.arrow);
        date_text = findViewById(R.id.date_text); // Replace with your TextView ID
        add_cust_image = findViewById(R.id.add_cust_image); // Replace with your TextView ID
        imageView = findViewById(R.id.imageView); // Replace with your TextView ID
        preview_photo = findViewById(R.id.preview_photo); // Replace with your TextView ID
        texts = findViewById(R.id.texts); // Replace with your TextView ID
//        k_min = findViewById(R.id.k_min); // Replace with your TextView ID
//        k_max = findViewById(R.id.k_max); // Replace with your TextView ID
//        i_min = findViewById(R.id.i_min); // Replace with your TextView ID
//        i_max = findViewById(R.id.i_max); // Replace with your TextView ID
//        task_id_box = findViewById(R.id.task_id_box); // Replace with your TextView ID
//        task_desc_box = findViewById(R.id.task_desc_box); // Replace with your TextView ID
//        remark_box = findViewById(R.id.remark_box); // Replace with your TextView ID
//        time_box = findViewById(R.id.time_box); // Replace with your TextView ID
        addImageButton = findViewById(R.id.add_image); // Replace with your TextView ID
        invoiceButton = findViewById(R.id.invoice_btn); // Replace with your TextView ID
        current_time = findViewById(R.id.current_time); // Replace with your TextView ID
        certificate_no = findViewById(R.id.certificate_nos); // Replace with your TextView ID
        rev_no = findViewById(R.id.rev_no); // Replace with your TextView ID
       // rev_date = findViewById(R.id.rev_date); // Replace with your TextView ID
        machine_no = findViewById(R.id.machine_no); // Replace with your TextView ID
        work_order_no_box = findViewById(R.id.work_order_no_box); // Replace with your TextView ID
        Item_box = findViewById(R.id.Item_box); // Replace with your TextView ID
        select_time = findViewById(R.id.select_time); // Replace with your TextView ID
        tableLayout = findViewById(R.id.tableLayout);
        save_btn = findViewById(R.id.save_btn);
        // standard_box = findViewById(R.id.standard_box);
       // qty_box = findViewById(R.id.qty_box);
        grade_box = findViewById(R.id.grade_box);
//        size_len_box = findViewById(R.id.size_len_box);
    marking_box = findViewById(R.id.marking_box);
        heat_no_box = findViewById(R.id.heat_no_box);
        operator_name_box = findViewById(R.id.operator_name_box);
        update_btn = findViewById(R.id.update_btn);
        entry_no_text = findViewById(R.id.entry_no_text);
        machine_descs = findViewById(R.id.machine_descs);
        imageViews = findViewById(R.id.imageViews);
        cancelImage = findViewById(R.id.cancelImage);
        Item_name_box = findViewById(R.id.Item_name_box);
        special_req = findViewById(R.id.special_req);
        progressBar = findViewById(R.id.progressBar);
        forging_text = findViewById(R.id.forging_text);
        process = findViewById(R.id.process);
        deptid = findViewById(R.id.deptid);
        prod_type_box = findViewById(R.id.prod_type_box);
        tap_btn = findViewById(R.id.tap_btn);
        add_new_entry = findViewById(R.id.add_new_entry);

        SharedPreferences sharedPreference = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreference.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreference.getString("TOKEN", null);
        String selectedCompanyName = sharedPreference.getString("selectedCompanyName", null);
        String selectedOrgId = sharedPreference.getString("selectedOrgId", null);
        String spname = sharedPreference.getString("SPNAME", null);

        Intent intent = getIntent();
        String selectedDepartmentDesc = intent.getStringExtra("SELECTED_DEPARTMENT_DESC");
        forging_text.setText(selectedDepartmentDesc);

        String docnum = intent.getStringExtra("DOC_NUM");
        rev_no.setText(docnum);

        Intent i = getIntent();
        String proces = i.getStringExtra("PROCESS");

// Make "PROCESS" bold, but leave the value normal
        SpannableString spannableProcess = new SpannableString("PROCESS : " + proces);
        spannableProcess.setSpan(new StyleSpan(Typeface.BOLD), 0, 8, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE); // Bold "PROCESS :"
        process.setText(spannableProcess);

        Intent in = getIntent();
        String deptids = in.getStringExtra("DEPTID");

// Make "DEPT ID" bold, but leave the value normal
        SpannableString spannableDeptid = new SpannableString("DEPT ID : " + deptids);
        spannableDeptid.setSpan(new StyleSpan(Typeface.BOLD), 0, 9, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE); // Bold "DEPT ID :"
        deptid.setText(spannableDeptid);

        Intent ins = getIntent();
        String prodtypes = ins.getStringExtra("PRODTYPE");

        SpannableString prodtypeids = new SpannableString(prodtypes);

// Check if the string is long enough to apply the span
        int spanLength = 9; // Length you want to apply the span to

        if (prodtypes.length() >= spanLength) {
            // Apply bold from index 0 to 9
            prodtypeids.setSpan(new StyleSpan(Typeface.BOLD), 0, spanLength, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        } else {
            // If the string is shorter, apply bold to the entire string
            prodtypeids.setSpan(new StyleSpan(Typeface.BOLD), 0, prodtypes.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        prod_type_box.setText(prodtypeids);

        // Set up the button click listener to fetch the image
        Button clickButton = findViewById(R.id.click);
        Button clickButtons = findViewById(R.id.clicks);

        clickButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                fetchImage();
            }
        });

        clickButtons.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                fetchImage();
            }
        });

        add_new_entry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Clear the EditText fields
                machine_no.setText("");
                machine_descs.setText("");
               // entry_no_text.setText("");
                entry_no_text.setText("NEWENTRY");

                update_btn.setVisibility(View.GONE);
                save_btn.setVisibility(View.VISIBLE);

                // Clear the table rows
                clearTableRows(token);
            }
        });

        // Sample data for the dropdown
        String[] markings = {"APL A2-70", "APL A4-70", "APL A2", "APL A4"};

// Create an ArrayAdapter with the data
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, markings);

// Set the adapter to the AutoCompleteTextView
        marking_box.setAdapter(adapter);

// Show the dropdown when the user taps on the AutoCompleteTextView
        marking_box.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!marking_box.isPerformingCompletion()) {
                    marking_box.requestFocus();  // Request focus if not already focused
                    marking_box.showDropDown();  // Show the dropdown immediately
                }
            }
        });

        // Sample data for the dropdown
        String[] grade = {"304L", "316L", "304CU", "304LCU"};

// Create an ArrayAdapter with the data
        ArrayAdapter<String> adapters = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, grade);

// Set the adapter to the AutoCompleteTextView
        grade_box.setAdapter(adapters);

// Show the dropdown when the user taps on the AutoCompleteTextView
        grade_box.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!grade_box.isPerformingCompletion()) {
                    grade_box.requestFocus();  // Request focus if not already focused
                    grade_box.showDropDown();  // Show the dropdown immediately
                }
            }
        });

        // Set up the cancel button click listener
        cancelImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Hide the image and the cancel button
                imageViews.setVisibility(View.GONE);
                cancelImage.setVisibility(View.GONE);
            }
        });

        // Update the time immediately when the activity starts
        updateTime();

        // Update the time every minute (60,000 milliseconds)
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                updateTime();
                handler.postDelayed(this, 60000); // update every minute
            }
        }, 0); // Starts immediately

       //
        // String token = getIntent().getStringExtra("TOKEN");
      //  String spid = getIntent().getStringExtra("SPID");

       fetchDataFromApi1(token);
        startRefreshingData(token);

//        new android.app.AlertDialog.Builder(Bolt_Screw_Activity.this)
//                .setTitle("IMP NOTE")
//                .setMessage("First select the time")
//                .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
//                .setPositiveButton("OK", null) // Simple OK button
//                .show();

        save_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Check if finalList is empty
                if (finalList.isEmpty()) {
                    // If the list is empty, show a Toast message
                    Toast.makeText(Bolt_Screw_Activity.this, "Please fill the measured observations and add into list", Toast.LENGTH_SHORT).show();
                } else {
                    // If the list is not empty, proceed with the API call
                    if (save_btn.isEnabled()) {
                        // Show the progress bar and hide the save button
                        save_btn.setVisibility(View.INVISIBLE);
                        progressBar.setVisibility(View.VISIBLE);

                        // Call your NewEntryAPI method
                        NewEntryAPI(token);
                    }
                }
            }
        });

        update_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Check if finalList is empty
                if (finalList.isEmpty()) {
                    // If the list is empty, show a Toast message
                    Toast.makeText(Bolt_Screw_Activity.this, "Please fill the measured observations and add into list", Toast.LENGTH_SHORT).show();
                } else {
                    sendUpdateRequest(finalList,token);
                }
            }
        });

        // Add Image into list
        add_cust_image.setOnClickListener(v -> {
            if (imageUri != null) {
                // Check if an image is already added to the list
                if (imageList.size() >= 10) {
                    Toast.makeText(this, "You can only add ten image.", Toast.LENGTH_LONG).show();
                } else {
                    // Add the image Uri to the list directly
                    imageList.add(imageUri);  // Add the image URI directly to the list
                    texts.setText("");  // Optionally reset description text
                    Toast.makeText(this, "Image added successfully", Toast.LENGTH_LONG).show();
                }
            } else {
                Toast.makeText(this, "No image selected", Toast.LENGTH_LONG).show();
            }
        });

        // Preview photo click listener to show the image list in preview activity
        preview_photo.setOnClickListener(v -> {
//            // Check if the imageList is empty or null
//            if (imageList.isEmpty()) {
//                // Optionally show a Toast or alert that no images are available
//                Toast.makeText(this, "No images to preview", Toast.LENGTH_SHORT).show();
//            }

            // Fetch the forgedEntryId from SharedPreferences
            SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
            String forgedEntryId = sharedPreferences.getString("forgedEntryId", null);

            // Start the preview activity with or without images
            Intent previewIntent = new Intent(this, Qc_Img_PreviewAct.class);
            previewIntent.putParcelableArrayListExtra("imageList", imageList); // Pass empty or populated list
            previewIntent.putExtra("forgedEntryId", forgedEntryId); // Pass the forgedEntryId
            previewIntent.putExtra("TOKEN", token); // Pass the forgedEntryId
            startActivityForResult(previewIntent, REQUEST_CODE); // Launch the preview activity
        });

        imageView.setOnClickListener(v -> checkPermissionsAndShowOptions());

//        save_btn.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                // Call the API only if the button is enabled
//                if (save_btn.isEnabled()) {
//                    NewEntryAPI();
//                }
//            }
//        });

//        addImageButton.setOnClickListener(v -> {
//            // Check if all the EditText fields in each row are filled before proceeding
//            if (areAllFieldsFilled()) {
//                collectDataAndSend();  // Proceed if all fields are filled
//            } else {
//                // Show a message if any field is empty
//                Toast.makeText(Bolt_Screw_Activity.this, "Please fill all fields in every row", Toast.LENGTH_SHORT).show();
//            }
//        });

        addImageButton.setOnClickListener(v -> {
            // First check if all fields are filled
//            if (!areAllFieldsFilled()) {
//                Toast.makeText(Bolt_Screw_Activity.this, "Please fill all fields in every row", Toast.LENGTH_SHORT).show();
//                return;
//            }

            // Then check our specific validation
            if (!validateQtyAndMeasurements()) {
                return; // Validation failed, error message already shown
            }

            // If both validations pass, proceed
            collectDataAndSend();
        });

        // Set up invoice button click listener
        invoiceButton.setOnClickListener(v -> collectDataAndGoToObservations());
//        fetchDataFromApi(token);
//        fetchSecondApiData(token);

       // String token = getIntent().getStringExtra("TOKEN");

        // Call the API to get the data and update the table

        machine_no.setThreshold(1);
//        work_order_no_box.setThreshold(1);
//        Item_box.setThreshold(1);

//        select_time.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                // Open TimePickerDialog when the TextView is clicked
//                openTimePicker();
//            }
//        });

//        dockey = getIntent().getIntExtra("DOCKEY", -1);  // Default to -1 if no DOCKEY is passed
//        // Log the received values for debugging
//        Log.d("Bolt_Screw_Activity", "Token: " + token);
//        Log.d("Bolt_Screw_Activity", "DOCKEY: " + dockey);
//
//        // Check if dockey is 1 (for Bolt Screw) and fetch data
//        if (dockey == 1) {
//            fetchisono(token, dockey);
//        } else {
//            // If dockey is not 1, display an error or handle accordingly
//            Toast.makeText(this, "Invalid DOCKEY", Toast.LENGTH_SHORT).show();
//        }

        fetchMachineDetails(token);
     //   fetchJobCardDetails(token);
        //getImageSrNo();

//        // Set an onItemClickListener for the Job Card AutoCompleteTextView (work_order_no_box)
//        work_order_no_box.setOnItemClickListener((parent, view, position, id) -> {
//            selectedJobCardNo = (String) parent.getItemAtPosition(position);
//            Log.d("Selected Job Card", "Job Card No: " + selectedJobCardNo);
//            if (selectedJobCardNo != null && !selectedJobCardNo.isEmpty()) {
//
//            } else {
//                Toast.makeText(Bolt_Screw_Activity.this, "Please select a valid job card", Toast.LENGTH_SHORT).show();
//            }
//        });

        // String spid = getIntent().getStringExtra("SPID");

        // Log the token to ensure it has been passed correctly
        if (token != null) {
            // Optionally show token if needed
            Log.e("Token in MainActivity", token);
        }

        boltscrewList = new ArrayList<>();

//        productDetailsList = new ArrayList<>();
//        boltScrewAdapter = new Bolt_Screw_Adapter(productDetailsList);

        // Get the current date
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
        String currentDate = sdf.format(new Date());

        // Set the current date to the TextView
        date_text.setText(currentDate);

        // Create a handler to update the time every minute (60,000 milliseconds)
        final Handler handler = new Handler();

        // Runnable to update the current time every minute
        Runnable timeUpdater = new Runnable() {
            @Override
            public void run() {
                updateTime();
                handler.postDelayed(this, 60000);  // Update every minute
            }
        };

        // Start the time updates
        handler.post(timeUpdater);

        arrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Retrieve the "LOCATION" string extra
//                String location = getIntent().getStringExtra("LOCATION");
//
//                // Create an intent to hold the result
//                Intent resultIntent = new Intent();
//                resultIntent.putExtra("LOCATION", location);
//                setResult(RESULT_OK, resultIntent);

               Intent i = new Intent(getApplicationContext(),Production_Dashboard.class);
                i.putExtra("TOKEN", token);
                i.putExtra("SPID", spid);
                i.putExtra("selectedCompanyName", selectedCompanyName);
                i.putExtra("selectedOrgId", selectedOrgId);
                i.putExtra("SPNAME", spname);
               startActivity(i);
            }
        });


//        // Add product button click listener
//        add_image.setOnClickListener(v -> {
//            // Collect the data from input fields
//            String kmin = k_min.getText().toString().trim();
//            String kmax = k_max.getText().toString().trim();
//            String imin = i_min.getText().toString().trim();
//            String imax = i_max.getText().toString().trim();
//            String remark = remark_box.getText().toString().trim();
//            String time = time_box.getText().toString().trim();
//            String taskid = task_id_box.getText().toString().trim();  // New field for taskid
//            String taskdesc = task_desc_box.getText().toString().trim();  // New field for taskdesc
//
//            // Validate that none of the fields are empty
//            if (kmin.isEmpty() || kmax.isEmpty() || imin.isEmpty() || imax.isEmpty() ||
//                    remark.isEmpty() || time.isEmpty() || taskid.isEmpty() || taskdesc.isEmpty()) {
//
//                // Show a toast message if any field is empty
//                new android.app.AlertDialog.Builder(Bolt_Screw_Activity.this)
//                        .setTitle("Missing Fields")
//                        .setMessage("All fields are required. Please fill in all the measured observations.")
//                        .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
//                        .setPositiveButton("OK", null) // Simple OK button
//                        .show();
//                return; // Exit the method without adding the item
//            }
//
//            try {
//                // Convert String inputs to BigDecimal
//                BigDecimal kminBD = new BigDecimal(kmin.isEmpty() ? "0" : kmin);
//                BigDecimal kmaxBD = new BigDecimal(kmax.isEmpty() ? "0" : kmax);
//                BigDecimal iminBD = new BigDecimal(imin.isEmpty() ? "0" : imin);
//                BigDecimal imaxBD = new BigDecimal(imax.isEmpty() ? "0" : imax);
//
//                // Create a Bolt_screw_class object with the collected data
//              //  Bolt_screw_class productDetails = new Bolt_screw_class(kminBD, kmaxBD, iminBD, imaxBD, remark, time, taskid, taskdesc);
//
//                // Add the product details to the boltscrewList
//                //boltscrewList.add(productDetails);
//
//                // Clear the input fields after adding the product details
//                k_min.setText("");  // Clear product input field
//                k_max.setText("");  // Clear product input field
//                i_min.setText("");  // Clear product input field
//                i_max.setText("");  // Clear product input field
//                remark_box.setText("");  // Clear product input field
//                time_box.setText("");  // Clear product input field
//                task_id_box.setText("");  // Clear taskid input field
//                task_desc_box.setText("");  // Clear taskdesc input field
//
//            } catch (Exception e) {
//                // Handle any exceptions (e.g., invalid input format)
//                new android.app.AlertDialog.Builder(Bolt_Screw_Activity.this)
//                        .setTitle("Error")
//                        .setMessage("An error occurred. Please fill details in proper format.")
//                        .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
//                        .setPositiveButton("OK", null) // Simple OK button
//                        .show();
//            }
//        });
//
//// Show button listener to handle showing the product list
//        invoice_btn.setOnClickListener(v -> {
//            // Check if the boltscrewList is empty
//            if (boltscrewList.isEmpty()) {
//                // Show a Toast message to inform the user to add at least one item
//                //Toast.makeText(Bolt_Screw_Activity.this, "Please add at least one item before proceeding.", Toast.LENGTH_SHORT).show();
//                new android.app.AlertDialog.Builder(Bolt_Screw_Activity.this)
//                        .setTitle("You can't proceed")
//                        .setMessage("Please add at least one measured observation before proceeding.")
//                        .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
//                        .setPositiveButton("OK", null) // Simple OK button
//                        .show();
//                return;
//            } else {
//                // Pass the list of products to Bolt_Screw_Observations activity
//                Intent intent = new Intent(Bolt_Screw_Activity.this, Bolt_Screw_Observations.class);
//                intent.putParcelableArrayListExtra("productList", boltscrewList); // Pass the list
//                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
//                startActivityForResult(intent, REQUEST_CODE_ADD_PRODUCT);
//            }
//        });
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

    private void openGallery() {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        if (galleryIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(galleryIntent, GALLERY_REQUEST);
        } else {
            Toast.makeText(this, "No gallery app available", Toast.LENGTH_LONG).show();
        }
    }

    private void openCamera() {
        File photoFile = null;
        try {
            // Create a temporary file for the image to be saved
            photoFile = File.createTempFile("camera_image", ".jpg", getExternalFilesDir(null));
            photoURI = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", photoFile);
        } catch (IOException e) {
            e.printStackTrace();
        }

        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (photoFile != null) {
            // Check if the camera intent is resolved
            if (cameraIntent.resolveActivity(getPackageManager()) != null) {
                // Provide the URI and grant permission to the camera app only
                cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                cameraIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                cameraIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                // Start the camera activity
                startActivityForResult(cameraIntent, CAMERA_REQUEST);
            } else {
                Toast.makeText(this, "No camera app found to handle this intent", Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(this, "Failed to create file for camera image", Toast.LENGTH_LONG).show();
        }
    }

    @SuppressLint("RestrictedApi")
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // Check if the result is successful
        if (resultCode == RESULT_OK) {

            // Handle image capture from the camera
            if (requestCode == CAMERA_REQUEST && photoURI != null) {
                texts.setText("Image Name: Camera Image");
                imageUri = photoURI;  // Store the image URI
                Log.d("CameraCapture", "Captured image URI: " + photoURI.toString());
            }

            // Handle image selection from the gallery
            else if (requestCode == GALLERY_REQUEST && data != null) {
                Uri selectedImage = data.getData();
                if (selectedImage != null) {
                    String imageName = getImageName(selectedImage);
                    texts.setText("Image Name: " + imageName);
                    imageUri = selectedImage;  // Store the image URI
                    Log.d("GalleryImage", "Selected image URI: " + selectedImage.toString());
                }
            }

            // Handle the result from the preview activity (after deletion or modification)
            else if (requestCode == REQUEST_CODE && data != null) {
                ArrayList<Uri> updatedImageList = data.getParcelableArrayListExtra("updatedImageList");
                if (updatedImageList != null) {
                    imageList.clear();
                    imageList.addAll(updatedImageList);  // Update the image list with the result
                }
            }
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

    private void fetchImage() {

        Intent i = getIntent();
        String proces = i.getStringExtra("PROCESS");

// Make "PROCESS" bold, but leave the value normal
        SpannableString spannableProcess = new SpannableString("PROCESS : " + proces);
        spannableProcess.setSpan(new StyleSpan(Typeface.BOLD), 0, 8, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE); // Bold "PROCESS :"
        process.setText(spannableProcess);

        Intent in = getIntent();
        String deptids = in.getStringExtra("DEPTID");

// Make "DEPT ID" bold, but leave the value normal
        SpannableString spannableDeptid = new SpannableString("DEPT ID : " + deptids);
        spannableDeptid.setSpan(new StyleSpan(Typeface.BOLD), 0, 9, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE); // Bold "DEPT ID :"
        deptid.setText(spannableDeptid);
        String itemNo = getIntent().getStringExtra("ITEM_NO");

        // Define the URL for the image
       // String url = "http://114.143.151.6:901/WebSalesappApi/api/OnlineQcapi/GetItemDinImagewithdeptprocess/?stritemno=0439ISA710&dept=NF&process=FG";
        //String url = "http://172.16.1.106/WebSalesappApi/api/OnlineQcapi/GetItemDinImagewithdeptprocess/?stritemno=0933BH021220&dept=BF&process=FG";
        String url = ApiConstants.BASE_URL_1 + ApiConstants.getqcitemimage + "?stritemno=" + itemNo;

// Create a StringRequest to fetch the image data
        RequestQueue queue = Volley.newRequestQueue(this);

        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            // If response is JSON with base64 string, parse accordingly.
                            // For now, assuming response is a base64 string directly.
                            String base64Image = response.replace("\"", ""); // remove quotes if any

                            byte[] decodedString = Base64.decode(base64Image, Base64.DEFAULT);
                            Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);

                            imageViews.setImageBitmap(decodedByte);

                            imageViews.setVisibility(View.VISIBLE);
                            cancelImage.setVisibility(View.VISIBLE);

                        } catch (Exception e) {
                            e.printStackTrace();
                            // You can set a placeholder image here if decode fails
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
                // Handle error e.g. show Toast or log
            }
        });

        queue.add(stringRequest);
    }

    private boolean validateQtyAndMeasurements() {
        boolean hasQtyOneOrMore = false;

        // First pass: Check if any row has qty >= 1
        for (int i = 1; i < tableLayout.getChildCount(); i++) {
            TableRow row = (TableRow) tableLayout.getChildAt(i);
            TextView qtyEditText = (TextView) row.getChildAt(5);

            try {
                int qty = Integer.parseInt(qtyEditText.getText().toString());
                if (qty >= 1) {
                    hasQtyOneOrMore = true;
                    break;
                }
            } catch (NumberFormatException e) {
                // Handle invalid number (shouldn't happen if areAllFieldsFilled passed)
                Toast.makeText(this, "Invalid quantity in row " + i, Toast.LENGTH_SHORT).show();
                return false;
            }
        }

        // Second pass: Validate based on the qty condition
        for (int i = 1; i < tableLayout.getChildCount(); i++) {
            TableRow row = (TableRow) tableLayout.getChildAt(i);
            TextView actMinEditText = (TextView) row.getChildAt(6);
            TextView actMaxEditText = (TextView) row.getChildAt(7);

            if (hasQtyOneOrMore) {
                // All rows must have both actMin and actMax values
                if (actMinEditText.getText().toString().trim().isEmpty() ||
                        actMaxEditText.getText().toString().trim().isEmpty()) {
                    Toast.makeText(this,
                            "Since some quantity is ≥1, all rows need both measurement values (columns 6 & 7)",
                            Toast.LENGTH_LONG).show();
                    return false;
                }
            } else {
                // All rows must have at least actMax value
                if (actMaxEditText.getText().toString().trim().isEmpty()) {
                    Toast.makeText(this,
                            "Since all quantities are <1, all rows need at least the maximum measurement value (column 7)",
                            Toast.LENGTH_LONG).show();
                    return false;
                }
            }
        }
        return true;
    }

    private void startRefreshingData(String token) {
        // Create a Handler to run the API call periodically
        Handler handler = new Handler();
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                // Call the fetchDataFromApi2 method to refresh the data
                //fetchDataFromApi2(token);
                //fetchDataFromApi(token);

                // Schedule the next run after 2 seconds (2000 milliseconds)
                handler.postDelayed(this, 2000); // 2000 ms = 2 seconds
            }
        };

        // Start the first execution of the runnable
        handler.post(runnable);
    }

//    private void openTimePicker() {
//        String token = getIntent().getStringExtra("TOKEN");
//        Calendar calendar = Calendar.getInstance();
//        int hour = calendar.get(Calendar.HOUR_OF_DAY);
//        int minute = calendar.get(Calendar.MINUTE);
//
//        // Create and show the TimePickerDialog

//        TimePickerDialog timePickerDialog = new TimePickerDialog(Bolt_Screw_Activity.this,
//                new TimePickerDialog.OnTimeSetListener() {
//                    @Override
//                    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
//                        // Format the time as HH:mm
//                        String time = String.format("%02d:%02d", hourOfDay, minute);
//
//                        // Store the selected time in the variable
//                        selectedTime = time;
//
//                        // Set the selected time in the TextView
//                        select_time.setText(selectedTime);
//                        fetchDataFromApi(token);  // Call API with the selected time
//                    }
//                }, hour, minute, true); // Use 24-hour format (true)
//        timePickerDialog.show();
//    }

    private void fetchDataFromApi1(String token) {
        // Extract Intent values
        String itemNo = getIntent().getStringExtra("ITEM_NO");
        String itemDesc = getIntent().getStringExtra("ITEM_DESC");
        String issueQty = getIntent().getStringExtra("ISSUE_QTY");
        String jobCardNo = getIntent().getStringExtra("JOB_CARD_NO");
        String deptid = getIntent().getStringExtra("SELECTED_DEPARTMENT_CODE");
        String specreq = getIntent().getStringExtra("SPECIAL REQUIREMENT");
        String process = getIntent().getStringExtra("PROCESS");
        String deptids = getIntent().getStringExtra("DEPTID");
        String selectedDescription = getIntent().getStringExtra("SELECTED_DEPARTMENT_DESC");
        String machnos = machine_no.getText().toString().trim();

        // Log all input values
        Log.d("Bolt_Screw_Activity", "Item No: " + itemNo);
        Log.d("Bolt_Screw_Activity", "Item Description: " + itemDesc);
        Log.d("Bolt_Screw_Activity", "Issue Quantity: " + issueQty);
        Log.d("Bolt_Screw_Activity", "Job Card No: " + jobCardNo);
        Log.d("Bolt_Screw_Activity", "DEPT ID: " + deptids);
        Log.d("Bolt_Screw_Activity", "PROCESS: " + process);

        // Set initial values in UI
        work_order_no_box.setText(jobCardNo);
        Item_box.setText(itemNo);
        Item_name_box.setText(itemDesc);
        special_req.setText(specreq);

        fetchDataFromApi(token); // Assuming this is another API call

        SharedPreferences sp = getSharedPreferences("MyPrefs", MODE_PRIVATE);

        String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(new Date());

        // 🔥 EXACT SAME KEY AS SAVE TIME
        String uniqueKey =
                itemNo + "|" +
                        process + "|" +
                        deptids + "|" +
                        jobCardNo + "|" +
                        machnos + "|" +
                        todayDate;

        String forgedEntryId = sp.getString(uniqueKey, null);

        Log.d("SP_FETCH", "Key = " + uniqueKey);
        Log.d("SP_FETCH", "forgedEntryId = " + forgedEntryId);

        // SharedPreferences logic
//        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
//        String forgedEntryIdKey = itemNo;
//        String forgedEntryDateKey = itemNo + "_date";
//
//        String forgedEntryId = sharedPreferences.getString(forgedEntryIdKey, null);
//        String storedDate = sharedPreferences.getString(forgedEntryDateKey, null);
//
//        String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
//
//        if (!todayDate.equals(storedDate)) {
//            SharedPreferences.Editor editor = sharedPreferences.edit();
//            editor.remove(forgedEntryIdKey);
//            editor.remove(forgedEntryDateKey);
//            editor.apply();
//            forgedEntryId = null;
//            Log.d("SharedPreferences", "Old forgedEntryId cleared for item: " + itemNo);
//        } else {
//            Log.d("SharedPreferences", "Fetched forgedEntryId for " + itemNo + ": " + forgedEntryId);
//        }
//
//        if (forgedEntryId != null && forgedEntryId.startsWith("\"") && forgedEntryId.endsWith("\"")) {
//            forgedEntryId = forgedEntryId.substring(1, forgedEntryId.length() - 1);
//        }
//        forgedEntryId = (forgedEntryId != null) ? forgedEntryId.trim() : null;
//
//        Log.d("SharedPreferences", "Trimmed forgedEntryId: '" + forgedEntryId + "'");

//        if ("TAPPING".equals(selectedDescription)) {
//            Log.d("BoltScrewActivity", "Selected Description is TAPPING. Showing tap_btn.");
//            save_btn.setVisibility(View.GONE);
//            update_btn.setVisibility(View.GONE);
//            tap_btn.setVisibility(View.VISIBLE);  // Show tap_btn
//        } else {
//            // Default behavior for other descriptions (manage save and update buttons as usual)
//            if (forgedEntryId == null || forgedEntryId.isEmpty()) {
//                Log.d("ButtonVisibility", "Showing save button.");
//                save_btn.setVisibility(View.VISIBLE);
//                update_btn.setVisibility(View.GONE);
//                tap_btn.setVisibility(View.GONE);  // Hide tap_btn
//            } else {
//                Log.d("ButtonVisibility", "Showing update button.");
//                save_btn.setVisibility(View.GONE);
//                update_btn.setVisibility(View.VISIBLE);
//                tap_btn.setVisibility(View.GONE);  // Hide tap_btn
//            }
//        }

        if (forgedEntryId == null || forgedEntryId.isEmpty()) {
            Log.d("ButtonVisibility", "Showing save button.");
            save_btn.setVisibility(View.VISIBLE);
            update_btn.setVisibility(View.GONE);
            return; // No ID, skip rest
        } else {
            Log.d("ButtonVisibility", "Showing update button.");
            save_btn.setVisibility(View.GONE);
            update_btn.setVisibility(View.VISIBLE);
        }

        // API Call
        String url = ApiConstants.BASE_URL_1 + ApiConstants.GETALLDATABYUID + "?struid=" + forgedEntryId;
        Log.d("API URL", "Constructed API URL: " + url);

        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading...");
        progressDialog.show();

        RequestQueue requestQueue = Volley.newRequestQueue(this);

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response != null && response.length() > 0) {
                            JSONObject data = response.getJSONObject(0);

                            // Extract values and trim
                            String docNum = data.getString("DOCUM").trim();
                            String uid = data.getString("ONQCUID").trim();
                           // String revision = data.getString("REVISION").trim();
                            //String revDate = data.getString("REVDATE").trim();
                            String machUid = data.getString("MACHUID").trim();
                            String mach_desc = data.getString("MACHDESC").trim();
                          //  String operatorNm = data.getString("OPERATORNM").trim();
                            String workOrderNo = data.getString("JOBCARDNO").trim();
                            String item = data.getString("FGITEMNO").trim();
                            String item_desc = data.getString("FGITEMDESC").trim();
                            String qty = data.getString("QTY").trim();
                            String grade = data.getString("GRADE").trim();
                            String sznLen = data.getString("SIZE").trim();
                            String marking = data.getString("MARKING").trim();
                            String heatNo = data.getString("HEATNO").trim();
                            String standard = data.getString("STANDARD").trim();
                            String deptidResp = data.getString("DEPTUID").trim();
                            String ploc = data.getString("PLOC").trim();
                            String prod_type = data.getString("PRODTYPE").trim();

                            // Matching logic with logs
                            Log.d("Match Check", "jobCardNo match: " + jobCardNo.trim().equals(workOrderNo));
                            Log.d("Match Check", "itemNo match: " + itemNo.trim().equals(item));
                            Log.d("Match Check", "deptid match: " + deptids.trim().equals(deptidResp));
                            Log.d("Match Check", "process match: " + process.trim().equals(ploc));

//                            if (jobCardNo.trim().equals(workOrderNo) &&
//                                    itemNo.trim().equals(item) &&
//                                    deptids.trim().equals(deptidResp) &&
//                                    process.trim().equals(ploc)) {

                                certificate_no.setText(docNum);
                                entry_no_text.setText(uid);
                                //rev_no.setText(revision);
                                machine_descs.setText(machUid);
                                //operator_name_box.setText(operatorNm);
                                work_order_no_box.setText(workOrderNo);
                                Item_box.setText(item);
                                grade_box.setText(grade);
                                heat_no_box.setText(heatNo);
                                Item_name_box.setText(item_desc);
                                machine_no.setText(mach_desc);
                                marking_box.setText(marking);
                                prod_type_box.setText(prod_type);

                                machine_no.setEnabled(false);
                                grade_box.setEnabled(false);
                                prod_type_box.setEnabled(false);
                                marking_box.setEnabled(false);
                                heat_no_box.setEnabled(false);

                                fetchSecondApiData(token);
                                Log.d("API Response", response.toString());

//                            } else {
//                                Log.d("API Response", "Match failed. Skipping data population.");
//                            }
                        } else {
                            Log.d("API Response", "Empty JSON response.");
                        }
                    } catch (JSONException e) {
                        Log.e("API Error", "JSON parsing error: " + e.getMessage(), e);
                        handleError();
                    } finally {
                        progressDialog.dismiss();
                    }
                },
                error -> {
                    Log.e("API Error", "Volley error: " + error.toString());
                    if (error.networkResponse != null) {
                        Log.e("API Error", "Status Code: " + error.networkResponse.statusCode);
                        Log.e("API Error", "Response Data: " + new String(error.networkResponse.data));
                    }
                    progressDialog.dismiss();
                    handleError();
                }) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                return headers;
            }
        };

        // Set timeout to 10 seconds (not 10 minutes!)
        request.setRetryPolicy(new DefaultRetryPolicy(
                600000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // Add request to queue
        Log.d("RequestStatus", "Adding request to queue.");
        requestQueue.add(request);
    }

    private void fetchDataFromApi2(String token) {

        String url = ApiConstants.BASE_URL_1 + ApiConstants.GETISO;
        // Show a loading dialog
//        ProgressDialog progressDialog = new ProgressDialog(this);
//        progressDialog.setMessage("Loading fallback data...");
//        progressDialog.show();

        // Create a new Volley RequestQueue for second API
        RequestQueue requestQueue = Volley.newRequestQueue(this);

        // JsonArrayRequest for second API
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        try {
                            boolean found = false;  // Flag to check if the required DOCKEY is found
                            int targetDockey = 1;  // Change this to the DOCKEY you're looking for

                            // Iterate through the response to find the specific DOCKEY
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject data = response.getJSONObject(i);
                                int dockey = data.getInt("DOCKEY");

                                if (dockey == targetDockey) {
                                    // Once the target DOCKEY is found, extract and set the required data
                                    String isoDocNum = data.getString("ISODOCNUM").trim();
                                    String isoRev = data.getString("ISOREV").trim();
                                    String isoRvdt = data.getString("ISORVDT").trim();

                                    // Set the values into respective fields
                                    // Set values in the TextViews
                                    certificate_no.setText(isoDocNum);
                                    rev_no.setText("Rev: " + isoRev);

                                    // Format the date to yyyy/MM/dd
                                    //String formattedDate = formatDate(isoRvdt);

                                    isoRvdt = isoRvdt.split("T")[0]; // Extract only the date part

                                  //  rev_date.setText(isoRvdt);

                                    // Log for debugging
                                    //Log.d("Second API Response", "DOCKEY " + targetDockey + " found: " + data.toString());
                                    found = true;
                                    break;  // Exit the loop once the DOCKEY is found
                                }
                            }

                            if (!found) {
                                //Log.d("Second API Response", "DOCKEY " + targetDockey + " not found.");
                            }

                        } catch (JSONException e) {
                            Log.e("API Error", e.getMessage());
                        } finally {
                           // progressDialog.dismiss();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("API Error", error.toString());
                       // progressDialog.dismiss();
                        handleError();
                    }
                }) {
            @Override
            public Map<String, String> getHeaders() {
                // Add Authorization Header
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                return headers;
            }
        };

        // Add the request to the RequestQueue
        requestQueue.add(request);
    }

    private void handleError() {
        //Toast.makeText(this, "Error occurred while fetching data", Toast.LENGTH_SHORT).show();
    }

    // Helper method to show AlertDialog with custom message
    private void showAlertDialog(String title, String message) {

        certificate_no.setText("");
        rev_no.setText("");
        // rev_date.setText("");
        machine_no.setText("");
        operator_name_box.setText("");
        work_order_no_box.setText("");
        Item_box.setText("");
        // qty_box.setText("");
        grade_box.setText("");
        // size_len_box.setText("");
        marking_box.setText("");
        heat_no_box.setText("");
        // standard_box.setText("");
        entry_no_text.setText("");
        machine_descs.setText("");
        Item_name_box.setText("");

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(title)
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.dismiss(); // Dismiss the dialog when OK is pressed
                    }
                });
        builder.create().show();
    }

    private void sendUpdateRequest(ArrayList<Bolt_screw_class> finalList, String token) {
        // Construct the URL for the update API
        String updateApiUrl = ApiConstants.BASE_URL_1 + ApiConstants.updateapi + "?intupdtflg=1";

        String certno = certificate_no.getText().toString().trim();
        String revno = rev_no.getText().toString().trim();
        // String revdate = rev_date.getText().toString().trim();
        String machno = machine_no.getText().toString().trim();
        String opname = operator_name_box.getText().toString().trim();
        String jobno = work_order_no_box.getText().toString().trim();
        String itemno = Item_box.getText().toString().trim();
        // String qtyString = qty_box.getText().toString().trim();  // Treat this as a string, later convert to number
        String grade = grade_box.getText().toString().trim();
        // String sile = size_len_box.getText().toString().trim();
        String mark = marking_box.getText().toString().trim();
        String heatno = heat_no_box.getText().toString().trim();
        //String stand = standard_box.getText().toString().trim();
        String entry_no = entry_no_text.getText().toString().trim();
        String machinedesc = machine_descs.getText().toString().trim();
        String item_desc = Item_name_box.getText().toString().trim();
        String prod_type = prod_type_box.getText().toString().trim();
        ArrayList<String> locationLists = getIntent().getStringArrayListExtra("LOC");
        String itemDesc = getIntent().getStringExtra("LOC");

        Intent is = getIntent();
        String proces = is.getStringExtra("PROCESS");

        Intent in = getIntent();
        String deptids = in.getStringExtra("DEPTID");

       // String spid = getIntent().getStringExtra("SPID");

//        // Create the payload (body) for the request
        JSONObject payload = new JSONObject();

        try {

            // Get the current date
            Date currentDate = new Date();

// Define the date format
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

// Format the current date into the desired format
            String formattedDate = dateFormat.format(currentDate);

// Initialize qty as a placeholder (you can replace this with the actual qtyString you receive)
            int qty = 0; // Default to 0 in case of errors

//            try {
//                // Try parsing as an integer
//                qty = Integer.parseInt(qtyString);
//            } catch (NumberFormatException e) {
//                // If parsing as an integer fails, try parsing as a float
//                try {
//                    qty = (int) Float.parseFloat(qtyString); // Convert float to int
//                } catch (NumberFormatException ex) {
//                    // Handle the case where the string is not a valid number at all
//                    System.out.println("Invalid quantity value: " + qtyString);
//                    ex.printStackTrace();
//                }
//            }

            // Create the root JSON object for the request body
            // JSONObject payload = new JSONObject();

            // Fetch the forgedEntryId from SharedPreferences
            SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
            String forgedEntryId = sharedPreferences.getString(itemno, null);  // Fetch using itemno as key

// Log the fetched forgedEntryId
           // Log.d("SharedPreferences", "Fetched forgedEntryId for " + itemno + ": " + forgedEntryId);

// Clean the forgedEntryId if needed (removing extra quotes)
            if (forgedEntryId != null && forgedEntryId.startsWith("\"") && forgedEntryId.endsWith("\"")) {
                forgedEntryId = forgedEntryId.substring(1, forgedEntryId.length() - 1);  // Remove the extra quotes
            }

// Extract numeric part from forgedEntryId
            int qcfgId = 0;  // Default value
            if (forgedEntryId != null && !forgedEntryId.isEmpty()) {
                // Use regex to extract digits
                String numberPart = forgedEntryId.replaceAll("[^0-9]", "");  // Removes everything except digits

                try {
                    qcfgId = Integer.parseInt(numberPart);  // Convert to integer
                } catch (NumberFormatException e) {
                    Log.e("SharedPreferences", "Error parsing QCFGID: " + e.getMessage());
                }
            }

// Add to payload
//            payload.put("ONQCID", qcfgId);
//            payload.put("ONQCUID", entry_no);
//            payload.put("ONQCUID", entry_no);
//            payload.put("DOCNUM", certno);
//            payload.put("REVISION", revno);
//            payload.put("REVDATE", "2024-03-01");
////            payload.put("MACHUID",machno);
////            payload.put("MACHDESC", machinedesc);
//            payload.put("MACHUID", "1MDPW01");
//            payload.put("MACHDESC", "TER POLISH DRUM");
//            payload.put("OPERATORNM", opname);
//            payload.put("WORKORDERNO", jobno);
//            payload.put("ITEM", itemno);
//            payload.put("QTY", "123");
//            payload.put("GRADE", grade);
//            payload.put("SZNLEN", "sile");
//            payload.put("MARKING", mark);
//            payload.put("HEATNO", heatno);
//            payload.put("STANDARD", "stand");
//            payload.put("DRAWINGIMG", JSONObject.NULL);
//            payload.put("INSPBY", "Mahesh Gupta");
//            payload.put("REVIEWEDBY", "Mukesh Chauhaun");
//            payload.put("CREATEDBY", spid);
//            payload.put("CREATEDDATE", formattedDate);
//            payload.put("DEPTUID", "BF");
//            payload.put("PLOC", "FORGING");


            SharedPreferences sharedPreference = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
            String spid = sharedPreference.getString("SPID", null);  // Default value is null if not found
           // String token = sharedPreference.getString("TOKEN", null);

            // Adding the main fields
            payload.put("ONQCID", qcfgId);
            payload.put("ONQCUID", entry_no);
            payload.put("BATCHNO", " ");
            payload.put("LOCATION", itemDesc);
            payload.put("JOBCARDNO", jobno);
            payload.put("PRODTYPE", prod_type);
            payload.put("DOCUM", revno); //////////////////
            payload.put("FGITEMNO", itemno); //////////////////
            payload.put("FGITEMDESC", item_desc); //////////////////
            payload.put("HEATNO", heatno);
            payload.put("STANDARD", " ");
            payload.put("MACHUID", machinedesc);
            payload.put("MACHDESC", machno);
            payload.put("SIZE", " ");
            payload.put("GRADE", grade);
            payload.put("DEPTUID", deptids);
            payload.put("PLOC", proces);
            payload.put("DRAWINGIMG", JSONObject.NULL);
            payload.put("INSPBY", " ");
            payload.put("REVIEWEDBY", " ");
            payload.put("CREATEDBY", spid);
            payload.put("CREATEDDATE", formattedDate);

            //JSONArray bltScrwfgDtl1 = new JSONArray();

            // Add the final list (merged records) as BLTSCRWFG_DTL1
            //JSONArray bltScrwfgDtl1 = new JSONArray();

// Log existingRowsList to check SRNO values
// Step 1: Log existing rows and find the highest SRNO in existingRowsList
            Log.d("Existing Rows", "Logging existing rows:");
            int highestSrNo = 0;  // Default if no existing rows
            if (!existingRowsList.isEmpty()) {
                for (Bolt_screw_class existingRow : existingRowsList) {
                    Log.d("Existing Row", "SRNO: " + existingRow.getSrNo());  // Log each existing SRNO
                    if (existingRow.getSrNo() > highestSrNo) {
                        highestSrNo = existingRow.getSrNo();  // Find the highest SRNO
                    }
                }
            }

// Log the highest SRNO found
            Log.d("Highest SRNO in Existing", "Highest SRNO: " + highestSrNo);

// Step 2: Start the counter for new rows (SRNO starts from highestSrNo + 1)
            int srNoCounter = highestSrNo + 1;  // Incrementing from the highest SRNO

            JSONArray bltScrwfgDtl1 = new JSONArray();

            for (int i = 0; i < finalList.size(); i++) {
                Bolt_screw_class boltScrew = finalList.get(i);

                // Only include the row if it's not in existingRowsList
                boolean isExisting = false;
                for (Bolt_screw_class existingRow : existingRowsList) {
                    if (boltScrew.getSrNo() == existingRow.getSrNo()) {
                        isExisting = true;  // This row already exists in the existing rows
                        break;
                    }
                }

                // If this row is new (not in existingRowsList), add it to the payload
                if (!isExisting) {
                    JSONObject item = new JSONObject();
                    item.put("SRNO", srNoCounter++);  // Increment SRNO for each new row
                    item.put("TASKID", boltScrew.getTaskid());
                    item.put("TASKDESC", boltScrew.getTaskdesc());
                    item.put("MINVAL", boltScrew.getK_min());
                    item.put("MAXVAL", boltScrew.getK_max());
                    item.put("ACTMINVAL", boltScrew.getAct_max1());
                    item.put("ACTMAXVAL", boltScrew.getAct_max2());
                    item.put("MARKING", mark);
                    item.put("TIME", boltScrew.getTime_box());
                    item.put("REMARK", boltScrew.getRemark_box());
                    item.put("QTY", boltScrew.getQty());
                    item.put("RESULT", boltScrew.getResult());
                    item.put("PLGCHKGO", " ");
                    item.put("PLGCHKNOGO", " ");
                    item.put("MACHNO", " ");
                    item.put("ITEMNO", " ");
                    item.put("ITEMDESC", " ");
                    item.put("GRADE", " ");
                    item.put("LENGTH", " ");
                    item.put("ONQCID",-111);  // Placeholder, check if this needs to be replaced

                    // Log the new row before adding it to the array
                    Log.d("New Payload", item.toString());  // Log the new row
                    bltScrwfgDtl1.put(item);
                }
            }


            payload.put("ONQC_DETAIL", bltScrwfgDtl1);

            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
            String currentTime = sdf.format(new Date());

            // Add images to the BLTSCRWFG_DTL2 array
            JSONArray imagesArray = new JSONArray();

            if (imageList != null && !imageList.isEmpty()) {
                for (Uri imageUri : imageList) {
                    JSONObject imageObject = new JSONObject();
                    imageObject.put("ONQCID", -111);
                    imageObject.put("SRNO", getImageSrNo());
                    imageObject.put("IMGID", 1);  // Assuming 1 for now, but you can dynamically change this
                    imageObject.put("SAMPIMG", convertImageToByteArray(imageUri));  // Convert image to Base64 and add it
                    imageObject.put("TIME", currentTime);  // Convert image to Base64 and add it
                    imagesArray.put(imageObject);
                }
            } else {
                // Adding default image object when no images are present
                JSONObject imageObject = new JSONObject();
                imageObject.put("ONQCID", -111);
                imageObject.put("SRNO", -111);
                imageObject.put("IMGID", -111);
                imageObject.put("SAMPIMG", JSONObject.NULL);  // Explicitly using JSONObject.NULL instead of null
                imageObject.put("TIME", -111);  // Explicitly using JSONObject.NULL instead of null
                imagesArray.put(imageObject);
            }

            payload.put("ONQC_DETAIL1", imagesArray);

        } catch (JSONException e) {
            e.printStackTrace();
            Log.e("JSONException", "Error creating JSON payload: " + e.getMessage());
            showAlertDialog("Error", "Error creating JSON payload: " + e.getMessage());
        }

        // Log the payload that is being sent
        Log.d("update request sending", payload.toString());

        // Send the request with the payload using StringRequest
        StringRequest updateRequest = new StringRequest(Request.Method.POST, updateApiUrl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        // Log the raw response to see if it's a valid response
                        Log.d("Raw Response", response);

                        // Check if the response is null or empty
                        if (response != null && !response.trim().isEmpty()) {
                            // Handle JSON response or string response
                            if (response.trim().startsWith("{")) {
                                // This is a valid JSON response, try to parse it
                                try {
                                    JSONObject responseObject = new JSONObject(response);
                                    Log.d("Response JSON", responseObject.toString());

                                    // Further processing of the response
                                    String responseStatus = responseObject.optString("status", "unknown");
                                    String message = responseObject.optString("message", "No message provided");

                                    String deptid = getIntent().getStringExtra("SELECTED_DEPARTMENT_CODE");
                                    SharedPreferences sharedPreference = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
                                    String spid = sharedPreference.getString("SPID", null);  // Default value is null if not found
                                    //String token = sharedPreference.getString("TOKEN", null);

                                    if (responseObject.has("DOCKEY")) {
                                        int dockey = responseObject.getInt("DOCKEY");

                                        if ("success".equalsIgnoreCase(responseStatus)) {
                                            Log.d("Update Status", "Update Successful");

                                            SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
                                            String forgedEntryId = sharedPreferences.getString(itemno, "");  // ✅ use correct key

                                            AlertDialog.Builder builder = new AlertDialog.Builder(Bolt_Screw_Activity.this);
                                            builder.setTitle("Response Saved");
                                            builder.setMessage("Response: " + message + "\n\nForged Entry ID: " + forgedEntryId);
                                            builder.setPositiveButton("OK", (dialog, which) -> {
                                                dialog.dismiss();

                                                // 🟢 Move to next activity after OK click
                                              //  String deptid = getIntent().getStringExtra("SELECTED_DEPARTMENT_CODE");
                                                menuItems = getIntent().getParcelableArrayListExtra("menuItems");

                                                Intent nextIntent = new Intent(Bolt_Screw_Activity.this, Production_Dashboard.class);
                                                nextIntent.putExtra("forgedEntryId", forgedEntryId);
                                                nextIntent.putExtra("TOKEN", token);
                                                nextIntent.putExtra("SPID", spid);
                                                nextIntent.putExtra("SELECTED_DEPARTMENT", deptid);
                                                nextIntent.putParcelableArrayListExtra("menuItems", menuItems);
                                                startActivity(nextIntent);
                                            });
                                            builder.show();


                                            fetchPdf(token,forgedEntryId);

                                        }
                                    } else {
                                        Log.e("Update Status", "Update Failed");
                                        showAlertDialog("Error", "Update Failed: " + message);
                                    }
                                } catch (JSONException e) {
                                    Log.e("JSONException", "Error parsing response: " + e.getMessage());
                                    showAlertDialog("Error", "Error parsing response: " + e.getMessage());
                                }
                            } else {
                                // If the response is not in JSON format, it's likely a plain string response
                                Log.d("Non-JSON Response", response);
                                showAlertDialog("Success", response);  // Show the string response as is
                            }
                        } else {
                            // Handle empty or null response
                            Log.e("Update Response", "Received empty or null response");
                            showAlertDialog("Error", "Received empty response");
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        String errorMessage = error.getMessage();
                        if (errorMessage == null) {
                            errorMessage = "Unknown error occurred";  // Default error message
                        }
                        Log.e("Update Error", errorMessage);
                        showAlertDialog("Error", "Failed to update: " + errorMessage);
                    }
                }) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);  // Use your actual token
                headers.put("Content-Type", "application/json");
                return headers;
            }

            @Override
            public byte[] getBody() {
                // Convert payload to byte array for the request body
                return payload.toString().getBytes();
            }
        };

        int socketTimeout = 600000;  // 30 seconds
        RetryPolicy retryPolicy = new DefaultRetryPolicy(
                socketTimeout,  // Timeout in milliseconds
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,  // Maximum number of retries
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);  // Backoff multiplier

        updateRequest.setRetryPolicy(retryPolicy);

// Add the request to the Volley queue
        Volley.newRequestQueue(this).add(updateRequest);
    }

        private int getImageSrNo() {
        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);

        // Get the current date in yyyy-MM-dd format
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String currentDate = dateFormat.format(new Date());

        // Get the saved date and SRNO
        String savedDate = sharedPreferences.getString("lastUploadDate", "");
        int srNo = sharedPreferences.getInt("srNo", 1); // Default to 1 if SRNO doesn't exist

        // If the current date is different from the saved date, reset SRNO to 1
        if (!currentDate.equals(savedDate)) {
            srNo = 1; // Reset to 1 for a new day
        }

        // Save the current date and updated SRNO
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("lastUploadDate", currentDate);
        editor.putInt("srNo", srNo + 1); // Increment SRNO for the next image
        editor.apply();

        return srNo; // Return the current SRNO
    }

    private void NewEntryAPI(String token) {

        String certno = certificate_no.getText().toString().trim();
        String revno = rev_no.getText().toString().trim();
       // String revdate = rev_date.getText().toString().trim();
        String machno = machine_no.getText().toString().trim();
        String opname = operator_name_box.getText().toString().trim();
        String jobno = work_order_no_box.getText().toString().trim();
        String itemno = Item_box.getText().toString().trim();
     //   String qtyString = qty_box.getText().toString().trim();  // Treat this as a string, later convert to number
        String grade = grade_box.getText().toString().trim();
      //  String sile = size_len_box.getText().toString().trim();
       String mark = marking_box.getText().toString().trim();
        String heatno = heat_no_box.getText().toString().trim();
       // String stand = standard_box.getText().toString().trim();
        String machinedesc = machine_descs.getText().toString().trim();
        String item_desc = Item_name_box.getText().toString().trim();
        String prod_type = prod_type_box.getText().toString().trim();

        ArrayList<String> locationLists = getIntent().getStringArrayListExtra("LOC");
        String itemDesc = getIntent().getStringExtra("LOC");

        Intent i = getIntent();
        String proces = i.getStringExtra("PROCESS");

        Intent in = getIntent();
        String deptids = in.getStringExtra("DEPTID");

       // String spid = getIntent().getStringExtra("SPID");
       // Log.d("DEBUG", "spid value = " + spid);
        ArrayList<Uri> imageList = getImageList();  // Implement a method that returns the image list

        try {

                Date currentDate = new Date();

                // Define the date format
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

                // Format the current date into the desired format
                String formattedDate = dateFormat.format(currentDate);
               // int qty = Integer.parseInt(qtyString);  // If qty is integer

                // Create the root JSON object for the request body
                JSONObject requestBody = new JSONObject();

//                requestBody.put("QCFGID", -111);
//                requestBody.put("QCFGUID", "NEWENTRY");
//                requestBody.put("DOCNUM", "certno"); //////////////////
//                requestBody.put("REVISION", "revno"); //////////////////
//                requestBody.put("REVDATE", "2024-03-01");
////                requestBody.put("MACHUID", selectedMachineNo);
////                requestBody.put("MACHDESC", selectedMachineDesc);
//            requestBody.put("MACHUID", "1MDWP01");
//            requestBody.put("MACHDESC", "TER POLISH DRUM");
//                requestBody.put("OPERATORNM",opname);
//                requestBody.put("WORKORDERNO", jobno);
//                requestBody.put("ITEM", itemno);
//                requestBody.put("QTY", "123");
//                requestBody.put("GRADE", grade);
//                requestBody.put("SZNLEN","len");
//                requestBody.put("MARKING", mark);
//                requestBody.put("HEATNO", heatno);
//                requestBody.put("STANDARD","stndrd");
//                requestBody.put("DRAWINGIMG", JSONObject.NULL);
//                requestBody.put("INSPBY", "Mahesh Gupta");
//                requestBody.put("REVIEWEDBY", "Mukesh Chauhaun");
//                requestBody.put("CREATEDBY", spid);
//                requestBody.put("CREATEDDATE", formattedDate);
//                requestBody.put("DEPTUID", "BF");
//                requestBody.put("PLOC", "FORGING");

                // Static fields
//                requestBody.put("QCFGID", -111);
//                requestBody.put("QCFGUID", "NEWENTRY");
//                requestBody.put("DOCNUM", "F/QA/8.6/04");
//                requestBody.put("REVISION", "00");
//                requestBody.put("REVDATE", "2024-03-01");
//                requestBody.put("MACHUID", "1MDWP01");
//                requestBody.put("MACHDESC", "TER POLISH DRUM");
//                requestBody.put("OPERATORNM", "Mahesh Jha");
//                requestBody.put("WORKORDERNO", "PJD/02698-01-01");
//                requestBody.put("ITEM", "S02402001440");
//                requestBody.put("QTY", 10);
//                requestBody.put("GRADE", "304");
//                requestBody.put("SZNLEN", "M4X50");
//                requestBody.put("MARKING", "APL A2-70");
//                requestBody.put("HEATNO", "434LAJ352B");
//                requestBody.put("STANDARD", "7985");
//                requestBody.put("DRAWINGIMG", JSONObject.NULL);
//                requestBody.put("INSPBY", "Mahesh Gupta");
//                requestBody.put("REVIEWEDBY", "Mukesh Chauhaun");
//                requestBody.put("CREATEDBY", "APL Group");
//                requestBody.put("CREATEDDATE", "2025-02-12");
            SharedPreferences sharedPreference = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
            String spid = sharedPreference.getString("SPID", null);  // Default value is null if not found
           // String token = sharedPreference.getString("TOKEN", null);

            requestBody.put("ONQCID", -111);
            requestBody.put("ONQCUID", "NEWENTRY");
            requestBody.put("BATCHNO", " ");
            requestBody.put("LOCATION", itemDesc);
            requestBody.put("JOBCARDNO", jobno);
            requestBody.put("PRODTYPE",prod_type);
          //  requestBody.put("DOCUM", revno); //////////////////
            requestBody.put("DOCUM", "F/QA/8.6/04"); //////////////////
            requestBody.put("FGITEMNO",itemno); //////////////////
            requestBody.put("FGITEMDESC", item_desc); //////////////////
            requestBody.put("HEATNO", heatno);
            requestBody.put("STANDARD"," ");
            requestBody.put("MACHUID", machinedesc);
            requestBody.put("MACHDESC",machno);
            requestBody.put("SIZE"," ");
            requestBody.put("GRADE", grade);
            requestBody.put("DEPTUID",deptids );
            requestBody.put("PLOC", proces);
            requestBody.put("DRAWINGIMG", JSONObject.NULL);
            requestBody.put("INSPBY", " ");
            requestBody.put("REVIEWEDBY", " ");
            requestBody.put("CREATEDBY", spid);
            requestBody.put("CREATEDDATE", formattedDate);


                // Create the BLTSCRWFG_DTL1 array
                JSONArray detailsArray = new JSONArray();
                for (Bolt_screw_class item : finalList) {
                    JSONObject detailObject = new JSONObject();
                    detailObject.put("ONQCID", -111);
                    detailObject.put("SRNO", item.getSrNo());
                    detailObject.put("TASKID", item.getTaskid());
                    detailObject.put("TASKDESC", item.getTaskdesc());
                    detailObject.put("MINVAL", item.getK_min());
                    detailObject.put("MAXVAL", item.getK_max());
                    detailObject.put("ACTMINVAL",item.getAct_max1());
                    detailObject.put("ACTMAXVAL", item.getAct_max2());
                    detailObject.put("MARKING", mark);
                    detailObject.put("TIME", item.getTime_box());
                    detailObject.put("REMARK", item.getRemark_box());
                    detailObject.put("QTY", item.getQty());
                    detailObject.put("RESULT", item.getResult());
                    detailObject.put("PLGCHKGO"," ");
                    detailObject.put("PLGCHKNOGO"," ");
                    detailObject.put("MACHNO", " ");
                    detailObject.put("ITEMNO", " ");
                    detailObject.put("ITEMDESC"," ");
                    detailObject.put("GRADE", " ");
                    detailObject.put("LENGTH", " ");

                    detailsArray.put(detailObject); // Add each row to the array
                }

                // Add the details array to the main request body
                requestBody.put("ONQC_DETAIL", detailsArray);

            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
            String currentTime = sdf.format(new Date());

            // Add images to the BLTSCRWFG_DTL2 array
            JSONArray imagesArray = new JSONArray();

            if (imageList != null && !imageList.isEmpty()) {
                for (Uri imageUri : imageList) {
                    JSONObject imageObject = new JSONObject();
                    imageObject.put("ONQCID", -111);
                    imageObject.put("SRNO", getImageSrNo());
                    imageObject.put("IMGID", 1);  // Assuming 1 for now, but you can dynamically change this
                    imageObject.put("SAMPIMG", convertImageToByteArray(imageUri));  // Convert image to Base64 and add it
                    imageObject.put("TIME", currentTime);  // Convert image to Base64 and add it
                    imagesArray.put(imageObject);
                }
                } else{
                // Adding default image object when no images are present
                JSONObject imageObject = new JSONObject();
                imageObject.put("ONQCID", -111);
                imageObject.put("SRNO", -111);
                imageObject.put("IMGID", -111);
                imageObject.put("SAMPIMG", JSONObject.NULL);  // Explicitly using JSONObject.NULL instead of null
                imageObject.put("TIME", -111);  // Explicitly using JSONObject.NULL instead of null
                imagesArray.put(imageObject);
            }

        requestBody.put("ONQC_DETAIL1", imagesArray);

                // Log the request body
                Log.d("API Request Body", requestBody.toString());

                // Define the token (replace with your actual token)
              //  String token = "cA8wXTXCqSWb4qeTbRtE1L4dZuBC2uXMA35ssDCcSyUYbV48QBYbDcx-TbwI3UM-ny1LV_RZrFlvtxCh9FQcx12lz6n3gk1JH3vFJ2uTsKAqW6EGMVacPK4Jz1G6ZZICyHYIaBfRPw6jQJoNQyYoMM7CZHAsk9hKQ8IdJNjyI0CczTVqPcfPgzWkMrhKxDU4tIIsUsg3fejbozl2DidoSKIxoGkjQih8kCSFZa_K-m8o3vCyXGNNNUlQ-UvPMyMfwAMHLcKuQNR8o_VQHjkdeEhw8_nNAeLu1EHgQU_VJWkXM2lkYp8BO1EhHmI3NLEZkGTD-w4CsBmI4GHL8MvY_A";

                // Create the StringRequest for the POST request (instead of JsonObjectRequest)
            StringRequest stringRequest = new StringRequest(Request.Method.POST, ApiConstants.BASE_URL_1 + ApiConstants.postnewentry,
                    new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            progressBar.setVisibility(View.GONE);
                            save_btn.setVisibility(View.VISIBLE);
                            Log.d("API Response", response);

                            if (response != null && !response.isEmpty()) {
                                try {
                                    // Check if the response contains the success message
                                    if (response.contains("Online Qc Entry Successfully Saved")) {
                                        // Extract the forgedEntryId part after the colon
                                        String[] parts = response.split(":");

                                        if (parts.length > 1) {
                                            forgedEntryId = parts[1].trim();
                                            forgedEntryId = forgedEntryId.replaceAll("^\"|\"$", "").trim();

                                            if (forgedEntryId.contains(" ")) {
                                                forgedEntryId = forgedEntryId.substring(0, forgedEntryId.indexOf(" ")).trim();
                                            }

                                            Log.d("Extracted forgedEntryId", forgedEntryId);

                                            // Save to SharedPreferences
                                            SharedPreferences sp = getSharedPreferences("MyPrefs", MODE_PRIVATE);
                                            SharedPreferences.Editor editor = sp.edit();

                                            String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                                    .format(new Date());

// 🔥 EXACT COMPOSITE KEY
                                            String uniqueKey =
                                                    itemno + "|" +
                                                            proces + "|" +
                                                            deptids + "|" +
                                                            jobno + "|" +
                                                            machno + "|" +
                                                            todayDate;

// SAVE
                                            editor.putString(uniqueKey, forgedEntryId);
                                            editor.apply();

                                            Log.d("SP_SAVE", "Saved ID " + forgedEntryId + " for key: " + uniqueKey);

                                            // Log.d("SharedPreferences", "forgedEntryId saved: " + forgedEntryId);
                                            Log.d("SharedPreferences", "Stored date: " + todayDate);

                                            AlertDialog.Builder builder = new AlertDialog.Builder(Bolt_Screw_Activity.this);
                                            builder.setTitle("Response Saved");
                                            builder.setMessage("Response: " + response + "\n\nForged Entry ID: " + forgedEntryId);
                                            builder.setPositiveButton("OK", (dialog, which) -> {
                                                dialog.dismiss();

                                                // 🟢 Move to next activity after OK click
                                                String deptid = getIntent().getStringExtra("SELECTED_DEPARTMENT_CODE");
                                                menuItems = getIntent().getParcelableArrayListExtra("menuItems");

                                                Intent nextIntent = new Intent(Bolt_Screw_Activity.this, Production_Dashboard.class);
                                                nextIntent.putExtra("forgedEntryId", forgedEntryId);
                                                nextIntent.putExtra("TOKEN", token);
                                                nextIntent.putExtra("SPID", spid);
                                                nextIntent.putExtra("SELECTED_DEPARTMENT", deptid);
                                                nextIntent.putParcelableArrayListExtra("menuItems", menuItems);
                                                startActivity(nextIntent);
                                            });
                                            builder.show();

                                            fetchPdf(token,forgedEntryId);

                                        }
                                    }

                                } catch (Exception e) {
                                    progressBar.setVisibility(View.GONE);
                                    save_btn.setVisibility(View.VISIBLE);
                                    Log.e("API Response Error", "Error handling response: " + e.getMessage());

                                    // Show an alert if parsing fails
                                    new AlertDialog.Builder(Bolt_Screw_Activity.this)
                                            .setTitle("Error")
                                            .setMessage("Error parsing response.")
                                            .setPositiveButton("OK", null)
                                            .show();
                                }
                            } else {
                                progressBar.setVisibility(View.GONE);
                                save_btn.setVisibility(View.VISIBLE);
                                // Handle empty response
                                new AlertDialog.Builder(Bolt_Screw_Activity.this)
                                        .setTitle("Error")
                                        .setMessage("Received an empty response.")
                                        .setPositiveButton("OK", null)
                                        .show();
                            }
                        }

                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            progressBar.setVisibility(View.GONE);
                            save_btn.setVisibility(View.VISIBLE);
                            if (error.networkResponse != null) {
                                String errorDetails = new String(error.networkResponse.data);
                                Log.e("API Error Details", "Response code: " + error.networkResponse.statusCode + ", Details: " + errorDetails);
                            } else {

                                Log.e("API Error", "Error: " + error.getMessage());
                            }
                            error.printStackTrace();  // Logs the full stack trace for better debugging

                            // Show error dialog box
                            new AlertDialog.Builder(Bolt_Screw_Activity.this)
                                    .setTitle("API Request Failed")
                                    .setMessage("Error: " + error.getMessage())
                                    .setPositiveButton("OK", null)
                                    .show();
                        }
                    }) {

                @Override
                public byte[] getBody() throws AuthFailureError {
                    return requestBody.toString().getBytes(StandardCharsets.UTF_8);
                }

                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String, String> headers = new HashMap<>();

                    // Check if token is not null and not empty
                    if (token != null && !token.trim().isEmpty()) {
                        String trimmedToken = token.trim();  // Trim spaces

                        if (trimmedToken.startsWith("\"") && trimmedToken.endsWith("\"")) {
                            trimmedToken = trimmedToken.substring(1, trimmedToken.length() - 1);  // Remove surrounding quotes
                        }

                        // Add the Authorization header with Bearer token
                        headers.put("Authorization", "Bearer " + trimmedToken);
                        Log.d("makeApiRequest", "Using Token: " + trimmedToken);
                    } else {
                        Log.w("makeApiRequest", "Token is null or empty.");
                    }

                    // Add content type header for JSON request
                    headers.put("Content-Type", "application/json");
                    return headers;
                }
            };

            int socketTimeout = 8000000;  // seconds
            RetryPolicy retryPolicy = new DefaultRetryPolicy(
                    socketTimeout,  // Timeout in milliseconds
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,  // Maximum number of retries
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);  // Backoff multiplier

            stringRequest.setRetryPolicy(retryPolicy);

// Add the request to the Volley request queue
            Volley.newRequestQueue(this).add(stringRequest);

        } catch (Exception e) {
            progressBar.setVisibility(View.GONE);
            save_btn.setVisibility(View.VISIBLE);
                e.printStackTrace();
                Toast.makeText(Bolt_Screw_Activity.this, "Error preparing the request", Toast.LENGTH_SHORT).show();
            }
    }

    private String getUniqueFileName() {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        return "OnlineQCReport_" + timeStamp + ".pdf";
    }

    // ✅ Fetch and save PDF file
    private void fetchPdf(String token,String forentryid) {

        String entry_no = entry_no_text.getText().toString().trim();

        SharedPreferences sharedPreference = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String selectedOrgId = sharedPreference.getString("selectedOrgId", null);

        String PDF_URL =
                ApiConstants.BASE_URL_6 + ApiConstants.QCPDF + "?stronqcuid=" + forentryid + "&strdbnm=" + selectedOrgId;

        Log.d("pdf url", "pdf url" + PDF_URL);

        //  String updateApiUrl = ApiConstants.BASE_URL_1 + ApiConstants.updateapi + "?intupdtflg=1";

        RequestQueue queue = Volley.newRequestQueue(this);

        qcreportbytearrayrequest request = new qcreportbytearrayrequest(
                Request.Method.GET,
                PDF_URL,
                new Response.Listener<byte[]>() {
                    @Override
                    public void onResponse(byte[] response) {
                        try {
                            savePdfScopedStorage(response);
                        } catch (IOException e) {
                            Toast.makeText(Bolt_Screw_Activity.this,
                                    "Error saving PDF: " + e.getMessage(),
                                    Toast.LENGTH_SHORT).show();

//                            click.setVisibility(View.VISIBLE);
//                            progressBar.setVisibility(View.INVISIBLE);
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(Bolt_Screw_Activity.this,
                                "Error fetching PDF: " + error.getMessage(),
                                Toast.LENGTH_SHORT).show();
                        Log.e("PDF_FETCH", "Error: ", error);

//                        click.setVisibility(View.VISIBLE);
//                        progressBar.setVisibility(View.INVISIBLE);
                    }
                }) {
            // ✅ Override getHeaders() inside your custom request object
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                return headers;
            }
        };

        // ✅ Set timeout to 10 minutes (600000 ms)
        request.setRetryPolicy(new DefaultRetryPolicy(
                600000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        // ✅ Add to queue
        queue.add(request);
    }

    // ✅ Scoped storage save (no permissions needed)
    private void savePdfScopedStorage(byte[] pdfData) throws IOException {
        String fileName = getUniqueFileName();

        ContentValues values = new ContentValues();
        values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
        values.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
        values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

        Uri uri;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
        } else {
            uri = null;
        }

        if (uri != null) {
            try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                out.write(pdfData);
                out.flush();
                new androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("Success")
                        .setMessage("Online QC Report saved to Downloads folder.")
                        .setCancelable(false)
                        .setPositiveButton("OK", (dialog, which) -> {
                            dialog.dismiss();
                            // Optional: open PDF after user clicks OK
                            openPdf(uri);
                        })
                        .show();
                openPdf(uri);

//                click.setVisibility(View.VISIBLE);
//                progressBar.setVisibility(View.INVISIBLE);
            }
        } else {
            Toast.makeText(this, "Error: Unable to create file", Toast.LENGTH_SHORT).show();
        }
    }

    // ✅ Open the saved PDF
    private void openPdf(Uri uri) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, "application/pdf");
        intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NO_HISTORY);
        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "No PDF viewer found!", Toast.LENGTH_SHORT).show();
        }
    }


    // Convert image URI to Base64 encoded string
    private JSONArray convertImageToByteArray(Uri imageUri) {
        JSONArray byteArrayJson = new JSONArray();  // To store the byte values as integers
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

        try {
            // Open the input stream for the image URI
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            if (inputStream != null) {
                // Decode the image from the input stream to Bitmap
                Bitmap originalBitmap = BitmapFactory.decodeStream(inputStream);

                // Optionally, resize the image if it's too large (adjust the width and height as necessary)
                int maxWidth = 1024;  // Maximum width (can adjust based on your needs)
                int maxHeight = 1024;  // Maximum height (can adjust based on your needs)
                Bitmap resizedBitmap = resizeBitmap(originalBitmap, maxWidth, maxHeight);

                // Start with a quality of 100 and reduce it until the file size is <= 20 KB
                int quality = 100;
                int maxSize = 20 * 1024;  // 20 KB in bytes

                while (true) {
                    // Clear the previous ByteArrayOutputStream
                    byteArrayOutputStream.reset();

                    // Compress the Bitmap to JPEG format with current quality
                    resizedBitmap.compress(Bitmap.CompressFormat.JPEG, quality, byteArrayOutputStream);

                    // Check the current size of the image
                    byte[] byteArray = byteArrayOutputStream.toByteArray();
                    if (byteArray.length <= maxSize) {
                        // If the compressed image is <= 20 KB, break out of the loop
                        break;
                    } else {
                        // Otherwise, reduce the quality and try again
                        quality -= 10;  // Decrease quality by 10
                        if (quality <= 10) {
                            break;  // Prevent quality from going below 10 to avoid excessive degradation
                        }
                    }
                }

                // Get the final byte array from the ByteArrayOutputStream
                byte[] byteArray = byteArrayOutputStream.toByteArray();

                // Convert each byte into an integer (0-255) and add to the JSONArray
                for (byte b : byteArray) {
                    byteArrayJson.put(b & 0xFF);  // Mask the byte to get the unsigned value (0-255)
                }
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }

        return byteArrayJson;  // Return the JSONArray containing byte values as integers (0-255)
    }

    // Optional: Resize the Bitmap to fit within a maximum width and height
    private Bitmap resizeBitmap(Bitmap originalBitmap, int maxWidth, int maxHeight) {
        int originalWidth = originalBitmap.getWidth();
        int originalHeight = originalBitmap.getHeight();

        // Calculate the scaling factors for width and height
        float scaleWidth = ((float) maxWidth) / originalWidth;
        float scaleHeight = ((float) maxHeight) / originalHeight;

        // Use the smaller scale factor to maintain aspect ratio
        float scaleFactor = Math.min(scaleWidth, scaleHeight);

        // Calculate the new dimensions of the bitmap
        int newWidth = (int) (originalWidth * scaleFactor);
        int newHeight = (int) (originalHeight * scaleFactor);

        // Create a scaled bitmap using the new dimensions
        return Bitmap.createScaledBitmap(originalBitmap, newWidth, newHeight, true);
    }

    // Method to check if all required fields are filled
    private boolean areAllFieldsFilled() {
        for (int i = 1; i < tableLayout.getChildCount(); i++) {  // Start from index 1 to skip the header row
            TableRow row = (TableRow) tableLayout.getChildAt(i);

            // Get the EditText views for ActMin, ActMax, and Remark fields
           // TextView actMinEditText = (TextView) row.getChildAt(5);  // ActMin input field
            TextView actMaxEditText = (TextView) row.getChildAt(6);  // ActMax input field
            TextView remarkEditText = (TextView) row.getChildAt(7);  // Remark input field

            // Check if any of these fields are empty
            if (actMaxEditText.getText().toString().trim().isEmpty() ||
                    remarkEditText.getText().toString().trim().isEmpty()) {
                return false;  // Return false if any field is empty
            }
        }
        return true;  // Return true if all fields are filled
    }

    private void fetchSecondApiData(String token) {
        Date currentDate = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
        String formattedDate = dateFormat.format(currentDate);
        Intent i = getIntent();
        String proces = i.getStringExtra("PROCESS");

        Intent in = getIntent();
        String deptids = in.getStringExtra("DEPTID");

        String jobno = work_order_no_box.getText().toString().trim();
        String itemno = Item_box.getText().toString().trim();

        String secondApiUrl = ApiConstants.BASE_URL_1 + ApiConstants.getqcdata +
                "?decentrydt=" + formattedDate + "&strjbno=" + jobno + "&stritemno=" + itemno + "&strdeptid=" + deptids + "&strprocess=" + proces;
        Log.d("API URL", "fetching details already of table: " + secondApiUrl);  // Debug the URL

        JsonArrayRequest secondApiRequest = new JsonArrayRequest(Request.Method.GET, secondApiUrl, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        try {
                            Log.d("Second API Response", "Response valid: " + response.toString());

                            if (response.length() > 0) {
                                // Process existing rows from second API
                                globalSrNoCounter = 1;  // Start SRNO from 1 for second API data
                                for (int i = 0; i < response.length(); i++) {
                                    JSONObject data = response.getJSONObject(i);
                                    int srNo = globalSrNoCounter++;
                                    String taskId = data.getString("TASKID").trim();
                                    String taskDesc = data.getString("TASKDESC").trim();
                                    double minVal = Double.parseDouble(data.getString("MINVAL").trim());
                                    double maxVal = Double.parseDouble(data.getString("MAXVAL").trim());
                                    String qty = data.getString("QTY").trim();
                                    double actMinVal = Double.parseDouble(data.getString("ACTMINVAL").trim());
                                    double actMaxVal = Double.parseDouble(data.getString("ACTMAXVAL").trim());

                                    DecimalFormat decimalFormat = new DecimalFormat("0.00");
                                    BigDecimal formattedMinVal = new BigDecimal(decimalFormat.format(minVal)).setScale(2, RoundingMode.HALF_UP);
                                    BigDecimal formattedMaxVal = new BigDecimal(decimalFormat.format(maxVal)).setScale(2, RoundingMode.HALF_UP);
                                    BigDecimal formattedActMinVal1 = new BigDecimal(decimalFormat.format(actMinVal)).setScale(2, RoundingMode.HALF_UP);
                                    BigDecimal formattedActMaxVal2 = new BigDecimal(decimalFormat.format(actMaxVal)).setScale(2, RoundingMode.HALF_UP);

                                    String remark = data.getString("REMARK").trim();
                                    String time = data.getString("TIME").trim();
                                    String result = data.getString("RESULT").trim();

                                    runOnUiThread(() -> addRowNonEditable(srNo, taskId, taskDesc, formattedMinVal, formattedMaxVal, qty, formattedActMinVal1, formattedActMaxVal2, remark, time, result));

                                    Bolt_screw_class boltScrew = new Bolt_screw_class(
                                            srNo, taskId, taskDesc, formattedMinVal, formattedMaxVal,
                                            formattedActMinVal1, formattedActMaxVal2, remark, time, qty, result, BigDecimal.valueOf(-111)
                                    );
                                    existingRowsList.add(boltScrew);
                                }

                                // Continue with the next API call after the second API data is loaded
                                // Now you can fetch fresh data based on the last `globalSrNoCounter` if required
                            }
                            fetchDataFromApi(token); // Call fetchDataFromApi to load fresh data

//                            else {
//                                // If second API doesn't return data, fetch fresh data
//                                globalSrNoCounter = 1; // Reset to 1 for fresh data
//                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(Bolt_Screw_Activity.this, "Error parsing second API data", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                error -> {
                    Log.e("Second API Request Error", "Error: " + error.getMessage());
                    Toast.makeText(Bolt_Screw_Activity.this, "Second API Request failed", Toast.LENGTH_SHORT).show();
                }) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                return headers;
            }
        };

        secondApiRequest.setRetryPolicy(new DefaultRetryPolicy(
                60000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        Volley.newRequestQueue(this).add(secondApiRequest);
    }

    private void addRowNonEditable(int srNo, String taskId, String taskDesc, BigDecimal kMin, BigDecimal kMax, String qty, BigDecimal actMax1, BigDecimal actMax2, String remark, String time,String result) {

        TableRow dataRow = new TableRow(this);
        dataRow.setLayoutParams(new TableLayout.LayoutParams(
                TableLayout.LayoutParams.MATCH_PARENT, TableLayout.LayoutParams.WRAP_CONTENT));

        // Apply black and bold styling to the first five columns
        addTextViewToRow(dataRow, String.valueOf(srNo), true);   // First column
        addTextViewToRow(dataRow, taskId, true);                 // Second column
        addTextViewToRow(dataRow, taskDesc, true);               // Third column
        addTextViewToRow(dataRow, kMin.toString(), true);        // Fourth column
        addTextViewToRow(dataRow, kMax.toString(), true);        // Fifth column

        // Apply normal styling to the rest of the columns
        addTextViewToRow(dataRow, qty, false);                   // Sixth column
        addTextViewToRow(dataRow, actMax1.toString(), false);    // Seventh column
        addTextViewToRow(dataRow, actMax2.toString(), false);    // Eighth column
        addTextViewToRow(dataRow, result, false);                // eleventh column
        addTextViewToRow(dataRow, remark, false);                // Ninth column
        addTextViewToRow(dataRow, time, false);                  // Tenth column

        tableLayout.addView(dataRow);
        dynamicRows.add(dataRow);
    }

    private void addTextViewToRow(TableRow row, String text, boolean isBoldAndBlack) {
        // Create a TextView to represent a cell in the table
        TextView textView = new TextView(this);
        textView.setText(text);

        // Apply bold and black text style if specified
        if (isBoldAndBlack) {
            textView.setTextColor(Color.BLACK); // Set text color to black
            textView.setTypeface(Typeface.DEFAULT_BOLD); // Set text to bold
        } else {
            textView.setTextColor(Color.BLACK); // Keep text color black
            textView.setTypeface(Typeface.DEFAULT); // Use normal text style
        }

        // Apply padding for better readability
        textView.setPadding(16, 16, 16, 16); // Add padding for cells (can adjust padding as needed)

        // Apply the border drawable to give the appearance of borders around each cell
        textView.setBackgroundResource(R.drawable.cell_border); // Apply border from the drawable resource

        // Set the layout parameters for each TextView (cells) to align properly
        TableRow.LayoutParams params = new TableRow.LayoutParams(
                TableRow.LayoutParams.WRAP_CONTENT,
                TableRow.LayoutParams.WRAP_CONTENT
        );

        textView.setLayoutParams(params); // Apply layout parameters for alignment

        // Add the TextView to the TableRow (which represents the row in the table)
        row.addView(textView);
    }

    private void fetchDataFromApi(String token) {

        int childCount = tableLayout.getChildCount();

        // Remove all rows except the first one (header)
        if (childCount > 1) {
            tableLayout.removeViews(1, childCount - 1);
        }

        // Also clear your data list
        existingRowsList.clear();

        // Continue from last srNo or start fresh
        final int startSrNo = globalSrNoCounter;

        Intent i = getIntent();
        String proces = i.getStringExtra("PROCESS");

// Make "PROCESS" bold, but leave the value normal
        SpannableString spannableProcess = new SpannableString("PROCESS : " + proces);
        spannableProcess.setSpan(new StyleSpan(Typeface.BOLD), 0, 8, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE); // Bold "PROCESS :"
        process.setText(spannableProcess);

        Intent in = getIntent();
        String deptids = in.getStringExtra("DEPTID");

// Make "DEPT ID" bold, but leave the value normal
        SpannableString spannableDeptid = new SpannableString("DEPT ID : " + deptids);
        spannableDeptid.setSpan(new StyleSpan(Typeface.BOLD), 0, 9, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE); // Bold "DEPT ID :"
        deptid.setText(spannableDeptid);

        TextView selectTimeTextView = findViewById(R.id.select_time);
        String selectedTime = selectTimeTextView.getText().toString().trim();

        if (selectedTime.isEmpty()) {
            // Show alert if select_time is empty
            new AlertDialog.Builder(Bolt_Screw_Activity.this)
                    .setTitle("Time Not Selected")
                    .setMessage("Please select a time for getting a new entry table.")
                    .setPositiveButton("OK", null)
                    .show();
            return;  // Exit the method early
        }

        String itemno = Item_box.getText().toString().trim();
       // String apiUrl = ApiConstants.BASE_URL_1 + ApiConstants.getitemdin + "?stritemno=" + itemno;
        String apiUrl = ApiConstants.BASE_URL_1 + ApiConstants.getitemdin + "?stritemno=" + itemno + "&strdeptuid=" + deptids + "&strprocess=" + proces;
        Log.d("API URL", "Fetching details by item no: " + apiUrl);  // Debug the URL

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, apiUrl, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        try {
                            Log.d("API Response", "Response: " + response.toString());

                            if (response.length() == 0) {
                                new AlertDialog.Builder(Bolt_Screw_Activity.this)
                                        .setTitle("No Data Found")
                                        .setMessage("No observations found for the selected item.")
                                        .setPositiveButton("OK", null)
                                        .show();
                                return;
                            }

                            // Loop through the API response and process each item
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject data = response.getJSONObject(i);
                                int srNo = startSrNo + i; //

                                // Fetch data for the columns
                                String mainDesc = data.getString("mainDesc").trim();
                                String taskDesc = data.getString("TaskDesc").trim();

                                DecimalFormat decimalFormat = new DecimalFormat("0.00");
                                double itemValue = Double.parseDouble(data.getString("ItemValue").trim());
                                double itemValue1 = Double.parseDouble(data.getString("ItemValue1").trim());

                                BigDecimal formattedItemValue = new BigDecimal(decimalFormat.format(itemValue))
                                        .setScale(2, BigDecimal.ROUND_HALF_UP);
                                BigDecimal formattedItemValue1 = new BigDecimal(decimalFormat.format(itemValue1))
                                        .setScale(2, BigDecimal.ROUND_HALF_UP);

                                int currentRowCount = existingRowsList.size();
                                int qcfgId = (i < currentRowCount) ? 1 : -111;

                                // Correctly pass parameters to addRow() based on the expected order
                                addRow(
                                        srNo,                   // 1. SrNo
                                        mainDesc,               // 2. TaskID
                                        taskDesc,               // 3. TaskDesc
                                        formattedItemValue,     // 4. kMin (Min)
                                        formattedItemValue1,    // 5. kMax (Max)
                                        "",                     // 6. Empty string for Pcs. Inspected
                                        "",                     // 7. ActMin (Editable: start empty or with a default value)
                                        "",                     // 8. ActMax (Editable: start empty or with a default value)
                                        "",                     // 9. Empty string for Result
                                        "",                     // 10. Empty string for Remark
                                        selectedTime,           // 11. Time
                                        qcfgId                  // 12. qcfgId (not counted as a field, just for processing)
                                );
}

                            } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(Bolt_Screw_Activity.this, "Error parsing data", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("API Error", "Error: " + error.getMessage());
                        Toast.makeText(Bolt_Screw_Activity.this, "API Request failed", Toast.LENGTH_SHORT).show();
                    }
                }) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                return headers;
            }
        };

        int socketTimeout = 60000;  // 60 seconds
        RetryPolicy retryPolicy = new DefaultRetryPolicy(
                socketTimeout, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);

        jsonArrayRequest.setRetryPolicy(retryPolicy);
        Volley.newRequestQueue(this).add(jsonArrayRequest);
    }

    private void fetchDatafirstFromApi(String token) {
        TextView selectTimeTextView = findViewById(R.id.select_time);
        String selectedTime = selectTimeTextView.getText().toString().trim();

//        if (selectedTime.isEmpty()) {
//            // Show alert if select_time is empty
//            new AlertDialog.Builder(Bolt_Screw_Activity.this)
//                    .setTitle("Time Not Selected")
//                    .setMessage("Please select a time before proceeding.")
//                    .setPositiveButton("OK", null)
//                    .show();
//            return;  // Exit the method early
//        }

        String itemno = Item_box.getText().toString().trim();
        String apiUrl = ApiConstants.BASE_URL_1 + ApiConstants.getitemdin + "?stritemno=" + selectedItemNo;
        Log.d("API URL", "Fetching details by item no: " + apiUrl);  // Debug the URL

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, apiUrl, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        try {
                            Log.d("API Response", "Response: " + response.toString());

                            if (response.length() == 0) {
                                new AlertDialog.Builder(Bolt_Screw_Activity.this)
                                        .setTitle("No Data Found")
                                        .setMessage("No observations found for the selected item.")
                                        .setPositiveButton("OK", null)
                                        .show();
                                return;
                            }

                            for (int i = 0; i < response.length(); i++) {
                                JSONObject data = response.getJSONObject(i);
                                String mainDesc = data.getString("mainDesc").trim();
                                String taskDesc = data.getString("TaskDesc").trim();

                                DecimalFormat decimalFormat = new DecimalFormat("0.00");
                                double itemValue = Double.parseDouble(data.getString("ItemValue").trim());
                                double itemValue1 = Double.parseDouble(data.getString("ItemValue1").trim());

                                BigDecimal formattedItemValue = new BigDecimal(decimalFormat.format(itemValue))
                                        .setScale(2, BigDecimal.ROUND_HALF_UP);
                                BigDecimal formattedItemValue1 = new BigDecimal(decimalFormat.format(itemValue1))
                                        .setScale(2, BigDecimal.ROUND_HALF_UP);

                                int currentRowCount = existingRowsList.size();
                                int qcfgId = (i < currentRowCount) ? 1 : -111;

//                                addRow(i + 1, mainDesc, taskDesc,
//                                        formattedItemValue,    // kMin (already BigDecimal)
//                                        formattedItemValue1,   // kMax (already BigDecimal)
//                                        "",                    // Empty string for qty
//                                        formattedItemValue,    // actMin1 (same as kMin)
//                                        formattedItemValue1,   // actMax2 (same as kMax)
//                                        "",                    // Empty string for remarkBox
//                                        selectedTime,
//                                        qcfgId);
                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(Bolt_Screw_Activity.this, "Error parsing data", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("API Error", "Error: " + error.getMessage());
                        Toast.makeText(Bolt_Screw_Activity.this, "API Request failed", Toast.LENGTH_SHORT).show();
                    }
                }) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                return headers;
            }
        };

        int socketTimeout = 60000;  // 60 seconds
        RetryPolicy retryPolicy = new DefaultRetryPolicy(
                socketTimeout, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);

        jsonArrayRequest.setRetryPolicy(retryPolicy);
        Volley.newRequestQueue(this).add(jsonArrayRequest);
    }

    private void addRow(int srNo, String taskId, String taskDesc, BigDecimal kMin, BigDecimal kMax, String qty,
                        Object actMin1, Object actMax2, String result, String remarkBox, String time, int qcfgId) {

        // Create a new TableRow for the data
        TableRow dataRow = new TableRow(this);

        // Set layout parameters for TableRow to ensure it stretches based on content
        TableRow.LayoutParams params = new TableRow.LayoutParams(
                TableRow.LayoutParams.MATCH_PARENT,  // TableRow will take the full width of TableLayout
                TableRow.LayoutParams.WRAP_CONTENT);  // Height will wrap content
        dataRow.setLayoutParams(params);

        // Add the data to the row (SrNo, TaskId, TaskDesc, Min, Max)
        addBoldTextViewToRow(dataRow, String.valueOf(srNo));  // SrNo
        addBoldTextViewToRow(dataRow, taskId);  // TaskId
        addBoldTextViewToRow(dataRow, taskDesc);  // TaskDesc
        addBoldTextViewToRow(dataRow, formatBigDecimal(kMin));  // kMin (formatted)
        addBoldTextViewToRow(dataRow, formatBigDecimal(kMax));  // kMax (formatted)

        // Add EditText for qty, ActMin1, ActMax2, Result, and Remark fields (editable fields for user input)
        EditText qtys = new EditText(this);
        qtys.setPadding(8, 8, 8, 8);
        qtys.setBackgroundResource(R.drawable.cell_border);  // Ensure the border is applied here as well
        qtys.setText(qty);  // Set the initial text value
        qtys.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);  // Allow decimal values

        // Add dynamic width adjustment for actMinEditText
        EditText actMinEditText = new EditText(this);
        actMinEditText.setPadding(8, 8, 8, 8);
        actMinEditText.setBackgroundResource(R.drawable.cell_border);  // Ensure the border is applied here as well
        actMinEditText.setText(convertToString(actMin1));  // Set the initial text value
        actMinEditText.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);  // Allow decimal values

        // Dynamically adjust the width based on the text entered
        actMinEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int after) {
                // Adjust the width based on the entered text length
                int width = (int) (actMinEditText.getPaint().measureText(charSequence.toString()) + 16); // 16 for padding
                TableRow.LayoutParams params = new TableRow.LayoutParams(width, TableRow.LayoutParams.WRAP_CONTENT);
                actMinEditText.setLayoutParams(params);
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });

        // Add dynamic width adjustment for actMaxEditText
        EditText actMaxEditText = new EditText(this);
        actMaxEditText.setPadding(8, 8, 8, 8);
        actMaxEditText.setBackgroundResource(R.drawable.cell_border);  // Ensure the border is applied here as well
        actMaxEditText.setText(convertToString(actMax2));  // Set the initial text value
        actMaxEditText.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);  // Allow decimal values

        // Dynamically adjust the width based on the text entered
        actMaxEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int after) {
                // Adjust the width based on the entered text length
                int width = (int) (actMaxEditText.getPaint().measureText(charSequence.toString()) + 16); // 16 for padding
                TableRow.LayoutParams params = new TableRow.LayoutParams(width, TableRow.LayoutParams.WRAP_CONTENT);
                actMaxEditText.setLayoutParams(params);
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });

        // Add the text fields to the row
        dataRow.addView(qtys);  // Qty
        dataRow.addView(actMinEditText);  // ActMin1
        dataRow.addView(actMaxEditText);  // ActMax2

        // Add other fields
        TextView resultEditText = new TextView(this);
        resultEditText.setPadding(8, 8, 8, 8);
        resultEditText.setBackgroundResource(R.drawable.cell_border);  // Ensure the border is applied here as well
        resultEditText.setText(result);  // Set the initial text value
        resultEditText.setFocusable(false);
        resultEditText.setClickable(false);
        resultEditText.setCursorVisible(false); // Remove cursor visibility

        EditText remarkEditText = new EditText(this);
        remarkEditText.setPadding(8, 8, 8, 8);
        remarkEditText.setBackgroundResource(R.drawable.cell_border);  // Ensure the border is applied here as well
        remarkEditText.setText(remarkBox);  // Set the initial text value
        remarkEditText.setInputType(InputType.TYPE_CLASS_TEXT);  // Allow text values

        // Add the rest of the views
        dataRow.addView(resultEditText);  // Result
        dataRow.addView(remarkEditText);  // Remark
        addBoldTextViewToRow(dataRow, time);  // Time (non-editable)

        // Add the row to the TableLayout
        tableLayout.addView(dataRow);
        //dynamicRows.add(dataRow);

        // Add TextWatcher to check values on ActMin1 and ActMax2 EditTexts
        TextWatcher checkValuesWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int after) {
                String actMinStr = actMinEditText.getText().toString().trim();
                String actMaxStr = actMaxEditText.getText().toString().trim();

                try {
                    BigDecimal actMin = new BigDecimal(actMinStr.isEmpty() ? "0" : actMinStr);
                    BigDecimal actMax = new BigDecimal(actMaxStr.isEmpty() ? "0" : actMaxStr);

                    boolean isOk;

                    // ⭐ NEW LOGIC for Task E and Task T → when kMax = 0
                    if ((taskId.equalsIgnoreCase("e") || taskId.equalsIgnoreCase("t")  || taskId.equalsIgnoreCase("l") || taskId.equalsIgnoreCase("d"))
                            && kMax.compareTo(BigDecimal.ZERO) == 0) {

                        // Determine tolerance based on kMin value
                        BigDecimal tolerance = BigDecimal.ZERO;

//                          if (kMin.compareTo(new BigDecimal("8")) < 0) {
//                            tolerance = new BigDecimal("0.25"); // tolerance = 0.25 if kMin is less than 8
//                        } else if (kMin.compareTo(new BigDecimal("8")) >= 0 && kMin.compareTo(new BigDecimal("12")) <= 0) {
//                            tolerance = new BigDecimal("0.5"); // tolerance = 0.5 if kMin is between 8 and 12
//                        } else if (kMin.compareTo(new BigDecimal("12")) > 0) {
//                            tolerance = new BigDecimal("1.0"); // tolerance = 1.0 if kMin is greater than 12
//                        }

                        // Adjust tolerance based on taskId
                        if (taskId.equalsIgnoreCase("l")) {
                            tolerance = tolerance.add(new BigDecimal("0.4")); // increase tolerance by 0.4 for 'l'
                        } else if (taskId.equalsIgnoreCase("d")) {
                            tolerance = tolerance.add(new BigDecimal("0.2")); // increase tolerance by 0.2 for 'd'
                        }

                        // Apply tolerance to actMin and actMax
                        isOk = actMin.compareTo(kMin) >= 0 &&
                                actMax.compareTo(kMin) >= 0 &&
                                actMin.compareTo(kMin.add(tolerance)) <= 0 &&
                                actMax.compareTo(kMin.add(tolerance)) <= 0;
                    }
                    // ⭐ NORMAL LOGIC for all other tasks
                    else {
                        isOk = actMin.compareTo(kMin) >= 0 &&
                                actMax.compareTo(kMin) >= 0 &&
                                actMin.compareTo(kMax) <= 0 &&
                                actMax.compareTo(kMax) <= 0;
                    }

                    if (isOk) {
                        resultEditText.setText("OK");
                        resultEditText.setTextColor(Color.GREEN);
                    } else {
                        resultEditText.setText("Not Ok");
                        resultEditText.setTextColor(Color.RED);
                    }

                } catch (NumberFormatException e) {
                    resultEditText.setText("");
                }
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        };

// Add watcher
        actMinEditText.addTextChangedListener(checkValuesWatcher);
        actMaxEditText.addTextChangedListener(checkValuesWatcher);
    }

        private String convertToString(Object value) {
        if (value instanceof BigDecimal) {
            // If the value is a BigDecimal, convert it to a string
            return ((BigDecimal) value).toString();
        } else if (value instanceof String) {
            // If the value is already a String, return it as is
            return (String) value;
        }
        return "";  // Default empty string for any other type
    }

    // Helper method to create a TextView with bold text and black color
    private void addBoldTextViewToRow(TableRow row, String text) {
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setTextColor(Color.BLACK);  // Set text color to black
        textView.setTypeface(null, Typeface.BOLD);  // Set text to bold
        textView.setPadding(8, 8, 8, 8);  // Add padding for better readability
        textView.setBackgroundResource(R.drawable.cell_border);  // Ensure background has the border
        row.addView(textView);
    }

    // Helper method to create and return a formatted EditText field
//    private EditText createEditTextField(String initialText) {
//        EditText editText = new EditText(this);
//        editText.setPadding(8, 8, 8, 8);
//        editText.setBackgroundResource(R.drawable.border_style);  // Ensure the border is applied here as well
//        editText.setText(initialText);  // Set the initial text value (e.g., from actMin1, actMax2, etc.)
//        editText.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);  // Allow decimal values
//        return editText;
//    }

    // Helper method to format BigDecimal values to 2 decimal places
    private String formatBigDecimal(BigDecimal value) {
        DecimalFormat decimalFormat = new DecimalFormat("#.##");
        return decimalFormat.format(value);
    }

    private void addTextViewToRow(TableRow row, String text) {
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setPadding(8, 8, 8, 8);
        textView.setBackgroundResource(R.drawable.border_style); // Set the border style
        row.addView(textView);
    }

    private void collectDataAndSend() {
        // Check if data has already been added, if yes, don't add again
        if (isDataAdded) {
            return; // Exit if data has already been added
        }
        int srNo = 1;  // Start with 1 for the first row

        // Loop through all the rows in the table layout and collect user input
        for (int i = 1; i < tableLayout.getChildCount(); i++) {  // Start from index 1 to skip the header row
            TableRow row = (TableRow) tableLayout.getChildAt(i);
            Log.d("CollectData", "Row " + i + " being processed");  // Log each row being processed

            // Extract the TextViews for TaskId, TaskDesc, Min, Max
            TextView taskIdTextView = (TextView) row.getChildAt(1);  // TaskId column
            TextView taskDescTextView = (TextView) row.getChildAt(2);  // TaskDesc column
            TextView minTextView = (TextView) row.getChildAt(3);  // Min column
            TextView maxTextView = (TextView) row.getChildAt(4);  // Max column
            TextView qty = (TextView) row.getChildAt(5);  // ActMin1 input field
            TextView actMinTextView = (TextView) row.getChildAt(6);  // ActMin1 input field
            TextView actMaxTextView = (TextView) row.getChildAt(7);  // ActMax2 input field
            TextView result = (TextView) row.getChildAt(8);  // result input field
            TextView remarkTextView = (TextView) row.getChildAt(9);  // Remark input field

            // Get the values entered by the user
            String remark = remarkTextView.getText().toString().isEmpty() ? " " : remarkTextView.getText().toString();  // Default if blank

// Handle invalid or non-numeric "Min" value
            BigDecimal minValue = parseBigDecimal(minTextView.getText().toString(), BigDecimal.ZERO);
            BigDecimal maxValue = parseBigDecimal(maxTextView.getText().toString(), BigDecimal.ZERO);
            BigDecimal actMaxValue1 = parseBigDecimal(actMinTextView.getText().toString(), BigDecimal.ZERO);
            BigDecimal actMaxValue2 = parseBigDecimal(actMaxTextView.getText().toString(), BigDecimal.ZERO);
            String resultString = result.getText().toString();  // Extract the text from the TextView

            if (selectedTime == null || selectedTime.isEmpty()) {
                selectedTime = "No time";  // Ensure it has a value
            }

// Create a new Bolt_screw_class object with the collected data
            Bolt_screw_class item = new Bolt_screw_class(
                    srNo++,  // Increment srNo for each row
                    taskIdTextView.getText().toString(),
                    taskDescTextView.getText().toString(),
                    minValue,
                    maxValue,
                    actMaxValue1,  // This is now act_max1
                    actMaxValue2,  // Default value for act_max2 (or provide your actual value)
                    remark,        // Correct remark assignment
                    selectedTime,  // Ensure selectedTime is assigned correctly
                    qty.getText().toString(),
                    resultString, // Default quantity (or provide your actual value)
                    BigDecimal.valueOf(-111)

            );

            // Add this item to the list
            finalList.add(item);
        }

        // Remove all data rows (starting from index 1) but keep the header
        for (int i = tableLayout.getChildCount() - 1; i > 0; i--) {
            tableLayout.removeViewAt(i);
        }

        // Show a Toast indicating the data was added
        Toast.makeText(Bolt_Screw_Activity.this, "Added to the list", Toast.LENGTH_SHORT).show();

        // You can store finalList in a member variable for later use (if needed)
        //this.finalList = finalList; // Assuming you have a member variable named finalList
    }

    // This method collects the data and proceeds to the next activity
    private void collectDataAndGoToObservations() {
        // Now, pass the collected data to the next activity
        goToBoltScrewObservations(finalList); // Send finalList to the next activity
    }

    // Navigate to Bolt_Screw_Observations Activity with the collected data
    private void goToBoltScrewObservations(ArrayList<Bolt_screw_class> finalList) {
        Intent intent = new Intent(Bolt_Screw_Activity.this, Bolt_Screw_Observations.class);
        intent.putParcelableArrayListExtra("productList", finalList);  // Passing the list to the next activity
        startActivity(intent);
    }

    // Helper method to safely parse a string into a BigDecimal
    private BigDecimal parseBigDecimal(String value, BigDecimal defaultValue) {
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            // Log the error if necessary
            Log.e("NumberFormat", "Invalid number format: " + value);
            return defaultValue;  // Return a default value if parsing fails
        }
    }
    private void fetchJobCardDetails(String token) {
       // String url = "http://114.143.151.6:901/WebSalesappApi/api/OnlineQcapi/GetJobcard";
        String url = ApiConstants.BASE_URL_1 + ApiConstants.jobcard;


        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        try {
                            List<String> jobCardList = new ArrayList<>();
                            final Map<String, String> jobCardMap = new HashMap<>();

                            // Check if the response contains any job cards
                            if (response.length() == 0) {
                                Toast.makeText(Bolt_Screw_Activity.this, "No job card data available", Toast.LENGTH_SHORT).show();
                                return; // If no data is returned, do not proceed further.
                            }

                            // Iterate over the response array and extract job card numbers
                            for (int i = 0; i < response.length(); i++) {
                                String jobCard = response.getString(i).trim();

                                // Add the job card number to the list for displaying
                                jobCardList.add(jobCard);
                                jobCardMap.put(jobCard, jobCard); // Storing job card number for later use (in case of selection)
                            }

                            // Create an ArrayAdapter for AutoCompleteTextView
                            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                    Bolt_Screw_Activity.this, android.R.layout.simple_dropdown_item_1line, jobCardList);

                            // Set the adapter to AutoCompleteTextView (work_order_no_box)
//                            work_order_no_box.setAdapter(adapter);
//
//                            // Set a listener to capture when the user selects an item
//                            work_order_no_box.setOnItemClickListener((parent, view, position, id) -> {
//                                String selectedJobCard = (String) parent.getItemAtPosition(position);
//                                selectedJobCardNo = jobCardMap.get(selectedJobCard);  // Store the selected job card number
//                                fetchJobCardItems(selectedJobCardNo, token); // Call API with selected job card number
//
//                                // Log the selected work order number (you can use this value later)
//                                Log.d("Selected Job Card", "Work Order No: " + selectedJobCardNo);
//                            });

                        } catch (JSONException e) {
                            e.printStackTrace();
                           // Toast.makeText(Bolt_Screw_Activity.this, "Error parsing job card data", Toast.LENGTH_SHORT).show();
                            new android.app.AlertDialog.Builder(Bolt_Screw_Activity.this)
                                    .setTitle("Error")
                                    .setMessage("Error calling on job card data api")
                                    .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
                                    .setPositiveButton("OK", null) // Simple OK button
                                    .show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Log the error message to see what’s causing the issue
                        Log.e("Volley Error", "Error: " + error.getMessage());

                        new android.app.AlertDialog.Builder(Bolt_Screw_Activity.this)
                                .setTitle("Error")
                                .setMessage("Error: " + error.getMessage())  // Concatenate the error message
                                .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
                                .setPositiveButton("OK", null) // Simple OK button
                                .show();

                        // If the error contains network response, log the status code and body
                        if (error.networkResponse != null) {
                            Log.e("Volley Error", "Status Code: " + error.networkResponse.statusCode);
                            try {
                                String responseBody = new String(error.networkResponse.data, "UTF-8");
                                Log.e("Volley Error", "Response Body: " + responseBody);
                                new android.app.AlertDialog.Builder(Bolt_Screw_Activity.this)
                                        .setTitle("Error")
                                        .setMessage("Response Body: " + responseBody)  // Concatenate the error message
                                        .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
                                        .setPositiveButton("OK", null) // Simple OK button
                                        .show();

                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        } else {
                            Log.e("Volley Error", "No network response received.");
                            new android.app.AlertDialog.Builder(Bolt_Screw_Activity.this)
                                    .setTitle("Error")
                                    .setMessage("No network response received.")  // Concatenate the error message
                                    .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
                                    .setPositiveButton("OK", null) // Simple OK button
                                    .show();
                        }

                        // Show a toast with the error message
                        //Toast.makeText(Bolt_Screw_Activity.this, "Error fetching job card data", Toast.LENGTH_SHORT).show();
                        new android.app.AlertDialog.Builder(Bolt_Screw_Activity.this)
                                .setTitle("Error")
                                .setMessage("Error fetching job card data")  // Concatenate the error message
                                .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
                                .setPositiveButton("OK", null) // Simple OK button
                                .show();
                    }
                }) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                if (token != null) {
                    String cleanedToken = token.replace("\"", "").trim();
                    headers.put("Authorization", "Bearer " + cleanedToken);
                }
                return headers;
            }
        };

        int socketTimeout = 600000;  // 30 seconds
        RetryPolicy retryPolicy = new DefaultRetryPolicy(
                socketTimeout,  // Timeout in milliseconds
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,  // Maximum number of retries
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);  // Backoff multiplier

        jsonArrayRequest.setRetryPolicy(retryPolicy);

        // Add the request to the Volley request queue
        Volley.newRequestQueue(this).add(jsonArrayRequest);
    }

    // Helper method to format the date
    private String formatDate(String dateStr) {
        try {
            // Parse the original date string to Date object
            SimpleDateFormat originalFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
            Date date = originalFormat.parse(dateStr);

            // Format the Date object to the desired format
            SimpleDateFormat targetFormat = new SimpleDateFormat("yyyy/MM/dd");
            return targetFormat.format(date);
        } catch (Exception e) {
            e.printStackTrace();
            return dateStr; // Return original string if there's an error
        }
    }

    private void fetchMachineDetails(String token) {
        String specreq = getIntent().getStringExtra("SELECTED_DEPARTMENT_CODE");
        String itemno = Item_box.getText().toString().trim();

        //String url = ApiConstants.BASE_URL_1 + ApiConstants.GETMACHINE + "?strdeptid=" + specreq + "&stritemno=" + itemno;
        String url = ApiConstants.BASE_URL_1 + ApiConstants.GETMACHINE + "?strdeptid=" + specreq + "&stritemno=" + itemno;

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        try {
                            List<String> machineDataList = new ArrayList<>();
                            final Map<String, String> machineDataMap = new HashMap<>();

                            if (response.length() == 0) {
                                new android.app.AlertDialog.Builder(Bolt_Screw_Activity.this)
                                        .setTitle("Error")
                                        .setMessage("Machine name or No. not available")
                                        .setCancelable(false)
                                        .setPositiveButton("OK", null)
                                        .show();

                                return;
                            }

                            // Populate the list and map with machine data
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject machine = response.getJSONObject(i);
                                String machineUID = machine.getString("MACHINEUID").trim();
                                String machineDesc = machine.getString("MACHINEDEC").trim();

                                String displayText = machineUID + " - " + machineDesc;
                                machineDataList.add(displayText);
                                machineDataMap.put(displayText, machineUID);
                            }

                            // Create an ArrayAdapter
                            ArrayAdapter<String> adapter = new ArrayAdapter<>(Bolt_Screw_Activity.this, android.R.layout.simple_dropdown_item_1line, machineDataList);

                            // Set the adapter to AutoCompleteTextView
                            machine_no.setAdapter(adapter);

                            // Make sure the dropdown opens on click or focus
                            machine_no.setOnFocusChangeListener((v, hasFocus) -> {
                                if (hasFocus) {
                                    machine_no.showDropDown();  // Opens the dropdown when the field gains focus
                                }
                            });

                            // Optionally, you can trigger showDropDown() directly when the user taps it
                            machine_no.setOnClickListener(v -> {
                                machine_no.showDropDown();
                            });

                            machine_no.setOnItemClickListener((parent, view, position, id) -> {
                                String selectedItem = (String) parent.getItemAtPosition(position);
                                selectedMachineNo = machineDataMap.get(selectedItem);
                                selectedMachineDesc = selectedItem.split(" - ")[1];

                                // Show the Machine UID in machine_descs EditText
                                machine_descs.setText(selectedMachineNo);

                                // Do NOT set machine_no text manually!
                                // machine_no.setText("(" + selectedMachineDesc + ")"); // remove this

                                fetchDataFromApi1(token);
                            });

                        } catch (JSONException e) {
                            e.printStackTrace();
                            new android.app.AlertDialog.Builder(Bolt_Screw_Activity.this)
                                    .setTitle("Error")
                                    .setMessage("Error parsing machine data")
                                    .setCancelable(false)
                                    .setPositiveButton("OK", null)
                                    .show();

                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley Error", "Error: " + error.getMessage());
                        new android.app.AlertDialog.Builder(Bolt_Screw_Activity.this)
                                .setTitle("Error")
                                .setMessage("Error: " + error.getMessage())
                                .setCancelable(false)
                                .setPositiveButton("OK", null)
                                .show();
                    }
                }) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                if (token != null) {
                    String cleanedToken = token.replace("\"", "").trim();
                    headers.put("Authorization", "Bearer " + cleanedToken);
                }
                return headers;
            }
        };

        // Set retry policy for network requests
        int socketTimeout = 600000;
        RetryPolicy retryPolicy = new DefaultRetryPolicy(
                socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);

        jsonArrayRequest.setRetryPolicy(retryPolicy);

        // Add the request to the Volley request queue
        Volley.newRequestQueue(this).add(jsonArrayRequest);
    }

    private void fetchJobCardItems(String selectedJobCardNo, String token) {
        //String url = "http://114.143.151.6:901/WebSalesappApi/api/OnlineQcapi/GetJobcardItem?strwsisuno=" + selectedJobCardNo;
        String url = ApiConstants.BASE_URL_1 + ApiConstants.GETJCITEM + "?strwsisuno=" + selectedJobCardNo;

        Log.d("API URL", "Request URL: " + url);  // Debug the URL

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        try {
                            List<String> itemDataList = new ArrayList<>();
                            final Map<String, String> itemDataMap = new HashMap<>();

                            // Check if the response contains any items
                            if (response.length() == 0) {
                              //  Toast.makeText(Bolt_Screw_Activity.this, "No items available for the selected job card", Toast.LENGTH_SHORT).show();
                                new android.app.AlertDialog.Builder(Bolt_Screw_Activity.this)
                                        .setTitle("Error")
                                        .setMessage("No items available for the selected job card")  // Concatenate the error message
                                        .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
                                        .setPositiveButton("OK", null) // Simple OK button
                                        .show();
                                return; // If no data is returned, do not proceed further.
                            }

                            // Iterate over the response array and extract item number and description
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject item = response.getJSONObject(i);
                                String itemNo = item.getString("ITEMNO").trim();
                                String itemDesc = item.getString("ITEMDESC").trim();

                                // Combine both ITEMNO and ITEMDESC for the AutoCompleteTextView
                                String displayText = itemNo + " - " + itemDesc;
                                itemDataList.add(displayText);
                                itemDataMap.put(displayText, itemNo); // Store mapping of displayText to ITEMNO
                            }

                            // Create an ArrayAdapter for AutoCompleteTextView
                            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                    Bolt_Screw_Activity.this, android.R.layout.simple_dropdown_item_1line, itemDataList);

                            // Set the adapter to AutoCompleteTextView (Item_box)
//                            Item_box.setAdapter(adapter);
//
//// Set a listener to capture when the user selects an item
//                            Item_box.setOnItemClickListener((parent, view, position, id) -> {
//                                String selectedItem = (String) parent.getItemAtPosition(position);
//                                selectedItemNo = itemDataMap.get(selectedItem);  // Get ITEMNO
//                               // selectedItemDesc = selectedItem.split(" - ")[1]; // Get ITEMDESC (description)
//                               // fetchDataFromApi(token);
//                               fetchDatafirstFromApi(token);
//                                //fetchSecondApiData(token);
//
//                                // Log the selected item (you can use these values later)
//                                Log.d("Selected Item", "Item No: " + selectedItemNo);
//                                Log.d("Selected Item", "Item Desc: " + selectedItemDesc);
//                            });

                        } catch (JSONException e) {
                            e.printStackTrace();
                          //  Toast.makeText(Bolt_Screw_Activity.this, "Error parsing item data", Toast.LENGTH_SHORT).show();
                            new android.app.AlertDialog.Builder(Bolt_Screw_Activity.this)
                                    .setTitle("Error")
                                    .setMessage("Error parsing item data")  // Concatenate the error message
                                    .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
                                    .setPositiveButton("OK", null) // Simple OK button
                                    .show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Log the error message to see what’s causing the issue
                        Log.e("Volley Error", "Error: " + error.getMessage());
                        new android.app.AlertDialog.Builder(Bolt_Screw_Activity.this)
                                .setTitle("Error")
                                .setMessage("Error: " + error.getMessage())  // Concatenate the error message
                                .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
                                .setPositiveButton("OK", null) // Simple OK button
                                .show();

                        // If the error contains network response, log the status code and body
                        if (error.networkResponse != null) {
                            Log.e("Volley Error", "Status Code: " + error.networkResponse.statusCode);
                            try {
                                String responseBody = new String(error.networkResponse.data, "UTF-8");
                                Log.e("Volley Error", "Response Body: " + responseBody);
                                new android.app.AlertDialog.Builder(Bolt_Screw_Activity.this)
                                        .setTitle("Error")
                                        .setMessage("Response Body: " + responseBody)  // Concatenate the error message
                                        .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
                                        .setPositiveButton("OK", null) // Simple OK button
                                        .show();
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        } else {
                            Log.e("Volley Error", "No network response received.");
                        }

                        // Show a toast with the error message
                       // Toast.makeText(Bolt_Screw_Activity.this, "Error fetching item data", Toast.LENGTH_SHORT).show();
                        new android.app.AlertDialog.Builder(Bolt_Screw_Activity.this)
                                .setTitle("Error")
                                .setMessage("Error fetching item data")  // Concatenate the error message
                                .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
                                .setPositiveButton("OK", null) // Simple OK button
                                .show();
                    }
                }) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                // Pass token in the Authorization header without quotes
                if (token != null) {
                    headers.put("Authorization", "Bearer " + token.trim());
                }
                return headers;
            }
        };

        int socketTimeout = 600000;  // 30 seconds
        RetryPolicy retryPolicy = new DefaultRetryPolicy(
                socketTimeout,  // Timeout in milliseconds
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,  // Maximum number of retries
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);  // Backoff multiplier

        jsonArrayRequest.setRetryPolicy(retryPolicy);

        // Add the request to the Volley request queue
        Volley.newRequestQueue(this).add(jsonArrayRequest);
    }

    private void updateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        String currentTime = sdf.format(new Date());
        select_time.setText(currentTime);
        // Store the current time in the selectedTime variable
        selectedTime = currentTime;
    }

    // Method to save the date in SharedPreferences
    private void saveClickDate() {
        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        // Save the current date as a string (yyyy-MM-dd format)
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String currentDate = sdf.format(new Date());
        editor.putString("lastClickedDats", currentDate);
        editor.apply();
    }

    // Method to get the saved date from SharedPreferences
    private String getSavedClickDate() {
        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        return sharedPreferences.getString("lastClickedDats", null); // Returns null if no date is saved
    }

    // Check if the save_btn should be visible and enabled
    @SuppressLint("ResourceType")
    private void checkButtonState() {
        String savedDate = getSavedClickDate();
        if (savedDate != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String currentDate = sdf.format(new Date());
            if (savedDate.equals(currentDate)) {
                // Button has already been clicked today, hide it and make update_btn visible
                save_btn.setVisibility(View.VISIBLE);
                save_btn.setBackgroundColor(Color.GRAY); // Set background color to gray
                save_btn.setEnabled(false); // Disable the save_btn
                update_btn.setVisibility(View.VISIBLE); // Show the update_btn
                update_btn.setEnabled(true); // Enable the update_btn
            } else {
                // Enable the save_btn if it's a new day
                save_btn.setVisibility(View.VISIBLE);
                save_btn.setBackground(ContextCompat.getDrawable(this, R.drawable.qcbtn)); // Use for drawable
                save_btn.setEnabled(true);
                update_btn.setVisibility(View.INVISIBLE);
                update_btn.setEnabled(false); // Hide the update_btn initially
            }
        } else {
            // If no date is saved, enable the save_btn (first time usage)
            save_btn.setVisibility(View.VISIBLE);
            save_btn.setBackground(ContextCompat.getDrawable(this, R.drawable.qcbtn)); // Use for drawable
            save_btn.setEnabled(true);
            update_btn.setVisibility(View.INVISIBLE);
            update_btn.setEnabled(false); // Hide the update_btn
        }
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
        Intent mainIntent = new Intent(getApplicationContext(), Production_Dashboard.class);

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

//    @Override
//    public void onStart() {
//        super.onStart();
//        checkButtonState(); // Check button state when the activity starts
//    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Remove all callbacks to prevent memory leaks
        handler.removeCallbacksAndMessages(null);
    }

    // Method to clear all rows from the TableLayout
    private void clearTableRows(String token) {
        // Remove only the dynamically added rows
        for (TableRow row : dynamicRows) {
            tableLayout.removeView(row);
        }
        dynamicRows.clear(); // Clear the list after removing all rows

        machine_no.setEnabled(true);
        grade_box.setEnabled(true);
        prod_type_box.setEnabled(true);
        marking_box.setEnabled(true);
        heat_no_box.setEnabled(true);

        // 🔹 Reset SrNo counter before fetching new data
        globalSrNoCounter = 1;

        fetchDataFromApi(token);
    }


    public ArrayList<Uri> getImageList() {
        return imageList;  // Simply return the image list
    }

//    @Override
//    public void onBackPressed() {
//        // Retrieve the "LOCATION" string extra
//        String location = getIntent().getStringExtra("LOCATION");
//
//        // Create an intent to hold the result
//        Intent resultIntent = new Intent();
//
//        // Put the location back into the result Intent
//        resultIntent.putExtra("LOCATION", location);
//        setResult(RESULT_OK, resultIntent);
//
//        // Call the finish method to close the current activity
//        super.onBackPressed();
//    }

}

//onqchdr

//private void addRow(int srNo, String taskId, String taskDesc, BigDecimal kMin, BigDecimal kMax, String qty,
//                    Object actMin1, Object actMax2, String result, String remarkBox, String time, int qcfgId) {
//
//    // Create a new TableRow for the data
//    TableRow dataRow = new TableRow(this);
//
//    // Set layout parameters for TableRow to ensure it stretches based on content
//    TableRow.LayoutParams params = new TableRow.LayoutParams(
//            TableRow.LayoutParams.MATCH_PARENT,  // TableRow will take the full width of TableLayout
//            TableRow.LayoutParams.WRAP_CONTENT);  // Height will wrap content
//    dataRow.setLayoutParams(params);
//
//    // Add the data to the row (SrNo, TaskId, TaskDesc, Min, Max)
//    addBoldTextViewToRow(dataRow, String.valueOf(srNo));  // SrNo
//    addBoldTextViewToRow(dataRow, taskId);  // TaskId
//    addBoldTextViewToRow(dataRow, taskDesc);  // TaskDesc
//    addBoldTextViewToRow(dataRow, formatBigDecimal(kMin));  // kMin (formatted)
//    addBoldTextViewToRow(dataRow, formatBigDecimal(kMax));  // kMax (formatted)
//
//    // Add EditText for qty, ActMin1, ActMax2, Result, and Remark fields (editable fields for user input)
//    EditText qtys = new EditText(this);
//    qtys.setPadding(8, 8, 8, 8);
//    qtys.setBackgroundResource(R.drawable.cell_border);  // Ensure the border is applied here as well
//    qtys.setText(qty);  // Set the initial text value
//    qtys.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);  // Allow decimal values
//
//    // Add dynamic width adjustment for actMinEditText
//    EditText actMinEditText = new EditText(this);
//    actMinEditText.setPadding(8, 8, 8, 8);
//    actMinEditText.setBackgroundResource(R.drawable.cell_border);  // Ensure the border is applied here as well
//    actMinEditText.setText(convertToString(actMin1));  // Set the initial text value
//    actMinEditText.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);  // Allow decimal values
//
//    // Dynamically adjust the width based on the text entered
//    actMinEditText.addTextChangedListener(new TextWatcher() {
//        @Override
//        public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
//        }
//
//        @Override
//        public void onTextChanged(CharSequence charSequence, int start, int before, int after) {
//            // Adjust the width based on the entered text length
//            int width = (int) (actMinEditText.getPaint().measureText(charSequence.toString()) + 16); // 16 for padding
//            TableRow.LayoutParams params = new TableRow.LayoutParams(width, TableRow.LayoutParams.WRAP_CONTENT);
//            actMinEditText.setLayoutParams(params);
//        }
//
//        @Override
//        public void afterTextChanged(android.text.Editable s) {
//        }
//    });
//
//    // Add dynamic width adjustment for actMaxEditText
//    EditText actMaxEditText = new EditText(this);
//    actMaxEditText.setPadding(8, 8, 8, 8);
//    actMaxEditText.setBackgroundResource(R.drawable.cell_border);  // Ensure the border is applied here as well
//    actMaxEditText.setText(convertToString(actMax2));  // Set the initial text value
//    actMaxEditText.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);  // Allow decimal values
//
//    // Dynamically adjust the width based on the text entered
//    actMaxEditText.addTextChangedListener(new TextWatcher() {
//        @Override
//        public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
//        }
//
//        @Override
//        public void onTextChanged(CharSequence charSequence, int start, int before, int after) {
//            // Adjust the width based on the entered text length
//            int width = (int) (actMaxEditText.getPaint().measureText(charSequence.toString()) + 16); // 16 for padding
//            TableRow.LayoutParams params = new TableRow.LayoutParams(width, TableRow.LayoutParams.WRAP_CONTENT);
//            actMaxEditText.setLayoutParams(params);
//        }
//
//        @Override
//        public void afterTextChanged(android.text.Editable s) {
//        }
//    });
//
//    // Add the text fields to the row
//    dataRow.addView(qtys);  // Qty
//    dataRow.addView(actMinEditText);  // ActMin1
//    dataRow.addView(actMaxEditText);  // ActMax2
//
//    // Add other fields
//    TextView resultEditText = new TextView(this);
//    resultEditText.setPadding(8, 8, 8, 8);
//    resultEditText.setBackgroundResource(R.drawable.cell_border);  // Ensure the border is applied here as well
//    resultEditText.setText(result);  // Set the initial text value
//    resultEditText.setFocusable(false);
//    resultEditText.setClickable(false);
//    resultEditText.setCursorVisible(false); // Remove cursor visibility
//
//    EditText remarkEditText = new EditText(this);
//    remarkEditText.setPadding(8, 8, 8, 8);
//    remarkEditText.setBackgroundResource(R.drawable.cell_border);  // Ensure the border is applied here as well
//    remarkEditText.setText(remarkBox);  // Set the initial text value
//    remarkEditText.setInputType(InputType.TYPE_CLASS_TEXT);  // Allow text values
//
//    // Add the rest of the views
//    dataRow.addView(resultEditText);  // Result
//    dataRow.addView(remarkEditText);  // Remark
//    addBoldTextViewToRow(dataRow, time);  // Time (non-editable)
//
//    // Add the row to the TableLayout
//    tableLayout.addView(dataRow);
//    //dynamicRows.add(dataRow);
//
//    // Add TextWatcher to check values on ActMin1 and ActMax2 EditTexts
//    TextWatcher checkValuesWatcher = new TextWatcher() {
//        @Override
//        public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
//        }
//
//        @Override
//        public void onTextChanged(CharSequence charSequence, int start, int before, int after) {
//            String actMinStr = actMinEditText.getText().toString().trim();
//            String actMaxStr = actMaxEditText.getText().toString().trim();
//
//            try {
//                BigDecimal actMin = new BigDecimal(actMinStr.isEmpty() ? "0" : actMinStr);
//                BigDecimal actMax = new BigDecimal(actMaxStr.isEmpty() ? "0" : actMaxStr);
//
//
//                isOk = actMin.compareTo(kMin) >= 0 &&
//                        actMax.compareTo(kMin) >= 0 &&
//                        actMin.compareTo(kMax) <= 0 &&
//                        actMax.compareTo(kMax) <= 0;
//            }
//
//            if (isOk) {
//                resultEditText.setText("OK");
//                resultEditText.setTextColor(Color.GREEN);
//            } else {
//                resultEditText.setText("Not Ok");
//                resultEditText.setTextColor(Color.RED);
//            }
//
//        } catch (NumberFormatException e) {
//            resultEditText.setText("");
//        }
//    }
//
//    @Override
//    public void afterTextChanged(android.text.Editable s) {
//    }
//};
//
//// Add watcher
//        actMinEditText.addTextChangedListener(checkValuesWatcher);
//        actMaxEditText.addTextChangedListener(checkValuesWatcher);
//    }
//
//mughe isme krna he ki agar kmin me value 0 he and kmax me smjho value 4 he toh
//actmin 1 me and actmax2 me jo bhi value rhegi dono me vo kmax ke andr rhegi toh ok show hona chaiye result me otherwsie kmax se greater hui toh not ok dikhna chaiye
//ye logic chaiye mghe