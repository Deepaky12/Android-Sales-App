package com.technos.salesperson.ONLINEQC;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.Gravity;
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
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.technos.salesperson.Adapter.ApiConstants;
import com.technos.salesperson.OnilneQCAdapter.Bolt_Screw_Observations;
import com.technos.salesperson.OnilneQCAdapter.Bolt_screw_class;
import com.technos.salesperson.OnilneQCAdapter.Rm_Dtl;
import com.technos.salesperson.OnilneQCAdapter.Rm_Dtl_1;
import com.technos.salesperson.OnilneQCAdapter.Rm_insp_1;
import com.technos.salesperson.OnilneQCAdapter.Screw_Class;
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
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Raw_Mat_Ins extends AppCompatActivity {

    private TableLayout tableLayout;
    private TableLayout tableLayout_sec;
    private ImageView addRowImage, deleteRowImage, arrow, addRowImage_1, deleteRowImage_1;
    private ImageView addImageButton, invoiceButton, add_image_insrec, invoice_btn_insrec;
    private boolean isDataAdded = false; // To check if data is already added
    private boolean isDataAdded_1 = false; // To check if data is already added
    ArrayList<Screw_Class> finalList = new ArrayList<>();
    ArrayList<Rm_insp_1> finalList_1 = new ArrayList<>();
    private int rowCount = 1; // To keep track of added rows// (starting from 1, since headers are already there)
    private int rowCount_1 = 1; // To keep track of added rows// (starting from 1, since headers are already there)
    private AutoCompleteTextView supp_name,product_box;
    private TextView inv_date_box,vend_id,item_no, texts,certificate_no,rev_no,date_text,entry_no_text;
    private EditText inv_box;
    private ArrayList<String> vendorNames;
    private ArrayList<String> vendorIds;
    List<String> vendorSuggestions = new ArrayList<>();
    private Button save_btn;
    private ProgressBar progressBar;
    private Uri imageUri = null;
    private ArrayList<Uri> imageList = new ArrayList<>();
    private Uri photoURI;
    private static final int CAMERA_REQUEST = 1;
    private static final int GALLERY_REQUEST = 2;
    private static final int PERMISSION_REQUEST_CODE = 100;
    private static final int REQUEST_CODE = 101;
    private ImageView add_cust_image,imageView,preview_photo;
    private String forgedEntryId;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_raw_mat_ins);

        // Get references to the views
        tableLayout = findViewById(R.id.tableLayout);
        addRowImage = findViewById(R.id.addRowImage);
        deleteRowImage = findViewById(R.id.deleteRowImage); // Add reference for the delete image
        arrow = findViewById(R.id.arrow); // Add reference for the delete image
        addImageButton = findViewById(R.id.add_image); // Replace with your TextView ID
        invoiceButton = findViewById(R.id.invoice_btn); // Replace with your TextView ID
        addRowImage_1 = findViewById(R.id.addRowImage_1); // Replace with your TextView ID
        deleteRowImage_1 = findViewById(R.id.deleteRowImage_1); // Replace with your TextView ID
        tableLayout_sec = findViewById(R.id.tableLayout_sec); // Replace with your TextView ID
        supp_name = findViewById(R.id.supp_name); // Replace with your TextView ID
        add_image_insrec = findViewById(R.id.add_image_insrec); // Replace with your TextView ID
        inv_date_box = findViewById(R.id.inv_date_box); // Replace with your TextView ID
        invoice_btn_insrec = findViewById(R.id.invoice_btn_insrec); // Replace with your TextView ID
        vend_id = findViewById(R.id.vend_id); // Replace with your TextView ID
        product_box = findViewById(R.id.product_box); // Replace with your TextView ID
        item_no = findViewById(R.id.item_no); // Replace with your TextView ID
        save_btn = findViewById(R.id.save_btn); // Replace with your TextView ID
        progressBar = findViewById(R.id.progressBar); // Replace with your TextView ID
        add_cust_image = findViewById(R.id.add_cust_image); // Replace with your TextView ID
        imageView = findViewById(R.id.imageView); // Replace with your TextView ID
        preview_photo = findViewById(R.id.preview_photo); // Replace with your TextView ID
        texts = findViewById(R.id.texts); // Replace with your TextView ID
        certificate_no = findViewById(R.id.certificate_no); // Replace with your TextView ID
        rev_no = findViewById(R.id.rev_no); // Replace with your TextView ID
        date_text = findViewById(R.id.date_text); // Replace with your TextView ID
        inv_box = findViewById(R.id.inv_box); // Replace with your TextView ID
        entry_no_text = findViewById(R.id.entry_no_text); // Replace with your TextView ID

        vendorNames = new ArrayList<>();
        vendorIds = new ArrayList<>();

        // Call the API to fetch vendor data
        fetchVendorData();

        // Add Image into list
        add_cust_image.setOnClickListener(v -> {
            if (imageUri != null) {
                // Check if an image is already added to the list
                if (imageList.size() >= 1) {
                    Toast.makeText(this, "You can only add one image.", Toast.LENGTH_LONG).show();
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
            if (!imageList.isEmpty()) {
                Intent previewIntent = new Intent(this, Qc_Img_PreviewAct.class);
                previewIntent.putParcelableArrayListExtra("imageList", imageList);
                startActivityForResult(previewIntent, REQUEST_CODE); // Launch the preview activity
            } else {
                Toast.makeText(this, "No images added yet", Toast.LENGTH_LONG).show();
            }
        });

        imageView.setOnClickListener(v -> checkPermissionsAndShowOptions());

        String token = getIntent().getStringExtra("TOKEN");
        String spid = getIntent().getStringExtra("SPID");

        save_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Check if finalList is empty
                if (finalList.isEmpty()) {
                    // If the list is empty, show a Toast message
                    Toast.makeText(Raw_Mat_Ins.this, "Please fill the measured observations and add into list", Toast.LENGTH_SHORT).show();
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
        
        // Set OnClickListener for the TextView
        inv_date_box.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Show the DatePickerDialog when the TextView is clicked
                showDatePickerDialog();
            }
        });
        // Set up invoice button click listener
        invoiceButton.setOnClickListener(v -> {
            // Check if the list is empty
            if (finalList.isEmpty()) {
                // Show a Toast message if the list is empty
                Toast.makeText(Raw_Mat_Ins.this, "No list is added yet.", Toast.LENGTH_SHORT).show();
            } else {
                // If the list is not empty, proceed with collecting data and navigating
                collectDataAndGoToObservations();
            }
        });

        invoice_btn_insrec.setOnClickListener(v -> {
            // Check if the list is empty
            if (finalList_1.isEmpty()) {
                // Show a Toast message if the list is empty
                Toast.makeText(Raw_Mat_Ins.this, "No list is added yet.", Toast.LENGTH_SHORT).show();
            } else {
                // If the list is not empty, proceed with collecting data and navigating
                collectDataAndGoToObservations_1();
            }
        });

        addImageButton.setOnClickListener(v -> {
            // First check if all fields are filled
//            if (!areAllFieldsFilled()) {
//                Toast.makeText(Bolt_Screw_Activity.this, "Please fill all fields in every row", Toast.LENGTH_SHORT).show();
//                return;
//            }

//            // Then check our specific validation
//            if (!validateQtyAndMeasurements()) {
//                return; // Validation failed, error message already shown
//            }

            // If both validations pass, proceed
            collectDataAndSend();
        });

        add_image_insrec.setOnClickListener(v -> {
            collectDataAndSend_1();
        });


        arrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Set OnClickListener to the ImageView for adding rows
        addRowImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addNewRow();
            }
        });

        // Set OnClickListener to the ImageView for deleting the last row
        deleteRowImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteLastRow();
            }
        });

        // Set OnClickListener to the ImageView for adding rows
        addRowImage_1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addNewRow_1();
            }
        });

        // Set OnClickListener to the ImageView for deleting the last row
        deleteRowImage_1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteLastRow_1();
            }
        });

        // Set OnClickListener to the TextView for the DatePicker
        TextView dateText = findViewById(R.id.date_text);  // Your TextView ID
        dateText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePickerDialog(dateText);  // Open the DatePicker when clicked
            }
        });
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
    String date = date_text.getText().toString().trim();
    String supplier_name = supp_name.getText().toString().trim();
    String new_entry = entry_no_text.getText().toString().trim();
    String ventid = vend_id.getText().toString().trim();
    String itemno = item_no.getText().toString().trim();
    String itemdesc = product_box.getText().toString().trim();
    String inv = inv_box.getText().toString().trim();
    String invdate = inv_date_box.getText().toString().trim();

    String spid = getIntent().getStringExtra("SPID");
        Log.d("DEBUG", "spid value = " + spid);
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

        requestBody.put("RMDOCNUM", -111);
        requestBody.put("DOCUID", "NEWENTRY");
        requestBody.put("DOCNUM", certno);
        requestBody.put("DOCDATE", "2024-03-01");
        requestBody.put("REVISION", revno);
        requestBody.put("REVDATE", "2024-03-01");
        requestBody.put("SUPPLIER",supplier_name);
        requestBody.put("DATE", date);
        requestBody.put("INVNUM", inv);
        requestBody.put("INVDATE", invdate);
        requestBody.put("ITEMNO",itemno);
        requestBody.put("ITEMDESC",itemdesc);
        requestBody.put("INSPBY", "Mahesh Gupta");
        requestBody.put("REVIEWEDBY", "Mukesh Chauhaun");
        requestBody.put("CREATEDBY", spid);
        requestBody.put("CREATEDDATE", formattedDate);

        // Static fields
