package com.technos.salesperson.Activity;

import static android.content.ContentValues.TAG;
import static com.technos.salesperson.Adapter.ApiConstants.BASE_URL_6;
import static com.technos.salesperson.Adapter.ApiConstants.batchwise_pdf;
import static com.technos.salesperson.Adapter.ApiConstants.invoice_2;
import static com.technos.salesperson.Adapter.ApiConstants.invoicewise_pdf;

import android.annotation.SuppressLint;
import android.app.TimePickerDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.technos.salesperson.Adapter.ApiConstants;
import com.technos.salesperson.Adapter.GlobalData;
import com.technos.salesperson.Adapter.Machine;
import com.technos.salesperson.Adapter.MenuItem;
import com.technos.salesperson.Adapter.MyExceptionHandler;
import com.technos.salesperson.Adapter.qcreportbytearrayrequest;

import com.technos.salesperson.ONLINEQC.Prod_Entry_Save_Act;
import com.technos.salesperson.ONLINEQC.QCLogin;
import com.technos.salesperson.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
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

public class Trial_Activity extends AppCompatActivity {

//   private Button draw_btn;
//    BarChart barChart;
//    private List<String> titlelist = new ArrayList<>();
//    private ArrayAdapter<String> adapter;

    //    private AutoCompleteTextView macNoBox;
//    private TextView machineUIDText, machineDescText;
//    private RequestQueue requestQueue;
//    private ArrayList<Machine> machineList = new ArrayList<>();
//    private ArrayAdapter<String> machineIDAdapter;
//    private TextView timeTextView1, timeTextView2;
//
//    private AutoCompleteTextView uomBox;
//    private ArrayList<Machine> machineList = new ArrayList<>();
//    private ArrayAdapter<String> machineIDAdapter;
//    private int hour, minute;
    private ImageView myImageView;
    private ImageButton btnCancelOverlay;
    private RequestQueue queue;
    private StringRequest stringRequest;

    private Button report;
    private static final String REQUEST_TAG = "image_request";
    private static final int PERMISSION_REQUEST_CODE = 101;
    String token = "aOCIbdFZHOrqXlIjfh_Tg7Zybibk0uii10qG6onOJqmYlStgH3_AP8fp9rnvkxDp6ceSOZX_CND5OQPXMxR5aC6bCFQ6mLV_cgbe3rbWETACRSqE3fW80MAbTWRu3160uyngjB1frrT2C8UPRU_BX1_jycdZAzDnwyH-A60JNFThfCwCrS1fnfKMjoBsuSgvJCXT6j2swgGudySgb8WUGAY11H4BmEL683wKs4fxvEBjLx6oRKVUPxmiHDEZjJ95TRyYgC7ZEPNvI538cPQMH4FxBlH9YC4_jTqYleQcISS3s52x0AqmiV1IDRwRw83c4sba0uFQzXVTmzVYsL17ew";

    private static final String PDF_URL =
            "http://172.16.1.106/WebSalesappApi/api/reportapi/GetOnlineqcreportpdf?stronqcuid=BLTFG/00000003&strdbnm=AGDATA";

    private boolean isMethodCalled = false; // Flag to track if the method is already called

//    String token = "JrbsfvLKZyo-WNdINWPMMp2ggWrFk2sbAnUU0zFYNKNPbRv_hiR9UQDhB49oN9NYGfGOHpuxzOnNXYgqS0JSdLvZw02R0TwKd5j61H2FsZ5jtGdPigo6sTNy_n2LErQ819t-01boXsB0owl9SfeTuU-FpabJuw_SYSXDbrD2WombSXCbeIRmWCl29nf4XFfpIrG4c6cN6C08co8E9fsJCnbJ6DpGaPj2V57K0DHTX-XFkDdCmdIStOsQpKK2LXaibrEUzx_Q1yI1ZGFBXz-9eomzaDOvr2pIf-CDCwh9iOlG6Q4DLRUzHqVBuiY_tXLvWVnkhIuFa_pLCQTminpCHw";

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trial);

        report = findViewById(R.id.report);

        fetchPdf();

//        report.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                fetchPdf();
//            }
//        });
     //   updtextrawstg = findViewById(R.id.updtextrawstg);

//        updtextrawstg.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                if (!isMethodCalled) {  // Only call the method if it hasn't been called yet
//                    produpdatextrawstg();
//                    isMethodCalled = true; // Set the flag to true after calling the method
//                } else {
//                    // Optionally show a message or feedback to the user indicating the method has already been called
//                    Toast.makeText(Trial_Activity.this, "Method already called, please proceed further.", Toast.LENGTH_SHORT).show();
//                }
//
//            }
//        });
//
//        allprocess.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                onemethod();
//            }
//        });
//        myImageView = findViewById(R.id.my_image_view);
//        btnCancelOverlay = findViewById(R.id.btn_cancel_overlay);
//
//        queue = Volley.newRequestQueue(this);
//
//        fetchImageUsingVolley();
//
//        btnCancelOverlay.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//
//                // Cancel Volley request
//                if (queue != null) {
//                    queue.cancelAll(REQUEST_TAG);
//                }
//
//                // Clear image
//                myImageView.setImageDrawable(null);
//
//                // Optionally hide the cancel button itself after clearing
//                btnCancelOverlay.setVisibility(View.GONE);
//            }
//        });
       // uomBox = findViewById(R.id.uom_box);

//        timeTextView1 = findViewById(R.id.timeTextView1);
//        timeTextView2 = findViewById(R.id.timeTextView2);
//
//        // Get the current time
//        Calendar calendar = Calendar.getInstance();
//        hour = calendar.get(Calendar.HOUR_OF_DAY);
//        minute = calendar.get(Calendar.MINUTE);
//
//        // Set onClickListener for the first TextView
//        timeTextView1.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                openTimePickerDialog(timeTextView1);
//            }
//        });
//
//        // Set onClickListener for the second TextView
//        timeTextView2.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                openTimePickerDialog(timeTextView2);
//            }
//        });
//
//        fetchuom();

