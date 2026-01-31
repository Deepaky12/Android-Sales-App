package com.technos.salesperson.ONLINEQC;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.technos.salesperson.Activity.LOCACTIVITY;
import com.technos.salesperson.Activity.LoginActivity;
import com.technos.salesperson.Activity.MainActivity;
import com.technos.salesperson.Activity.Main_Menu;
import com.technos.salesperson.Activity.Trial_Activity;
import com.technos.salesperson.Activity.main_dup;
import com.technos.salesperson.Adapter.ApiConstants;
import com.technos.salesperson.Adapter.Company;
import com.technos.salesperson.Adapter.GlobalData;
import com.technos.salesperson.Adapter.MenuItem;
import com.technos.salesperson.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import androidx.biometric.BiometricPrompt.PromptInfo;
import androidx.biometric.BiometricPrompt;
import androidx.biometric.BiometricManager;
import androidx.core.content.ContextCompat;



public class QCLogin extends AppCompatActivity {

    private static final String TAG = "QCLogin";
    private static final String PREFS_NAME = "MyAppPreferences";
    private static final String TOKEN_KEY = "NED0q1W9dXuOSmWqn6OgMt8zzFSXcui9SuSmH4d15cVUG7zVaKNRxVJy7iD94D7nmQ3vY2_7dz2T3j4m9ZgXR_LPIwCR8dgwr-vDfiJPo7VR50mIsX7MZ0eaSna_bE56w1t__GdPMdre5Y9SicMxsq_GOiqNsY0dxvTHtaPVSwFhXoBQCvRE6qmmFXM2F2cYR5pWd4yTLWhuvMsmay1XwZ8ynaNVUUf_b_vpSTIZDnLk1w_7wkz77INdfTeJ5E4LoYICWL7CURAnEInGwf7h-Icj29TjqKtsD2a26myHH7nwGO3hz3OviykD_bOtdsUKk8UQBYWYzNBpi4AlPWz03Q";
    private Button btn;
    private ImageView eye_on, eye_off;
    private EditText edit_password, edit_username;
    private ProgressBar progressBar;
    private String username;  // Global username variable
    private Spinner cmpnySelection;
    private ArrayList<Company> companyList;

    private static final String APP_PREFERENCES = "AppPreferences";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private String selectedOrgId = "";
    //    private Button btn;
//    private EditText edit_password, edit_username;
//    private String username; // Global username variable
//    private Spinner cmpnySelection;
//    private ArrayList<Company> companyList;
//    private static final String PREFS_NAME = "MyAppPreferences"; // SharedPreferences file name
//    private static final String TOKEN_KEY = "token"; // Key to store the token
    private String currentToken = ""; // Variable to store the token temporarily
    public static final String LOGIN_PREF = "login_prefs";

    @SuppressLint({"WrongViewCast", "MissingInflatedId"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qclogin);

//        if (isReturningUser()) {
//            Log.d("LoginCheck", "Is returning user: " + isReturningUser());
//
//            // User already logged in before → show face login
//            showFaceLoginPrompt();
//        }

        if (isReturningUser()) {
            Log.d("LoginCheck", "Returning user and face prompt already shown today → show again");
            showFaceLoginPrompt();
        } else {
            Log.d("LoginCheck", "Skipping face prompt for today or first-time user.");
        }

        btn = findViewById(R.id.btn);
        eye_on = findViewById(R.id.eye_on);
        eye_off = findViewById(R.id.eye_off);
        edit_password = findViewById(R.id.edit_password);
        edit_username = findViewById(R.id.edit_username);
        progressBar = findViewById(R.id.progressBar);
        cmpnySelection = findViewById(R.id.cmpny_selection);

//        if (getIntent().getBooleanExtra("crash", false)) {
//            Toast.makeText(this, "Something went wrong", Toast.LENGTH_LONG).show();
//        }

        String token = getTokenFromPreferences();

        if (!token.isEmpty()) {
            // Token is available, proceed with the next steps
            Log.d("Token", "Found token: " + token);
            // You can use the token for further API requests
        } else {
            // Token is not available, show an error or request a new token
            Log.d("Token", "No token found, please log in.");
        }

        companyList = new ArrayList<>();

        ArrayList<String> defaultList = new ArrayList<>();
        defaultList.add("Select a company");

        ArrayAdapter<String> defaultAdapter = new ArrayAdapter<>(QCLogin.this,
                android.R.layout.simple_spinner_item, defaultList);
        defaultAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        cmpnySelection.setAdapter(defaultAdapter);

        // Fetch data from the API and populate the spinner
        fetchCompanyData();

        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Disable the button to prevent multiple clicks while processing
                btn.setEnabled(false);

                // Retrieve the token from SharedPreferences
                username = edit_username.getText().toString().trim();
                String password = edit_password.getText().toString().trim();

                String usernames = edit_username.getText().toString().trim();
                if (usernames.isEmpty()) {
                    Toast.makeText(getApplicationContext(), "Username is required", Toast.LENGTH_LONG).show();
                    btn.setEnabled(true);  // Re-enable the button if validation fails
                    return;  // Exit early if no customer is selected
                }

                String paswords = edit_password.getText().toString().trim();
                if (paswords.isEmpty()) {
                    Toast.makeText(getApplicationContext(), "Password is required", Toast.LENGTH_LONG).show();
                    btn.setEnabled(true);  // Re-enable the button if validation fails
                    return;  // Exit early if no customer is selected
                }

                String token = getTokenFromPreferences();

                // Get today's date timestamp (start of the day)
                long currentDayStartTimestamp = resetToMidnight(System.currentTimeMillis());

                // Get the stored token's timestamp (start of the day)
                long storedTokenTimestamp = getStoredTokenTimestamp();
                storedTokenTimestamp = resetToMidnight(storedTokenTimestamp);  // Reset the stored token timestamp to midnight

                // Check if the token is available for today or needs to be generated again
                if (!token.isEmpty() && currentDayStartTimestamp == storedTokenTimestamp) {
                    // Token is already generated today, show it in logs
                    Log.d("Token", "Token found in SharedPreferences for today: " + token);

                    // Proceed with the next method (SPRACTIVE, etc.)
                    String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
                    Log.d("passing orgidss", selectedOrgId);
                    LOGIN(username, password, selectedOrgId);
                    // proceedToNextMethod(token);

                    // Re-enable the button after the process
                    btn.setEnabled(true);

                } else {
                    // Token is not available or expired, proceed to generate a new token
                    Log.d("Token", "No token found or token expired, proceeding with token generation.");

                    // Proceed with token generation first
                    generateNewToken();

                    // Re-enable the button after the process
                    // This should be handled within the generateNewToken method, once the process is finished
                }
            }
        });

        eye_on.setOnClickListener(v -> {
            eye_on.setVisibility(View.GONE);
            eye_off.setVisibility(View.VISIBLE);
            edit_password.setTransformationMethod(PasswordTransformationMethod.getInstance());
        });

        eye_off.setOnClickListener(v -> {
            eye_on.setVisibility(View.VISIBLE);
            eye_off.setVisibility(View.GONE);
            edit_password.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
        });
    }

    private boolean shouldShowFacePromptToday() {
//        SharedPreferences preferences = getSharedPreferences("login_prefs", MODE_PRIVATE);
//
//        String facePromptShownDate = preferences.getString("FACE_PROMPT_SHOWN_DATE", null);
//        String todayDate = getTodayDate();
//
//        Log.d("LoginCheck", "FACE_PROMPT_SHOWN_DATE = " + facePromptShownDate);
//        Log.d("LoginCheck", "Today's date = " + todayDate);
//
//        if (todayDate.equals(facePromptShownDate)) {
//            Log.d("LoginCheck", "Face prompt already shown today → show again");
//            return true;
//        } else {
//            Log.d("LoginCheck", "First open of today → saving date and skipping prompt");
//
//            // ✅ Use only commit
//            boolean success = preferences.edit().putString("FACE_PROMPT_SHOWN_DATE", todayDate).commit();
//            Log.d("LoginCheck", "FACE_PROMPT_SHOWN_DATE saved: " + success);
//
//            return false;
//        }
        return false;
    }


