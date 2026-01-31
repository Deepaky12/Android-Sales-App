package com.technos.salesperson.Activity;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.technos.salesperson.Adapter.ApiConstants;
import com.technos.salesperson.Adapter.MenuItem;
import com.technos.salesperson.Adapter.MyExceptionHandler;
import com.technos.salesperson.Adapter.qcreportbytearrayrequest;
import com.technos.salesperson.ONLINEQC.Production_Dashboard;
import com.technos.salesperson.R;

import org.json.JSONArray;

import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class OnlineQC_show_report extends AppCompatActivity {

    private AutoCompleteTextView qc_entry;
    //String token = "aOCIbdFZHOrqXlIjfh_Tg7Zybibk0uii10qG6onOJqmYlStgH3_AP8fp9rnvkxDp6ceSOZX_CND5OQPXMxR5aC6bCFQ6mLV_cgbe3rbWETACRSqE3fW80MAbTWRu3160uyngjB1frrT2C8UPRU_BX1_jycdZAzDnwyH-A60JNFThfCwCrS1fnfKMjoBsuSgvJCXT6j2swgGudySgb8WUGAY11H4BmEL683wKs4fxvEBjLx6oRKVUPxmiHDEZjJ95TRyYgC7ZEPNvI538cPQMH4FxBlH9YC4_jTqYleQcISS3s52x0AqmiV1IDRwRw83c4sba0uFQzXVTmzVYsL17ew";
    ArrayList<String> qcList = new ArrayList<>();
    ArrayList<MenuItem> menuItems;
    private Button click;
    ProgressBar progressBar;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_online_qc_show_report);

        Thread.setDefaultUncaughtExceptionHandler(new MyExceptionHandler(this));

        click = findViewById(R.id.click);
        progressBar = findViewById(R.id.progressBar);

        click.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                fetchPdf();

                click.setVisibility(View.INVISIBLE);
                progressBar.setVisibility(View.VISIBLE);
            }
        });

        SharedPreferences sharedPreference = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreference.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreference.getString("TOKEN", null);
        String selectedCompanyName = sharedPreference.getString("selectedCompanyName", null);
        String selectedOrgId = sharedPreference.getString("selectedOrgId", null);
        String spname = sharedPreference.getString("SPNAME", null);

        qc_entry = findViewById(R.id.qc_entry);

        fetchreportData();

        // 👇 Show dropdown on tap (no typing)
        qc_entry.setOnClickListener(v -> {
            if (!qcList.isEmpty()) {
                qc_entry.showDropDown();
            } else {
                Toast.makeText(this, "Loading QC list...", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getUniqueFileName() {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        return "OnlineQCReport_" + timeStamp + ".pdf";
    }

    // ✅ Fetch and save PDF file
    private void fetchPdf() {

        String qcid = qc_entry.getText().toString().trim();

        SharedPreferences sharedPreference = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String selectedOrgId = sharedPreference.getString("selectedOrgId", null);
        String token = sharedPreference.getString("TOKEN", null);

        String PDF_URL =
                ApiConstants.BASE_URL_6 + ApiConstants.QCPDF + "?stronqcuid=" + qcid + "&strdbnm=" + selectedOrgId;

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
                            Toast.makeText(OnlineQC_show_report.this,
                                    "Error saving PDF: " + e.getMessage(),
                                    Toast.LENGTH_SHORT).show();

                            click.setVisibility(View.VISIBLE);
                            progressBar.setVisibility(View.INVISIBLE);
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(OnlineQC_show_report.this,
                                "Error fetching PDF: " + error.getMessage(),
                                Toast.LENGTH_SHORT).show();
                        Log.e("PDF_FETCH", "Error: ", error);

                        click.setVisibility(View.VISIBLE);
                        progressBar.setVisibility(View.INVISIBLE);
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

                click.setVisibility(View.VISIBLE);
                progressBar.setVisibility(View.INVISIBLE);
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

    private void fetchreportData() {
        //String url = "http://172.16.1.106/WebSalesappApi/api/reportapi/GetOnqcno";
        String url =   ApiConstants.BASE_URL_6 + ApiConstants.GETQCIDNO;

        SharedPreferences sharedPreference = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String selectedOrgId = sharedPreference.getString("selectedOrgId", null);
        String token = sharedPreference.getString("TOKEN", null);

        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONArray jsonArray = new JSONArray(response);
                        qcList.clear();
                        for (int i = 0; i < jsonArray.length(); i++) {
                            qcList.add(jsonArray.getString(i));
                        }

                        // ✅ Set data to dropdown
                        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                                android.R.layout.simple_dropdown_item_1line, qcList);
                        qc_entry.setAdapter(adapter);

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing data", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                return headers;
            }
        };

        stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                7000000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(stringRequest);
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