//            requestBody.put("RMDOCNUM", -111);
//            requestBody.put("DOCUID", "NEWENTRY");
//            requestBody.put("DOCNUM", certno);
//            requestBody.put("DOCDATE", "2024-03-01");
//            requestBody.put("REVISION", revno);
//            requestBody.put("REVDATE", "2024-03-01");
//            requestBody.put("SUPPLIER",supplier_name);
//            requestBody.put("DATE", date);
//            requestBody.put("INVNUM", inv);
//            requestBody.put("INVDATE", invdate);
//            requestBody.put("ITEMNO",itemno);
//            requestBody.put("ITEMDESC",itemdesc);
//            requestBody.put("INSPBY", "Mahesh Gupta");
//            requestBody.put("REVIEWEDBY", "Mukesh Chauhaun");
//            requestBody.put("CREATEDBY", spid);
//            requestBody.put("CREATEDDATE", formattedDate);

            // Create the BLTSCRWFG_DTL1 array
            JSONArray detailsArray = new JSONArray();
            int srNoSubCounter = 1; // Start counter

            for (Screw_Class item : finalList) {
                JSONObject detailObject = new JSONObject();
                detailObject.put("RMDOCNUM", -111);
                detailObject.put("SRNOSUB", String.valueOf(srNoSubCounter++)); // Incrementing SRNOSUB
                detailObject.put("GRADE", item.getGrade());
                detailObject.put("SIZE", item.getSize());
                detailObject.put("HEATNO", item.getHeatNo());
                detailObject.put("NOOFCOILS", item.getNoOfCoils());
                detailObject.put("QTY", item.getQty());

                detailsArray.put(detailObject);
            }
