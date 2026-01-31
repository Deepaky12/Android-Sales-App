package com.technos.salesperson.ONLINEQC;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.app.TimePickerDialog;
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
import android.os.Handler;
import android.provider.MediaStore;
import android.text.InputType;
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
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.technos.salesperson.Adapter.ApiConstants;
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
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Screw_Activity extends AppCompatActivity {
    private ImageView arrow, add_cust_image, imageView, preview_photo;
    private TextView texts, special_req, Item_name_box, date_text, work_order_no_box, Item_box, current_time, rev_no, rev_date, certificate_no, select_time, entry_no_text, machine_descs;
    private EditText task_id_box, task_desc_box, i_min, i_max, k_min, k_max, remark_box, time_box, qty_box, grade_box, size_len_box, marking_box, heat_no_box, standard_box;
    private ImageView addImageButton, invoiceButton;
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
    private AutoCompleteTextView machine_no, operator_name_box;
    private ArrayList<Uri> imageList = new ArrayList<>();
    private TableLayout tableLayout;
    private String selectedTime;
    ArrayList<Bolt_screw_class> finalList = new ArrayList<>();
    private boolean isDataAdded = false; // To check if data is already added
    // private String apiUrl = "http://114.143.151.6:901/WebSalesappApi/api/OnlineQcapi/GETITEMDININSP?stritemno=S02402001440";
    // private String apiUrls = "http://114.143.151.6:901/WebSalesappApi/api/OnlineQCapi/AddOnQcBltScwFrg";
    private Button save_btn, update_btn;
    private List<Bolt_screw_class> existingRowsList = new ArrayList<>();
    private String forgedEntryId;
    private Handler handler = new Handler();
    private ImageView imageViews;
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

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_screw);