//        fetchsampleapi();
//        fetchapi();
       // fetchwire();
//
//        adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line,titlelist);
        //  idj.setadapter(adapter);

//        barChart = findViewById(R.id.barChart);
//        draw_btn = findViewById(R.id.draw_btn);
//
//        draw_btn.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                fetchnetyearlyamnt();
//            }
//        });

//        macNoBox = findViewById(R.id.mac_no_box); // AutoCompleteTextView
//        machineUIDText = findViewById(R.id.mac_station_box); // TextView for MachineUID
//        machineDescText = findViewById(R.id.mac_name_box); // TextView for MachineDesc

//        requestQueue = Volley.newRequestQueue(this);
//
//        fetchMachine(); // Example query parameters
//
//        // Set up AutoCompleteTextView
//        macNoBox.setThreshold(1); // Show suggestions after 1 character is typed
//        macNoBox.setAdapter(machineIDAdapter);
//
//        macNoBox.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                // Show the dropdown when the AutoCompleteTextView is clicked
//                macNoBox.showDropDown();
//            }
//        });
//
//// Inside onCreate or your relevant method:
//        macNoBox.setOnItemClickListener(new AdapterView.OnItemClickListener() {
//            @Override
//            public void onItemClick(AdapterView<?> parentView, View selectedItemView, int position, long id) {
//                // Get the selected MachineID
//                String selectedMachineID = (String) parentView.getItemAtPosition(position);
//
//                // Find the corresponding Machine object using the selected MachineID
//                for (Machine machine : machineList) {
//                    if (machine.getMachineID().equals(selectedMachineID)) {
//                        // Set the corresponding MachineUID and MachineDesc in the TextViews
//                        machineUIDText.setText(machine.getMachineUID());
//                        machineDescText.setText(machine.getMachineDesc());
//                        break;
//                    }
//                }
//            }
//        });
//
//    }
//
//    private void fetchMachine() {
//
//        String url = "http://172.16.1.106/WebSalesappApi/api/Prodentry/ProdMachinelist?prdentitem=S088020520&prdentitemwsiid=26496&prdentitemprcno=3&prdentitemploc=TH&prdentitembtch=NA&prdrepid=20461&MCATID=4&prodtyid=4";
//
//        Log.d(TAG, "fetching machine: " + url);
//
//        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
//                new Response.Listener<JSONArray>() {
//                    @Override
//                    public void onResponse(JSONArray response) {
//                        machineList.clear();
//                        ArrayList<String> machineIDSuggestions = new ArrayList<>();
//                        JSONObject fullResponse = null;  // Variable to store the full response
//
//                        try {
//                            // Store the full response in the SharedPreferences
//                            fullResponse = new JSONObject();
//                            fullResponse.put("response", response);
//
//                            // Convert the response to a string and save in SharedPreferences
//                            String fullResponseString = fullResponse.toString();
//
//                            // Get the SharedPreferences editor to save data
//                            SharedPreferences sharedPreferences = getSharedPreferences("MachineData", MODE_PRIVATE);
//                            SharedPreferences.Editor editor = sharedPreferences.edit();
//
//                            // Save the full response string in SharedPreferences
//                            editor.putString("fullMachineResponse", fullResponseString);
//                            editor.apply();  // Apply changes to SharedPreferences
//
//                            // Log to confirm storing
//                            Log.d(TAG, "Full Response Stored in SharedPreferences: " + fullResponseString);
//
//                            // You can also log the individual machine details if necessary
//                            for (int i = 0; i < response.length(); i++) {
//                                JSONObject machineObject = response.getJSONObject(i);
//                                String machineID = machineObject.getString("MachineID");
//                                String machineUID = machineObject.getString("MachineUID");
//                                String machineDesc = machineObject.getString("MachineDesc");
//
//                                // Add to machine list and suggestions
//                                machineList.add(new Machine(machineID, machineUID, machineDesc));
//                                machineIDSuggestions.add(machineID);
//                            }
//
//                            // Set up the adapter for AutoCompleteTextView
//                            machineIDAdapter = new ArrayAdapter<>(Trial_Activity.this, android.R.layout.simple_dropdown_item_1line, machineIDSuggestions);
//                            macNoBox.setAdapter(machineIDAdapter);
//
//                            sendPostRequest();
//
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//                    }
//                },
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        error.printStackTrace();
//                        // Handle error here
//                    }
//                }) {
//
//            @Override
//            public Map<String, String> getHeaders() throws AuthFailureError {
//                Map<String, String> headers = new HashMap<>();
//                // Replace token with the actual value
//                headers.put("Authorization", "Bearer " + token);
//                headers.put("Content-Type", "application/json");
//                headers.put("Accept", "application/json");
//
//                Log.d("API_HEADERS", "Authorization: Bearer " + token);
//                return headers;
//            }
//        };
//
//        // Set the retry policy for the request
//        jsonArrayRequest.setRetryPolicy(new DefaultRetryPolicy(
//                700000,  // Timeout in milliseconds
//                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
//                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
//
//        // Add the request to the Volley request queue
//        Volley.newRequestQueue(this).add(jsonArrayRequest);
//    }
//
//    private void sendPostRequest() {
//        // Retrieve the stored object from SharedPreferences
//        SharedPreferences sharedPreferences = getSharedPreferences("MachineData", MODE_PRIVATE);
//        String storedResponseString = sharedPreferences.getString("fullMachineResponse", null);
//
//        if (storedResponseString != null && !storedResponseString.isEmpty()) {
//            try {
//                // Log the stored JSON string to inspect its content
//                Log.d(TAG, "Stored Response String: " + storedResponseString);
//
//                // Parse the stored response string back to a JSONObject
//                JSONObject fullResponse = new JSONObject(storedResponseString);
//
//                // Check if 'response' array exists and is not empty
//                if (fullResponse.has("response") && fullResponse.getJSONArray("response").length() > 0) {
//                    // Extract the first machine object from the response array
//                    JSONArray responseArray = fullResponse.getJSONArray("response");
//                    JSONObject machineObject = responseArray.getJSONObject(0);
//
//                    // Log the machine object to check the data
//                    Log.d(TAG, "Machine Object sending: " + machineObject.toString());  // Log the machine object
//
//                    // Prepare the request body directly with the machine data (no nested object)
//                    JSONObject requestBody = machineObject; // Directly pass the machine object without wrapping in another key
//
//                    // Add other parameters to the request body
//                    // You can add additional fields here as needed, or add them in the URL if preferred
//                    requestBody.put("prdentitem", "S088020520");
//                    requestBody.put("prdentitemwsiid", "26496"); // You can dynamically pass this if needed
//                    requestBody.put("prdentitemprcno", "1");
//                    requestBody.put("prdentitemploc", "FG");
//                    requestBody.put("prdentitembtch", "NA");
//                    requestBody.put("prdrepid", "20432");
//                    requestBody.put("MCATID", "2"); // You can pass this dynamically too
//                    requestBody.put("prodtyid", "1");
//
//                    // Log the request body before sending
//                    Log.d(TAG, "Request Body: " + requestBody.toString());
//
//                    // Define the URL for the POST request
//                    String url = "http://172.16.1.106/WebSalesappapi/api/Prodentry/Prodselmacndtl?prdentitem=S088020520&prdentitemwsiid=26496&prdentitemprcno=1&prdentitemploc=FG&prdentitembtch=NA&prdrepid=20432&MCATID=2&prodtyid=1";
//
//                    // Create a JsonObjectRequest to make the POST request
//                    JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, requestBody,
//                            new Response.Listener<JSONObject>() {
//                                @Override
//                                public void onResponse(JSONObject response) {
//                                    // Handle the response here
//                                    Log.d(TAG, "POST response: " + response.toString());
//                                    handlePostResponse(response);
//                                }
//                            },
//                            new Response.ErrorListener() {
//                                @Override
//                                public void onErrorResponse(VolleyError error) {
//                                    // Handle error here
//                                    error.printStackTrace();
//                                }
//                            }) {
//
//                        @Override
//                        public Map<String, String> getHeaders() throws AuthFailureError {
//                            Map<String, String> headers = new HashMap<>();
//                            headers.put("Authorization", "Bearer " + token);
//                            headers.put("Content-Type", "application/json");
//                            headers.put("Accept", "application/json");
//
//                            Log.d("API_HEADERS", "Authorization: Bearer " + token);
//                            return headers;
//                        }
//                    };
//
//                    // Set the retry policy for the request (optional)
//                    jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
//                            700000,  // Timeout in milliseconds
//                            DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
//                            DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
//
//                    // Add the request to the Volley request queue
//                    Volley.newRequestQueue(this).add(jsonObjectRequest);
//
//
//                } else {
//                    Log.d(TAG, "'response' array is empty or not found in stored data.");
//                }
//
//            } catch (Exception e) {
//                e.printStackTrace();
//                Log.e(TAG, "Error parsing stored response or preparing POST request: " + e.getMessage());
//            }
//        } else {
//            Log.d(TAG, "No stored response found in SharedPreferences or the stored response is empty.");
//        }
//    }
//
//    private void handlePostResponse(JSONObject response) {
//        try {
//            // Extract the required parts from the response
//            JSONObject stProcessStock = response.getJSONObject("st_ProcessStock");
//            JSONObject stProdRepsubtbl1 = response.getJSONObject("st_ProdRepsubtbl1");
//
//            // Log the parts to verify
//            Log.d(TAG, "st_ProcessStock: " + stProcessStock.toString());
//            Log.d(TAG, "st_ProdRepsubtbl1: " + stProdRepsubtbl1.toString());
//
//            // Get SharedPreferences editor to store the response parts
//            SharedPreferences sharedPreferences = getSharedPreferences("APIResponseData", MODE_PRIVATE);
//            SharedPreferences.Editor editor = sharedPreferences.edit();
//
//            // Store st_ProcessStock in SharedPreferences
//            editor.putString("st_ProcessStock", stProcessStock.toString());
//
//            // Store st_ProdRepsubtbl1 in SharedPreferences
//            editor.putString("st_ProdRepsubtbl1", stProdRepsubtbl1.toString());
//
//            // Apply changes to SharedPreferences
//            editor.apply();
//
//            // Log to confirm that the data has been saved
//            Log.d(TAG, "Data saved to SharedPreferences");
//
//        } catch (Exception e) {
//            e.printStackTrace();
//            Log.e(TAG, "Error storing response data: " + e.getMessage());
//        }
//    }
        //fetchIsoDocNumberForDepartment();
       // fetchMachine();
    }