// Add the first array to the request body
            requestBody.put("RMINSPDTL1", detailsArray);

// Create the RMINSPDTL2 array
            JSONArray detailsArrays = new JSONArray();
            for (Rm_insp_1 item : finalList_1) {
                JSONObject detailObject = new JSONObject();
                detailObject.put("RMDOCNUM", -111);
                detailObject.put("SRNOSUB", String.valueOf(srNoSubCounter++)); // Continue incrementing SRNOSUB
                detailObject.put("SRNO", item.getSrNo());
                detailObject.put("SIZEMIN", item.getSizeMin());
                detailObject.put("SIZEMAX", item.getSizeMax());
                detailObject.put("CRPERCENT", item.getCr());
                detailObject.put("NIPERCENT", item.getNi());
                detailObject.put("MOPERCENT", item.getMo());

                detailsArrays.put(detailObject);
            }

// Add the second array to the request body
            requestBody.put("RMINSPDTL2", detailsArrays);

            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
        String currentTime = sdf.format(new Date());

        // Add images to the BLTSCRWFG_DTL2 array
        JSONArray imagesArray = new JSONArray();

        if (imageList != null && !imageList.isEmpty()) {
            for (Uri imageUri : imageList) {
                JSONObject imageObject = new JSONObject();
                imageObject.put("RMDOCNUM", -111);
                imageObject.put("SRNO", getImageSrNo());
                imageObject.put("IMGID", 1);  // Assuming 1 for now, but you can dynamically change this
                imageObject.put("SAMPIMG", convertImageToByteArray(imageUri));  // Convert image to Base64 and add it
                imageObject.put("TIME", currentTime);  // Convert image to Base64 and add it
                imagesArray.put(imageObject);
            }
        } else{
            // Adding default image object when no images are present
            JSONObject imageObject = new JSONObject();
            imageObject.put("QCFGID", -111);
            imageObject.put("SRNO", -111);
            imageObject.put("IMGID", -111);
            imageObject.put("SAMPIMG", JSONObject.NULL);  // Explicitly using JSONObject.NULL instead of null
            imageObject.put("TIME", -111);  // Explicitly using JSONObject.NULL instead of null
            imagesArray.put(imageObject);
        }

        requestBody.put("RMINSPDTL3", imagesArray);

        // Log the request body
        Log.d("API Request Body", requestBody.toString());

        // Define the token (replace with your actual token)
        //  String token = "cA8wXTXCqSWb4qeTbRtE1L4dZuBC2uXMA35ssDCcSyUYbV48QBYbDcx-TbwI3UM-ny1LV_RZrFlvtxCh9FQcx12lz6n3gk1JH3vFJ2uTsKAqW6EGMVacPK4Jz1G6ZZICyHYIaBfRPw6jQJoNQyYoMM7CZHAsk9hKQ8IdJNjyI0CczTVqPcfPgzWkMrhKxDU4tIIsUsg3fejbozl2DidoSKIxoGkjQih8kCSFZa_K-m8o3vCyXGNNNUlQ-UvPMyMfwAMHLcKuQNR8o_VQHjkdeEhw8_nNAeLu1EHgQU_VJWkXM2lkYp8BO1EhHmI3NLEZkGTD-w4CsBmI4GHL8MvY_A";

        // Create the StringRequest for the POST request (instead of JsonObjectRequest)
        StringRequest stringRequest = new StringRequest(Request.Method.POST, ApiConstants.BASE_URL_6 + ApiConstants.rmpostnewentry,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        progressBar.setVisibility(View.GONE);
                        save_btn.setVisibility(View.VISIBLE);
                        Log.d("API Response", response);

                        if (response != null && !response.isEmpty()) {
                            try {
                                // Check if the response contains the success message
                                if (response.contains("Bolt Screw Forging Entry Successfully Saved")) {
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
                                        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
                                        SharedPreferences.Editor editor = sharedPreferences.edit();

                                        // Get today's date
                                        String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

                                        editor.putString(itemno, forgedEntryId); // Store the ID
                                        editor.putString(itemno + "_date", todayDate); // 🟢 Store today's date!
                                        editor.apply();

                                        Log.d("SharedPreferences", "forgedEntryId saved: " + forgedEntryId);
                                        Log.d("SharedPreferences", "Stored date: " + todayDate);

                                        // Proceed with the rest of your logic (navigate to the next activity)
                                        String deptid = getIntent().getStringExtra("SELECTED_DEPARTMENT");

                                        // Since the response is not a JSON, we can skip parsing it as JSON.
                                        // Proceed directly with the next activity navigation
                                        Intent nextIntent = new Intent(Raw_Mat_Ins.this, Bolt_Screw_Submit_Act.class);
                                        nextIntent.putExtra("forgedEntryId", forgedEntryId);
                                        nextIntent.putExtra("TOKEN", token);
                                        nextIntent.putExtra("SPID", spid);
                                        nextIntent.putExtra("SELECTED_DEPARTMENT", deptid);  // Pass deptid to the next activity
                                        startActivity(nextIntent);
                                    }
                                }

                            } catch (Exception e) {
                                progressBar.setVisibility(View.GONE);
                                save_btn.setVisibility(View.VISIBLE);
                                Log.e("API Response Error", "Error handling response: " + e.getMessage());

                                // Show an alert if parsing fails
                                new AlertDialog.Builder(Raw_Mat_Ins.this)
                                        .setTitle("Error")
                                        .setMessage("Error parsing response.")
                                        .setPositiveButton("OK", null)
                                        .show();
                            }
                        } else {
                            progressBar.setVisibility(View.GONE);
                            save_btn.setVisibility(View.VISIBLE);
                            // Handle empty response
                            new AlertDialog.Builder(Raw_Mat_Ins.this)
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
                        new AlertDialog.Builder(Raw_Mat_Ins.this)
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
        Toast.makeText(Raw_Mat_Ins.this, "Error preparing the request", Toast.LENGTH_SHORT).show();
    }
}

    public ArrayList<Uri> getImageList() {
        return imageList;  // Simply return the image list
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

            // Convert each byte into an integer (absolute value) and add to the JSONArray
            for (byte b : byteArray) {
                byteArrayJson.put(Math.abs((int) b));  // Convert each byte to absolute integer and put it in the JSONArray
            }
        }
    } catch (FileNotFoundException e) {
        e.printStackTrace();
    }

    return byteArrayJson;  // Return the JSONArray containing byte values as integers (absolute)
}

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


    private void fetchVendorData() {
        String url = "http://114.143.151.6:901/WebSalesappApi/api/OnlineQcapi/GETVendmst";

        Log.d("API URL", "fetching supplier name: " + url);  // Debug the URL

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        try {
                            // Clear any previous data
                            vendorNames.clear();
                            vendorIds.clear();
                            vendorSuggestions.clear();

                            // Parse the response
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject vendor = response.getJSONObject(i);
                                String vendorId = vendor.getString("VENDORID");
                                String vendorName = vendor.getString("VENDNAME");

                                vendorNames.add(vendorName);
                                vendorIds.add(vendorId);
                                vendorSuggestions.add(vendorName + " (" + vendorId + ")"); // Add combined suggestion
                            }

                            // Set the AutoCompleteTextView adapter
                            ArrayAdapter<String> adapter = new ArrayAdapter<>(Raw_Mat_Ins.this, android.R.layout.simple_dropdown_item_1line, vendorNames);
                            supp_name.setAdapter(adapter);

                            // Set an item click listener for the AutoCompleteTextView
                            supp_name.setOnItemClickListener((parent, view, position, id) -> {
                                // Extract the vendorId from the selected suggestion
                                String selectedSuggestion = vendorSuggestions.get(position);
                                String selectedVendorName = vendorNames.get(position);
                                String selectedVendorId = vendorIds.get(position);

                                vend_id.setText(selectedVendorId);  // Show VENDORID in TextView

                                // Optional: you can also update the AutoCompleteTextView with just the vendor name if needed
                                supp_name.setText(selectedVendorName);
                            });

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(Raw_Mat_Ins.this, "Failed to parse response", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

                    }
                }
        );

        // Add the request to the Volley queue
        Volley.newRequestQueue(this).add(jsonArrayRequest);
    }

    private void collectDataAndGoToObservations_1() { // Now, pass the collected data to the next activity
        goToBoltScrewObservations_1(finalList_1); // Send finalList to the next activity
    }