//        arrow = findViewById(R.id.arrow);
//        date_text = findViewById(R.id.date_text); // Replace with your TextView ID
//        add_cust_image = findViewById(R.id.add_cust_image); // Replace with your TextView ID
//        imageView = findViewById(R.id.imageView); // Replace with your TextView ID
//        preview_photo = findViewById(R.id.preview_photo); // Replace with your TextView ID
//        texts = findViewById(R.id.texts); // Replace with your TextView ID
//        addImageButton = findViewById(R.id.add_image); // Replace with your TextView ID
//        invoiceButton = findViewById(R.id.invoice_btn); // Replace with your TextView ID
//        current_time = findViewById(R.id.current_time); // Replace with your TextView ID
//        certificate_no = findViewById(R.id.certificate_no); // Replace with your TextView ID
//        rev_no = findViewById(R.id.rev_no); // Replace with your TextView ID
//        // rev_date = findViewById(R.id.rev_date); // Replace with your TextView ID
//        machine_no = findViewById(R.id.machine_no); // Replace with your TextView ID
//        work_order_no_box = findViewById(R.id.work_order_no_box); // Replace with your TextView ID
//        Item_box = findViewById(R.id.Item_box); // Replace with your TextView ID
//        select_time = findViewById(R.id.select_time); // Replace with your TextView ID
//        tableLayout = findViewById(R.id.tableLayout);
//        save_btn = findViewById(R.id.save_btn);
//        // standard_box = findViewById(R.id.standard_box);
//        // qty_box = findViewById(R.id.qty_box);
//        grade_box = findViewById(R.id.grade_box);
////        size_len_box = findViewById(R.id.size_len_box);
//        marking_box = findViewById(R.id.marking_box);
//        heat_no_box = findViewById(R.id.heat_no_box);
//        operator_name_box = findViewById(R.id.operator_name_box);
//        update_btn = findViewById(R.id.update_btn);
//        entry_no_text = findViewById(R.id.entry_no_text);
//        machine_descs = findViewById(R.id.machine_descs);
//        imageViews = findViewById(R.id.imageViews);
//        cancelImage = findViewById(R.id.cancelImage);
//        Item_name_box = findViewById(R.id.Item_name_box);
//        special_req = findViewById(R.id.special_req);
//        progressBar = findViewById(R.id.progressBar);
//
//        // Set up the button click listener to fetch the image
//        Button clickButton = findViewById(R.id.click);
//        clickButton.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                fetchImage();
//            }
//        });
//
//        // Set up the cancel button click listener
//        cancelImage.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                // Hide the image and the cancel button
//                imageViews.setVisibility(View.GONE);
//                cancelImage.setVisibility(View.GONE);
//            }
//        });
//
//        // Update the time immediately when the activity starts
//        updateTime();
//
//        // Update the time every minute (60,000 milliseconds)
//        handler.postDelayed(new Runnable() {
//            @Override
//            public void run() {
//                updateTime();
//                handler.postDelayed(this, 60000); // update every minute
//            }
//        }, 0); // Starts immediately
//
//        String token = getIntent().getStringExtra("TOKEN");
//        String spid = getIntent().getStringExtra("SPID");
//
//        fetchDataFromApi1(token);
//        startRefreshingData(token);
//
////        new android.app.AlertDialog.Builder(Screw_Activity.this)
////                .setTitle("IMP NOTE")
////                .setMessage("First select the time")
////                .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
////                .setPositiveButton("OK", null) // Simple OK button
////                .show();
//
//        save_btn.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                // Check if finalList is empty
//                if (finalList.isEmpty()) {
//                    // If the list is empty, show a Toast message
//                    Toast.makeText(Screw_Activity.this, "Please fill the measured observations and add into list", Toast.LENGTH_SHORT).show();
//                } else {
//                    // If the list is not empty, proceed with the API call
//                    if (save_btn.isEnabled()) {
//                        // Show the progress bar and hide the save button
//                        save_btn.setVisibility(View.INVISIBLE);
//                        progressBar.setVisibility(View.VISIBLE);
//
//                        // Call your NewEntryAPI method
//                        NewEntryAPI(token);
//                    }
//                }
//            }
//        });
//
//        update_btn.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                // Check if finalList is empty
//                if (finalList.isEmpty()) {
//                    // If the list is empty, show a Toast message
//                    Toast.makeText(Screw_Activity.this, "Please fill the measured observations and add into list", Toast.LENGTH_SHORT).show();
//                } else {
//                    sendUpdateRequest(finalList,token);
//                }
//            }
//        });
//
//        // Add Image into list
//        add_cust_image.setOnClickListener(v -> {
//            if (imageUri != null) {
//                // Check if an image is already added to the list
//                if (imageList.size() >= 1) {
//                    Toast.makeText(this, "You can only add one image.", Toast.LENGTH_LONG).show();
//                } else {
//                    // Add the image Uri to the list directly
//                    imageList.add(imageUri);  // Add the image URI directly to the list
//                    texts.setText("");  // Optionally reset description text
//                    Toast.makeText(this, "Image added successfully", Toast.LENGTH_LONG).show();
//                }
//            } else {
//                Toast.makeText(this, "No image selected", Toast.LENGTH_LONG).show();
//            }
//        });
//
//        // Preview photo click listener to show the image list in preview activity
//        preview_photo.setOnClickListener(v -> {
//            if (!imageList.isEmpty()) {
//                Intent previewIntent = new Intent(this, Qc_Img_PreviewAct.class);
//                previewIntent.putParcelableArrayListExtra("imageList", imageList);
//                startActivityForResult(previewIntent, REQUEST_CODE); // Launch the preview activity
//            } else {
//                Toast.makeText(this, "No images added yet", Toast.LENGTH_LONG).show();
//            }
//        });
//
//        imageView.setOnClickListener(v -> checkPermissionsAndShowOptions());
//
////        save_btn.setOnClickListener(new View.OnClickListener() {
////            @Override
////            public void onClick(View v) {
////                // Call the API only if the button is enabled
////                if (save_btn.isEnabled()) {
////                    NewEntryAPI();
////                }
////            }
////        });
//
////        addImageButton.setOnClickListener(v -> {
////            // Check if all the EditText fields in each row are filled before proceeding
////            if (areAllFieldsFilled()) {
////                collectDataAndSend();  // Proceed if all fields are filled
////            } else {
////                // Show a message if any field is empty
////                Toast.makeText(Screw_Activity.this, "Please fill all fields in every row", Toast.LENGTH_SHORT).show();
////            }
////        });
//
//        addImageButton.setOnClickListener(v -> {
//            // First check if all fields are filled
//            if (!areAllFieldsFilled()) {
//                Toast.makeText(Screw_Activity.this, "Please fill all fields in every row", Toast.LENGTH_SHORT).show();
//                return;
//            }
//
//            // Then check our specific validation
//            if (!validateQtyAndMeasurements()) {
//                return; // Validation failed, error message already shown
//            }
//
//            // If both validations pass, proceed
//            collectDataAndSend();
//        });
//
//        // Set up invoice button click listener
//        invoiceButton.setOnClickListener(v -> collectDataAndGoToObservations());
////        fetchDataFromApi(token);
////        fetchSecondApiData(token);
//
//        // String token = getIntent().getStringExtra("TOKEN");
//
//        // Call the API to get the data and update the table
//
//        machine_no.setThreshold(1);
////        work_order_no_box.setThreshold(1);
////        Item_box.setThreshold(1);
//
////        select_time.setOnClickListener(new View.OnClickListener() {
////            @Override
////            public void onClick(View v) {
////                // Open TimePickerDialog when the TextView is clicked
////                openTimePicker();
////            }
////        });
//
////        dockey = getIntent().getIntExtra("DOCKEY", -1);  // Default to -1 if no DOCKEY is passed
////        // Log the received values for debugging
////        Log.d("Screw_Activity", "Token: " + token);
////        Log.d("Screw_Activity", "DOCKEY: " + dockey);
////
////        // Check if dockey is 1 (for Bolt Screw) and fetch data
////        if (dockey == 1) {
////            fetchisono(token, dockey);
////        } else {
////            // If dockey is not 1, display an error or handle accordingly
////            Toast.makeText(this, "Invalid DOCKEY", Toast.LENGTH_SHORT).show();
////        }
//
//        fetchMachineDetails(token);
//        fetchJobCardDetails(token);
//        //getImageSrNo();
//
////        // Set an onItemClickListener for the Job Card AutoCompleteTextView (work_order_no_box)
////        work_order_no_box.setOnItemClickListener((parent, view, position, id) -> {
////            selectedJobCardNo = (String) parent.getItemAtPosition(position);
////            Log.d("Selected Job Card", "Job Card No: " + selectedJobCardNo);
////            if (selectedJobCardNo != null && !selectedJobCardNo.isEmpty()) {
////
////            } else {
////                Toast.makeText(Screw_Activity.this, "Please select a valid job card", Toast.LENGTH_SHORT).show();
////            }
////        });
//
//        // String spid = getIntent().getStringExtra("SPID");
//
//        // Log the token to ensure it has been passed correctly
//        if (token != null) {
//            // Optionally show token if needed
//            Log.e("Token in MainActivity", token);
//        }
//
//        boltscrewList = new ArrayList<>();
//
////        productDetailsList = new ArrayList<>();
////        boltScrewAdapter = new Bolt_Screw_Adapter(productDetailsList);
//
//        // Get the current date
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
//        String currentDate = sdf.format(new Date());
//
//        // Set the current date to the TextView
//        date_text.setText(currentDate);
//
//        // Create a handler to update the time every minute (60,000 milliseconds)
//        final Handler handler = new Handler();
//
//        // Runnable to update the current time every minute
//        Runnable timeUpdater = new Runnable() {
//            @Override
//            public void run() {
//                updateTime();
//                handler.postDelayed(this, 60000);  // Update every minute
//            }
//        };
//
//        // Start the time updates
//        handler.post(timeUpdater);
//
//        arrow.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                // Retrieve the "LOCATION" string extra
////                String location = getIntent().getStringExtra("LOCATION");
////
////                // Create an intent to hold the result
////                Intent resultIntent = new Intent();
////                resultIntent.putExtra("LOCATION", location);
////                setResult(RESULT_OK, resultIntent);
//
//                Intent i = new Intent(getApplicationContext(),Production_Dashboard.class);
//                i.putExtra("TOKEN", token);
//                i.putExtra("SPID", spid);
//                startActivity(i);
//            }
//        });
//    }
//
//    private void checkPermissionsAndShowOptions() {
//        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED ||
//                ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
//            ActivityCompat.requestPermissions(this,
//                    new String[]{Manifest.permission.CAMERA, Manifest.permission.READ_EXTERNAL_STORAGE},
//                    PERMISSION_REQUEST_CODE);
//        } else {
//            showImageSourceOptions();
//        }
//    }
//
//    private void showImageSourceOptions() {
//        AlertDialog.Builder builder = new AlertDialog.Builder(this);
//        builder.setTitle("Select Image Source")
//                .setItems(new CharSequence[]{"Camera", "Gallery"}, (dialog, which) -> {
//                    if (which == 0) {
//                        openCamera();
//                    } else {
//                        openGallery();
//                    }
//                })
//                .show();
//    }
//
//    private void openGallery() {
//        Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
//        if (galleryIntent.resolveActivity(getPackageManager()) != null) {
//            startActivityForResult(galleryIntent, GALLERY_REQUEST);
//        } else {
//            Toast.makeText(this, "No gallery app available", Toast.LENGTH_LONG).show();
//        }
//    }
//
//    private void openCamera() {
//        File photoFile = null;
//        try {
//            // Create a temporary file for the image to be saved
//            photoFile = File.createTempFile("camera_image", ".jpg", getExternalFilesDir(null));
//            photoURI = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", photoFile);
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//
//        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
//        if (photoFile != null) {
//            // Check if the camera intent is resolved
//            if (cameraIntent.resolveActivity(getPackageManager()) != null) {
//                // Provide the URI and grant permission to the camera app only
//                cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
//                cameraIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
//                cameraIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//
//                // Start the camera activity
//                startActivityForResult(cameraIntent, CAMERA_REQUEST);
//            } else {
//                Toast.makeText(this, "No camera app found to handle this intent", Toast.LENGTH_LONG).show();
//            }
//        } else {
//            Toast.makeText(this, "Failed to create file for camera image", Toast.LENGTH_LONG).show();
//        }
//    }
//
//    @SuppressLint("RestrictedApi")
//    @Override
//    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
//        super.onActivityResult(requestCode, resultCode, data);
//
//        // Check if the result is successful
//        if (resultCode == RESULT_OK) {
//
//            // Handle image capture from the camera
//            if (requestCode == CAMERA_REQUEST && photoURI != null) {
//                texts.setText("Image Name: Camera Image");
//                imageUri = photoURI;  // Store the image URI
//                Log.d("CameraCapture", "Captured image URI: " + photoURI.toString());
//            }
//
//            // Handle image selection from the gallery
//            else if (requestCode == GALLERY_REQUEST && data != null) {
//                Uri selectedImage = data.getData();
//                if (selectedImage != null) {
//                    String imageName = getImageName(selectedImage);
//                    texts.setText("Image Name: " + imageName);
//                    imageUri = selectedImage;  // Store the image URI
//                    Log.d("GalleryImage", "Selected image URI: " + selectedImage.toString());
//                }
//            }
//
//            // Handle the result from the preview activity (after deletion or modification)
//            else if (requestCode == REQUEST_CODE && data != null) {
//                ArrayList<Uri> updatedImageList = data.getParcelableArrayListExtra("updatedImageList");
//                if (updatedImageList != null) {
//                    imageList.clear();
//                    imageList.addAll(updatedImageList);  // Update the image list with the result
//                }
//            }
//        }
//    }
//
//    private String getImageName(Uri uri) {
//        String result = null;
//        String[] projection = {MediaStore.Images.Media.DISPLAY_NAME};
//        Cursor cursor = getContentResolver().query(uri, projection, null, null, null);
//        if (cursor != null) {
//            int nameIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME);
//            cursor.moveToFirst();
//            result = cursor.getString(nameIndex);
//            cursor.close();
//        }
//        return result != null ? result : "Unknown Image";
//    }
//
//    @Override
//    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
//        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
//        if (requestCode == PERMISSION_REQUEST_CODE) {
//            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
//                showImageSourceOptions();
//            } else {
//                Toast.makeText(this, "Permission denied", Toast.LENGTH_LONG).show();
//            }
//        }
//    }
//
//    private void fetchImage() {
//        // Define the URL for the image
//        String url = "http://114.143.151.6:901/WebSalesappApi/api/OnlineQcapi/GetItemDinImage/?stritemno=0931041225";
//
//        // Create a StringRequest to fetch the image data
//        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
//                new Response.Listener<String>() {
//                    @Override
//                    public void onResponse(String response) {
//                        try {
//                            // Decode the Base64 string into a byte array
//                            byte[] decodedString = Base64.decode(response, Base64.DEFAULT);
//                            Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
//
//                            // Set the decoded image to the ImageView
//                            imageViews.setImageBitmap(decodedByte);
//
//                            // Show the ImageView and the Cancel button
//                            imageViews.setVisibility(View.VISIBLE);
//                            cancelImage.setVisibility(View.VISIBLE);
//
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                            Toast.makeText(Screw_Activity.this, "Error decoding image", Toast.LENGTH_SHORT).show();
//                        }
//                    }
//                }, new Response.ErrorListener() {
//            @Override
//            public void onErrorResponse(VolleyError error) {
//                Toast.makeText(Screw_Activity.this, "Error fetching image", Toast.LENGTH_SHORT).show();
//            }
//        });
//
//        // Add the request to the request queue
//        RequestQueue requestQueue = Volley.newRequestQueue(this);
//        requestQueue.add(stringRequest);
//    }
//
//    private boolean validateQtyAndMeasurements() {
//        boolean hasQtyOneOrMore = false;
//
//        // First pass: Check if any row has qty >= 1
//        for (int i = 1; i < tableLayout.getChildCount(); i++) {
//            TableRow row = (TableRow) tableLayout.getChildAt(i);
//            TextView qtyEditText = (TextView) row.getChildAt(5);
//
//            try {
//                int qty = Integer.parseInt(qtyEditText.getText().toString());
//                if (qty >= 1) {
//                    hasQtyOneOrMore = true;
//                    break;
//                }
//            } catch (NumberFormatException e) {
//                // Handle invalid number (shouldn't happen if areAllFieldsFilled passed)
//                Toast.makeText(this, "Invalid quantity in row " + i, Toast.LENGTH_SHORT).show();
//                return false;
//            }
//        }
//
//        // Second pass: Validate based on the qty condition
//        for (int i = 1; i < tableLayout.getChildCount(); i++) {
//            TableRow row = (TableRow) tableLayout.getChildAt(i);
//            TextView actMinEditText = (TextView) row.getChildAt(6);
//            TextView actMaxEditText = (TextView) row.getChildAt(7);
//
//            if (hasQtyOneOrMore) {
//                // All rows must have both actMin and actMax values
//                if (actMinEditText.getText().toString().trim().isEmpty() ||
//                        actMaxEditText.getText().toString().trim().isEmpty()) {
//                    Toast.makeText(this,
//                            "Since some quantity is ≥1, all rows need both measurement values (columns 6 & 7)",
//                            Toast.LENGTH_LONG).show();
//                    return false;
//                }
//            } else {
//                // All rows must have at least actMax value
//                if (actMaxEditText.getText().toString().trim().isEmpty()) {
//                    Toast.makeText(this,
//                            "Since all quantities are <1, all rows need at least the maximum measurement value (column 7)",
//                            Toast.LENGTH_LONG).show();
//                    return false;
//                }
//            }
//        }
//        return true;
//    }
//
//    private void startRefreshingData(String token) {
//        // Create a Handler to run the API call periodically
//        Handler handler = new Handler();
//        Runnable runnable = new Runnable() {
//            @Override
//            public void run() {
//                // Call the fetchDataFromApi2 method to refresh the data
//                fetchDataFromApi2(token);
//                //fetchDataFromApi(token);
//
//                // Schedule the next run after 2 seconds (2000 milliseconds)
//                handler.postDelayed(this, 2000); // 2000 ms = 2 seconds
//            }
//        };
//
//        // Start the first execution of the runnable
//        handler.post(runnable);
//    }
//
////    private void openTimePicker() {
////        String token = getIntent().getStringExtra("TOKEN");
////        Calendar calendar = Calendar.getInstance();
////        int hour = calendar.get(Calendar.HOUR_OF_DAY);
////        int minute = calendar.get(Calendar.MINUTE);
////
////        // Create and show the TimePickerDialog
//
////        TimePickerDialog timePickerDialog = new TimePickerDialog(Screw_Activity.this,
////                new TimePickerDialog.OnTimeSetListener() {
////                    @Override
////                    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
////                        // Format the time as HH:mm
////                        String time = String.format("%02d:%02d", hourOfDay, minute);
////
////                        // Store the selected time in the variable
////                        selectedTime = time;
////
////                        // Set the selected time in the TextView
////                        select_time.setText(selectedTime);
////                        fetchDataFromApi(token);  // Call API with the selected time
////                    }
////                }, hour, minute, true); // Use 24-hour format (true)
////        timePickerDialog.show();
////    }
//
//    private void fetchDataFromApi1(String token) {
//
//        String itemNo = getIntent().getStringExtra("ITEM_NO");
//        String itemDesc = getIntent().getStringExtra("ITEM_DESC");
//        String issueQty = getIntent().getStringExtra("ISSUE_QTY");
//        String jobCardNo = getIntent().getStringExtra("JOB_CARD_NO");
//        String deptid = getIntent().getStringExtra("SELECTED_DEPARTMENT");
//        String specreq = getIntent().getStringExtra("SPECIAL REQUIREMENT");
//
//        // Log the extracted values
//        Log.d("Screw_Activity", "Item No: " + itemNo);
//        Log.d("Screw_Activity", "Item Description: " + itemDesc);
//        Log.d("Screw_Activity", "Issue Quantity: " + issueQty);
//        Log.d("Screw_Activity", "Job Card No: " + jobCardNo);
//
//        // Set only the jobCardNo in work_order_no_box
//        work_order_no_box.setText(jobCardNo);
//        Item_box.setText(itemNo);
//        Item_name_box.setText(itemDesc);
//        special_req.setText(specreq);
//
//        fetchDataFromApi(token);
//
//        String itemno = getIntent().getStringExtra("ITEM_NO");
//
//        // Fetch the forgedEntryId from SharedPreferences
//        // Fetch SharedPreferences
//        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
//
//// Keys based on itemno
//        String forgedEntryIdKey = itemno;
//        String forgedEntryDateKey = itemno + "_date";
//
//// Get stored values
//        String forgedEntryId = sharedPreferences.getString(forgedEntryIdKey, null);
//        String storedDate = sharedPreferences.getString(forgedEntryDateKey, null);
//
//// Get today's date
//        String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
//
//// Check if stored date is from a previous day
//        if (!todayDate.equals(storedDate)) {
//            // Clear old entry
//            SharedPreferences.Editor editor = sharedPreferences.edit();
//            editor.remove(forgedEntryIdKey);
//            editor.remove(forgedEntryDateKey);
//            editor.apply();
//
//            forgedEntryId = null; // Make sure it's treated as new
//            Log.d("SharedPreferences", "Old forgedEntryId cleared for item: " + itemno);
//        } else {
//            Log.d("SharedPreferences", "Fetched forgedEntryId for " + itemno + ": " + forgedEntryId);
//        }
//
//// Clean the forgedEntryId if needed
//        if (forgedEntryId != null && forgedEntryId.startsWith("\"") && forgedEntryId.endsWith("\"")) {
//            forgedEntryId = forgedEntryId.substring(1, forgedEntryId.length() - 1);
//        }
//        forgedEntryId = (forgedEntryId != null) ? forgedEntryId.trim() : null;
//        Log.d("SharedPreferences", "Trimmed forgedEntryId: '" + forgedEntryId + "'");
//
//// Button visibility logic
//        if (forgedEntryId == null || forgedEntryId.isEmpty()) {
//            Log.d("ButtonVisibility", "Showing save button.");
//            save_btn.setVisibility(View.VISIBLE);
//            update_btn.setVisibility(View.GONE);
//        } else {
//            Log.d("ButtonVisibility", "Showing update button.");
//            save_btn.setVisibility(View.GONE);
//            update_btn.setVisibility(View.VISIBLE);
//        }
//
//        String url = ApiConstants.BASE_URL_1 + ApiConstants.scwGETALLDATABYUID + "?struid=" + forgedEntryId;
//
//        // Log the final URL for debugging purposes
//        Log.d("API URL", "Constructed API URL: " + url);
//
//        Log.d("SharedPreferences", "fetching all data: " + url);
//        // Show a loading dialog
//        ProgressDialog progressDialog = new ProgressDialog(this);
//        progressDialog.setMessage("Loading...");
//        progressDialog.show();
//
//        // Create a new Volley RequestQueue
//        RequestQueue requestQueue = Volley.newRequestQueue(this);
//
//        // JsonArrayRequest for first API
//        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
//                new Response.Listener<JSONArray>() {
//                    @Override
//                    public void onResponse(JSONArray response) {
//                        try {
//                            // Check if response contains any data
//                            if (response != null && response.length() > 0) {
//                                // Process the data as needed
//                                JSONObject data = response.getJSONObject(0);  // Get the first item in the array
//
//                                // Fetch required fields
//                                String docNum = data.getString("DOCNUM").trim();
//                                String uid = data.getString("QCFGUID").trim();
//                                String revision = data.getString("REVISION").trim();
//                                String revDate = data.getString("REVDATE").trim();
//                                String machUid = data.getString("MACHUID").trim();
//                                String operatorNm = data.getString("OPERATORNM").trim();
//                                String workOrderNo = data.getString("WORKORDERNO").trim();
//                                String item = data.getString("ITEM").trim();
//                                String qty = data.getString("QTY").trim();
//                                String grade = data.getString("GRADE").trim();
//                                String sznLen = data.getString("SZNLEN").trim();
//                                String marking = data.getString("MARKING").trim();
//                                String heatNo = data.getString("HEATNO").trim();
//                                String standard = data.getString("STANDARD").trim();
//
//                                // Compare jobCardNo and itemNo
//                                if (jobCardNo.equals(workOrderNo) && itemNo.equals(item)) {
//                                    // If they match, populate the UI and proceed with any necessary logic
//                                    certificate_no.setText(docNum);
//                                    entry_no_text.setText(uid);
//                                    rev_no.setText(revision);
//
//                                    revDate = revDate.split("T")[0]; // Extract only the date part
//                                    // rev_date.setText(revDate);
//
//                                    machine_no.setText(machUid);
//                                    operator_name_box.setText(operatorNm);
//                                    work_order_no_box.setText(workOrderNo);
//                                    Item_box.setText(item);
//                                    grade_box.setText(grade);
//                                    heat_no_box.setText(heatNo);
//
//                                    fetchSecondApiData(token);
//
//                                    Log.d("API Response", response.toString());
//                                } else {
//                                    Log.d("API Response", "jobCardNo or itemNo do not match, skipping API data population.");
//                                }
//
//                            } else {
//                                // If response is empty, call the fallback method
//                            }
//                        } catch (JSONException e) {
//                            Log.e("API Error", e.getMessage());
//                            handleError();
//                        } finally {
//                            progressDialog.dismiss();
//                        }
//                    }
//                },
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        Log.e("API Error", error.toString());
//                        progressDialog.dismiss();
//                        handleError();
//                    }
//                }) {
//            @Override
//            public Map<String, String> getHeaders() {
//                // Add Authorization Header
//                Map<String, String> headers = new HashMap<>();
//                headers.put("Authorization", "Bearer " + token);
//                return headers;
//            }
//        };
//
//        // Add the request to the RequestQueue
//        requestQueue.add(request);
//    }
//
//    private void fetchDataFromApi2(String token) {
//
//        String url = ApiConstants.BASE_URL_1 + ApiConstants.GETISO;
//        // Show a loading dialog
////        ProgressDialog progressDialog = new ProgressDialog(this);
////        progressDialog.setMessage("Loading fallback data...");
////        progressDialog.show();
//
//        // Create a new Volley RequestQueue for second API
//        RequestQueue requestQueue = Volley.newRequestQueue(this);
//
//        // JsonArrayRequest for second API
//        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
//                new Response.Listener<JSONArray>() {
//                    @Override
//                    public void onResponse(JSONArray response) {
//                        try {
//                            boolean found = false;  // Flag to check if the required DOCKEY is found
//                            int targetDockey = 4;  // Change this to the DOCKEY you're looking for
//
//                            // Iterate through the response to find the specific DOCKEY
//                            for (int i = 0; i < response.length(); i++) {
//                                JSONObject data = response.getJSONObject(i);
//                                int dockey = data.getInt("DOCKEY");
//
//                                if (dockey == targetDockey) {
//                                    // Once the target DOCKEY is found, extract and set the required data
//                                    String isoDocNum = data.getString("ISODOCNUM").trim();
//                                    String isoRev = data.getString("ISOREV").trim();
//                                    String isoRvdt = data.getString("ISORVDT").trim();
//
//                                    // Set the values into respective fields
//                                    // Set values in the TextViews
//                                    certificate_no.setText(isoDocNum);
//                                    rev_no.setText(isoRev);
//
//                                    // Format the date to yyyy/MM/dd
//                                    //String formattedDate = formatDate(isoRvdt);
//
//                                    isoRvdt = isoRvdt.split("T")[0]; // Extract only the date part
//
//                                    //  rev_date.setText(isoRvdt);
//
//                                    // Log for debugging
//                                    //Log.d("Second API Response", "DOCKEY " + targetDockey + " found: " + data.toString());
//                                    found = true;
//                                    break;  // Exit the loop once the DOCKEY is found
//                                }
//                            }
//
//                            if (!found) {
//                                //Log.d("Second API Response", "DOCKEY " + targetDockey + " not found.");
//                            }
//
//                        } catch (JSONException e) {
//                            Log.e("API Error", e.getMessage());
//                        } finally {
//                            // progressDialog.dismiss();
//                        }
//                    }
//                },
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        Log.e("API Error", error.toString());
//                        // progressDialog.dismiss();
//                        handleError();
//                    }
//                }) {
//            @Override
//            public Map<String, String> getHeaders() {
//                // Add Authorization Header
//                Map<String, String> headers = new HashMap<>();
//                headers.put("Authorization", "Bearer " + token);
//                return headers;
//            }
//        };
//
//        // Add the request to the RequestQueue
//        requestQueue.add(request);
//    }
//
//    private void handleError() {
//        //Toast.makeText(this, "Error occurred while fetching data", Toast.LENGTH_SHORT).show();
//    }
//
//    // Helper method to show AlertDialog with custom message
//    private void showAlertDialog(String title, String message) {
//        AlertDialog.Builder builder = new AlertDialog.Builder(this);
//        builder.setTitle(title)
//                .setMessage(message)
//                .setCancelable(false)
//                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
//                    public void onClick(DialogInterface dialog, int id) {
//                        dialog.dismiss(); // Dismiss the dialog when OK is pressed
//                    }
//                });
//        builder.create().show();
//    }
//
//    private void sendUpdateRequest(ArrayList<Bolt_screw_class> finalList, String token) {
//        // Construct the URL for the update API
//        String updateApiUrl = ApiConstants.BASE_URL_1 + ApiConstants.scwupdateapi + "?intupdtflg=1";
//
//        String certno = certificate_no.getText().toString().trim();
//        String revno = rev_no.getText().toString().trim();
//        // String revdate = rev_date.getText().toString().trim();
//        String machno = machine_no.getText().toString().trim();
//        String opname = operator_name_box.getText().toString().trim();
//        String jobno = work_order_no_box.getText().toString().trim();
//        String itemno = Item_box.getText().toString().trim();
//        // String qtyString = qty_box.getText().toString().trim();  // Treat this as a string, later convert to number
//        String grade = grade_box.getText().toString().trim();
//        // String sile = size_len_box.getText().toString().trim();
//        String mark = marking_box.getText().toString().trim();
//        String heatno = heat_no_box.getText().toString().trim();
//        //String stand = standard_box.getText().toString().trim();
//        String entry_no = entry_no_text.getText().toString().trim();
//        String machinedesc = machine_descs.getText().toString().trim();
//
//        String spid = getIntent().getStringExtra("SPID");
//
////        // Create the payload (body) for the request
//        JSONObject payload = new JSONObject();
//
//        try {
//
//            // Get the current date
//            Date currentDate = new Date();
//
//// Define the date format
//            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
//
//// Format the current date into the desired format
//            String formattedDate = dateFormat.format(currentDate);
//
//// Initialize qty as a placeholder (you can replace this with the actual qtyString you receive)
//            int qty = 0; // Default to 0 in case of errors
//
////            try {
////                // Try parsing as an integer
////                qty = Integer.parseInt(qtyString);
////            } catch (NumberFormatException e) {
////                // If parsing as an integer fails, try parsing as a float
////                try {
////                    qty = (int) Float.parseFloat(qtyString); // Convert float to int
////                } catch (NumberFormatException ex) {
////                    // Handle the case where the string is not a valid number at all
////                    System.out.println("Invalid quantity value: " + qtyString);
////                    ex.printStackTrace();
////                }
////            }
//
//            // Create the root JSON object for the request body
//            // JSONObject payload = new JSONObject();
//
//            // Fetch the forgedEntryId from SharedPreferences
//            SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
//            String forgedEntryId = sharedPreferences.getString(itemno, null);  // Fetch using itemno as key
//
//// Log the fetched forgedEntryId
//            Log.d("SharedPreferences", "Fetched forgedEntryId for " + itemno + ": " + forgedEntryId);
//
//// Clean the forgedEntryId if needed (removing extra quotes)
//            if (forgedEntryId != null && forgedEntryId.startsWith("\"") && forgedEntryId.endsWith("\"")) {
//                forgedEntryId = forgedEntryId.substring(1, forgedEntryId.length() - 1);  // Remove the extra quotes
//            }
//
//// Extract numeric part from forgedEntryId
//            int qcfgId = 0;  // Default value
//            if (forgedEntryId != null && !forgedEntryId.isEmpty()) {
//                // Use regex to extract digits
//                String numberPart = forgedEntryId.replaceAll("[^0-9]", "");  // Removes everything except digits
//
//                try {
//                    qcfgId = Integer.parseInt(numberPart);  // Convert to integer
//                } catch (NumberFormatException e) {
//                    Log.e("SharedPreferences", "Error parsing QCFGID: " + e.getMessage());
//                }
//            }
//
//// Add to payload
//            payload.put("QCFGID", qcfgId);
//            payload.put("QCFGUID", entry_no);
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
//
//            // Adding the main fields
////            payload.put("QCFGID", 1);  // For existing records, QCFGID is 1
////            payload.put("QCFGUID", "BSFG/00000015");
////            payload.put("DOCNUM", "F/QA/8.6/04");
////            payload.put("REVISION", "00");
////            payload.put("REVDATE", "2024-03-01");
////            payload.put("MACHUID", "1MDWP01");
////            payload.put("MACHDESC", "TER POLISH DRUM");
////            payload.put("OPERATORNM", "Mahesh Jha");
////            payload.put("WORKORDERNO", "PJD/02698-01-01");
////            payload.put("ITEM", "S02402001440");
////            payload.put("QTY", 10);
////            payload.put("GRADE", "304");
////            payload.put("SZNLEN", "M4X50");
////            payload.put("MARKING", "APL A2-70");
////            payload.put("HEATNO", "434LAJ352B");
////            payload.put("STANDARD", "7985");
////            payload.put("DRAWINGIMG", JSONObject.NULL);  // Null value for drawing image
////            payload.put("INSPBY", "Mahesh Gupta");
////            payload.put("REVIEWEDBY", "Mukesh Chauhaun");
////            payload.put("CREATEDBY", "APL Group");
////            payload.put("CREATEDDATE", "2025-02-06");
//
//            // Add the final list (merged records) as BLTSCRWFG_DTL1
//            //JSONArray bltScrwfgDtl1 = new JSONArray();
//
//// Log existingRowsList to check SRNO values
//// Step 1: Log existing rows and find the highest SRNO in existingRowsList
//            Log.d("Existing Rows", "Logging existing rows:");
//            int highestSrNo = 0;  // Default if no existing rows
//            if (!existingRowsList.isEmpty()) {
//                for (Bolt_screw_class existingRow : existingRowsList) {
//                    Log.d("Existing Row", "SRNO: " + existingRow.getSrNo());  // Log each existing SRNO
//                    if (existingRow.getSrNo() > highestSrNo) {
//                        highestSrNo = existingRow.getSrNo();  // Find the highest SRNO
//                    }
//                }
//            }
//
//// Log the highest SRNO found
//            Log.d("Highest SRNO in Existing", "Highest SRNO: " + highestSrNo);
//
//// Step 2: Start the counter for new rows (SRNO starts from highestSrNo + 1)
//            int srNoCounter = highestSrNo + 1;  // Incrementing from the highest SRNO
//
//            JSONArray bltScrwfgDtl1 = new JSONArray();
//
//            for (int i = 0; i < finalList.size(); i++) {
//                Bolt_screw_class boltScrew = finalList.get(i);
//
//                // Only include the row if it's not in existingRowsList
//                boolean isExisting = false;
//                for (Bolt_screw_class existingRow : existingRowsList) {
//                    if (boltScrew.getSrNo() == existingRow.getSrNo()) {
//                        isExisting = true;  // This row already exists in the existing rows
//                        break;
//                    }
//                }
//
//                // If this row is new (not in existingRowsList), add it to the payload
//                if (!isExisting) {
//                    JSONObject item = new JSONObject();
//                    item.put("SRNO", srNoCounter++);  // Increment SRNO for each new row
//                    item.put("TASKID", boltScrew.getTaskid());
//                    item.put("TASKDESC", boltScrew.getTaskdesc());
//                    item.put("MINVAL", boltScrew.getK_min());
//                    item.put("MAXVAL", boltScrew.getK_max());
//                    item.put("ACTMINVAL", boltScrew.getAct_max1());
//                    item.put("ACTMAXVAL", boltScrew.getAct_max2());
//                    item.put("TIME", boltScrew.getTime_box());
//                    item.put("REMARK", boltScrew.getRemark_box());
//                    item.put("QTY", boltScrew.getQty());
//                    item.put("QCFGID", -111);  // Placeholder, check if this needs to be replaced
//
//                    // Log the new row before adding it to the array
//                    Log.d("New Payload", item.toString());  // Log the new row
//                    bltScrwfgDtl1.put(item);
//                }
//            }
//
//// Add the filtered list to the payload
//            payload.put("SCRWFG_DTL1", bltScrwfgDtl1);
//
//            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
//            String currentTime = sdf.format(new Date());
//
//            // Add images to the BLTSCRWFG_DTL2 array
//            JSONArray imagesArray = new JSONArray();
//
//            if (imageList != null && !imageList.isEmpty()) {
//                for (Uri imageUri : imageList) {
//                    JSONObject imageObject = new JSONObject();
//                    imageObject.put("QCFGID", -111);
//                    imageObject.put("SRNO", getImageSrNo());
//                    imageObject.put("IMGID", 1);  // Assuming 1 for now, but you can dynamically change this
//                    imageObject.put("SAMPIMG", convertImageToByteArray(imageUri));  // Convert image to Base64 and add it
//                    imageObject.put("TIME", currentTime);  // Convert image to Base64 and add it
//                    imagesArray.put(imageObject);
//                }
//            } else{
//                // Adding default image object when no images are present
//                JSONObject imageObject = new JSONObject();
//                imageObject.put("QCFGID", -111);
//                imageObject.put("SRNO", -111);
//                imageObject.put("IMGID", -111);
//                imageObject.put("SAMPIMG", JSONObject.NULL);  // Explicitly using JSONObject.NULL instead of null
//                imageObject.put("TIME", -111);  // Explicitly using JSONObject.NULL instead of null
//                imagesArray.put(imageObject);
//            }
//
//            payload.put("SCRWFG_DTL2", imagesArray);
//
//        } catch (JSONException e) {
//            e.printStackTrace();
//            Log.e("JSONException", "Error creating JSON payload: " + e.getMessage());
//            showAlertDialog("Error", "Error creating JSON payload: " + e.getMessage());
//        }
//
//        // Log the payload that is being sent
//        Log.d("Request Update Payload", payload.toString());
//
//        // Send the request with the payload using StringRequest
//        StringRequest updateRequest = new StringRequest(Request.Method.POST, updateApiUrl,
//                new Response.Listener<String>() {
//                    @Override
//                    public void onResponse(String response) {
//                        // Log the raw response to see if it's a valid response
//                        Log.d("Raw Response", response);
//
//                        // Check if the response is null or empty
//                        if (response != null && !response.trim().isEmpty()) {
//                            try {
//                                // Check if the response starts with a valid JSON format (e.g., {"status": ...})
//                                if (response.trim().startsWith("{")) {
//                                    // Try to parse the response into a JSON object
//                                    JSONObject responseObject = new JSONObject(response);
//                                    Log.d("Response JSON", responseObject.toString());
//
//                                    // Further processing of the response
//                                    String responseStatus = responseObject.optString("status", "unknown");
//                                    String message = responseObject.optString("message", "No message provided");
//
//                                    String deptid = getIntent().getStringExtra("SELECTED_DEPARTMENT");
//
//                                    JSONObject jsonResponse = new JSONObject(response);
//                                    if (jsonResponse.has("DOCKEY")) {
//                                        int dockey = jsonResponse.getInt("DOCKEY");
//
//                                        if ("success".equalsIgnoreCase(responseStatus)) {
//                                            Log.d("Update Status", "Update Successful");
//                                            showAlertDialog("Success", message);  // Success message from response
//                                            Intent i = new Intent(Screw_Activity.this, QCMainActivity.class);
//                                            i.putExtra("TOKEN", token);
//                                            i.putExtra("SPID", spid);
//                                            i.putExtra("DOCKEY", dockey);  // Pass dockey (integer) to the next activity
//                                            i.putExtra("SELECTED_DEPARTMENT", deptid);
//                                            startActivity(i);
//                                        }
//                                    } else {
//                                        Log.e("Update Status", "Update Failed");
//                                        showAlertDialog("Error", "Update Failed: " + message);
//                                    }
//                                } else {
//                                    // If the response isn't in JSON format, log and show an error
//                                    Log.e("Response Format", "Invalid response format: " + response);
//                                    showAlertDialog("Error", "Invalid response format: " + response);
//                                }
//                            } catch (JSONException e) {
//                                Log.e("JSONException", "Error parsing response: " + e.getMessage());
//                                showAlertDialog("Error", "Error parsing response: " + e.getMessage());
//                            }
//                        } else {
//                            // Handle empty or null response
//                            Log.e("Update Response", "Received empty or null response");
//                            showAlertDialog("Error", "Received empty response");
//                        }
//                    }
//                },
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        String errorMessage = error.getMessage();
//                        if (errorMessage == null) {
//                            errorMessage = "Unknown error occurred";  // Default error message
//                        }
//                        Log.e("Update Error", errorMessage);
//                        showAlertDialog("Error", "Failed to update: " + errorMessage);
//                    }
//                }) {
//            @Override
//            public Map<String, String> getHeaders() {
//                Map<String, String> headers = new HashMap<>();
//                headers.put("Authorization", "Bearer " + token);  // Use your actual token
//                headers.put("Content-Type", "application/json");
//                return headers;
//            }
//
//            @Override
//            public byte[] getBody() {
//                // Convert payload to byte array for the request body
//                return payload.toString().getBytes();
//            }
//        };
//
//        int socketTimeout = 600000;  // 30 seconds
//        RetryPolicy retryPolicy = new DefaultRetryPolicy(
//                socketTimeout,  // Timeout in milliseconds
//                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,  // Maximum number of retries
//                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);  // Backoff multiplier
//
//        updateRequest.setRetryPolicy(retryPolicy);
//
//        // Add the request to the Volley queue
//        Volley.newRequestQueue(this).add(updateRequest);
//    }
//
//    private int getImageSrNo() {
//        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
//
//        // Get the current date in yyyy-MM-dd format
//        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
//        String currentDate = dateFormat.format(new Date());
//
//        // Get the saved date and SRNO
//        String savedDate = sharedPreferences.getString("lastUploadDate", "");
//        int srNo = sharedPreferences.getInt("srNo", 1); // Default to 1 if SRNO doesn't exist
//
//        // If the current date is different from the saved date, reset SRNO to 1
//        if (!currentDate.equals(savedDate)) {
//            srNo = 1; // Reset to 1 for a new day
//        }
//
//        // Save the current date and updated SRNO
//        SharedPreferences.Editor editor = sharedPreferences.edit();
//        editor.putString("lastUploadDate", currentDate);
//        editor.putInt("srNo", srNo + 1); // Increment SRNO for the next image
//        editor.apply();
//
//        return srNo; // Return the current SRNO
//    }
//
//    private void NewEntryAPI(String token) {
//
//        String certno = certificate_no.getText().toString().trim();
//        String revno = rev_no.getText().toString().trim();
//        // String revdate = rev_date.getText().toString().trim();
//        String machno = machine_no.getText().toString().trim();
//        String opname = operator_name_box.getText().toString().trim();
//        String jobno = work_order_no_box.getText().toString().trim();
//        String itemno = Item_box.getText().toString().trim();
//        //   String qtyString = qty_box.getText().toString().trim();  // Treat this as a string, later convert to number
//        String grade = grade_box.getText().toString().trim();
//        //  String sile = size_len_box.getText().toString().trim();
//        String mark = marking_box.getText().toString().trim();
//        String heatno = heat_no_box.getText().toString().trim();
//        // String stand = standard_box.getText().toString().trim();
//
//        String spid = getIntent().getStringExtra("SPID");
//        Log.d("DEBUG", "spid value = " + spid);
//        ArrayList<Uri> imageList = getImageList();  // Implement a method that returns the image list
//
//        try {
//
//            Date currentDate = new Date();
//
//            // Define the date format
//            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
//
//            // Format the current date into the desired format
//            String formattedDate = dateFormat.format(currentDate);
//            // int qty = Integer.parseInt(qtyString);  // If qty is integer
//
//            // Create the root JSON object for the request body
//            JSONObject requestBody = new JSONObject();
//
//            requestBody.put("QCFGID", -111);
//            requestBody.put("QCFGUID", "NEWENTRY");
//            requestBody.put("DOCNUM", certno);
//            requestBody.put("REVISION", revno);
//            requestBody.put("REVDATE", "2024-03-01");
////                requestBody.put("MACHUID", selectedMachineNo);
////                requestBody.put("MACHDESC", selectedMachineDesc);
//            requestBody.put("MACHUID", "1MDWP01");
//            requestBody.put("MACHDESC", "TER POLISH DRUM");
//            requestBody.put("OPERATORNM",opname);
//            requestBody.put("WORKORDERNO", jobno);
//            requestBody.put("ITEM", itemno);
//            requestBody.put("QTY", "123");
//            requestBody.put("GRADE", grade);
//            requestBody.put("SZNLEN","len");
//            requestBody.put("MARKING", mark);
//            requestBody.put("HEATNO", heatno);
//            requestBody.put("STANDARD","stndrd");
//            requestBody.put("DRAWINGIMG", JSONObject.NULL);
//            requestBody.put("INSPBY", "Mahesh Gupta");
//            requestBody.put("REVIEWEDBY", "Mukesh Chauhaun");
//            requestBody.put("CREATEDBY", spid);
//            requestBody.put("CREATEDDATE", formattedDate);
//
//            // Static fields
////                requestBody.put("QCFGID", -111);
////                requestBody.put("QCFGUID", "NEWENTRY");
////                requestBody.put("DOCNUM", "F/QA/8.6/04");
////                requestBody.put("REVISION", "00");
////                requestBody.put("REVDATE", "2024-03-01");
////                requestBody.put("MACHUID", "1MDWP01");
////                requestBody.put("MACHDESC", "TER POLISH DRUM");
////                requestBody.put("OPERATORNM", "Mahesh Jha");
////                requestBody.put("WORKORDERNO", "PJD/02698-01-01");
////                requestBody.put("ITEM", "S02402001440");
////                requestBody.put("QTY", 10);
////                requestBody.put("GRADE", "304");
////                requestBody.put("SZNLEN", "M4X50");
////                requestBody.put("MARKING", "APL A2-70");
////                requestBody.put("HEATNO", "434LAJ352B");
////                requestBody.put("STANDARD", "7985");
////                requestBody.put("DRAWINGIMG", JSONObject.NULL);
////                requestBody.put("INSPBY", "Mahesh Gupta");
////                requestBody.put("REVIEWEDBY", "Mukesh Chauhaun");
////                requestBody.put("CREATEDBY", "APL Group");
////                requestBody.put("CREATEDDATE", "2025-02-12");
//
//            // Create the BLTSCRWFG_DTL1 array
//            JSONArray detailsArray = new JSONArray();
//            for (Bolt_screw_class item : finalList) {
//                JSONObject detailObject = new JSONObject();
//                detailObject.put("QCFGID", -111);
//                detailObject.put("SRNO", item.getSrNo());
//                detailObject.put("TASKID", item.getTaskid());
//                detailObject.put("TASKDESC", item.getTaskdesc());
//                detailObject.put("MINVAL", item.getK_min());
//                detailObject.put("MAXVAL", item.getK_max());
//                detailObject.put("ACTMINVAL",item.getAct_max1());
//                detailObject.put("ACTMAXVAL", item.getAct_max2());
//                detailObject.put("TIME", item.getTime_box());
//                detailObject.put("REMARK", item.getRemark_box());
//                detailObject.put("QTY", item.getQty());
//
//                detailsArray.put(detailObject); // Add each row to the array
//            }
//
//            // Add the details array to the main request body
//            requestBody.put("SCRWFG_DTL1", detailsArray);
//
//            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
//            String currentTime = sdf.format(new Date());
//
//            // Add images to the BLTSCRWFG_DTL2 array
//            JSONArray imagesArray = new JSONArray();
//
//            if (imageList != null && !imageList.isEmpty()) {
//                for (Uri imageUri : imageList) {
//                    JSONObject imageObject = new JSONObject();
//                    imageObject.put("QCFGID", -111);
//                    imageObject.put("SRNO", getImageSrNo());
//                    imageObject.put("IMGID", 1);  // Assuming 1 for now, but you can dynamically change this
//                    imageObject.put("SAMPIMG", convertImageToByteArray(imageUri));  // Convert image to Base64 and add it
//                    imageObject.put("TIME", currentTime);  // Convert image to Base64 and add it
//                    imagesArray.put(imageObject);
//                }
//            } else{
//                // Adding default image object when no images are present
//                JSONObject imageObject = new JSONObject();
//                imageObject.put("QCFGID", -111);
//                imageObject.put("SRNO", -111);
//                imageObject.put("IMGID", -111);
//                imageObject.put("SAMPIMG", JSONObject.NULL);  // Explicitly using JSONObject.NULL instead of null
//                imageObject.put("TIME", -111);  // Explicitly using JSONObject.NULL instead of null
//                imagesArray.put(imageObject);
//            }
//
//            requestBody.put("SCRWFG_DTL2", imagesArray);
//
//            // Log the request body
//            Log.d("API Request Body", requestBody.toString());
//
//            // Define the token (replace with your actual token)
//            //  String token = "cA8wXTXCqSWb4qeTbRtE1L4dZuBC2uXMA35ssDCcSyUYbV48QBYbDcx-TbwI3UM-ny1LV_RZrFlvtxCh9FQcx12lz6n3gk1JH3vFJ2uTsKAqW6EGMVacPK4Jz1G6ZZICyHYIaBfRPw6jQJoNQyYoMM7CZHAsk9hKQ8IdJNjyI0CczTVqPcfPgzWkMrhKxDU4tIIsUsg3fejbozl2DidoSKIxoGkjQih8kCSFZa_K-m8o3vCyXGNNNUlQ-UvPMyMfwAMHLcKuQNR8o_VQHjkdeEhw8_nNAeLu1EHgQU_VJWkXM2lkYp8BO1EhHmI3NLEZkGTD-w4CsBmI4GHL8MvY_A";
//
//            // Create the StringRequest for the POST request (instead of JsonObjectRequest)
//            StringRequest stringRequest = new StringRequest(Request.Method.POST, ApiConstants.BASE_URL_1 + ApiConstants.scwpostnewentry,
//                    new Response.Listener<String>() {
//                        @Override
//                        public void onResponse(String response) {
//                            progressBar.setVisibility(View.GONE);
//                            save_btn.setVisibility(View.VISIBLE);
//                            Log.d("API Response", response);
//
//                            if (response != null && !response.isEmpty()) {
//                                try {
//                                    // Check if the response contains the success message
//                                    if (response.contains("Screw Forging Entry Successfully Saved")) {
//                                        // Extract the forgedEntryId part after the colon
//                                        String[] parts = response.split(":");
//
//                                        if (parts.length > 1) {
//                                            forgedEntryId = parts[1].trim();
//                                            forgedEntryId = forgedEntryId.replaceAll("^\"|\"$", "").trim();
//
//                                            if (forgedEntryId.contains(" ")) {
//                                                forgedEntryId = forgedEntryId.substring(0, forgedEntryId.indexOf(" ")).trim();
//                                            }
//
//                                            Log.d("Extracted forgedEntryId", forgedEntryId);
//
//                                            // Save to SharedPreferences
//                                            SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
//                                            SharedPreferences.Editor editor = sharedPreferences.edit();
//
//                                            // Get today's date
//                                            String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
//
//                                            editor.putString(itemno, forgedEntryId); // Store the ID
//                                            editor.putString(itemno + "_date", todayDate); // 🟢 Store today's date!
//                                            editor.apply();
//
//                                            Log.d("SharedPreferences", "forgedEntryId saved: " + forgedEntryId);
//                                            Log.d("SharedPreferences", "Stored date: " + todayDate);
//
//                                            // Proceed with the rest of your logic (navigate to the next activity)
//                                            String deptid = getIntent().getStringExtra("SELECTED_DEPARTMENT");
//
//
//                                            JSONObject jsonResponse = new JSONObject(response);
//                                            if (jsonResponse.has("DOCKEY")) {
//                                                int dockey = jsonResponse.getInt("DOCKEY");
//
//                                                // Since the response is not a JSON, we can skip parsing it as JSON.
//                                                // Proceed directly with the next activity navigation
//                                                Intent nextIntent = new Intent(Screw_Activity.this, Screw_Submitted_Act.class);
//                                                nextIntent.putExtra("forgedEntryId", forgedEntryId);
//                                                nextIntent.putExtra("TOKEN", token);
//                                                nextIntent.putExtra("SPID", spid);
//                                                nextIntent.putExtra("DOCKEY", dockey);
//                                                nextIntent.putExtra("SELECTED_DEPARTMENT", deptid);  // Pass deptid to the next activity
//                                                startActivity(nextIntent);
//                                            }
//                                        }
//                                    }
//
//                                } catch (Exception e) {
//                                    progressBar.setVisibility(View.GONE);
//                                    save_btn.setVisibility(View.VISIBLE);
//                                    Log.e("API Response Error", "Error handling response: " + e.getMessage());
//
//                                    // Show an alert if parsing fails
//                                    new AlertDialog.Builder(Screw_Activity.this)
//                                            .setTitle("Error")
//                                            .setMessage("Error parsing response.")
//                                            .setPositiveButton("OK", null)
//                                            .show();
//                                }
//                            } else {
//                                progressBar.setVisibility(View.GONE);
//                                save_btn.setVisibility(View.VISIBLE);
//                                // Handle empty response
//                                new AlertDialog.Builder(Screw_Activity.this)
//                                        .setTitle("Error")
//                                        .setMessage("Received an empty response.")
//                                        .setPositiveButton("OK", null)
//                                        .show();
//                            }
//                        }
//
//                    },
//                    new Response.ErrorListener() {
//                        @Override
//                        public void onErrorResponse(VolleyError error) {
//                            progressBar.setVisibility(View.GONE);
//                            save_btn.setVisibility(View.VISIBLE);
//                            if (error.networkResponse != null) {
//                                String errorDetails = new String(error.networkResponse.data);
//                                Log.e("API Error Details", "Response code: " + error.networkResponse.statusCode + ", Details: " + errorDetails);
//                            } else {
//                                Log.e("API Error", "Error: " + error.getMessage());
//                            }
//                            error.printStackTrace();  // Logs the full stack trace for better debugging
//
//                            // Show error dialog box
//                            new AlertDialog.Builder(Screw_Activity.this)
//                                    .setTitle("API Request Failed")
//                                    .setMessage("Error: " + error.getMessage())
//                                    .setPositiveButton("OK", null)
//                                    .show();
//                        }
//                    }) {
//
//                @Override
//                public byte[] getBody() throws AuthFailureError {
//                    return requestBody.toString().getBytes(StandardCharsets.UTF_8);
//                }
//
//                @Override
//                public Map<String, String> getHeaders() throws AuthFailureError {
//                    Map<String, String> headers = new HashMap<>();
//
//                    // Check if token is not null and not empty
//                    if (token != null && !token.trim().isEmpty()) {
//                        String trimmedToken = token.trim();  // Trim spaces
//
//                        if (trimmedToken.startsWith("\"") && trimmedToken.endsWith("\"")) {
//                            trimmedToken = trimmedToken.substring(1, trimmedToken.length() - 1);  // Remove surrounding quotes
//                        }
//
//                        // Add the Authorization header with Bearer token
//                        headers.put("Authorization", "Bearer " + trimmedToken);
//                        Log.d("makeApiRequest", "Using Token: " + trimmedToken);
//                    } else {
//                        Log.w("makeApiRequest", "Token is null or empty.");
//                    }
//
//                    // Add content type header for JSON request
//                    headers.put("Content-Type", "application/json");
//                    return headers;
//                }
//            };
//
//            int socketTimeout = 8000000;  // seconds
//            RetryPolicy retryPolicy = new DefaultRetryPolicy(
//                    socketTimeout,  // Timeout in milliseconds
//                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,  // Maximum number of retries
//                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);  // Backoff multiplier
//
//            stringRequest.setRetryPolicy(retryPolicy);
//
//// Add the request to the Volley request queue
//            Volley.newRequestQueue(this).add(stringRequest);
//
//        } catch (Exception e) {
//            progressBar.setVisibility(View.GONE);
//            save_btn.setVisibility(View.VISIBLE);
//            e.printStackTrace();
//            Toast.makeText(Screw_Activity.this, "Error preparing the request", Toast.LENGTH_SHORT).show();
//        }
//    }
//
//    // Convert image URI to Base64 encoded string
//    private JSONArray convertImageToByteArray(Uri imageUri) {
//        JSONArray byteArrayJson = new JSONArray();  // To store the byte values as integers
//        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
//
//        try {
//            // Open the input stream for the image URI
//            InputStream inputStream = getContentResolver().openInputStream(imageUri);
//            if (inputStream != null) {
//                // Decode the image from the input stream to Bitmap
//                Bitmap originalBitmap = BitmapFactory.decodeStream(inputStream);
//
//                // Optionally, resize the image if it's too large (adjust the width and height as necessary)
//                int maxWidth = 1024;  // Maximum width (can adjust based on your needs)
//                int maxHeight = 1024;  // Maximum height (can adjust based on your needs)
//                Bitmap resizedBitmap = resizeBitmap(originalBitmap, maxWidth, maxHeight);
//
//                // Start with a quality of 100 and reduce it until the file size is <= 20 KB
//                int quality = 100;
//                int maxSize = 20 * 1024;  // 20 KB in bytes
//
//                while (true) {
//                    // Clear the previous ByteArrayOutputStream
//                    byteArrayOutputStream.reset();
//
//                    // Compress the Bitmap to JPEG format with current quality
//                    resizedBitmap.compress(Bitmap.CompressFormat.JPEG, quality, byteArrayOutputStream);
//
//                    // Check the current size of the image
//                    byte[] byteArray = byteArrayOutputStream.toByteArray();
//                    if (byteArray.length <= maxSize) {
//                        // If the compressed image is <= 20 KB, break out of the loop
//                        break;
//                    } else {
//                        // Otherwise, reduce the quality and try again
//                        quality -= 10;  // Decrease quality by 10
//                        if (quality <= 10) {
//                            break;  // Prevent quality from going below 10 to avoid excessive degradation
//                        }
//                    }
//                }
//
//                // Get the final byte array from the ByteArrayOutputStream
//                byte[] byteArray = byteArrayOutputStream.toByteArray();
//
//                // Convert each byte into an integer (absolute value) and add to the JSONArray
//                for (byte b : byteArray) {
//                    byteArrayJson.put(Math.abs((int) b));  // Convert each byte to absolute integer and put it in the JSONArray
//                }
//            }
//        } catch (FileNotFoundException e) {
//            e.printStackTrace();
//        }
//
//        return byteArrayJson;  // Return the JSONArray containing byte values as integers (absolute)
//    }
//
//    // Optional: Resize the Bitmap to fit within a maximum width and height
//    private Bitmap resizeBitmap(Bitmap originalBitmap, int maxWidth, int maxHeight) {
//        int originalWidth = originalBitmap.getWidth();
//        int originalHeight = originalBitmap.getHeight();
//
//        // Calculate the scaling factors for width and height
//        float scaleWidth = ((float) maxWidth) / originalWidth;
//        float scaleHeight = ((float) maxHeight) / originalHeight;
//
//        // Use the smaller scale factor to maintain aspect ratio
//        float scaleFactor = Math.min(scaleWidth, scaleHeight);
//
//        // Calculate the new dimensions of the bitmap
//        int newWidth = (int) (originalWidth * scaleFactor);
//        int newHeight = (int) (originalHeight * scaleFactor);
//
//        // Create a scaled bitmap using the new dimensions
//        return Bitmap.createScaledBitmap(originalBitmap, newWidth, newHeight, true);
//    }
//
//    // Method to check if all required fields are filled
//    private boolean areAllFieldsFilled() {
//        for (int i = 1; i < tableLayout.getChildCount(); i++) {  // Start from index 1 to skip the header row
//            TableRow row = (TableRow) tableLayout.getChildAt(i);
//
//            // Get the EditText views for ActMin, ActMax, and Remark fields
//            // TextView actMinEditText = (TextView) row.getChildAt(5);  // ActMin input field
//            TextView actMaxEditText = (TextView) row.getChildAt(6);  // ActMax input field
//            TextView remarkEditText = (TextView) row.getChildAt(7);  // Remark input field
//
//            // Check if any of these fields are empty
//            if (actMaxEditText.getText().toString().trim().isEmpty() ||
//                    remarkEditText.getText().toString().trim().isEmpty()) {
//                return false;  // Return false if any field is empty
//            }
//        }
//        return true;  // Return true if all fields are filled
//    }
//
//    private void fetchSecondApiData(String token) {
//        Date currentDate = new Date();
//        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
//        String formattedDate = dateFormat.format(currentDate);
//
//        String jobno = work_order_no_box.getText().toString().trim();
//        String itemno = Item_box.getText().toString().trim();
//
//        String secondApiUrl = ApiConstants.BASE_URL_1 + ApiConstants.scwgetqcdata +
//                "?decentrydt=" + formattedDate + "&strjbno=" + jobno + "&stritemno=" + itemno;
//        Log.d("API URL", "fetching details already of table: " + secondApiUrl);  // Debug the URL
//
//        JsonArrayRequest secondApiRequest = new JsonArrayRequest(Request.Method.GET, secondApiUrl, null,
//                new Response.Listener<JSONArray>() {
//                    @Override
//                    public void onResponse(JSONArray response) {
//                        try {
//                            Log.d("Second API Response", "Response valid: " + response.toString());
//
//                            for (int i = 0; i < response.length(); i++) {
//                                JSONObject data = response.getJSONObject(i);
//
//                                int srNo = globalSrNoCounter++;
//                                String taskId = data.getString("TASKID").trim();
//                                String taskDesc = data.getString("TASKDESC").trim();
//
//                                double minVal = Double.parseDouble(data.getString("MINVAL").trim());
//                                double maxVal = Double.parseDouble(data.getString("MAXVAL").trim());
//                                String qty = data.getString("QTYDTL").trim();
//                                double actMinVal = Double.parseDouble(data.getString("ACTMINVAL").trim());
//                                double actMaxVal = Double.parseDouble(data.getString("ACTMAXVAL").trim());
//
//                                DecimalFormat decimalFormat = new DecimalFormat("0.00");
//                                BigDecimal formattedMinVal = new BigDecimal(decimalFormat.format(minVal)).setScale(2, RoundingMode.HALF_UP);
//                                BigDecimal formattedMaxVal = new BigDecimal(decimalFormat.format(maxVal)).setScale(2, RoundingMode.HALF_UP);
//                                BigDecimal formattedActMinVal1 = new BigDecimal(decimalFormat.format(actMinVal)).setScale(2, RoundingMode.HALF_UP);
//                                BigDecimal formattedActMaxVal2 = new BigDecimal(decimalFormat.format(actMaxVal)).setScale(2, RoundingMode.HALF_UP);
//
//                                String remark = data.getString("REMARK").trim();
//                                String time = data.getString("TIME").trim();
//                                // Log the existing rows to verify the data
//                                Log.d("Existing Rows", "Existing row SRNO: " + srNo);
//
//                                runOnUiThread(() -> addRowNonEditable(srNo, taskId, taskDesc, formattedMinVal, formattedMaxVal, qty,formattedActMinVal1, formattedActMaxVal2,remark, time));
//
//                                Bolt_screw_class boltScrew = new Bolt_screw_class(
//                                        srNo,
//                                        taskId,
//                                        taskDesc,
//                                        formattedMinVal,
//                                        formattedMaxVal,
//                                        formattedActMinVal1, // This is now act_max1
//                                        formattedActMaxVal2,    // Default value for act_max2 (or provide your actual value)
//                                        remark,
//                                        time,
//                                        qty               // Default quantity (or provide your actual value)
//                                );                                existingRowsList.add(boltScrew);
//                            }
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                            Toast.makeText(Screw_Activity.this, "Error parsing second API data", Toast.LENGTH_SHORT).show();
//                        }
//                    }
//                },
//                error -> {
//                    Log.e("Second API Request Error", "Error: " + error.getMessage());
//                    Toast.makeText(Screw_Activity.this, "Second API Request failed", Toast.LENGTH_SHORT).show();
//                }) {
//            @Override
//            public Map<String, String> getHeaders() {
//                Map<String, String> headers = new HashMap<>();
//                headers.put("Authorization", "Bearer " + token);
//                return headers;
//            }
//        };
//
//        secondApiRequest.setRetryPolicy(new DefaultRetryPolicy(
//                60000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
//
//        Volley.newRequestQueue(this).add(secondApiRequest);
//    }
//
//    private void addRowNonEditable(int srNo, String taskId, String taskDesc, BigDecimal kMin, BigDecimal kMax, String qty,BigDecimal actMax1,BigDecimal actMax2, String remark, String time) {
//
//        TableRow dataRow = new TableRow(this);
//        dataRow.setLayoutParams(new TableLayout.LayoutParams(
//                TableLayout.LayoutParams.MATCH_PARENT, TableLayout.LayoutParams.WRAP_CONTENT));
//
//        addTextViewToRow(dataRow, String.valueOf(srNo));
//        addTextViewToRow(dataRow, taskId);
//        addTextViewToRow(dataRow, taskDesc);
//        addTextViewToRow(dataRow, kMin.toString());
//        addTextViewToRow(dataRow, kMax.toString());
//        addTextViewToRow(dataRow, qty);
//        addTextViewToRow(dataRow, actMax1.toString());
//        addTextViewToRow(dataRow, actMax2.toString());
//        addTextViewToRow(dataRow, remark);
//        addTextViewToRow(dataRow, time);
//
//        tableLayout.addView(dataRow);
//    }
//
//    private void fetchDataFromApi(String token) {
//        TextView selectTimeTextView = findViewById(R.id.select_time);
//        String selectedTime = selectTimeTextView.getText().toString().trim();
//
//        if (selectedTime.isEmpty()) {
//            // Show alert if select_time is empty
//            new AlertDialog.Builder(Screw_Activity.this)
//                    .setTitle("Time Not Selected")
//                    .setMessage("Please select a time for getting a new entry table.")
//                    .setPositiveButton("OK", null)
//                    .show();
//            return;  // Exit the method early
//        }
//
//        String itemno = Item_box.getText().toString().trim();
//        String apiUrl = ApiConstants.BASE_URL_1 + ApiConstants.getitemdin + "?stritemno=" + itemno;
//        Log.d("API URL", "Fetching details by item no: " + apiUrl);  // Debug the URL
//
//        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, apiUrl, null,
//                new Response.Listener<JSONArray>() {
//                    @Override
//                    public void onResponse(JSONArray response) {
//                        try {
//                            Log.d("API Response", "Response: " + response.toString());
//
//                            if (response.length() == 0) {
//                                new AlertDialog.Builder(Screw_Activity.this)
//                                        .setTitle("No Data Found")
//                                        .setMessage("No observations found for the selected item.")
//                                        .setPositiveButton("OK", null)
//                                        .show();
//                                return;
//                            }
//
//                            for (int i = 0; i < response.length(); i++) {
//                                JSONObject data = response.getJSONObject(i);
//                                int srNo = globalSrNoCounter++;
//
//                                String mainDesc = data.getString("mainDesc").trim();
//                                String taskDesc = data.getString("TaskDesc").trim();
//
//                                DecimalFormat decimalFormat = new DecimalFormat("0.00");
//                                double itemValue = Double.parseDouble(data.getString("ItemValue").trim());
//                                double itemValue1 = Double.parseDouble(data.getString("ItemValue1").trim());
//
//                                BigDecimal formattedItemValue = new BigDecimal(decimalFormat.format(itemValue))
//                                        .setScale(2, BigDecimal.ROUND_HALF_UP);
//                                BigDecimal formattedItemValue1 = new BigDecimal(decimalFormat.format(itemValue1))
//                                        .setScale(2, BigDecimal.ROUND_HALF_UP);
//
//                                int currentRowCount = existingRowsList.size();
//                                int qcfgId = (i < currentRowCount) ? 1 : -111;
//
//                                addRow(srNo, mainDesc, taskDesc,
//                                        formattedItemValue,    // kMin (already BigDecimal)
//                                        formattedItemValue1,   // kMax (already BigDecimal)
//                                        "",                    // Empty string for qty
//                                        formattedItemValue,    // actMin1 (same as kMin)
//                                        formattedItemValue1,   // actMax2 (same as kMax)
//                                        "",                    // Empty string for remarkBox
//                                        selectedTime,
//                                        qcfgId);
//                            }
//
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                            Toast.makeText(Screw_Activity.this, "Error parsing data", Toast.LENGTH_SHORT).show();
//                        }
//                    }
//                },
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        Log.e("API Error", "Error: " + error.getMessage());
//                        Toast.makeText(Screw_Activity.this, "API Request failed", Toast.LENGTH_SHORT).show();
//                    }
//                }) {
//            @Override
//            public Map<String, String> getHeaders() {
//                Map<String, String> headers = new HashMap<>();
//                headers.put("Authorization", "Bearer " + token);
//                return headers;
//            }
//        };
//
//        int socketTimeout = 60000;  // 60 seconds
//        RetryPolicy retryPolicy = new DefaultRetryPolicy(
//                socketTimeout, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);
//
//        jsonArrayRequest.setRetryPolicy(retryPolicy);
//        Volley.newRequestQueue(this).add(jsonArrayRequest);
//    }
//
//    private void fetchDatafirstFromApi(String token) {
//        TextView selectTimeTextView = findViewById(R.id.select_time);
//        String selectedTime = selectTimeTextView.getText().toString().trim();
//
////        if (selectedTime.isEmpty()) {
////            // Show alert if select_time is empty
////            new AlertDialog.Builder(Screw_Activity.this)
////                    .setTitle("Time Not Selected")
////                    .setMessage("Please select a time before proceeding.")
////                    .setPositiveButton("OK", null)
////                    .show();
////            return;  // Exit the method early
////        }
//
//        String itemno = Item_box.getText().toString().trim();
//        String apiUrl = ApiConstants.BASE_URL_1 + ApiConstants.getitemdin + "?stritemno=" + selectedItemNo;
//        Log.d("API URL", "Fetching details by item no: " + apiUrl);  // Debug the URL
//
//        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, apiUrl, null,
//                new Response.Listener<JSONArray>() {
//                    @Override
//                    public void onResponse(JSONArray response) {
//                        try {
//                            Log.d("API Response", "Response: " + response.toString());
//
//                            if (response.length() == 0) {
//                                new AlertDialog.Builder(Screw_Activity.this)
//                                        .setTitle("No Data Found")
//                                        .setMessage("No observations found for the selected item.")
//                                        .setPositiveButton("OK", null)
//                                        .show();
//                                return;
//                            }
//
//                            for (int i = 0; i < response.length(); i++) {
//                                JSONObject data = response.getJSONObject(i);
//                                String mainDesc = data.getString("mainDesc").trim();
//                                String taskDesc = data.getString("TaskDesc").trim();
//
//                                DecimalFormat decimalFormat = new DecimalFormat("0.00");
//                                double itemValue = Double.parseDouble(data.getString("ItemValue").trim());
//                                double itemValue1 = Double.parseDouble(data.getString("ItemValue1").trim());
//
//                                BigDecimal formattedItemValue = new BigDecimal(decimalFormat.format(itemValue))
//                                        .setScale(2, BigDecimal.ROUND_HALF_UP);
//                                BigDecimal formattedItemValue1 = new BigDecimal(decimalFormat.format(itemValue1))
//                                        .setScale(2, BigDecimal.ROUND_HALF_UP);
//
//                                int currentRowCount = existingRowsList.size();
//                                int qcfgId = (i < currentRowCount) ? 1 : -111;
//
//                                addRow(i + 1, mainDesc, taskDesc,
//                                        formattedItemValue,    // kMin (already BigDecimal)
//                                        formattedItemValue1,   // kMax (already BigDecimal)
//                                        "",                    // Empty string for qty
//                                        formattedItemValue,    // actMin1 (same as kMin)
//                                        formattedItemValue1,   // actMax2 (same as kMax)
//                                        "",                    // Empty string for remarkBox
//                                        selectedTime,
//                                        qcfgId);
//                            }
//
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                            Toast.makeText(Screw_Activity.this, "Error parsing data", Toast.LENGTH_SHORT).show();
//                        }
//                    }
//                },
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        Log.e("API Error", "Error: " + error.getMessage());
//                        Toast.makeText(Screw_Activity.this, "API Request failed", Toast.LENGTH_SHORT).show();
//                    }
//                }) {
//            @Override
//            public Map<String, String> getHeaders() {
//                Map<String, String> headers = new HashMap<>();
//                headers.put("Authorization", "Bearer " + token);
//                return headers;
//            }
//        };
//
//        int socketTimeout = 60000;  // 60 seconds
//        RetryPolicy retryPolicy = new DefaultRetryPolicy(
//                socketTimeout, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);
//
//        jsonArrayRequest.setRetryPolicy(retryPolicy);
//        Volley.newRequestQueue(this).add(jsonArrayRequest);
//    }
//
//
//    private void addRow(int srNo, String taskId, String taskDesc, BigDecimal kMin, BigDecimal kMax, String qty,
//                        BigDecimal actMin1, BigDecimal actMax2, String remarkBox, String time, int extraParam) {
//
//        // Create a DecimalFormat object to format the number to 2 decimal places
//        DecimalFormat decimalFormat = new DecimalFormat("#.##"); // You can change the pattern to "#.###" for 3 decimal places, etc.
//
//        // Create a new TableRow for the data
//        TableRow dataRow = new TableRow(this);
//
//        // Add the data to the row (SrNo, TaskId, TaskDesc, Min, Max)
//        addTextViewToRow(dataRow, String.valueOf(srNo));  // SrNo
//        addTextViewToRow(dataRow, taskId);  // TaskId (from mainDesc)
//        addTextViewToRow(dataRow, taskDesc);  // TaskDesc (from TaskDesc)
//
//        // Format kMin and kMax values to remove extra decimals
//        addTextViewToRow(dataRow, decimalFormat.format(kMin));  // kMin (formatted)
//        addTextViewToRow(dataRow, decimalFormat.format(kMax));  // kMax (formatted)
//
//        // Add EditText for qty, ActMin1, ActMax2, and Remark fields (editable fields for user input)
//
//        EditText qtys = new EditText(this);
//        qtys.setPadding(8, 8, 8, 8);
//        qtys.setBackgroundResource(R.drawable.border_style);
//        qtys.setText("");  // Leave blank for user to fill in
//        qtys.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);  // Allow decimal values
//
//        EditText actMinEditText = new EditText(this);
//        actMinEditText.setPadding(8, 8, 8, 8);
//        actMinEditText.setBackgroundResource(R.drawable.border_style);
//        actMinEditText.setText("");  // Leave blank for user to fill in
//        actMinEditText.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);  // Allow decimal values
//
//        EditText actMaxEditText = new EditText(this);
//        actMaxEditText.setPadding(8, 8, 8, 8);
//        actMaxEditText.setBackgroundResource(R.drawable.border_style);
//        actMaxEditText.setText("");  // Leave blank for user to fill in
//        actMaxEditText.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);  // Allow decimal values
//
//        EditText remarkEditText = new EditText(this);
//        remarkEditText.setPadding(8, 8, 8, 8);
//        remarkEditText.setBackgroundResource(R.drawable.border_style);
//        remarkEditText.setText("");  // Leave blank for user to fill in
//
//        // Add these EditText fields to the row
//        dataRow.addView(qtys);
//        dataRow.addView(actMinEditText);
//        dataRow.addView(actMaxEditText);
//        dataRow.addView(remarkEditText);
//
//        // Add the Time TextView (this is not editable by the user)
//        addTextViewToRow(dataRow, time);
//
//        // Add the row to the TableLayout
//        tableLayout.addView(dataRow);
//    }
//
//    private void addTextViewToRow(TableRow row, String text) {
//        TextView textView = new TextView(this);
//        textView.setText(text);
//        textView.setPadding(8, 8, 8, 8);
//        textView.setBackgroundResource(R.drawable.border_style); // Set the border style
//        row.addView(textView);
//    }
//
//    private void collectDataAndSend() {
//        // Check if data has already been added, if yes, don't add again
//        if (isDataAdded) {
//            return; // Exit if data has already been added
//        }
//        int srNo = 1;  // Start with 1 for the first row
//
//        // Loop through all the rows in the table layout and collect user input
//        for (int i = 1; i < tableLayout.getChildCount(); i++) {  // Start from index 1 to skip the header row
//            TableRow row = (TableRow) tableLayout.getChildAt(i);
//            Log.d("CollectData", "Row " + i + " being processed");  // Log each row being processed
//
//            // Extract the TextViews for TaskId, TaskDesc, Min, Max
//            TextView taskIdTextView = (TextView) row.getChildAt(1);  // TaskId column
//            TextView taskDescTextView = (TextView) row.getChildAt(2);  // TaskDesc column
//            TextView minTextView = (TextView) row.getChildAt(3);  // Min column
//            TextView maxTextView = (TextView) row.getChildAt(4);  // Max column
//            TextView qty = (TextView) row.getChildAt(5);  // ActMin1 input field
//            TextView actMinTextView = (TextView) row.getChildAt(6);  // ActMin1 input field
//            TextView actMaxTextView = (TextView) row.getChildAt(7);  // ActMax2 input field
//            TextView remarkTextView = (TextView) row.getChildAt(8);  // Remark input field
//
//            // Get the values entered by the user
//            // Get the values entered by the user
//            String remark = remarkTextView.getText().toString().isEmpty() ? "No remark" : remarkTextView.getText().toString();  // Default if blank
//
//// Handle invalid or non-numeric "Min" value
//            BigDecimal minValue = parseBigDecimal(minTextView.getText().toString(), BigDecimal.ZERO);
//            BigDecimal maxValue = parseBigDecimal(maxTextView.getText().toString(), BigDecimal.ZERO);
//            BigDecimal actMaxValue1 = parseBigDecimal(actMinTextView.getText().toString(), BigDecimal.ZERO);
//            BigDecimal actMaxValue2 = parseBigDecimal(actMaxTextView.getText().toString(), BigDecimal.ZERO);
//
//            if (selectedTime == null || selectedTime.isEmpty()) {
//                selectedTime = "No time";  // Ensure it has a value
//            }
//
//// Create a new Bolt_screw_class object with the collected data
//            Bolt_screw_class item = new Bolt_screw_class(
//                    srNo++,  // Increment srNo for each row
//                    taskIdTextView.getText().toString(),
//                    taskDescTextView.getText().toString(),
//                    minValue,
//                    maxValue,
//                    actMaxValue1,  // This is now act_max1
//                    actMaxValue2,  // Default value for act_max2 (or provide your actual value)
//                    remark,        // Correct remark assignment
//                    selectedTime,  // Ensure selectedTime is assigned correctly
//                    qty.getText().toString()          // Default quantity (or provide your actual value)
//            );
//
//            // Add this item to the list
//            finalList.add(item);
//        }
//
//        // Remove all data rows (starting from index 1) but keep the header
//        for (int i = tableLayout.getChildCount() - 1; i > 0; i--) {
//            tableLayout.removeViewAt(i);
//        }
//
//        // Show a Toast indicating the data was added
//        Toast.makeText(Screw_Activity.this, "Added to the list", Toast.LENGTH_SHORT).show();
//
//        // You can store finalList in a member variable for later use (if needed)
//        //this.finalList = finalList; // Assuming you have a member variable named finalList
//    }
//
//    // This method collects the data and proceeds to the next activity
//    private void collectDataAndGoToObservations() {
//        // Now, pass the collected data to the next activity
//        goToBoltScrewObservations(finalList); // Send finalList to the next activity
//    }
//
//    // Navigate to Bolt_Screw_Observations Activity with the collected data
//    private void goToBoltScrewObservations(ArrayList<Bolt_screw_class> finalList) {
//        Intent intent = new Intent(Screw_Activity.this, Bolt_Screw_Observations.class);
//        intent.putParcelableArrayListExtra("productList", finalList);  // Passing the list to the next activity
//        startActivity(intent);
//    }
//
//    // Helper method to safely parse a string into a BigDecimal
//    private BigDecimal parseBigDecimal(String value, BigDecimal defaultValue) {
//        try {
//            return new BigDecimal(value);
//        } catch (NumberFormatException e) {
//            // Log the error if necessary
//            Log.e("NumberFormat", "Invalid number format: " + value);
//            return defaultValue;  // Return a default value if parsing fails
//        }
//    }
//    private void fetchJobCardDetails(String token) {
//        // String url = "http://114.143.151.6:901/WebSalesappApi/api/OnlineQcapi/GetJobcard";
//        String url = ApiConstants.BASE_URL_1 + ApiConstants.jobcard;
//
//
//        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
//                Request.Method.GET, url, null,
//                new Response.Listener<JSONArray>() {
//                    @Override
//                    public void onResponse(JSONArray response) {
//                        try {
//                            List<String> jobCardList = new ArrayList<>();
//                            final Map<String, String> jobCardMap = new HashMap<>();
//
//                            // Check if the response contains any job cards
//                            if (response.length() == 0) {
//                                Toast.makeText(Screw_Activity.this, "No job card data available", Toast.LENGTH_SHORT).show();
//                                return; // If no data is returned, do not proceed further.
//                            }
//
//                            // Iterate over the response array and extract job card numbers
//                            for (int i = 0; i < response.length(); i++) {
//                                String jobCard = response.getString(i).trim();
//
//                                // Add the job card number to the list for displaying
//                                jobCardList.add(jobCard);
//                                jobCardMap.put(jobCard, jobCard); // Storing job card number for later use (in case of selection)
//                            }
//
//                            // Create an ArrayAdapter for AutoCompleteTextView
//                            ArrayAdapter<String> adapter = new ArrayAdapter<>(
//                                    Screw_Activity.this, android.R.layout.simple_dropdown_item_1line, jobCardList);
//
//                            // Set the adapter to AutoCompleteTextView (work_order_no_box)
////                            work_order_no_box.setAdapter(adapter);
////
////                            // Set a listener to capture when the user selects an item
////                            work_order_no_box.setOnItemClickListener((parent, view, position, id) -> {
////                                String selectedJobCard = (String) parent.getItemAtPosition(position);
////                                selectedJobCardNo = jobCardMap.get(selectedJobCard);  // Store the selected job card number
////                                fetchJobCardItems(selectedJobCardNo, token); // Call API with selected job card number
////
////                                // Log the selected work order number (you can use this value later)
////                                Log.d("Selected Job Card", "Work Order No: " + selectedJobCardNo);
////                            });
//
//                        } catch (JSONException e) {
//                            e.printStackTrace();
//                            // Toast.makeText(Screw_Activity.this, "Error parsing job card data", Toast.LENGTH_SHORT).show();
//                            new android.app.AlertDialog.Builder(Screw_Activity.this)
//                                    .setTitle("Error")
//                                    .setMessage("Error calling on job card data api")
//                                    .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
//                                    .setPositiveButton("OK", null) // Simple OK button
//                                    .show();
//                        }
//                    }
//                },
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        // Log the error message to see what’s causing the issue
//                        Log.e("Volley Error", "Error: " + error.getMessage());
//
//                        new android.app.AlertDialog.Builder(Screw_Activity.this)
//                                .setTitle("Error")
//                                .setMessage("Error: " + error.getMessage())  // Concatenate the error message
//                                .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
//                                .setPositiveButton("OK", null) // Simple OK button
//                                .show();
//
//                        // If the error contains network response, log the status code and body
//                        if (error.networkResponse != null) {
//                            Log.e("Volley Error", "Status Code: " + error.networkResponse.statusCode);
//                            try {
//                                String responseBody = new String(error.networkResponse.data, "UTF-8");
//                                Log.e("Volley Error", "Response Body: " + responseBody);
//                                new android.app.AlertDialog.Builder(Screw_Activity.this)
//                                        .setTitle("Error")
//                                        .setMessage("Response Body: " + responseBody)  // Concatenate the error message
//                                        .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
//                                        .setPositiveButton("OK", null) // Simple OK button
//                                        .show();
//
//                            } catch (Exception e) {
//                                e.printStackTrace();
//                            }
//                        } else {
//                            Log.e("Volley Error", "No network response received.");
//                            new android.app.AlertDialog.Builder(Screw_Activity.this)
//                                    .setTitle("Error")
//                                    .setMessage("No network response received.")  // Concatenate the error message
//                                    .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
//                                    .setPositiveButton("OK", null) // Simple OK button
//                                    .show();
//                        }
//
//                        // Show a toast with the error message
//                        //Toast.makeText(Screw_Activity.this, "Error fetching job card data", Toast.LENGTH_SHORT).show();
//                        new android.app.AlertDialog.Builder(Screw_Activity.this)
//                                .setTitle("Error")
//                                .setMessage("Error fetching job card data")  // Concatenate the error message
//                                .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
//                                .setPositiveButton("OK", null) // Simple OK button
//                                .show();
//                    }
//                }) {
//            @Override
//            public Map<String, String> getHeaders() {
//                Map<String, String> headers = new HashMap<>();
//                if (token != null) {
//                    String cleanedToken = token.replace("\"", "").trim();
//                    headers.put("Authorization", "Bearer " + cleanedToken);
//                }
//                return headers;
//            }
//        };
//
//
//        int socketTimeout = 600000;  // 30 seconds
//        RetryPolicy retryPolicy = new DefaultRetryPolicy(
//                socketTimeout,  // Timeout in milliseconds
//                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,  // Maximum number of retries
//                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);  // Backoff multiplier
//
//        jsonArrayRequest.setRetryPolicy(retryPolicy);
//
//        // Add the request to the Volley request queue
//        Volley.newRequestQueue(this).add(jsonArrayRequest);
//    }
//
//    // Helper method to format the date
//    private String formatDate(String dateStr) {
//        try {
//            // Parse the original date string to Date object
//            SimpleDateFormat originalFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
//            Date date = originalFormat.parse(dateStr);
//
//            // Format the Date object to the desired format
//            SimpleDateFormat targetFormat = new SimpleDateFormat("yyyy/MM/dd");
//            return targetFormat.format(date);
//        } catch (Exception e) {
//            e.printStackTrace();
//            return dateStr; // Return original string if there's an error
//        }
//    }
//
//    private void fetchMachineDetails(String token) {
//        //String url = "http://114.143.151.6:901/WebSalesappApi/api/OnlineQcapi/GETMachinedtl";
//        // String url = ApiConstants.BASE_URL_1 + ApiConstants.GETMACHINE;
//        String specreq = getIntent().getStringExtra("SELECTED_DEPARTMENT");
//        String itemno = Item_box.getText().toString().trim();
//
//        String url = ApiConstants.BASE_URL_1 + ApiConstants.GETMACHINE + "?strdeptid=" + specreq + "&stritemno=" + itemno;
//
//        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
//                Request.Method.GET, url, null,
//                new Response.Listener<JSONArray>() {
//                    @Override
//                    public void onResponse(JSONArray response) {
//                        try {
//                            List<String> machineDataList = new ArrayList<>();
//                            final Map<String, String> machineDataMap = new HashMap<>();
//
//                            if (response.length() == 0) {
//                                // Toast.makeText(Screw_Activity.this, "No machine data available", Toast.LENGTH_SHORT).show();
//                                new android.app.AlertDialog.Builder(Screw_Activity.this)
//                                        .setTitle("Error")
//                                        .setMessage("Machine name or No. not available")  // Concatenate the error message
//                                        .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
//                                        .setPositiveButton("OK", null) // Simple OK button
//                                        .show();
//
//                                return; // If no data is returned, do not proceed further.
//                            }
//
//                            // Iterate over the response array and extract machine UID and Description
//                            for (int i = 0; i < response.length(); i++) {
//                                JSONObject machine = response.getJSONObject(i);
//                                String machineUID = machine.getString("MACHINEUID").trim();
//                                String machineDesc = machine.getString("MACHINEDEC").trim();
//
//                                // Combine both machineUID and machineDesc for the AutoCompleteTextView
//                                String displayText = machineUID + " - " + machineDesc;
//                                machineDataList.add(displayText);
//                                machineDataMap.put(displayText, machineUID); // Store mapping of displayText to MACHINEUID
//                            }
//
//                            // Create an ArrayAdapter for AutoCompleteTextView
//                            ArrayAdapter<String> adapter = new ArrayAdapter<>(
//                                    Screw_Activity.this, android.R.layout.simple_dropdown_item_1line, machineDataList);
//
//                            // Set the adapter to AutoCompleteTextView
//                            machine_no.setAdapter(adapter);
//
//                            // Set a listener to capture when the user selects an item
//                            machine_no.setOnItemClickListener((parent, view, position, id) -> {
//                                String selectedItem = (String) parent.getItemAtPosition(position);
//                                selectedMachineNo = machineDataMap.get(selectedItem);  // Get MACHINEUID
//                                selectedMachineDesc = selectedItem.split(" - ")[1];    // Get MACHINEDEC (description)
//
//                                // Set the Machine Desc in the EditText box (machine_descs)
//                                machine_descs.setText(selectedMachineDesc);
//
//                                // Set only the Machine No in the AutoCompleteTextView (machine_no)
//                                machine_no.setText("(" + selectedMachineNo + ")");
//
//                                // Log the selected values (you can use these values later)
//                                Log.d("Selected Machine", "Machine No: " + selectedMachineNo);
//                                Log.d("Selected Machine", "Machine Desc: " + selectedMachineDesc);
//                            });
//
//
//                        } catch (JSONException e) {
//                            e.printStackTrace();
//                            // Toast.makeText(Screw_Activity.this, "Error parsing machine data", Toast.LENGTH_SHORT).show();
//                            new android.app.AlertDialog.Builder(Screw_Activity.this)
//                                    .setTitle("Error")
//                                    .setMessage("Error parsing machine data")  // Concatenate the error message
//                                    .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
//                                    .setPositiveButton("OK", null) // Simple OK button
//                                    .show();
//                        }
//                    }
//                },
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        // Log the error message to see what’s causing the issue
//                        Log.e("Volley Error", "Error: " + error.getMessage());
//                        new android.app.AlertDialog.Builder(Screw_Activity.this)
//                                .setTitle("Error")
//                                .setMessage("Error: " + error.getMessage())  // Concatenate the error message
//                                .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
//                                .setPositiveButton("OK", null) // Simple OK button
//                                .show();
//
//                        // If the error contains network response, log the status code and body
//                        if (error.networkResponse != null) {
//                            Log.e("Volley Error", "Status Code: " + error.networkResponse.statusCode);
//                            try {
//                                String responseBody = new String(error.networkResponse.data, "UTF-8");
//                                Log.e("Volley Error", "Response Body: " + responseBody);
//                                new android.app.AlertDialog.Builder(Screw_Activity.this)
//                                        .setTitle("Error")
//                                        .setMessage("Response Body: " + responseBody)  // Concatenate the error message
//                                        .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
//                                        .setPositiveButton("OK", null) // Simple OK button
//                                        .show();
//                            } catch (Exception e) {
//                                e.printStackTrace();
//                            }
//                        } else {
//                            Log.e("Volley Error", "No network response received.");
//                            new android.app.AlertDialog.Builder(Screw_Activity.this)
//                                    .setTitle("Error")
//                                    .setMessage("No network response received.")  // Concatenate the error message
//                                    .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
//                                    .setPositiveButton("OK", null) // Simple OK button
//                                    .show();
//                        }
//
//                        // Show a toast with the error message
//                        // Toast.makeText(Screw_Activity.this, "Error fetching machine data", Toast.LENGTH_SHORT).show();
//                        new android.app.AlertDialog.Builder(Screw_Activity.this)
//                                .setTitle("Error")
//                                .setMessage("Error fetching machine data")  // Concatenate the error message
//                                .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
//                                .setPositiveButton("OK", null) // Simple OK button
//                                .show();
//                    }
//                }) {
//            @Override
//            public Map<String, String> getHeaders() {
//                Map<String, String> headers = new HashMap<>();
//                if (token != null) {
//                    String cleanedToken = token.replace("\"", "").trim();
//                    headers.put("Authorization", "Bearer " + cleanedToken);
//                }
//                return headers;
//            }
//        };
//
//
//        int socketTimeout = 600000;  // 30 seconds
//        RetryPolicy retryPolicy = new DefaultRetryPolicy(
//                socketTimeout,  // Timeout in milliseconds
//                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,  // Maximum number of retries
//                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);  // Backoff multiplier
//
//        jsonArrayRequest.setRetryPolicy(retryPolicy);
//
//        // Add the request to the Volley request queue
//        Volley.newRequestQueue(this).add(jsonArrayRequest);
//    }
//
//    private void fetchJobCardItems(String selectedJobCardNo, String token) {
//        //String url = "http://114.143.151.6:901/WebSalesappApi/api/OnlineQcapi/GetJobcardItem?strwsisuno=" + selectedJobCardNo;
//        String url = ApiConstants.BASE_URL_1 + ApiConstants.GETJCITEM + "?strwsisuno=" + selectedJobCardNo;
//
//        Log.d("API URL", "Request URL: " + url);  // Debug the URL
//
//        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
//                Request.Method.GET, url, null,
//                new Response.Listener<JSONArray>() {
//                    @Override
//                    public void onResponse(JSONArray response) {
//                        try {
//                            List<String> itemDataList = new ArrayList<>();
//                            final Map<String, String> itemDataMap = new HashMap<>();
//
//                            // Check if the response contains any items
//                            if (response.length() == 0) {
//                                //  Toast.makeText(Screw_Activity.this, "No items available for the selected job card", Toast.LENGTH_SHORT).show();
//                                new android.app.AlertDialog.Builder(Screw_Activity.this)
//                                        .setTitle("Error")
//                                        .setMessage("No items available for the selected job card")  // Concatenate the error message
//                                        .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
//                                        .setPositiveButton("OK", null) // Simple OK button
//                                        .show();
//                                return; // If no data is returned, do not proceed further.
//                            }
//
//                            // Iterate over the response array and extract item number and description
//                            for (int i = 0; i < response.length(); i++) {
//                                JSONObject item = response.getJSONObject(i);
//                                String itemNo = item.getString("ITEMNO").trim();
//                                String itemDesc = item.getString("ITEMDESC").trim();
//
//                                // Combine both ITEMNO and ITEMDESC for the AutoCompleteTextView
//                                String displayText = itemNo + " - " + itemDesc;
//                                itemDataList.add(displayText);
//                                itemDataMap.put(displayText, itemNo); // Store mapping of displayText to ITEMNO
//                            }
//
//                            // Create an ArrayAdapter for AutoCompleteTextView
//                            ArrayAdapter<String> adapter = new ArrayAdapter<>(
//                                    Screw_Activity.this, android.R.layout.simple_dropdown_item_1line, itemDataList);
//
//                            // Set the adapter to AutoCompleteTextView (Item_box)
////                            Item_box.setAdapter(adapter);
////
////// Set a listener to capture when the user selects an item
////                            Item_box.setOnItemClickListener((parent, view, position, id) -> {
////                                String selectedItem = (String) parent.getItemAtPosition(position);
////                                selectedItemNo = itemDataMap.get(selectedItem);  // Get ITEMNO
////                               // selectedItemDesc = selectedItem.split(" - ")[1]; // Get ITEMDESC (description)
////                               // fetchDataFromApi(token);
////                               fetchDatafirstFromApi(token);
////                                //fetchSecondApiData(token);
////
////                                // Log the selected item (you can use these values later)
////                                Log.d("Selected Item", "Item No: " + selectedItemNo);
////                                Log.d("Selected Item", "Item Desc: " + selectedItemDesc);
////                            });
//
//                        } catch (JSONException e) {
//                            e.printStackTrace();
//                            //  Toast.makeText(Screw_Activity.this, "Error parsing item data", Toast.LENGTH_SHORT).show();
//                            new android.app.AlertDialog.Builder(Screw_Activity.this)
//                                    .setTitle("Error")
//                                    .setMessage("Error parsing item data")  // Concatenate the error message
//                                    .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
//                                    .setPositiveButton("OK", null) // Simple OK button
//                                    .show();
//                        }
//                    }
//                },
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        // Log the error message to see what’s causing the issue
//                        Log.e("Volley Error", "Error: " + error.getMessage());
//                        new android.app.AlertDialog.Builder(Screw_Activity.this)
//                                .setTitle("Error")
//                                .setMessage("Error: " + error.getMessage())  // Concatenate the error message
//                                .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
//                                .setPositiveButton("OK", null) // Simple OK button
//                                .show();
//
//                        // If the error contains network response, log the status code and body
//                        if (error.networkResponse != null) {
//                            Log.e("Volley Error", "Status Code: " + error.networkResponse.statusCode);
//                            try {
//                                String responseBody = new String(error.networkResponse.data, "UTF-8");
//                                Log.e("Volley Error", "Response Body: " + responseBody);
//                                new android.app.AlertDialog.Builder(Screw_Activity.this)
//                                        .setTitle("Error")
//                                        .setMessage("Response Body: " + responseBody)  // Concatenate the error message
//                                        .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
//                                        .setPositiveButton("OK", null) // Simple OK button
//                                        .show();
//                            } catch (Exception e) {
//                                e.printStackTrace();
//                            }
//                        } else {
//                            Log.e("Volley Error", "No network response received.");
//                        }
//
//                        // Show a toast with the error message
//                        // Toast.makeText(Screw_Activity.this, "Error fetching item data", Toast.LENGTH_SHORT).show();
//                        new android.app.AlertDialog.Builder(Screw_Activity.this)
//                                .setTitle("Error")
//                                .setMessage("Error fetching item data")  // Concatenate the error message
//                                .setCancelable(false) // Disable the user from dismissing the alert by tapping outside
//                                .setPositiveButton("OK", null) // Simple OK button
//                                .show();
//                    }
//                }) {
//            @Override
//            public Map<String, String> getHeaders() {
//                Map<String, String> headers = new HashMap<>();
//                // Pass token in the Authorization header without quotes
//                if (token != null) {
//                    headers.put("Authorization", "Bearer " + token.trim());
//                }
//                return headers;
//            }
//        };
//
//        int socketTimeout = 600000;  // 30 seconds
//        RetryPolicy retryPolicy = new DefaultRetryPolicy(
//                socketTimeout,  // Timeout in milliseconds
//                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,  // Maximum number of retries
//                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);  // Backoff multiplier
//
//        jsonArrayRequest.setRetryPolicy(retryPolicy);
//
//        // Add the request to the Volley request queue
//        Volley.newRequestQueue(this).add(jsonArrayRequest);
//    }
//
//    private void updateTime() {
//        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
//        String currentTime = sdf.format(new Date());
//        select_time.setText(currentTime);
//        // Store the current time in the selectedTime variable
//        selectedTime = currentTime;
//    }
//
//    // Method to save the date in SharedPreferences
//    private void saveClickDate() {
//        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
//        SharedPreferences.Editor editor = sharedPreferences.edit();
//
//        // Save the current date as a string (yyyy-MM-dd format)
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
//        String currentDate = sdf.format(new Date());
//        editor.putString("lastClickedDats", currentDate);
//        editor.apply();
//    }
//
//    // Method to get the saved date from SharedPreferences
//    private String getSavedClickDate() {
//        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
//        return sharedPreferences.getString("lastClickedDats", null); // Returns null if no date is saved
//    }
//
//    // Check if the save_btn should be visible and enabled
//    @SuppressLint("ResourceType")
//    private void checkButtonState() {
//        String savedDate = getSavedClickDate();
//        if (savedDate != null) {
//            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
//            String currentDate = sdf.format(new Date());
//            if (savedDate.equals(currentDate)) {
//                // Button has already been clicked today, hide it and make update_btn visible
//                save_btn.setVisibility(View.VISIBLE);
//                save_btn.setBackgroundColor(Color.GRAY); // Set background color to gray
//                save_btn.setEnabled(false); // Disable the save_btn
//                update_btn.setVisibility(View.VISIBLE); // Show the update_btn
//                update_btn.setEnabled(true); // Enable the update_btn
//            } else {
//                // Enable the save_btn if it's a new day
//                save_btn.setVisibility(View.VISIBLE);
//                save_btn.setBackground(ContextCompat.getDrawable(this, R.drawable.qcbtn)); // Use for drawable
//                save_btn.setEnabled(true);
//                update_btn.setVisibility(View.INVISIBLE);
//                update_btn.setEnabled(false); // Hide the update_btn initially
//            }
//        } else {
//            // If no date is saved, enable the save_btn (first time usage)
//            save_btn.setVisibility(View.VISIBLE);
//            save_btn.setBackground(ContextCompat.getDrawable(this, R.drawable.qcbtn)); // Use for drawable
//            save_btn.setEnabled(true);
//            update_btn.setVisibility(View.INVISIBLE);
//            update_btn.setEnabled(false); // Hide the update_btn
//        }
//    }
//
////    @Override
////    public void onStart() {
////        super.onStart();
////        checkButtonState(); // Check button state when the activity starts
////    }
//
//    @Override
//    protected void onDestroy() {
//        super.onDestroy();
//        // Remove all callbacks to prevent memory leaks
//        handler.removeCallbacksAndMessages(null);
//    }
//
//    public ArrayList<Uri> getImageList() {
//        return imageList;  // Simply return the image list
//    }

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
}