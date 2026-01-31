package com.technos.salesperson.Activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.technos.salesperson.Adapter.MenuItem;
import com.technos.salesperson.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.technos.salesperson.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class menulogin extends AppCompatActivity {

    private Button fetchButton;
    String token = "SjybNz7JO0nbdtCP6RVmHFuU3IazDjG5KoK7k5YkNxn1ymmw8VYvGAUomsOLHfS4M-ip3UuMDJHLZ7iyOGPKreJwFxB10fVzlWfYGhQQ4Rhitc1aBisIgwAosj9QiI4NzaUuv4d_5loAtOsyr6qasV_-W4Hh3Fgmqme2N2C9Ckp74fdJ0rvSYnvskvJ9ufQnIxiM9EBmvT9oGEm5NPnNpFO4NdMXw_KLLGl2OPRshueSZ-ziFdNBtCqLxR9QfqrmJSNkaK6rOV5eqIQP1cmNNJNs_yf6fjuDk2cKhM0LRcUFLjYzhAuTvDjeSOQqQO4dyDqLUi9azGdQWJKcHilk9A";

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menulogin);

        fetchButton = findViewById(R.id.fetchButton);

        fetchButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                fetchMenuData();
            }
        });
    }

    private void fetchMenuData() {
        //String url = "http://114.143.151.6:901/WebSalesappApi/api/Adminapi/GETSLPUSRRGHT?spid=ADMIN&strdbnm=AGDATA";
        String url = "http://172.16.1.11:901/WebSalesappApi/api/Adminapi/GETSLPUSRRGHT?spid=ADMIN&strdbnm=AGDATA";

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null, new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {
                ArrayList<MenuItem> menuItems = new ArrayList<>();

                // Log the raw response to inspect the data structure
                Log.d("API Response", response.toString());

                try {
                    for (int i = 0; i < response.length(); i++) {
                        // If the element is a JSONObject
                        if (response.get(i) instanceof JSONObject) {
                            JSONObject menu = response.getJSONObject(i);
                            int parentId = menu.getInt("PARENTID");
                            String menuDesc = menu.getString("MENUDESC");
                            int menuId = menu.getInt("MENUID");

                            // Log the values of parentId, menuDesc, and menuId
                            Log.d("Menu Item", "ParentId: " + parentId + ", MenuDesc: " + menuDesc + ", MenuId: " + menuId);

                            // Add to menuItems list if PARENTID is 0
                            if (parentId == 0) {
                                menuItems.add(new MenuItem(menuDesc, menuId, parentId));
                            }
                        } else if (response.get(i) instanceof String) {
                            // Handle case where the response is just a list of strings
                            String menuDesc = response.getString(i);
                            // You can create a default parentId and menuId or handle it differently
                            menuItems.add(new MenuItem(menuDesc, -1, -1));  // Just an example, adapt as needed
                        }
                    }

                    // After processing all the data, pass it to the next activity
                    if (!menuItems.isEmpty()) {
                        Intent intent = new Intent(menulogin.this, Main_Menu.class);
                        intent.putParcelableArrayListExtra("menuItems", menuItems);
                        intent.putExtra("TOKEN", token);
                        startActivity(intent);
                    } else {
                        Toast.makeText(menulogin.this, "No menu found with PARENTID = 0.", Toast.LENGTH_SHORT).show();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    Toast.makeText(menulogin.this, "Error parsing JSON.", Toast.LENGTH_SHORT).show();
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                // Log the error response for debugging
                Log.e("API Error", error.toString());
                Toast.makeText(menulogin.this, "Error fetching data.", Toast.LENGTH_SHORT).show();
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
}