//    private String getTodayDate() {
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
//       // return sdf.format(new Date());
//        return "2025-07-22"; // 👈 change this date as needed
//    }

    private void showFaceLoginPrompt() {
        BiometricManager biometricManager = BiometricManager.from(this);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            int canAuthenticate = biometricManager.canAuthenticate(
                    BiometricManager.Authenticators.BIOMETRIC_STRONG | BiometricManager.Authenticators.DEVICE_CREDENTIAL
            );

            if (canAuthenticate == BiometricManager.BIOMETRIC_SUCCESS) {
                BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
                        .setTitle("Secure Login")
                        .setSubtitle("Use Face, Fingerprint, or Screen Lock")
                        .setAllowedAuthenticators(
                                BiometricManager.Authenticators.BIOMETRIC_STRONG | BiometricManager.Authenticators.DEVICE_CREDENTIAL
                        )
                        .build();

                BiometricPrompt biometricPrompt = new BiometricPrompt(this,
                        ContextCompat.getMainExecutor(this),
                        new BiometricPrompt.AuthenticationCallback() {
                            @Override
                            public void onAuthenticationSucceeded(
                                    @NonNull BiometricPrompt.AuthenticationResult result) {
                                super.onAuthenticationSucceeded(result);
                                Toast.makeText(QCLogin.this, "Authentication Successful", Toast.LENGTH_SHORT).show();

                                String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
                                SharedPreferences preferences = getSharedPreferences("login_prefs", MODE_PRIVATE);
                                String token = getTokenFromPreferences();
                              //  String spname = getApplication().getString(Integer.parseInt("SPNAME")).trim();
                                String spname = preferences.getString("SPNAME", null);
                                String orgid = preferences.getString("SELECTEDORGID", null);
                                String spid = preferences.getString("SPID", null);

                                String selectedCompanyName = preferences.getString("selectedCompanyName", null);
                               // loginWithFace(); // Proceed with saved login
                                fetchMenuData(spid, token, orgid,spname,selectedCompanyName);

                                Log.d("fetchMenuData", "username: " + spid);
                                Log.d("fetchMenuData", "token: " + token);
                                Log.d("fetchMenuData", "selectedOrgId: " + orgid);
                                Log.d("fetchMenuData", "spname: " + spname);

                            }

                            @Override
                            public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                                super.onAuthenticationError(errorCode, errString);
                              //  Toast.makeText(QCLogin.this, "Authentication Error: " + errString, Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onAuthenticationFailed() {
                                super.onAuthenticationFailed();
                                Toast.makeText(QCLogin.this, "Authentication Failed", Toast.LENGTH_SHORT).show();
                            }
                        });

                biometricPrompt.authenticate(promptInfo);
            } else {
                Toast.makeText(this, "Biometric features are not set up or supported.", Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(this, "Your Android version doesn't support modern biometric authentication.", Toast.LENGTH_LONG).show();
        }

    }