// Navigate to Bolt_Screw_Observations Activity with the collected data
private void goToBoltScrewObservations_1(ArrayList<Rm_insp_1> finalList_1) {
    Intent intent = new Intent(Raw_Mat_Ins.this, Rm_Dtl_1.class);
    intent.putParcelableArrayListExtra("productList_1", finalList_1);  // Passing the list to the next activity
    startActivity(intent);
}
    private void collectDataAndSend_1() {
        // Check if data has already been added, if yes, don't add again
        if (isDataAdded_1) {
            return; // Exit if data has already been added
        }

        // Loop through all the rows in the table layout and collect user input
        for (int i = 1; i < tableLayout_sec.getChildCount(); i++) {  // Start from index 1 to skip the header row
            TableRow row = (TableRow) tableLayout_sec.getChildAt(i);
            Log.d("CollectData", "Row " + i + " being processed");  // Log each row being processed

            // Extract the TextViews for Grade, Size, HeatNo, NoOfCoils, Qty
            TextView min = (TextView) row.getChildAt(1);  // grade column
            TextView max = (TextView) row.getChildAt(2);  // size column
            TextView cr = (TextView) row.getChildAt(3);  // heatno column
            TextView ni = (TextView) row.getChildAt(4);  // noofcoils column
            TextView mo = (TextView) row.getChildAt(5);  // qty input field

            // Create a new Screw_Class object with the collected data
            Rm_insp_1 item = new Rm_insp_1(
                    i,  // Use `i` directly as `SrNo` (starts from 1)
                    min.getText().toString(),
                    max.getText().toString(),
                    cr.getText().toString(),  // Make sure to get text from the TextView
                    ni.getText().toString(), // Convert noOfCoils to Integer
                    mo.getText().toString()          // Default quantity (or provide your actual value)
            );

            // Add this item to the list
            finalList_1.add(item);
        }

        // Remove all data rows (starting from index 1) but keep the header
        for (int i = tableLayout_sec.getChildCount() - 1; i > 0; i--) {
            tableLayout_sec.removeViewAt(i);
        }

        // Show a Toast indicating the data was added
        Toast.makeText(Raw_Mat_Ins.this, "Added to the list", Toast.LENGTH_SHORT).show();
    }

    private void collectDataAndGoToObservations() {
        // Now, pass the collected data to the next activity
        goToBoltScrewObservations(finalList); // Send finalList to the next activity
    }

    // Navigate to Bolt_Screw_Observations Activity with the collected data
    private void goToBoltScrewObservations(ArrayList<Screw_Class> finalList) {
        Intent intent = new Intent(Raw_Mat_Ins.this, Rm_Dtl.class);
        intent.putParcelableArrayListExtra("productList", finalList);  // Passing the list to the next activity
        startActivity(intent);
    }

    private void deleteLastRow_1() {
        int childCount = tableLayout_sec.getChildCount();
        if (childCount > 1) { // Ensure that there is more than one row (excluding the header row)
            tableLayout_sec.removeViewAt(childCount - 1); // Remove the last row
            rowCount_1--;  // Decrement the row count
        }
    }

    // Method called when the TextView is clicked
    public void showDatePickerDialog() {
        // Get the current date
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);

        // Create a DatePickerDialog
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                android.R.style.Theme_Holo_Light_Dialog_MinWidth, // Optional style for dialog
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(android.widget.DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                        // Format the selected date in dd-MM-yyyy format
                        Calendar selectedDate = Calendar.getInstance();
                        selectedDate.set(year, monthOfYear, dayOfMonth);

                        // Use SimpleDateFormat to format the date
                        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
                        String formattedDate = dateFormat.format(selectedDate.getTime());

                        // Set the formatted date to the TextView
                        inv_date_box.setText(formattedDate);
                    }
                },
                year, month, dayOfMonth
        );

        // Show the DatePickerDialog
        datePickerDialog.show();
    }

    private void addNewRow_1() {
        // Create a new TableRow dynamically
        TableRow newRow = new TableRow(this);
        newRow.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.MATCH_PARENT, TableRow.LayoutParams.WRAP_CONTENT));

        // Calculate the SrNo as the next number
        int nextSrNo = tableLayout_sec.getChildCount();  // Number of rows, which corresponds to the SrNo

        // Create EditTexts for the new row (for user input)
        TextView srNo = new TextView(this);
        srNo.setText(String.valueOf(nextSrNo));  // Use the nextSrNo
        srNo.setPadding(8, 8, 8, 8);
        srNo.setBackgroundResource(R.drawable.border_style);
        srNo.setGravity(Gravity.CENTER);
        srNo.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.WRAP_CONTENT));

        EditText Smin = new EditText(this);
        Smin.setText("");  // Allow the user to enter text for Grade
        Smin.setPadding(8, 8, 8, 8);
        Smin.setBackgroundResource(R.drawable.border_style);
        Smin.setGravity(Gravity.CENTER);
        Smin.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.WRAP_CONTENT));

        EditText Smax = new EditText(this);
        Smax.setText("");  // Allow the user to enter text for Size
        Smax.setPadding(8, 8, 8, 8);
        Smax.setBackgroundResource(R.drawable.border_style);
        Smax.setGravity(Gravity.CENTER);
        Smax.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.WRAP_CONTENT));

        EditText cr = new EditText(this);
        cr.setText("");  // Allow the user to enter text for Heat No
        cr.setPadding(8, 8, 8, 8);
        cr.setBackgroundResource(R.drawable.border_style);
        cr.setGravity(Gravity.CENTER);
        cr.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.WRAP_CONTENT));

        EditText ni = new EditText(this);
        ni.setText("");  // Allow the user to enter text for No of Coils
        ni.setPadding(8, 8, 8, 8);
        ni.setBackgroundResource(R.drawable.border_style);
        ni.setGravity(Gravity.CENTER);
        ni.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.WRAP_CONTENT));

        EditText mo = new EditText(this);
        mo.setText("");  // Allow the user to enter text for Qty
        mo.setPadding(8, 8, 8, 8);
        mo.setBackgroundResource(R.drawable.border_style);
        mo.setGravity(Gravity.CENTER);
        mo.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.WRAP_CONTENT));

        // Add the EditTexts to the new TableRow
        newRow.addView(srNo);
        newRow.addView(Smin);
        newRow.addView(Smax);
        newRow.addView(cr);
        newRow.addView(ni);
        newRow.addView(mo);

        // Add the new row to the TableLayout
        tableLayout_sec.addView(newRow);
    }

    private void collectDataAndSend() {
        // Check if data has already been added, if yes, don't add again
        if (isDataAdded) {
            return; // Exit if data has already been added
        }

        // Loop through all the rows in the table layout and collect user input
        for (int i = 1; i < tableLayout.getChildCount(); i++) {  // Start from index 1 to skip the header row
            TableRow row = (TableRow) tableLayout.getChildAt(i);
            Log.d("CollectData", "Row " + i + " being processed");  // Log each row being processed

            // Extract the TextViews for Grade, Size, HeatNo, NoOfCoils, Qty
            TextView grade = (TextView) row.getChildAt(1);  // grade column
            TextView size = (TextView) row.getChildAt(2);  // size column
            TextView heatno = (TextView) row.getChildAt(3);  // heatno column
            TextView noofcoils = (TextView) row.getChildAt(4);  // noofcoils column
            TextView qty = (TextView) row.getChildAt(5);  // qty input field

            // Create a new Screw_Class object with the collected data
            Screw_Class item = new Screw_Class(
                    i,  // Use `i` directly as `SrNo` (starts from 1)
                    grade.getText().toString(),
                    size.getText().toString(),
                    heatno.getText().toString(),  // Make sure to get text from the TextView
                    Integer.parseInt(noofcoils.getText().toString()), // Convert noOfCoils to Integer
                    qty.getText().toString()          // Default quantity (or provide your actual value)
            );

            // Add this item to the list
            finalList.add(item);
        }

        // Remove all data rows (starting from index 1) but keep the header
        for (int i = tableLayout.getChildCount() - 1; i > 0; i--) {
            tableLayout.removeViewAt(i);
        }

        // Show a Toast indicating the data was added
        Toast.makeText(Raw_Mat_Ins.this, "Added to the list", Toast.LENGTH_SHORT).show();
    }

    // Method to show the DatePickerDialog
    private void showDatePickerDialog(final TextView dateText) {
        // Get the current date
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        // Create a DatePickerDialog
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                Raw_Mat_Ins.this,  // Context (your Activity)
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(android.widget.DatePicker view, int selectedYear, int selectedMonth, int selectedDay) {
                        // Format the date as dd/mm/yyyy
                        String date = String.format(Locale.getDefault(), "%02d/%02d/%d", selectedDay, selectedMonth + 1, selectedYear);
                        dateText.setText(date);  // Set the selected date into the TextView
                    }
                },
                year,  // Initial year
                month, // Initial month
                day    // Initial day
        );

        // Show the DatePickerDialog
        datePickerDialog.show();
    }

    // Method to add a new row
    private void addNewRow() {
        // Create a new TableRow dynamically
        TableRow newRow = new TableRow(this);
        newRow.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.MATCH_PARENT, TableRow.LayoutParams.WRAP_CONTENT));

        // Calculate the SrNo as the next number
        int nextSrNo = tableLayout.getChildCount();  // Number of rows, which corresponds to the SrNo

        // Create EditTexts for the new row (for user input)
        TextView srNo = new TextView(this);
        srNo.setText(String.valueOf(nextSrNo));  // Use the nextSrNo
        srNo.setPadding(8, 8, 8, 8);
        srNo.setBackgroundResource(R.drawable.border_style);
        srNo.setGravity(Gravity.CENTER);
        srNo.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.WRAP_CONTENT));

        EditText grade = new EditText(this);
        grade.setText("");  // Allow the user to enter text for Grade
        grade.setPadding(8, 8, 8, 8);
        grade.setBackgroundResource(R.drawable.border_style);
        grade.setGravity(Gravity.CENTER);
        grade.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.WRAP_CONTENT));

        EditText size = new EditText(this);
        size.setText("");  // Allow the user to enter text for Size
        size.setPadding(8, 8, 8, 8);
        size.setBackgroundResource(R.drawable.border_style);
        size.setGravity(Gravity.CENTER);
        size.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.WRAP_CONTENT));

        EditText heatNo = new EditText(this);
        heatNo.setText("");  // Allow the user to enter text for Heat No
        heatNo.setPadding(8, 8, 8, 8);
        heatNo.setBackgroundResource(R.drawable.border_style);
        heatNo.setGravity(Gravity.CENTER);
        heatNo.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.WRAP_CONTENT));

        EditText noOfCoils = new EditText(this);
        noOfCoils.setText("");  // Allow the user to enter text for No of Coils
        noOfCoils.setPadding(8, 8, 8, 8);
        noOfCoils.setBackgroundResource(R.drawable.border_style);
        noOfCoils.setGravity(Gravity.CENTER);
        noOfCoils.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.WRAP_CONTENT));

        EditText qty = new EditText(this);
        qty.setText("");  // Allow the user to enter text for Qty
        qty.setPadding(8, 8, 8, 8);
        qty.setBackgroundResource(R.drawable.border_style);
        qty.setGravity(Gravity.CENTER);
        qty.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.WRAP_CONTENT));

        // Add the EditTexts to the new TableRow
        newRow.addView(srNo);
        newRow.addView(grade);
        newRow.addView(size);
        newRow.addView(heatNo);
        newRow.addView(noOfCoils);
        newRow.addView(qty);

        // Add the new row to the TableLayout
        tableLayout.addView(newRow);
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

    // Method to delete the last row
    private void deleteLastRow() {
        int childCount = tableLayout.getChildCount();
        if (childCount > 1) { // Ensure that there is more than one row (excluding the header row)
            tableLayout.removeViewAt(childCount - 1); // Remove the last row
            rowCount--;  // Decrement the row count
        }
    }
}
