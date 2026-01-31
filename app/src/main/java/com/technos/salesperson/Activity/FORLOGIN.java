package com.technos.salesperson.Activity;

import static androidx.constraintlayout.helper.widget.MotionEffect.TAG;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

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
import com.technos.salesperson.Adapter.Company;
import com.technos.salesperson.Adapter.GlobalData;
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

public class FORLOGIN extends AppCompatActivity {

    private Button btn;
    private EditText edit_password, edit_username;
    private String username; // Global username variable
    private Spinner cmpnySelection;
    private ArrayList<Company> companyList;
    private static final String PREFS_NAME = "MyAppPreferences"; // SharedPreferences file name
    private static final String TOKEN_KEY = "token"; // Key to store the token
    private String currentToken = ""; // Variable to store the token temporarily

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forlogin);

        btn = findViewById(R.id.btn);
        edit_password = findViewById(R.id.edit_password);
        edit_username = findViewById(R.id.edit_username);
        cmpnySelection = findViewById(R.id.cmpny_selection);

        // Retrieve the token from SharedPreferences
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

        ArrayAdapter<String> defaultAdapter = new ArrayAdapter<>(FORLOGIN.this,
                android.R.layout.simple_spinner_item, defaultList);
        defaultAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        cmpnySelection.setAdapter(defaultAdapter);

        // Fetch data from the API and populate the spinner
        fetchCompanyData();

        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Retrieve the token from SharedPreferences
                username = edit_username.getText().toString().trim();
                String password = edit_password.getText().toString().trim();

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
                    Log.d("passing orgid",selectedOrgId);
                    LOGIN(username, password, selectedOrgId);
                   // proceedToNextMethod(token);

                } else {
                    // Token is not available or expired, proceed to generate a new token
                    Log.d("Token", "No token found or token expired, proceeding with token generation.");

                    // Proceed with token generation first
                    generateNewToken();
                }
            }
        });
    }

    private void LOGIN(String username, String password, String selectedOrgId) {
        String apiUrl = "http://172.16.1.110/WebAplAllApi/api/Apltsalep/GetSpauth?strsid=" + username + "&strpw=" + password + "&strdbnm=" + selectedOrgId;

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
                            Toast.makeText(FORLOGIN.this, "Error: Null response from server", Toast.LENGTH_SHORT).show();
                            return; // Avoid further processing if the response is null
                        }

                        try {
                            // Extract SPID and PASSWORD from the response
                            String spid = response.getString("SPID").trim();
                            String passwords = response.getString("PASSWORD").trim();

                            // Check if the SPID and PASSWORD match
                            if (spid.equals(username) && passwords.equals(password)) {
                                // Show success message
                                Log.d("API Response", "Success: SPID and PASSWORD matched.");
                                //Toast.makeText(LoginActivity.this, "Success: SPID and PASSWORD matched.", Toast.LENGTH_LONG).show();

                                String token = getTokenFromPreferences();

                                String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
                                Log.d("passing orgid",selectedOrgId);
                                SPRACTIVE(username, token, selectedOrgId);

                            } else {
                                // Show failure message if values do not match
                                Log.d("API Response", "Failure: SPID or PASSWORD do not match.");
                                Toast.makeText(FORLOGIN.this, "Failure: SPID or PASSWORD do not match.", Toast.LENGTH_LONG).show();
                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(FORLOGIN.this, "Error parsing response", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Log and show error message
                        Log.e("API Error", error.getMessage(), error);
                        Toast.makeText(FORLOGIN.this, "Error fetching data", Toast.LENGTH_SHORT).show();
                    }
                }) {
        };
        int socketTimeout = 60000;  // 30 seconds
        RetryPolicy retryPolicy = new DefaultRetryPolicy(
                socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        );

        // Set the custom retry policy
        jsonObjectRequest.setRetryPolicy(retryPolicy);

        // Add the request to the request queue
        queue.add(jsonObjectRequest);
    }

    private void SPRACTIVE(String username, String token, String selectedOrgId) {
        String slpUsrApiUrl = "http://172.16.1.110/WebApltechnoApiWithAuth/api/Adminapi/GETSLPUSR?spid=" + username + "&strdbnm=" + selectedOrgId;

        // Create a request with Authorization header
        RequestQueue requestQueue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, slpUsrApiUrl, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    Log.d(TAG, "Salesperson Active or Not in ACCPAC: " + jsonResponse.toString());

                    // Handle the response (e.g., display user details or process further)
                    // Example of showing a toast with the response data
                    if (jsonResponse != null) {
                        // Process the data returned from the GETSLPUSR API
                        // You can check for specific fields or just display the whole response
                        String userDetails = jsonResponse.toString();
                        //Toast.makeText(LoginActivity.this, "User Details: " + userDetails, Toast.LENGTH_SHORT).show();

                        // Optionally, navigate to another screen if necessary
                        // Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                        // startActivity(intent);

                        // Call the next method for checking user modules
                        // Get the selected organization ID from GlobalData (selected from the Spinner)

                        String selectedOrgId = GlobalData.getInstance().getSelectedOrgId();
                        Log.d("passing orgid",selectedOrgId);
                        checkUserModules(username, token, selectedOrgId);

                    } else {
                        Toast.makeText(FORLOGIN.this, "No user details found.", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(FORLOGIN.this, "Error parsing response from GETSLPUSR API", Toast.LENGTH_SHORT).show();
                }
                //progressBar.setVisibility(View.GONE);
                btn.setVisibility(View.VISIBLE);
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.e(TAG, "Error fetching user data from GETSLPUSR API: " + error.getMessage());
                Toast.makeText(FORLOGIN.this, "Error fetching user data", Toast.LENGTH_SHORT).show();
              //  progressBar.setVisibility(View.GONE);
                btn.setVisibility(View.VISIBLE);
            }
        }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                if (token != null) {
                    String cleanedToken = token.replace("\"", "").trim();
                    headers.put("Authorization", "Bearer " + cleanedToken); // Add "Bearer " prefix
                    // Log.d(TAG, "Using Token for GETSLPUSR API: " + cleanedToken);
                }
                return headers;
            }
        };

        int socketTimeout = 60000;  // 30 seconds
        RetryPolicy retryPolicy = new DefaultRetryPolicy(
                socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        );

        // Set the custom retry policy
        stringRequest.setRetryPolicy(retryPolicy);

        // Add the request to the request queue
        requestQueue.add(stringRequest);

    }

    private void checkUserModules(String username, String token, String selectedOrgId) {
        String cleanedToken = token.replace("\"", "").trim();

        // Log the values of the parameters before proceeding
        Log.d(TAG, "Username: " + username);
        Log.d(TAG, "Token: " + cleanedToken);  // You can also log a truncated version of the token if it's too long
        Log.d(TAG, "Selected Organization ID (strdbnm): " + selectedOrgId);

        // URL for checking user modules, now including strdbnm (selectedOrgId)
        String userModulesUrl = "http://172.16.1.110/WebApltechnoApiWithAuth/api/Adminapi/GETSLPUSRRGHT?spid=" + username + "&strdbnm=" + selectedOrgId;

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
                                "CASH ENTRY".equals(moduleName)) {
                            availableModules.add(moduleName);  // Add valid module
                        }
                    }

                    // Check if the availableModules set has any data
                    if (availableModules.isEmpty()) {
                        Toast.makeText(FORLOGIN.this, "No available modules for the user.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Save the SPID and available modules to SharedPreferences
                    SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", Context.MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString("SPID", username);  // Store SPID
                    editor.putStringSet("AVAILABLE_MODULES", availableModules);  // Store available modules
                    editor.apply();

                    // Pass the SPID and available modules to MainActivity
                    Intent intent = new Intent(FORLOGIN.this, MainActivity.class);
                    intent.putExtra("SPID", username);  // Pass SPID
                    intent.putExtra("AVAILABLE_MODULES", new HashSet<>(availableModules));  // Pass modules
                    intent.putExtra("TOKEN", cleanedToken);  // Pass token
                    // intent.putExtra("STRDBNM", strdbnm);  // Pass the strdbnm (selected organization ID)
                    startActivity(intent);
                    Toast.makeText(FORLOGIN.this, "Login Success", Toast.LENGTH_SHORT).show();
                    finish();  // Close LoginActivity
                } catch (Exception e) {
                    e.printStackTrace();
                    Log.e(TAG, "Error parsing user modules response: " + e.getMessage());
                    Toast.makeText(FORLOGIN.this, "Error checking user modules.", Toast.LENGTH_SHORT).show();
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.e(TAG, "Error occurred: " + error.getMessage());
                Toast.makeText(FORLOGIN.this, "Error checking user modules.", Toast.LENGTH_SHORT).show();
            }
        }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                if (cleanedToken != null) {
                    // Remove quotes and trim the token
                    headers.put("Authorization", "Bearer " + cleanedToken); // Add "Bearer " prefix
                    // Log.d(TAG, "Using Token for GETSLPUSRRGHT API: " + cleanedToken);
                }
                return headers;
            }
        };

        int socketTimeout = 60000;  // 30 seconds
        RetryPolicy retryPolicy = new DefaultRetryPolicy(
                socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        );

        // Set the custom retry policy
        userModulesRequest.setRetryPolicy(retryPolicy);

        // Add the request to the request queue
        requestQueue.add(userModulesRequest);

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
        String url = "http://172.16.1.110/WebAplAllApi/api/AdminApi/GETCOMPMST";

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
                                int emailPort = companyObject.getInt("EMAILPORT");

                                // Add to companyList
                                //companyList.add(new Company(orgId, coname, emailHost, emailUser, emailPswd, emailPort));

                                // Add company name to the spinner list
                                companyNames.add(coname);
                            }

                            // Create an adapter to set the data in the spinner
                            ArrayAdapter<String> adapter = new ArrayAdapter<>(FORLOGIN.this,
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

                                        Log.d("Selected OrgId", selectedCompany.getORGID());
                                        Log.d("Selected EmailHost", selectedCompany.getEMAILHOST());
                                        Log.d("Selected EmailUser", selectedCompany.getEMAILUSER());
                                    }
                                }

                                @Override
                                public void onNothingSelected(android.widget.AdapterView<?> parentView) {
                                    // Do nothing
                                }
                            });

                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(FORLOGIN.this, "Error parsing response", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("VolleyError", error.toString());
                        Toast.makeText(FORLOGIN.this, "Failed to fetch data", Toast.LENGTH_SHORT).show();
                    }
                });

        int socketTimeout = 60000;  // 30 seconds
        RetryPolicy retryPolicy = new DefaultRetryPolicy(
                socketTimeout,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        );

        // Set the custom retry policy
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
        String url = "http://172.16.1.110/WebApltechnoApiWithAuth/token";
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
        // Define the base URL for the PUT request
        String url = "http://172.16.1.110/WebApltechnoApiWithAuth/api/Adminapi/UPDATETOKEN";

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