//    private void loginWithFace() {
//        SharedPreferences preferences = getSharedPreferences("login_prefs", MODE_PRIVATE);
//        String savedUsername = preferences.getString("SPID", null);
//        String savedPassword = preferences.getString("PASSWORD", null); // Optional
//        String spname = preferences.getString("SPNAME", null);
//        String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
//        String token = getTokenFromPreferences();
//
//        //fetchMenuData(savedUsername, token, selectedOrgId, spname); // Proceed as normal
//        fetchMenuData(username, token, selectedOrgId,spname);
//
////        if (savedUsername != null && selectedOrgId != null && spname != null) {
////
////        } else {
////            Toast.makeText(this, "Saved credentials not found", Toast.LENGTH_SHORT).show();
////        }
//    }


    private boolean isReturningUser() {
        SharedPreferences preferences = getSharedPreferences("login_prefs", MODE_PRIVATE);
        String lastLoginDate = preferences.getString("last_login_date", null);

        // Get current date
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String currentDate = sdf.format(new Date());
       // String currentDate = "2025-07-23";

        // Check if today's date matches the last login date
        if (lastLoginDate != null && lastLoginDate.equals(currentDate)) {
            // Returning user today
            boolean isReturning = preferences.contains("SPNAME");
            Log.d("LoginCheck", "SPNAME present in SharedPreferences: " + isReturning);
            return isReturning;
        } else {
            // It's a new day, reset SharedPreferences
            SharedPreferences.Editor editor = preferences.edit();
            editor.remove("SPNAME"); // Remove previous user data
            editor.putString("last_login_date", currentDate); // Save today's date as last login
            editor.apply();

            // Log for debugging
            Log.d("LoginCheck", "New day detected, SharedPreferences cleared.");

            return false; // First time login or new day, so no face prompt yet
        }
    }

    private void LOGIN(String username, String password, String selectedOrgId) {
        // Get reference to the login button
        final Button btnLogin = findViewById(R.id.btn);

        // Disable the button and change the text to "Loading..."
        btnLogin.setEnabled(false);
        btnLogin.setText("Loading...");

        // Construct the URL using the base URL, endpoint, and dynamic parameters
        //String apiUrl = ApiConstants.BASE_URL_6 + ApiConstants.LOGIN + "?strsid=" + username + "&strpw=" + password + "&strdbnm=" + selectedOrgId;
        //String apiUrl = "http://114.143.151.6:901/WebSalesappApi/api/Apltsalep/GetSpauth?strsid=" +username + "&strpw=" + password + "&strdbnm=" +selectedOrgId;
        //String apiUrl = "http://172.16.1.106/WebSalesappApi/api/Apltsalep/GetSpauth?strsid=" +username + "&strpw=" + password + "&strdbnm=" +selectedOrgId;

        String apiUrl = ApiConstants.BASE_URL_6 + ApiConstants.LOGIN + "?strsid=" + username + "&strpw=" + password + "&strdbnm=" + selectedOrgId;

        // Create a Volley request queue
        com.android.volley.RequestQueue queue = Volley.newRequestQueue(this);

        // Create the API request with the full URL
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.GET,
                apiUrl,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        // Log the raw response for debugging
                        Log.d("API Response", "Response: " + response.toString());

                        // Check if the response is null
                        if (response == null) {
                            Log.e("API Response", "Response is null");
                            Toast.makeText(QCLogin.this, "Error: Null response from server", Toast.LENGTH_SHORT).show();

                            // Restore the button state in case of error
                            btnLogin.setEnabled(true);
                            btnLogin.setText("Login");
                            return; // Avoid further processing if the response is null
                        }

                        try {
                            // Extract SPID and PASSWORD from the response
                            String spid = response.getString("SPID").trim();
                            String passwords = response.getString("PASSWORD").trim();
                            String spname = response.getString("SPNAME").trim();

                            // Check if the SPID and PASSWORD match
                            if (spid.equals(username) && passwords.equals(password)) {
                                String selectedCompanyName = GlobalData.getInstance().getSelectedCompanyName();

                                saveSpnameToPreferences(spname,passwords,selectedOrgId,spid,selectedCompanyName); // <-- Save SPNAM
                                Log.d("Save Preferences", "spname: " + spname);
                                Log.d("Save Preferences", "passwords: " + passwords);
                                Log.d("Save Preferences", "selectedOrgId: " + selectedOrgId);
                                Log.d("Save Preferences", "spid: " + spid);
                                Log.d("Save Preferences", "selectedCompanyName: " + selectedCompanyName);

                                // Show success message
                                Log.d("API Response", "Success: SPID and PASSWORD matched.");
                                // Toast.makeText(QCLogin.this, "Success: SPID and PASSWORD matched.", Toast.LENGTH_LONG).show();

                                // Fetch token and proceed with SPRACTIVE method
                                String token = getTokenFromPreferences();
                                String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
                                Log.d("passing orgids", selectedOrgId);
                                //SPRACTIVE(username, token, selectedOrgId);
                                fetchMenuData(username, token, selectedOrgId,spname,selectedCompanyName);
                                Log.d("fetchMenuData_CALL",
                                        "Calling fetchMenuData with values:\n" +
                                                "username: " + username + "\n" +
                                                "token: " + token + "\n" +
                                                "selectedOrgId: " + selectedOrgId + "\n" +
                                                "spname: " + spname + "\n" +
                                                "selectedCompanyName: " + selectedCompanyName
                                );

                            } else {
                                // Show failure message if values do not match
                                Log.d("API Response", "Failure: SPID or PASSWORD do not match.");
                                Toast.makeText(QCLogin.this, "Failure: SPID or PASSWORD do not match.", Toast.LENGTH_LONG).show();
                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Log.e("API Response", "Error parsing response", e);
                            Toast.makeText(QCLogin.this, "Error parsing response", Toast.LENGTH_SHORT).show();
                        }

                        // Restore the button state after response is processed
                        btnLogin.setEnabled(true);
                        btnLogin.setText("Login");
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Log and show error message
                        if (error.networkResponse != null) {
                            Log.e("API Error", "Status Code: " + error.networkResponse.statusCode);
                            Log.e("API Error", "Response Body: " + new String(error.networkResponse.data));
                        } else {
                            Log.e("API Error", error.getMessage(), error);
                        }
                        Toast.makeText(QCLogin.this, "Login Failed", Toast.LENGTH_SHORT).show();

                        // Restore the button state after error
                        btnLogin.setEnabled(true);
                        btnLogin.setText("Login");
                    }
                }) {
        };

        // Set a custom retry policy (optional)
        int socketTimeout = 600000;  // 60 seconds timeout
        RetryPolicy retryPolicy = new DefaultRetryPolicy(
                socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        );

        // Apply the custom retry policy
        jsonObjectRequest.setRetryPolicy(retryPolicy);

        // Add the request to the request queue
        queue.add(jsonObjectRequest);
    }

    private void saveSpnameToPreferences(String spname, String password,String selectedOrgId,String spid,String selectedCompanyName) {
            SharedPreferences sharedPref = getSharedPreferences("login_prefs", MODE_PRIVATE); // ✅ Corrected name
            SharedPreferences.Editor editor = sharedPref.edit();
            editor.putString("SPNAME", spname);
            editor.putString("PASSWORD", password);
            editor.putString("SELECTEDORGID", selectedOrgId);
            editor.putString("SPID", spid);
            editor.putString("selectedCompanyName", selectedCompanyName);
            editor.apply();
        }

        private void SPRACTIVE(String username, String token, String selectedOrgId) {
        final Button btn = findViewById(R.id.btn);
        btn.setEnabled(false);
        btn.setText("Loading...");

//        String slpUsrApiUrl = ApiConstants.BASE_URL_6 + ApiConstants.ACTIVE_ACCPAC +
//                "?spid=" + username + "&strdbnm=" + selectedOrgId;

        String slpUsrApiUrl = "http://114.143.151.6:901/WebSalesappApi/api/Adminapi/GETSLPUSR?spid=" +username + "&strdbnm=" +selectedOrgId;


        RequestQueue requestQueue = Volley.newRequestQueue(QCLogin.this);

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.GET,
                slpUsrApiUrl,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d(TAG, "✅ Response: " + response.toString());
                        try {
                            if (response.has("SWACTV")) {
                                int swactv = response.getInt("SWACTV");
                                if (swactv == 1) {
                                    Log.d(TAG, "✅ User is ACTIVE");
                                    //checkUserModules(username, token, selectedOrgId);
                                    //fetchMenuData(username, token, selectedOrgId);
                                } else {
                                    Log.d(TAG, "❌ User is NOT ACTIVE");
                                }
                            } else {
                                Log.e(TAG, "⚠️ SWACTV field not found in response");
                            }
                        } catch (JSONException e) {
                            Log.e(TAG, "❌ JSON Parsing error: " + e.getMessage());
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e(TAG, "❌ Volley Error: " + error.toString());

                        if (error.networkResponse != null) {
                            int statusCode = error.networkResponse.statusCode;
                            String errorMsg = new String(error.networkResponse.data);
                            Log.e(TAG, "❌ Error Code: " + statusCode);
                            Log.e(TAG, "❌ Error Response: " + errorMsg);

                            if (statusCode == 401) {
                                Log.e(TAG, "❌ Unauthorized: Token may be expired or incorrect.");
                                Log.e(TAG, "📌 Check if the API requires a different authentication method.");
                            } else if (statusCode == 403) {
                                Log.e(TAG, "❌ Forbidden: You don’t have permission to access this API.");
                            } else if (statusCode == 404) {
                                Log.e(TAG, "❌ Not Found: Check the API URL.");
                            }
                        }
                    }
                }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                headers.put("Content-Type", "application/json");
                headers.put("Accept", "application/json");

                // Log headers for debugging
                Log.d(TAG, "🔍 Headers: " + token);
                return headers;
            }
        };

        jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        requestQueue.add(jsonObjectRequest);
    }

    private void checkUserModules(String username, String token, String selectedOrgId) {
        final Button btn = findViewById(R.id.btn); // or the actual button ID you're using

        // Disable the button and change its text to "Loading..."
        btn.setEnabled(false);
        btn.setText("Loading...");

        // Log the values of the parameters before proceeding
        Log.d(TAG, "Username: " + username);
        Log.d(TAG, "Token: " + token);  // You can also log a truncated version of the token if it's too long
        Log.d(TAG, "Selected Organization ID (strdbnm): " + selectedOrgId);

        // URL for checking user modules, now including strdbnm (selectedOrgId)
        String userModulesUrl = ApiConstants.BASE_URL_6 + ApiConstants.USER_RIGHTS +
                "?spid=" + username + "&strdbnm=" + selectedOrgId;

        RequestQueue requestQueue = Volley.newRequestQueue(this);

        // API Request to check the modules available for the user
        StringRequest userModulesRequest = new StringRequest(Request.Method.GET, userModulesUrl, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                Log.d(TAG, "User Rights: " + response);
                try {
                    // Parse the JSON response for modules
                    JSONArray modulesArray = new JSONArray(response);  // Assuming response is a JSONArray

                    Set<String> availableModules = new HashSet<>();

                    // Dynamically iterate through the JSONArray to find if the user has any modules
                    for (int i = 0; i < modulesArray.length(); i++) {
                        JSONObject module = modulesArray.getJSONObject(i);  // Get each module object at index i
                        String moduleName = module.getString("MENUDESC").trim();  // Get the "MENUDESC" field and trim any extra spaces

                        // Add module to the set if it's one of the required modules
                        if ("ORDER ENTRY".equals(moduleName) ||
                                "PAYMENT ENTRY".equals(moduleName) ||
                                "SALES RETURN".equals(moduleName) ||
                                "DEALER MASTER".equals(moduleName) ||
                                "ITEM STOCK".equals(moduleName) ||
                                "PENDING ORDER".equals(moduleName) ||
                                "OUSTNDING REPORT".equals(moduleName) ||
                                "LEDGER".equals(moduleName)) {
                            // "CASH ENTRY".equals(moduleName)) {
                            availableModules.add(moduleName);  // Add valid module
                        }
                    }

                    // Check if the availableModules set has any data
                    if (availableModules.isEmpty()) {
                        Toast.makeText(QCLogin.this, "No available modules for the user.", Toast.LENGTH_SHORT).show();
                        return;
                    }

//                    SharedPreferences prefs = getSharedPreferences("AppPreferences", MODE_PRIVATE);
//                    SharedPreferences.Editor editors = prefs.edit();
//                    editors.putBoolean("KEY_IS_LOGGED_IN", true);  // User is logged in
//                    editors.apply();

                    // Save the SPID and available modules to SharedPreferences
                    SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", Context.MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString("SPID", username);  // Store SPID
                    editor.putStringSet("AVAILABLE_MODULES", availableModules);  // Store available modules
                    editor.apply();

                    // Pass the SPID and available modules to MainActivity
                    Intent intent = new Intent(QCLogin.this, MainActivity.class);
                    intent.putExtra("SPID", username);  // Pass SPID
                    intent.putExtra("AVAILABLE_MODULES", new HashSet<>(availableModules));  // Pass modules
                    intent.putExtra("TOKEN", token);  // Pass token
                    //  intent.putExtra("KEY_IS_LOGGED_IN", true);  // Pass token
                    startActivity(intent);
                    Toast.makeText(QCLogin.this, "Success! You’re logged in.", Toast.LENGTH_LONG).show();

                    finish();  // Close QCLogin
                } catch (Exception e) {
                    e.printStackTrace();
                    Log.e(TAG, "Error parsing user modules response: " + e.getMessage());
                    Toast.makeText(QCLogin.this, "Error checking user modules.", Toast.LENGTH_SHORT).show();
                }

                // Restore the button state (enable and reset text)
                btn.setEnabled(true);
                btn.setText("Login");
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.e(TAG, "Error occurred: " + error.getMessage());
                Toast.makeText(QCLogin.this, "Error checking user modules.", Toast.LENGTH_SHORT).show();

                // Restore the button state (enable and reset text)
                btn.setEnabled(true);
                btn.setText("Login");
            }
        }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                if (token != null) {
                    String cleanedToken = token.replace("\"", "").trim();
                    headers.put("Authorization", "Bearer " + cleanedToken); // Add "Bearer " prefix
                }
                return headers;
            }
        };

        // Set a custom retry policy (optional)
        int socketTimeout = 60000;  // 60 seconds timeout
        RetryPolicy retryPolicy = new DefaultRetryPolicy(
                socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        );

        // Apply the custom retry policy
        userModulesRequest.setRetryPolicy(retryPolicy);

        // Add the request to the request queue
        requestQueue.add(userModulesRequest);
    }

    private void fetchMenuData(String username, String token, String selectedOrgId,String spname,String selectedCompanyName) {
        final Button btn = findViewById(R.id.btn); // or the actual button ID you're using

        // Disable the button and change its text to "Loading..."
        btn.setEnabled(false);
        btn.setText("Loading...");

        //String url = "http://114.143.151.6:901/WebSalesappApi/api/Adminapi/GETSLPUSRRGHT?spid=ADMIN&strdbnm=AGDATA";
//        String url = "http://172.16.1.106/WebSalesappApi/api/Adminapi/GETSLPUSRRGHT?spid="
//                + username + "&strdbnm=" + selectedOrgId;

        String url = ApiConstants.BASE_URL_6 + ApiConstants.USER_RIGHTS + "?spid=" + username + "&strdbnm=" + selectedOrgId;

        Log.d("UserRights_URL", "Constructed URL: " + url);

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {

                if (response == null || response.length() == 0) {
                    // Log and show a message if the response is empty or null
                    Log.e("API Response", "Received empty or null response from API.");
                    btn.setEnabled(true);
                    btn.setText("Login");
                    Toast.makeText(QCLogin.this, "No menu data available or session expired.", Toast.LENGTH_SHORT).show();
                    return;
                }

                ArrayList<MenuItem> menuItems = new ArrayList<>();

                // Log the raw response to inspect the data structure
                Log.d("API Response", response.toString());

                try {
                    for (int i = 0; i < response.length(); i++) {
                        Object item = response.get(i);

                        if (item == null || item.equals(JSONObject.NULL)) {
                            Log.w("Menu Item", "Null item at index " + i);
                            continue; // skip null entries
                        }

                        if (item instanceof JSONObject) {
                            JSONObject menu = response.getJSONObject(i);
                            int parentId = menu.getInt("PARENTID");
                            String menuDesc = menu.getString("MENUDESC");
                            int menuId = menu.getInt("MENUID");

                            Log.d("Menu Item", "ParentId: " + parentId + ", MenuDesc: " + menuDesc + ", MenuId: " + menuId);

                            if (parentId == 0) {
                                menuItems.add(new MenuItem(menuDesc, menuId, parentId));
                            }
                        } else if (item instanceof String) {
                            String menuDesc = (String) item;
                            menuItems.add(new MenuItem(menuDesc, -1, -1));  // Handle string case
                        } else {
                            Log.w("Menu Item", "Unexpected type at index " + i + ": " + item.getClass().getSimpleName());
                        }
                    }

                    // String selectedCompanyName = GlobalData.getInstance().getSelectedCompanyName();
                    // After processing all the data, pass it to the next activity
                    if (!menuItems.isEmpty()) {

                        SharedPreferences sharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);

                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString("SPID", username);
                        editor.putString("TOKEN", token);
                        editor.putString("selectedOrgId", selectedOrgId);
                        editor.putString("selectedCompanyName", selectedCompanyName);
                        editor.putString("SPNAME", spname);
                        editor.apply();  // Save the data

                        // Start the next activity
                        Intent intent = new Intent(QCLogin.this, Main_Menu.class);
                        intent.putParcelableArrayListExtra("menuItems", menuItems);
                        intent.putExtra("SPID", username);  // Pass id
                        intent.putExtra("SPNAME", spname);  // Pass username
                        intent.putExtra("TOKEN", token);  // Pass token
                        intent.putExtra("selectedOrgId", selectedOrgId);  // Pass selectedcomany id
                        intent.putExtra("selectedCompanyName", selectedCompanyName);  // Pass comapy name
                        Log.d("Location Selection", "cmpny name to login menu to main menu: " + selectedCompanyName);
                        startActivity(intent);


                        Log.d("SendIntent", "Sending menuItems: " + menuItems);
                        Log.d("SendIntent", "Sending company name: " + selectedCompanyName);
                        Log.d("SendIntent", "Sending sales person id: " + username);
                        Log.d("SendIntent", "Sending sales person name: " + spname);

//                        Intent intent = new Intent(QCLogin.this, LOCACTIVITY.class);
//                        intent.putParcelableArrayListExtra("menuItems", menuItems);
//                        intent.putExtra("SPID", spname);  // Pass SPID
//                        intent.putExtra("TOKEN", token);  // Pass token
//                        intent.putExtra("selectedOrgId", selectedOrgId);  // Pass token
//                        startActivity(intent);
//                        Log.d("SendIntent", "Sending menuItems: " + menuItems);
                    } else {
                        // Restore the button state (enable and reset text)
                        btn.setEnabled(true);
                        btn.setText("Login");
                        Toast.makeText(QCLogin.this, "No menu found with PARENTID = 0.", Toast.LENGTH_SHORT).show();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    // Restore the button state (enable and reset text)
                    Log.e("Menu Parsing Error", "Error parsing JSON response: " + e.getMessage());
                    btn.setEnabled(true);
                    btn.setText("Login");
                    Toast.makeText(QCLogin.this, "Error parsing JSON.", Toast.LENGTH_SHORT).show();
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                // Log the error response for debugging
                if (error.networkResponse != null) {
                    Log.e("API Error", "Network Response Status Code: " + error.networkResponse.statusCode);
                    Log.e("API Error", "Response Body: " + new String(error.networkResponse.data));
                } else {
                    Log.e("API Error", "Error Message: " + error.getMessage());
                    if (error.getCause() != null) {
                        Log.e("API Error", "Error Cause: " + error.getCause().toString());
                    }
                }

                // Log the stack trace for more context
                error.printStackTrace();

                // Restore the button state and reset text
                btn.setEnabled(true);
                btn.setText("Login");
                Toast.makeText(QCLogin.this, "Error fetching data.", Toast.LENGTH_SHORT).show();
            }
        }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                // Add the Authorization token in the header
                headers.put("Authorization", "Bearer " + token);
                return headers;
            }

        };
        // Set timeout and retry policy
        jsonArrayRequest.setRetryPolicy(new DefaultRetryPolicy(
                600000, // seconds
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

// Add the request to the Volley request queue
        Volley.newRequestQueue(this).add(jsonArrayRequest);
    }

    private long resetToMidnight(long timestamp) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);
        calendar.set(Calendar.HOUR_OF_DAY, 0);  // Set hour to midnight
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    private long getStoredTokenTimestamp() {
        SharedPreferences sharedPreferences = getSharedPreferences("AppPreferences", MODE_PRIVATE);
        return sharedPreferences.getLong("token_timestamp", 0);
    }

    private void fetchCompanyData() {
        final Button btn = findViewById(R.id.btn); // or the actual button ID you're using
        final ProgressBar progressBar = findViewById(R.id.progressBar); // Assuming you have a ProgressBar in your layout

        // Disable the button and show the progress bar
        btn.setEnabled(false);
        btn.setText("Loading...");
        progressBar.setVisibility(View.VISIBLE);

        // Construct the URL using the base URL and endpoint constant
       // String url = ApiConstants.BASE_URL_6 + ApiConstants.GET_COMPNY_LIST;
         // String url = "http://114.143.151.6:901/WebSalesappApi/api/AdminApi/GETCOMPMST";
         // String url = "http://172.16.1.106/WebSalesappApi/api/AdminApi/GETCOMPMST";

        String url = ApiConstants.BASE_URL_6 + ApiConstants.GET_COMPNY_LIST;

        // Create a request queue
        RequestQueue queue = Volley.newRequestQueue(this);

        // Create a new JsonArrayRequest
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        try {
                            // Parse the response
                            ArrayList<String> companyNames = new ArrayList<>();
                            companyList.clear();

                            // Add a default item for "Select a company"
                            companyNames.add("Select a company");

                            for (int i = 0; i < response.length(); i++) {
                                JSONObject companyObject = response.getJSONObject(i);

                                String orgId = companyObject.getString("ORGID").trim();
                                String coname = companyObject.getString("CONAME").trim();
                                String emailHost = companyObject.getString("EMAILHOST").trim();
                                String emailUser = companyObject.getString("EMAILUSER").trim();
                                String emailPswd = companyObject.getString("EMAILPSWD").trim();
                                String emailrec = companyObject.getString("EMAILADDR").trim();
                                String cc = companyObject.getString("CCADDR").trim();
                                String bcc = companyObject.getString("BCCADDR").trim();
                                int emailPort = companyObject.getInt("EMAILPORT");

                                // Add to companyList
                                companyList.add(new Company(orgId, coname, emailHost, emailUser, emailPswd, emailPort, emailrec, cc, bcc));

                                // Add company name to the spinner list
                                companyNames.add(coname);
                            }

                            // Create an adapter to set the data in the spinner
                            ArrayAdapter<String> adapter = new ArrayAdapter<>(QCLogin.this,
                                    android.R.layout.simple_spinner_item, companyNames);
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            cmpnySelection.setAdapter(adapter);

                            // Set an item selected listener to save the ORGID and additional info in the global class
                            cmpnySelection.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
                                @Override
                                public void onItemSelected(android.widget.AdapterView<?> parentView, View selectedItemView, int position, long id) {
                                    if (position > 0) { // Avoid "Select a company" being selected
                                        Company selectedCompany = companyList.get(position - 1);

                                        // Save ORGID, EMAILHOST, EMAILUSER, EMAILPSWD, and EMAILPORT in GlobalData
                                        GlobalData.getInstance().setSelectedOrgId(selectedCompany.getORGID());
                                        GlobalData.getInstance().setEmailHost(selectedCompany.getEMAILHOST());
                                        GlobalData.getInstance().setEmailUser(selectedCompany.getEMAILUSER());
                                        GlobalData.getInstance().setEmailPswd(selectedCompany.getEMAILPSWD());
                                        GlobalData.getInstance().setEmailPort(selectedCompany.getEMAILPORT());
                                        GlobalData.getInstance().setEmailAddr(selectedCompany.getEMAILADDR());
                                        GlobalData.getInstance().setCcAddr(selectedCompany.getCCADDR());
                                        GlobalData.getInstance().setBccAddr(selectedCompany.getBCCADDR());
                                        GlobalData.getInstance().setSelectedCompanyName(selectedCompany.getCONAME());

                                        Log.d("Selected OrgId", selectedCompany.getORGID());
                                        Log.d("Selected EmailHost", selectedCompany.getEMAILHOST());
                                        Log.d("Selected EmailUser", selectedCompany.getEMAILUSER());
                                        Log.d("Selected Emailpass", selectedCompany.getEMAILPSWD());
                                        Log.d("Selected email to", selectedCompany.getEMAILADDR());
                                        Log.d("Selected cc", selectedCompany.getCCADDR());
                                        Log.d("Selected bcc", selectedCompany.getBCCADDR());
                                        Log.d("Selected company", selectedCompany.getCONAME());
                                    }
                                }

                                @Override
                                public void onNothingSelected(android.widget.AdapterView<?> parentView) {
                                    // Do nothing
                                }
                            });

                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(QCLogin.this, "Error parsing response", Toast.LENGTH_SHORT).show();
                        }

                        // Hide the progress bar and restore button text
                        progressBar.setVisibility(View.GONE);
                        btn.setEnabled(true);
                        btn.setText("Login"); // Or any appropriate text you want to set
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("VolleyError", error.toString());
                        //  Toast.makeText(QCLogin.this, "Failed to fetch data", Toast.LENGTH_SHORT).show();
                        AlertDialog.Builder builder = new AlertDialog.Builder(QCLogin.this);
                        builder.setMessage("Could not send the request check the server connection properly")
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
                        // Hide the progress bar and restore button text
                        progressBar.setVisibility(View.GONE);
                        btn.setEnabled(true);
                        btn.setText("Login");
                    }
                });

        // Set the custom retry policy
        int socketTimeout = 600000;  // 60 seconds
        RetryPolicy retryPolicy = new DefaultRetryPolicy(
                socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        );

        jsonArrayRequest.setRetryPolicy(retryPolicy);

        // Add the request to the request queue
        queue.add(jsonArrayRequest);
    }

    private void proceedToNextMethod(String token) {
        // Token is valid, you can now proceed to the next method (e.g., SPRACTIVE)
        Log.d("Token", "Proceeding with the next method using token: " + token);
        // Call your next method here
    }

    private void generateNewToken() {
       // String url = ApiConstants.BASE_URL_7 + ApiConstants.GENERATE_TOKEN;
         //String url = "http://114.143.151.6:901/WebSalesappApi/token";
       //  String url = "http://172.16.1.106/WebSalesappApi/token";

        String url = ApiConstants.BASE_URL_7 + ApiConstants.GENERATE_TOKEN;

        String username = "User1";
        String password = "User1@123";
        String grantType = "password";

        // Run the network operation in a background thread to avoid NetworkOnMainThreadException
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    // Create URL object
                    URL urlObj = new URL(url);

                    // Open connection
                    HttpURLConnection connection = (HttpURLConnection) urlObj.openConnection();
                    connection.setRequestMethod("GET"); // Set to GET method
                    connection.setDoOutput(true); // Allow writing data to the connection
                    connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                    // Construct the request body
                    String body = "username=" + URLEncoder.encode(username, "UTF-8") +
                            "&password=" + URLEncoder.encode(password, "UTF-8") +
                            "&grant_type=" + URLEncoder.encode(grantType, "UTF-8");

                    // Write the body data to the request
                    OutputStream os = connection.getOutputStream();
                    byte[] input = body.getBytes("utf-8");
                    os.write(input, 0, input.length);

                    // Get the response code
                    int responseCode = connection.getResponseCode();

                    // Read the response
                    if (responseCode == HttpURLConnection.HTTP_OK) { // Success
                        BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                        String inputLine;
                        StringBuilder response = new StringBuilder();
                        while ((inputLine = in.readLine()) != null) {
                            response.append(inputLine);
                        }
                        in.close();

                        // Parse the response (Assuming it's a JSON with the token)
                        JSONObject jsonResponse = new JSONObject(response.toString());
                        String token = jsonResponse.getString("access_token");

                        // Save the token to SharedPreferences
                        saveTokenToPreferences(token);

                        // Log the token
                        Log.d("Token", "Generated Token: " + token);

                        // Now update the token in the database using the PUT request
                        String currentDate = getCurrentDate();  // Get today's date
                        updateTokenWithVolley(token, currentDate);

                    } else {
                        Log.e("Token Generation Error", "Failed to get token. Response Code: " + responseCode);
                    }

                    connection.disconnect();
                } catch (Exception e) {
                    Log.e("Token Generation Error", "Error generating token: " + e.getMessage(), e);
                }
            }
        }).start(); // Start the background thread
    }

    private void updateTokenWithVolley(String token, String currentDate) {

        username = edit_username.getText().toString().trim();
        String password = edit_password.getText().toString().trim();

        // Define the base URL for the PUT request
        //String url = ApiConstants.BASE_URL_6 + ApiConstants.UPDATE_TOKEN;
         //String url = "http://114.143.151.6:901/WebSalesappApi/api/Adminapi/UPDATETOKEN";
         //String url = "http://172.16.1.106/WebSalesappApi/api/Adminapi/UPDATETOKEN";

        String url = ApiConstants.BASE_URL_6 + ApiConstants.UPDATE_TOKEN;

        // Append the query parameters to the URL
        Uri.Builder uriBuilder = Uri.parse(url).buildUpon();
        uriBuilder.appendQueryParameter("usrnm", "User1");
        uriBuilder.appendQueryParameter("usrpw", "User1@123");
        uriBuilder.appendQueryParameter("tknval", token);
        uriBuilder.appendQueryParameter("tkndt", currentDate);

        // Final URL with parameters
        String finalUrl = uriBuilder.toString();

        // Create the PUT request
        StringRequest stringRequest = new StringRequest(Request.Method.PUT, finalUrl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        // Handle success response
                        Log.d("Token Update", "Token updated successfully: " + response);

                        String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
                        Log.d("passing orgi",selectedOrgId);
                        LOGIN(username, password, selectedOrgId);
                        // Optionally save the response or perform other actions
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Handle error response
                        Log.e("Token Update Error", "Error updating token: " + error.getMessage());
                    }
                });

        // Set retry policy (optional)
        int socketTimeout = 60000; // 60 seconds timeout
        RetryPolicy retryPolicy = new DefaultRetryPolicy(socketTimeout, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT);
        stringRequest.setRetryPolicy(retryPolicy);

        // Add the request to the Volley request queue
        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(stringRequest);
    }

    private void saveTokenDateToPreferences(String currentDate) {
        // Get the SharedPreferences object
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Store the current date in SharedPreferences using an editor
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("token_date", currentDate);  // Save the date under the key "token_date"
        editor.apply();  // Apply the changes asynchronously
    }

    private void saveTokenToPreferences(String token) {
        SharedPreferences sharedPreferences = getSharedPreferences("AppPreferences", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        // Save the token and expiry time (current time + 24 hours)
        long expiryTime = System.currentTimeMillis() + 86400 * 1000;  // 24 hours in milliseconds
        long currentTimestamp = System.currentTimeMillis();
        editor.putString("access_token", token);
        editor.putLong("token_expiry_time", expiryTime);  // Save the token's expiry time
        editor.putLong("token_timestamp", currentTimestamp); // Store the generation timestamp
        editor.apply();

        Log.d("Token", "Token saved successfully with expiry time: " + expiryTime);
    }

    private String getCurrentDate() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd", Locale.getDefault());
        return dateFormat.format(new Date());
    }

    private String getStoredTokenDate() {
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return sharedPreferences.getString("token_date", "");  // Return the stored date, or an empty string if not found
    }

    private String getTokenFromPreferences() {
        SharedPreferences sharedPreferences = getSharedPreferences("AppPreferences", MODE_PRIVATE);

        // Retrieve the stored token and its expiry time
        String token = sharedPreferences.getString("access_token", "");
        long expiryTime = sharedPreferences.getLong("token_expiry_time", 0);

        // Log the expiry time and current time for debugging
        Log.d("Token", "Stored expiry time: " + expiryTime);
        Log.d("Token", "Current time: " + System.currentTimeMillis());

        // If the token has expired, return an empty string
        if (System.currentTimeMillis() > expiryTime) {
            Log.d("Token", "Token expired.");
            return "";  // Return an empty string if the token is expired
        }

        return token;
    }

}