//    private boolean checkPermission() {
//        int result = ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE);
//        return result == PackageManager.PERMISSION_GRANTED;
//    }
//
//    // ✅ Request permission
//    private void requestPermission() {
//        ActivityCompat.requestPermissions(this,
//                new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE},
//                PERMISSION_REQUEST_CODE);
//    }

    private String getUniqueFileName() {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        return "OnlineQCReport_" + timeStamp + ".pdf";
    }

    // ✅ Fetch and save PDF file
    private void fetchPdf() {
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
                            Toast.makeText(Trial_Activity.this,
                                    "Error saving PDF: " + e.getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(Trial_Activity.this,
                                "Error fetching PDF: " + error.getMessage(),
                                Toast.LENGTH_SHORT).show();
                        Log.e("PDF_FETCH", "Error: ", error);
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

    private void onemethod() {
        Log.d("weolcome to one method","wlcome to one method");
        secondmethod();
    }

    private void secondmethod() {
        Log.d("weolcome to one method","wlcome to second method");
        if (!isMethodCalled) {
            // Avoid calling the method here if it's already been triggered by the button
            produpdatextrawstg(); // Call your method here
        } else {
            // Call finaladdprodentry(token) if the method was already triggered earlier
            finaladdprodentry();
        }
    }


    private void produpdatextrawstg() {
        Log.d("weolcome to xtra wstg","wlcome to xtra wstg");
        finaladdprodentry();
    }
    private void finaladdprodentry() {
        Log.d("weolcome to last method","wlcome to last method");
    }


    private void fetchImageUsingVolley() {
        String url = "http://172.16.1.106/WebSalesappApi/api/OnlineQcapi/GetItemDInImage?stritemno=0933BH021025";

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

                            myImageView.setImageBitmap(decodedByte);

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

    @Override
    protected void onResume() {
        super.onResume();
        // Reset the flag when the activity is resumed (when user returns to the activity)
        isMethodCalled = false;
    }

//    private void fetchMachine() {
//        // Original URL
//        String url = "http://172.16.1.106/WebSalesappApi/api/Prodentry/ProdMachinelist?prdentitem=S088020520&prdentitemwsiid=26496&prdentitemprcno=3&prdentitemploc=TH&prdentitembtch=NA&prdrepid=20461&MCATID=4&prodtyid=4";
//
//        Log.d(TAG, "Fetching machine data from URL: " + url);
//
//        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
//                new Response.Listener<JSONArray>() {
//                    @Override
//                    public void onResponse(JSONArray response) {
//                        Log.d(TAG, "Response received: " + response.toString());
//
//                        if (response != null && response.length() > 0) {
//                            try {
//                                // Assuming the response is a JSONArray of machine objects directly
//                                machineList.clear();
//                                //machineIDSuggestions.clear();
//
//                                for (int i = 0; i < response.length(); i++) {
//                                    JSONObject machineObject = response.getJSONObject(i);
//
//                                    String machineID = machineObject.optString("MachineID");
//                                    String machineUID = machineObject.optString("MachineUID");
//                                    String machineDesc = machineObject.optString("MachineDesc");
//                                    String EMPNAME = machineObject.optString("EMPNAME");
//
//                                    machineList.add(new Machine(machineID, machineUID, machineDesc, EMPNAME));
//                                   // machineIDSuggestions.add(machineID);
//                                }
//
//                                // Save to SharedPreferences as a stringified JSONArray (optional)
//                                SharedPreferences sharedPreference = getSharedPreferences("Prodst_ProdRepsubtbl1", MODE_PRIVATE);
//                                SharedPreferences.Editor editor = sharedPreference.edit();
//                                editor.putString("st_ProdRepsubtbl1", response.toString());
//                                editor.apply();
//
//                                // Set up the adapter for AutoCompleteTextView
////                                machineIDAdapter = new ArrayAdapter<>(Trial_Activity.this,
////                                        android.R.layout.simple_dropdown_item_1line, machineIDSuggestions);
////
////                                // Assuming you have an AutoCompleteTextView named machineAutoCompleteTextView
////                                machineAutoCompleteTextView.setAdapter(machineIDAdapter);
////
////                                Log.d(TAG, "Machine list updated with " + machineIDSuggestions.size() + " machine IDs.");
//
//                                // Call retrieveMachineData after successfully updating list
//                                retrieveMachineData();
//
//                            } catch (JSONException e) {
//                                Log.e(TAG, "Error parsing JSON response: " + e.getMessage());
//                                e.printStackTrace();
//                            }
//                        } else {
//                            Log.d(TAG, "Response is empty or null.");
//                        }
//                    }
//                },
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        Log.e(TAG, "API Error: " + error.getMessage());
//                        if (error.getCause() != null) error.getCause().printStackTrace();
//                    }
//                }) {
//            @Override
//            public Map<String, String> getHeaders() throws AuthFailureError {
//                Map<String, String> headers = new HashMap<>();
//                headers.put("Authorization", "Bearer " + token);
//                headers.put("Content-Type", "application/json");
//                headers.put("Accept", "application/json");
//
//                Log.d("API_HEADERS", "Authorization: Bearer " + token);
//                return headers;
//            }
//        };
//
//        // Retry policy
//        jsonArrayRequest.setRetryPolicy(new DefaultRetryPolicy(
//                700000,  // Timeout in milliseconds
//                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
//                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
//
//        // Add request to queue
//        Volley.newRequestQueue(this).add(jsonArrayRequest);
//    }
//
//    private void retrieveMachineData() throws JSONException {
//        SharedPreferences sharedPreference = getSharedPreferences("Prodst_ProdRepsubtbl1", MODE_PRIVATE);
//        String Prodst_ProdRepsubtbl1String = sharedPreference.getString("st_ProdRepsubtbl1", null);
//
//        JSONArray jsonArray = new JSONArray(Prodst_ProdRepsubtbl1String);
//        JSONObject firstObj = jsonArray.getJSONObject(0);
//
//        String line_no = firstObj.optString("EMPUID", "No value found");
//
//
//        Log.d("lineno","lineno output" + line_no);
//    }
//
//
//    private void fetchuom() {
//        // Initialize Volley request queue
//        RequestQueue queue = Volley.newRequestQueue(this);
//
//// API URL
//        String url = "http://172.16.1.106/WebSalesappApi/api/Prodentry/Produomlist";
//
//// Create the GET request
//        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
//                new Response.Listener<JSONArray>() {
//                    @Override
//                    public void onResponse(JSONArray response) {
//                        List<String> uomList = new ArrayList<>();
//
//                        // Parse the response and extract UOM
//                        try {
//                            for (int i = 0; i < response.length(); i++) {
//                                JSONObject uomObj = response.getJSONObject(i);
//                                String uom = uomObj.getString("UOM");
//                                uomList.add(uom); // Add the UOM value to the list
//                            }
//
//                            // After fetching UOM values, populate AutoCompleteTextView
//                            setupAutoCompleteTextView(uomList);
//
//                        } catch (JSONException e) {
//                            e.printStackTrace();
//                        }
//                    }
//                },
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        // Handle error
//                        error.printStackTrace();
//                    }
//                }) {
//
//            @Override
//            public Map<String, String> getHeaders() throws AuthFailureError {
//                Map<String, String> headers = new HashMap<>();
//                headers.put("Authorization", "Bearer " + token);
//                headers.put("Content-Type", "application/json");
//                headers.put("Accept", "application/json");
//                Log.d("API_HEADERS", "Authorization: Bearer " + token);
//                return headers;
//            }
//        };
//
//
//        queue.add(request);
//
//    }
//
//    private void openTimePickerDialog(final TextView textView) {
//        // TimePickerDialog takes a listener and the current time to show
//        TimePickerDialog timePickerDialog = new TimePickerDialog(
//                Trial_Activity.this,
//                new TimePickerDialog.OnTimeSetListener() {
//                    @Override
//                    public void onTimeSet(TimePicker view, int hourOfDay, int minuteOfHour) {
//                        // Format the time in hh:mm
//                        String time = String.format("%02d:%02d", hourOfDay, minuteOfHour);
//                        // Set the time on the respective TextView
//                        textView.setText(time);
//                    }
//                },
//                hour,
//                minute,
//                true // Use 24-hour format
//        );
//        timePickerDialog.show();
//    }
//
//    // Setup the AutoCompleteTextView with the UOM data
//    private void setupAutoCompleteTextView(List<String> uomList) {
//        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, uomList);
//        uomBox.setAdapter(adapter);
//
//        // Trigger suggestion dropdown on first click
//        uomBox.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                if (uomBox.getText().length() == 0) {
//                    uomBox.showDropDown();
//                }
//            }
//        });
    }


//    private void fetchwire() {
//
//        RequestQueue requestQueue = Volley.newRequestQueue(this);
//        int prc = 2;  // Change this value to test the condition
//
//// Step 2: Define the URL
//        String url = "http://172.16.1.106/WebSalesappApi/api/Prodentry/ProdWiresizedtl?prdentitem=S088020520&prdentitemprcno=3";
//
//// Step 3: Create the JsonArrayRequest
//        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
//                Request.Method.GET, url, null,
//                new Response.Listener<JSONArray>() {
//                    @Override
//                    public void onResponse(JSONArray response) {
//                        try {
//                            for (int i = 0; i < response.length(); i++) {
//                                JSONObject item = response.getJSONObject(i);
//                                String hitem = item.getString("hitem");
//                                String heatNo = item.getString("HeatNo");
//                                String ditem = item.getString("ditem");
//
//                                // Log or use the values as needed
//                                Log.d("API_RESPONSE", "hitem: " + hitem);
//                                Log.d("API_RESPONSE", "HeatNo: " + heatNo);
//                                Log.d("API_RESPONSE", "ditem: " + ditem);
//                            }
//                            // Conditional check based on prc value
//                            if (prc == 1) {
//                                // If prc is 1, call the prc() method
//                                prcMethod();
//                            } else {
//                                // If prc is not 1, call the condtml() method
//                                condtmlMethod();
//                            }
//
//                        } catch (JSONException e) {
//                            e.printStackTrace();
//                            Toast.makeText(getApplicationContext(), "JSON Parsing Error", Toast.LENGTH_SHORT).show();
//                        }
//                    }
//                },
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        error.printStackTrace();
//                        Toast.makeText(getApplicationContext(), "API Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
//                    }
//                }
//        ) {
//            @Override
//            public Map<String, String> getHeaders() throws AuthFailureError {
//                Map<String, String> headers = new HashMap<>();
//                String token = "pMH07NmO6ICV-9kyWKdpELJb64MmkxShYVvmngu3JJFON3tuczXIcDExryl5OFJm8_95p7Lo0MUEME0iGYJfWvm3hzJ1NysEVpitTMqYTroDYyLtmiZnvS2HbhczvBKX1uLutuHpP03RQWYl87TNbKPozKFCQXG13qy1tQwK0jxZ1VRPs9S-6f8jixAAwhYsPxpRFFGWtNGU2my1T1INNVOQ7NmxvqIkizPpSq_AhY2lPpjbqatO3pRETUsXs9jSWhOwg8x44Y9LRu2zHFzkVqg5DzY__RzZrqsJRb2i8U-vCwYTqW7g_pU87lEN56Ii00odJY2qtdPAG0dS_zRsxw";
//                headers.put("Authorization", "Bearer " + token);
//                headers.put("Content-Type", "application/json");
//                headers.put("Accept", "application/json");
//                return headers;
//            }
//        };
//// Step 4: Add the request to the queue
//        requestQueue.add(jsonArrayRequest);
//
//    }
//    private void prcMethod() {
//        Log.d("API_SUCCESS", "prc == 1, Calling prcMethod.");
//    }
//
//    private void condtmlMethod() {
//        Log.d("API_SUCCESS", "prc != 1, Calling condtmlMethod.");
//    }

//    private void fetchIsoDocNumberForDepartment() {
//        // Hardcoded department value from dropdown
//        String department = "Wire Annealing";  // Dropdown value
//
//        // Make the Volley request
//        String url = "https://aplhome.info/WebSalesappApi/api/OnlineQcapi/GETISOONQCDOC";
//
//        // Make a request to the API
//        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
//                new Response.Listener<JSONArray>() {
//                    @Override
//                    public void onResponse(JSONArray response) {
//                        String isoDocNum = null;
//
//                        // Loop through the response
//                        for (int i = 0; i < response.length(); i++) {
//                            try {
//                                JSONObject jsonObject = response.getJSONObject(i);
//                                String modDesc = jsonObject.getString("MODDESC").trim(); // Get MODDESC
//
//                                // Normalize both the department (dropdown) and MODDESC (API) for comparison
//                                if (compareDescription(modDesc, department)) {
//                                    isoDocNum = jsonObject.getString("ISODOCNUM"); // Get ISODOCNUM
//                                    break; // Stop once we find the matching MODDESC
//                                }
//                            } catch (JSONException e) {
//                                e.printStackTrace();
//                                // Log error in case of invalid JSON structure or key issues
//                                Log.e("JSON Parsing Error", "Error parsing response: " + e.getMessage());
//                            }
//                        }
//
//                        // Update UI with the ISODOCNUM value
//                        if (isoDocNum != null) {
//                            // Display ISODOCNUM on your UI (e.g., TextView)
//                            TextView isoDocNumTextView = findViewById(R.id.isoDocNumTextView);
//                            isoDocNumTextView.setText(isoDocNum);
//                        } else {
//                            // Handle case where no matching MODDESC was found
//                            Log.e("ISO Doc Not Found", "No matching MODDESC found for department: " + department);
//                        }
//                    }
//                },
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        Log.e("API Error", "Error response from API: " + error.getMessage());
//                        // Optionally, show a toast or dialog to inform the user
//                        Toast.makeText(getApplicationContext(), "Error fetching data from API", Toast.LENGTH_SHORT).show();
//                    }
//                }
//        ) {
//            @Override
//            public Map<String, String> getHeaders() throws AuthFailureError {
//                Map<String, String> headers = new HashMap<>();
//                String token = "EU9YWrJWOSpVVgCm0TjDxD9MnvorZT76rKFsedbMLbNi1IVT5tyOUbYVL0akW8zGCDCSy7cD15sQn2oCPj-7ImtQVpc6Q27KTHDt5zMg_UISap6l7JITs5F_FJz1zc1vxpSIpmfcUi6NKh5oYxVTQmoupdi_riDdxZgPbRBYtRC3MG1S4rG5lBurli-E-0_By5315AocQJHv42gQJBjCTdULeJZGVBbEiEDHSHl2uote1BONBW4YM5tRcwyBKWFbx4U2mz6sr16vCeQp_MgET9t63jWKwo6ZXYSqAZkr8dT8iWhOctfB-vUTZMWulsRardSBP3PC6IhXAPN2Yl_QEw";
//                headers.put("Authorization", "Bearer " + token);
//                headers.put("Content-Type", "application/json");
//                headers.put("Accept", "application/json");
//                return headers;
//            }
//        };
//
//        // Add the request to the request queue
//        Volley.newRequestQueue(this).add(request);
//    }
//
//    // Helper method to compare MODDESC and department (case-insensitive, trimmed)
//    private boolean compareDescription(String modDesc, String department) {
//        return modDesc != null && department != null &&
//                modDesc.trim().equalsIgnoreCase(department.trim());
//    }





//    private void fetchapi() {
//
//        String url = "https://jsonplaceholder.typicode.com/todos/1";
//
//        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null, new Response.Listener<JSONObject>() {
//            @Override
//            public void onResponse(JSONObject  response) {
//                    try {
//                     //   JSONObject jsonObject = response.getJSONObject(i);
//                        String title = response.getString("TITLE");
//                        titlelist.add(title);
//
//                        adapter.notifyDataSetChanged();
//
//                    } catch (JSONException e) {
//                        e.printStackTrace();
//                    }
//
//
//                     }
//            },
//        new Response.ErrorListener(){
//            @Override
//            public void onErrorResponse(VolleyError error){
//                    error.printStackTrace();
//                Toast.makeText(Trial_Activity.this, "", Toast.LENGTH_SHORT).show();
//                Log.e("error","print" + error);
//                }
//
//        });
//        Volley.newRequestQueue(this).add(jsonObjectRequest);
//    }
//
//    private void fetchsampleapi() {
//        String url = "https://jsonplaceholder.typicode.com/todos/1";
//
//        JsonArrayRequest arrayRequest = new JsonArrayRequest(Request.Method.GET, url, null, new Response.Listener<JSONArray>() {
//            @Override
//            public void onResponse(JSONArray response) {
////                for (int i = 0; i <response.length(); i++){
////                    try {
////                            JSONObject object = response.getJSONObject(i);
////                            String title = object.getString("title");
////                            Log.d("api response", "title mess:" + title);
////                    } catch (JSONException e){
////                        e.printStackTrace();
////                    }
////                }
//
//                }
//            },
//            new Response.ErrorListener(){
//                @Override
//                public void onErrorResponse(VolleyError error) {
//                    error.printStackTrace();
//                }
//        });
//        Volley.newRequestQueue(this).add(arrayRequest);
//    }

//    private void fetchnetyearlyamnt() {
//        RequestQueue requestQueue = Volley.newRequestQueue(this);
//        String url = ApiConstants.BASE_URL_6
//                + ApiConstants.salesprsn_yrlyamnt
//                + "?spid=" + "0001"
//                + "&strdbnm=" + "AGDATA"
//                + "&mnthno=" + "05";
//
//        Log.d("API_URL", "yearly payment URL: " + url);
//
//
//        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
//                Request.Method.GET,
//                url,
//                null,
//                response -> {
//                    try {
//                        String invweightyrly = response.getString("INVWEIGHTYRLY");
//                        String invweight = response.getString("INVWEIGHT");
//                        String invnet = response.getString("INVNET");
//                        String invNetYrly = response.getString("INVNETYRLY");
//                        String totaloutamnt = response.getString("TOTALOUTAMT");
//                        String amntalarg = response.getString("AMTANLTARG");
//
//                        // Parse values to float
//                        float weightYrly = Float.parseFloat(invweightyrly);
//                        float netYrly = Float.parseFloat(invNetYrly);
//                        float totalOut = Float.parseFloat(totaloutamnt);
//                        float amtTarget = Float.parseFloat(amntalarg);
//                        float invweights = Float.parseFloat(invweight);
//                        float invnets = Float.parseFloat(invnet);
//
//                        List<BarEntry> entries = new ArrayList<>();
//                        entries.add(new BarEntry(0, invweights));
//                        entries.add(new BarEntry(1, invnets));
//                        entries.add(new BarEntry(2, weightYrly));
//                        entries.add(new BarEntry(3, netYrly));
//                        entries.add(new BarEntry(4, totalOut));
//                        entries.add(new BarEntry(5, amtTarget));
//
//                        BarDataSet dataSet = new BarDataSet(entries, "Yearly Stats");
//                        dataSet.setColors(Color.BLUE, Color.GREEN, Color.MAGENTA, Color.RED,Color.CYAN,Color.YELLOW);
//                        dataSet.setValueTextSize(14f);
//                        barChart.getLegend().setEnabled(false);
//
//
//                        BarData barData = new BarData(dataSet);
//
//                        // Setup chart
//                        barChart.setData(barData);
//
//                        // Set labels
//                        String[] labels = new String[]{"INV Weight","INV Net","INV Weight\n Yrly", "INV Net\n Yrly", "Total OutAmt", "Target"};
//                        XAxis xAxis = barChart.getXAxis();
//                        xAxis.setLabelRotationAngle(-45f); // Rotate 45 degrees
//                        xAxis.setGranularity(1f);
//                        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
//                        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
//
//                        barChart.getDescription().setEnabled(false);
//                        barChart.animateY(1000);
//                        barChart.invalidate(); // Refresh chart
//                        barChart.setExtraBottomOffset(50f); // Add space below X-axis
//                    } catch (JSONException e) {
//                        e.printStackTrace();
//                    }
//    },
//    error -> {
//        error.printStackTrace();
//        Log.e("API_ERROR", "Error fetching data: " + error.getMessage());
//    }
//        ) {
//        @Override
//        public Map<String, String> getHeaders() throws AuthFailureError {
//            Map<String, String> headers = new HashMap<>();
//            String token = "KVjSNNsKAReVtf8jHzT_0HW9Sf-z54lrIi7ob44ecxfBU9qjoHxrJu775qudkgSabQr7Mu-l2rdwP1jV3-7DM4T7ER4_4t6ecLBfi25HIka1Fp69BU2EOXFOA7voJ4jG5sXJymdBR9FxRdpa9XpYT3_syzoQJmugItJOMGnajUTUJ-BezxzglRwi2V3cqnS5RCDS-ux5_Auf5Lb7qa3E0VUcaxbXK3gPh2i_TouNOobWYXIV5qf_ANHJuXBJMssUQ7agtE8ICCMsqPhR0g7G1dj3gn3zPkI_c9ahuIDtiPPDgz1HKwtqth5r8aC9EzwokK-kdLgtSM5_iqJRERPsfg";  // Replace with your actual token
//
//            headers.put("Authorization", "Bearer " + token);
//            headers.put("Content-Type", "application/json");
//            headers.put("Accept", "application/json");
//
//            Log.d("API_HEADERS", "Authorization: Bearer " + token);
//            return headers;
//        }
//    };
//
//        jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
//                200000,
//                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
//                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
//
//        requestQueue.add(jsonObjectRequest);
//}


//        draw_btn = findViewById(R.id.draw_btn);
//
//        draw_btn.setOnClickListener(v -> {
//
//            String pdfUrl = BASE_URL_6 + invoicewise_pdf + "?" +
//                    "strfrminv=" + "26/004000" +
//                    "&strtoinv=" + "26/004000" +
//                    "&strdbnm=" + "AGDATA";
//
//            fetchbatchpdf(pdfUrl);
//
//        });
//
//    }
//
//    private void fetchbatchpdf(String pdfUrl) {
//
//        RequestQueue queue = Volley.newRequestQueue(this);
//
//        // Create request to fetch PDF
//        StringRequest pdfRequest = new StringRequest(Request.Method.GET, pdfUrl,
//                new Response.Listener<String>() {
//                    @Override
//                    public void onResponse(String response) {
//                        // Handle any string response (if any) here, you may not need this part for the PDF
//                    }
//                },
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        // Handle error
//                        Log.e("Volley Error", error.toString());
//                        Toast.makeText(Trial_Activity.this, "Error fetching PDF: " + error.toString(), Toast.LENGTH_SHORT).show();
//                    }
//                }) {
//
//            @Override
//            public Map<String, String> getHeaders() throws AuthFailureError {
//                Map<String, String> headers = new HashMap<>();
//                String token = "KVjSNNsKAReVtf8jHzT_0HW9Sf-z54lrIi7ob44ecxfBU9qjoHxrJu775qudkgSabQr7Mu-l2rdwP1jV3-7DM4T7ER4_4t6ecLBfi25HIka1Fp69BU2EOXFOA7voJ4jG5sXJymdBR9FxRdpa9XpYT3_syzoQJmugItJOMGnajUTUJ-BezxzglRwi2V3cqnS5RCDS-ux5_Auf5Lb7qa3E0VUcaxbXK3gPh2i_TouNOobWYXIV5qf_ANHJuXBJMssUQ7agtE8ICCMsqPhR0g7G1dj3gn3zPkI_c9ahuIDtiPPDgz1HKwtqth5r8aC9EzwokK-kdLgtSM5_iqJRERPsfg";  // Replace with your actual token
//                headers.put("Authorization", "Bearer " + token);  // Use the passed token here
//                headers.put("Content-Type", "application/json");
//                headers.put("Accept", "application/json");
//                return headers;
//            }
//
//            @Override
//            protected Response<String> parseNetworkResponse(NetworkResponse response) {
//                byte[] pdfData = response.data;
//
//                if (pdfData != null && pdfData.length > 0) {
//                    // Create a temporary file in cache
//                    try {
//                        File tempFile = File.createTempFile("temp", ".pdf", getCacheDir());
//
//                        // Write the PDF data to the temporary file
//                        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
//                            fos.write(pdfData);
//                            fos.flush();
//
//                            // Now, view the PDF by passing the file URI to an Intent
//                            openPDF(tempFile);
//
//                        } catch (IOException e) {
//                            e.printStackTrace();
//                            Toast.makeText(Trial_Activity.this, "Error writing PDF to file", Toast.LENGTH_SHORT).show();
//                        }
//
//                    } catch (IOException e) {
//                        e.printStackTrace();
//                        Toast.makeText(Trial_Activity.this, "Error creating temp file", Toast.LENGTH_SHORT).show();
//                    }
//                } else {
//                    Toast.makeText(Trial_Activity.this, "No data received", Toast.LENGTH_SHORT).show();
//                }
//
//                return super.parseNetworkResponse(response);
//            }
//        };
//
//        // Set the retry policy to increase timeout
//        int socketTimeout = 60 * 1000; // 60 seconds timeout
//        DefaultRetryPolicy retryPolicy = new DefaultRetryPolicy(
//                socketTimeout,
//                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
//                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);
//        pdfRequest.setRetryPolicy(retryPolicy);
//
//        // Add the request to the Volley queue
//        queue.add(pdfRequest);
//    }
//
//    private void openPDF(File pdfFile) {
//        // Generate URI from the temporary file using FileProvider
//        Uri pdfUri = FileProvider.getUriForFile(this, "com.technos.salesperson.fileprovider", pdfFile);
//
//        // Create intent to open the PDF
//        Intent intent = new Intent(Intent.ACTION_VIEW);
//        intent.setDataAndType(pdfUri, "application/pdf");
//        intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);  // Grant permission to the receiving app
//
//        try {
//            startActivity(intent);
//        } catch (Exception e) {
//            e.printStackTrace();
//            Toast.makeText(this, "No PDF viewer app found", Toast.LENGTH_SHORT).show();
//        }
//    }


//    private void fetchinvoice() {
//    }

//        draw_btn = findViewById(R.id.draw_btn);
//        String url = "http://172.16.1.106/WebSalesappApi/api/Reportapi/GetTCBatchwiseinpdf?strbatchno=W122429&strdbnm=AGDATA";
//
//
//        draw_btn.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                // Make Volley request to fetch the PDF
//                fetchAndDisplayPDF(url);
//            }
//        });
//     }
//
//    private void fetchAndDisplayPDF(String url) {
//        // Initialize Volley request queue
//        RequestQueue queue = Volley.newRequestQueue(this);
//
//        // Create request to fetch PDF
//        StringRequest pdfRequest = new StringRequest(Request.Method.GET, url,
//                new Response.Listener<String>() {
//                    @Override
//                    public void onResponse(String response) {
//                        // Handle any string response (if any) here
//                    }
//                },
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        // Handle error
//                        Log.e("Volley Error", error.toString());
//                        Toast.makeText(Trial_Activity.this, "Error fetching PDF: " + error.toString(), Toast.LENGTH_SHORT).show();
//                    }
//                }) {
//
//            @Override
//            public Map<String, String> getHeaders() throws AuthFailureError {
//                Map<String, String> headers = new HashMap<>();
//                headers.put("Authorization", "Bearer KVjSNNsKAReVtf8jHzT_0HW9Sf-z54lrIi7ob44ecxfBU9qjoHxrJu775qudkgSabQr7Mu-l2rdwP1jV3-7DM4T7ER4_4t6ecLBfi25HIka1Fp69BU2EOXFOA7voJ4jG5sXJymdBR9FxRdpa9XpYT3_syzoQJmugItJOMGnajUTUJ-BezxzglRwi2V3cqnS5RCDS-ux5_Auf5Lb7qa3E0VUcaxbXK3gPh2i_TouNOobWYXIV5qf_ANHJuXBJMssUQ7agtE8ICCMsqPhR0g7G1dj3gn3zPkI_c9ahuIDtiPPDgz1HKwtqth5r8aC9EzwokK-kdLgtSM5_iqJRERPsfg");  // Replace with actual token
//                return headers;
//            }
//
//            @Override
//            protected Response<String> parseNetworkResponse(NetworkResponse response) {
//                // Get the PDF data from the response (this is a byte array)
//                byte[] pdfData = response.data;
//
//                // Create a temporary file (but not save it permanently)
//                try {
//                    // Create a temporary file in cache
//                    File tempFile = File.createTempFile("temp", ".pdf", getCacheDir());
//
//                    // Write the PDF data to the temporary file
//                    try (FileOutputStream fos = new FileOutputStream(tempFile)) {
//                        fos.write(pdfData);
//                        fos.flush();
//
//                        // Now, view the PDF by passing the file URI to an Intent
//                        openPDF(tempFile);
//
//                    } catch (IOException e) {
//                        e.printStackTrace();
//                        Toast.makeText(Trial_Activity.this, "Error writing PDF to file", Toast.LENGTH_SHORT).show();
//                    }
//
//                } catch (IOException e) {
//                    e.printStackTrace();
//                    Toast.makeText(Trial_Activity.this, "Error creating temp file", Toast.LENGTH_SHORT).show();
//                }
//
//                return super.parseNetworkResponse(response);
//            }
//        };
//
//        int socketTimeout = 60 * 1000; // 60 seconds timeout
//        DefaultRetryPolicy retryPolicy = new DefaultRetryPolicy(
//                socketTimeout,
//                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
//                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);
//        pdfRequest.setRetryPolicy(retryPolicy);
//
//        // Add the request to the Volley queue
//        queue.add(pdfRequest);
//    }
//
//    private void openPDF(File pdfFile) {
//        // Generate URI from the temporary file using FileProvider
//        Uri pdfUri = FileProvider.getUriForFile(this, "com.technos.salesperson.fileprovider", pdfFile);
//
//        // Create intent to open the PDF
//        Intent intent = new Intent(Intent.ACTION_VIEW);
//        intent.setDataAndType(pdfUri, "application/pdf");
//        intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);  // Grant permission to the receiving app
//
//        try {
//            startActivity(intent);
//        } catch (Exception e) {
//            e.printStackTrace();
//            Toast.makeText(this, "No PDF viewer app found", Toast.LENGTH_SHORT).show();
//        }

