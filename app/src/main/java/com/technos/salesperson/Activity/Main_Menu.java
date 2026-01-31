package com.technos.salesperson.Activity;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Html;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.technos.salesperson.Adapter.ApiConstants;
import com.technos.salesperson.Adapter.MenuItem; // Use the MenuItem class from the Adapter package
import com.technos.salesperson.Adapter.MyExceptionHandler;
import com.technos.salesperson.ONLINEQC.ProdEntryAct;
import com.technos.salesperson.ONLINEQC.Production_Dashboard;
import com.technos.salesperson.ONLINEQC.QCLogin;
import com.technos.salesperson.R;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Main_Menu extends AppCompatActivity {

    private LinearLayout menuContainer;
    private ArrayList<MenuItem> menuItems; // This will store MenuItem objects passed from the previous activity.
    private TextView user;
    Button logout_button;
    private TextView inv_weight,invnet,INVWEIGHTYRLY,INVNETYRLY,TOTALOUTAMT,AMTANLTARG;
    BarChart barChart;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_menu);

        Thread.setDefaultUncaughtExceptionHandler(new MyExceptionHandler(this));

        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedCompanyName = sharedPreferences.getString("selectedCompanyName", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
        String spname = sharedPreferences.getString("SPNAME", null);

        // Log the retrieved values to confirm
        Log.d("SharedPrefs", "SPID: " + spid);
        Log.d("SharedPrefs", "TOKEN: " + token);
        Log.d("SharedPrefs", "selectedOrgId: " + selectedOrgId);
        Log.d("SharedPrefs", "spname aaya: " + spname);

        logout_button = findViewById(R.id.logout_button);
        inv_weight = findViewById(R.id.inv_weight);
        invnet = findViewById(R.id.invnet);
        INVWEIGHTYRLY = findViewById(R.id.INVWEIGHTYRLY);
        INVNETYRLY = findViewById(R.id.INVNETYRLY);
        TOTALOUTAMT = findViewById(R.id.TOTALOUTAMT);
        AMTANLTARG = findViewById(R.id.AMTANLTARG);
        barChart = findViewById(R.id.barChart);
        ProgressBar progressBar = findViewById(R.id.progressBar);

        fetchnetyearlyamnt();

        if (getIntent().getBooleanExtra("crash", false)) {
            Toast.makeText(this, "Something went wrong", Toast.LENGTH_LONG).show();
        }

        // Initialize the LinearLayout where we will add CardViews
        menuContainer = findViewById(R.id.menuContainer);
        user = findViewById(R.id.user);

        // Get the list of MenuItems passed from the previous activity
        menuItems = getIntent().getParcelableArrayListExtra("menuItems");

//        String token = getIntent().getStringExtra("TOKEN");
//        String selectedOrgId = getIntent().getStringExtra("selectedOrgId");
//
//        String spid = getIntent().getStringExtra("SPID");
        user.setText(spname);

        if (menuItems != null && !menuItems.isEmpty()) {
            Log.d("Main_Menu", "Received " + menuItems.size() + " menu items:");

            for (MenuItem item : menuItems) {
                Log.d("Main_Menu_Item", item.toString());
            }
            // Now display the cards
            showMenuItems();
        } else {
            // If there are no items, show a Toast
            Toast.makeText(this, "No menu found.", Toast.LENGTH_SHORT).show();
        }

        logout_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create an AlertDialog to ask for confirmation
                new AlertDialog.Builder(Main_Menu.this)
                        .setTitle("Logout")
                        .setMessage("Are you sure you want to logout?")
                        .setCancelable(false) // This makes sure the dialog cannot be dismissed by tapping outside
                        .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                // Step 1: Clear session or user data
                                //clearUserSession();

                                // Step 2: Navigate to LoginActivity
                                Intent intent = new Intent(Main_Menu.this, QCLogin.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // Clear the stack
                                startActivity(intent);

                                // Optionally, you can finish the current activity to prevent the user from returning to the MainActivity
                                finish();
                            }
                        })
                        .setNegativeButton("No", null) // If 'No' is pressed, simply dismiss the dialog
                        .show();
            }
        });
    }

    private void fetchnetyearlyamnt() {

        ProgressBar progressBar = findViewById(R.id.progressBar);
        progressBar.setVisibility(View.VISIBLE); // Show progress

        RequestQueue requestQueue = Volley.newRequestQueue(this);

        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String spid = sharedPreferences.getString("SPID", null);  // Default value is null if not found
        String token = sharedPreferences.getString("TOKEN", null);
        String selectedCompanyName = sharedPreferences.getString("selectedCompanyName", null);
        String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);

        Calendar calendar = Calendar.getInstance();
        int currentMonth = calendar.get(Calendar.MONTH) + 1; // +1 because months are 0-indexed

        String url = ApiConstants.BASE_URL_6
                + ApiConstants.salesprsn_yrlyamnt
                + "?spid=" + spid
                + "&strdbnm=" + selectedOrgId
                + "&mnthno=" + String.format("%02d", currentMonth);
               // + "&mnthno=" + "05";

        Log.d("API_URL", "yearly payment URL: " + url);

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    progressBar.setVisibility(View.GONE); // ✅ Hide progress

                    try {
                        String invweightyrly = response.getString("INVWEIGHTYRLY");
                        String invweight = response.getString("INVWEIGHT");
                        String invnet = response.getString("INVNET");
                        String invNetYrly = response.getString("INVNETYRLY");
                        String totaloutamnt = response.getString("TOTALOUTAMT");
                        String amntalarg = response.getString("AMTANLTARG");

                        // Parse values to float
                        float weightYrly = parseSafeFloat(invweightyrly);
                        float netYrly = parseSafeFloat(invNetYrly);
                        float totalOut = parseSafeFloat(totaloutamnt);
                        float amtTarget = parseSafeFloat(amntalarg);
                        float invweights = parseSafeFloat(invweight);
                        float invnets = parseSafeFloat(invnet);

                        List<BarEntry> entries = new ArrayList<>();
                        entries.add(new BarEntry(0, invweights));
                        entries.add(new BarEntry(1, invnets));
                        entries.add(new BarEntry(2, weightYrly));
                        entries.add(new BarEntry(3, netYrly));
                        entries.add(new BarEntry(4, totalOut));
                        entries.add(new BarEntry(5, amtTarget));

                        float scaledDensity = getResources().getDisplayMetrics().scaledDensity;
                        float textSizeInPx = Math.min(8 * scaledDensity, 10f); // Smaller, density-safe

                        BarDataSet dataSet = new BarDataSet(entries, "Yearly Stats");
                        dataSet.setColors(Color.BLUE, Color.GREEN, Color.MAGENTA, Color.RED, Color.CYAN, Color.YELLOW);
                        dataSet.setValueTextSize(textSizeInPx);

// ✅ Format large numbers
                        dataSet.setValueFormatter(new ValueFormatter() {
                            @Override
                            public String getBarLabel(BarEntry barEntry) {
                                float value = barEntry.getY();
                                if (value >= 10000000) {
                                    return String.format(Locale.US, "₹%.2fCr", value / 10000000.0);
                                } else if (value >= 100000) {
                                    return String.format(Locale.US, "₹%.1fL", value / 100000.0);
                                } else if (value >= 1000) {
                                    return String.format(Locale.US, "₹%.1fK", value / 1000.0);
                                } else {
                                    return String.format(Locale.US, "₹%.2f", value);
                                }
                            }
                        });

                        barChart.getLegend().setEnabled(false);

                        BarData barData = new BarData(dataSet);

                        // Setup chart
                        barChart.setData(barData);
                        barData.setBarWidth(0.6f); // Optional: Spacing between bars
                                                                                                                                                                                    
                        // Set labels
                        String[] labels = new String[]{"INV Weight","INV Net","INV Weight\n Yrly", "INV Net\n Yrly", "Total OutAmt", "Target"};
                        XAxis xAxis = barChart.getXAxis();
                        xAxis.setLabelRotationAngle(-45f); // Rotate 45 degrees
                        xAxis.setGranularity(1f);
                        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
                        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);

                        barChart.getDescription().setEnabled(false);
                        barChart.animateY(1000);
                        barChart.invalidate(); // Refresh chart
                        barChart.setExtraBottomOffset(50f); // Add space below X-axis
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    error.printStackTrace();
                    Log.e("API_ERROR", "Error fetching data: " + error.getMessage());
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                //String token = "KVjSNNsKAReVtf8jHzT_0HW9Sf-z54lrIi7ob44ecxfBU9qjoHxrJu775qudkgSabQr7Mu-l2rdwP1jV3-7DM4T7ER4_4t6ecLBfi25HIka1Fp69BU2EOXFOA7voJ4jG5sXJymdBR9FxRdpa9XpYT3_syzoQJmugItJOMGnajUTUJ-BezxzglRwi2V3cqnS5RCDS-ux5_Auf5Lb7qa3E0VUcaxbXK3gPh2i_TouNOobWYXIV5qf_ANHJuXBJMssUQ7agtE8ICCMsqPhR0g7G1dj3gn3zPkI_c9ahuIDtiPPDgz1HKwtqth5r8aC9EzwokK-kdLgtSM5_iqJRERPsfg";  // Replace with your actual token

                headers.put("Authorization", "Bearer " + token);
                headers.put("Content-Type", "application/json");
                headers.put("Accept", "application/json");

                Log.d("API_HEADERS", "Authorization: Bearer " + token);
                return headers;
            }
        };

        jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                200000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        requestQueue.add(jsonObjectRequest);
    }

    private float parseSafeFloat(String value) {
        try {
            if (value == null || value.equalsIgnoreCase("null") || value.trim().isEmpty()) {
                return 0f;
            }
            return Float.parseFloat(value);
        } catch (NumberFormatException e) {
            return 0f;
        }
    }

    // Method to dynamically create and display CardViews based on parent-child relationships
    // Method to dynamically create and display CardViews based on parent-child relationships
    private void showMenuItems() {
        LinearLayout rowLayout = new LinearLayout(this);

        // Loop through the menuItems and create a CardView for each
        for (int i = 0; i < menuItems.size(); i++) {
            MenuItem item = menuItems.get(i);

            if (item.getParentId() == 0 || hasChild(item.getMenuId())) {

                // Create a new row every two items
                if (i % 2 == 0) {
                    rowLayout = new LinearLayout(this);
                    rowLayout.setOrientation(LinearLayout.HORIZONTAL);
                    rowLayout.setLayoutParams(new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    ));
                    menuContainer.addView(rowLayout);
                }

                // Create the CardView for each item
                CardView cardView = new CardView(this);
                LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                        0,
                        dpToPx(50),
                        1
                );
                cardParams.setMargins(16, 16, 16, 16);
                cardView.setLayoutParams(cardParams);
                cardView.setCardElevation(16f);
                cardView.setRadius(12f);
                cardView.setCardBackgroundColor(getResources().getColor(R.color.clicked_color));

                // Inner layout for the text
                LinearLayout cardContent = new LinearLayout(this);
                cardContent.setOrientation(LinearLayout.VERTICAL);
                cardContent.setPadding(16, 16, 16, 16);
                cardContent.setGravity(Gravity.CENTER);
                cardContent.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.MATCH_PARENT
                ));

                // TextView for menu name
                TextView textView = new TextView(this);
                textView.setText(item.getMenuDesc());
                textView.setTextSize(16);
                textView.setTextColor(getResources().getColor(android.R.color.black));
                cardContent.addView(textView);
                cardView.addView(cardContent);

                // Add click listener
                LinearLayout finalRowLayout = rowLayout;
                cardView.setOnClickListener(v -> {
                    String menuDesc = item.getMenuDesc().trim();

                    SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
                    String spid = sharedPreferences.getString("SPID", null);
                    String token = sharedPreferences.getString("TOKEN", null);
                    String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
                    String selectedCompanyName = sharedPreferences.getString("selectedCompanyName", null);

                    Log.d("SharedPrefs", "SPID: " + spid);
                    Log.d("SharedPrefs", "TOKEN: " + token);
                    Log.d("SharedPrefs", "selectedOrgId: " + selectedOrgId);

                    if ("ONLINE QC".equalsIgnoreCase(menuDesc) && item.getParentId() == 0) {
                        Intent intent = new Intent(Main_Menu.this, Production_Dashboard.class);
                        intent.putExtra("TOKEN", token);
                        intent.putExtra("PARENTID", item.getMenuId());
                        intent.putParcelableArrayListExtra("menuItems", menuItems);
                        intent.putExtra("SPID", spid);
                        intent.putExtra("selectedOrgId", selectedOrgId);
                        intent.putExtra("selectedCompanyName", selectedCompanyName);
                        startActivity(intent);
                    } else if ("DOCUMENTS".equalsIgnoreCase(menuDesc) && item.getParentId() == 0) {
                        Intent intent = new Intent(Main_Menu.this, Drive_Act.class); // Aapko DocumentsActivity ko define karna hoga
                        intent.putExtra("TOKEN", token);
                        intent.putExtra("PARENTID", item.getMenuId());
                        intent.putParcelableArrayListExtra("menuItems", menuItems);
                        intent.putExtra("SPID", spid);
                        intent.putExtra("selectedOrgId", selectedOrgId);
                        intent.putExtra("selectedCompanyName", selectedCompanyName);
                        startActivity(intent);
                    } else if ("PRODUCTION ENTRY".equalsIgnoreCase(menuDesc) && item.getParentId() == 0) {
                        Intent intent = new Intent(Main_Menu.this, ProdEntryAct.class); // Aapko DocumentsActivity ko define karna hoga
                        intent.putExtra("TOKEN", token);
                        intent.putExtra("PARENTID", item.getMenuId());
                        intent.putParcelableArrayListExtra("menuItems", menuItems);
                        intent.putExtra("SPID", spid);
                        intent.putExtra("selectedOrgId", selectedOrgId);
                        intent.putExtra("selectedCompanyName", selectedCompanyName);
                        startActivity(intent);
                    } else if (item.getParentId() == 0) {
                        Intent intent = new Intent(Main_Menu.this, Sub_Menu.class);
                        intent.putExtra("TOKEN", token);
                        intent.putExtra("PARENT_MENU_ID", item.getMenuId());
                        intent.putExtra("MENU_ID", item.getMenuDesc());
                        intent.putParcelableArrayListExtra("menuItems", menuItems);
                        intent.putExtra("SPID", spid);
                        intent.putExtra("selectedCompanyName", selectedCompanyName);
                        intent.putExtra("selectedOrgId", selectedOrgId);
                        startActivity(intent);
                    } else {
                        Toast.makeText(Main_Menu.this, "Clicked on Sub-menu: " + menuDesc, Toast.LENGTH_SHORT).show();
                    }
                });

                // Add card to row
                rowLayout.addView(cardView);

                // ✅ If this is "ONLINE QC", add "REPORT" card immediately below
                if ("ONLINE QC".equalsIgnoreCase(item.getMenuDesc().trim()) && item.getParentId() == 0) {
                    LinearLayout newRowLayout = new LinearLayout(this);
                    newRowLayout.setOrientation(LinearLayout.HORIZONTAL);
                    newRowLayout.setLayoutParams(new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    ));
                    menuContainer.addView(newRowLayout);

                    CardView reportCardView = new CardView(this);
                    LinearLayout.LayoutParams reportParams = new LinearLayout.LayoutParams(
                            0,
                            dpToPx(50),
                            1
                    );
                    reportParams.setMargins(16, 16, 16, 16);
                    reportCardView.setLayoutParams(reportParams);
                    reportCardView.setCardElevation(16f);
                    reportCardView.setRadius(12f);
                    reportCardView.setCardBackgroundColor(getResources().getColor(R.color.clicked_color));

                    LinearLayout reportContent = new LinearLayout(this);
                    reportContent.setOrientation(LinearLayout.VERTICAL);
                    reportContent.setPadding(16, 16, 16, 16);
                    reportContent.setGravity(Gravity.CENTER);
                    reportContent.setLayoutParams(new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.MATCH_PARENT
                    ));

                    TextView reportText = new TextView(this);
                    reportText.setText("ONLINE QC REPORT");
                    reportText.setTextSize(16);
                    reportText.setTextColor(getResources().getColor(android.R.color.black));
                    reportContent.addView(reportText);

                    reportCardView.addView(reportContent);
                    newRowLayout.addView(reportCardView);

                    SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
                    String spid = sharedPreferences.getString("SPID", null);
                    String token = sharedPreferences.getString("TOKEN", null);
                    String selectedOrgId = sharedPreferences.getString("selectedOrgId", null);
                    String selectedCompanyName = sharedPreferences.getString("selectedCompanyName", null);

                    // Optional click action
                   reportCardView.setOnClickListener(new View.OnClickListener() {
                       @Override
                       public void onClick(View v) {
                           Intent intent = new Intent(Main_Menu.this, OnlineQC_show_report.class);
                           intent.putExtra("TOKEN", token);
                           intent.putExtra("PARENTID", item.getMenuId());
                           intent.putParcelableArrayListExtra("menuItems", menuItems);
                           intent.putExtra("SPID", spid);
                           intent.putExtra("selectedOrgId", selectedOrgId);
                           intent.putExtra("selectedCompanyName", selectedCompanyName);
                           startActivity(intent);
                       }
                   });
                }
            }
        }
    }



    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round((float) dp * density);
    }

    // Method to check if a given menu item has children
    private boolean hasChild(int parentMenuId) {
        for (MenuItem item : menuItems) {
            if (item.getParentId() == parentMenuId) {
                return true;
            }
        }
        return false;
    }
}
