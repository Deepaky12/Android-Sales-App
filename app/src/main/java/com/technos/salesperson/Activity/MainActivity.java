package com.technos.salesperson.Activity;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.ViewFlipper;

import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;

import com.technos.salesperson.R;

import java.util.HashSet;
import java.util.Set;

public class MainActivity extends BaseActivity {
    private CardView card_1, card_2, card_3, card_4,card_5,card_6,card_7,card_8;
    private ViewFlipper viewFlipper;
    private Handler handler;
    private Runnable flipRunnable;
    private TextView user;
    Button logout_button;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        viewFlipper = findViewById(R.id.viewFlipper);
        user = findViewById(R.id.user);
        logout_button = findViewById(R.id.logout_button);

        handler = new Handler();

        // Set flip interval for auto-scrolling (in milliseconds)
        viewFlipper.setFlipInterval(3000);  // Flip every 3 seconds
        viewFlipper.startFlipping();         // Start flipping immediately

// Inside your onCreate method or where you're setting up the button
        logout_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create an AlertDialog to ask for confirmation
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Logout")
                        .setMessage("Are you sure you want to logout?")
                        .setCancelable(false) // This makes sure the dialog cannot be dismissed by tapping outside
                        .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                // Step 1: Clear session or user data
                                clearUserSession();

                                // Step 2: Navigate to LoginActivity
                                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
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

//// Method to clear user session
//        private void clearUserSession() {
//            // If you're using SharedPreferences to store user session data:
//            SharedPreferences preferences = getSharedPreferences("user_session", MODE_PRIVATE);
//            SharedPreferences.Editor editor = preferences.edit();
//            editor.clear(); // Remove all the session data
//            editor.apply(); // Apply the changes
//        }



//        if (isRestrictedTime()) {
//            // If it's restricted time, show a toast and close the app
//            Toast.makeText(this, "App cannot be used outside 9 AM to 6 PM.", Toast.LENGTH_LONG).show();
//            finish();  // Close the app immediately
//        } else {
//            // If it's within allowed time, proceed with normal functionality
//            setContentView(R.layout.activity_main);
//        }

        // Retrieve SPID, available modules, and token from the Intent passed from LoginActivity
       // Intent intent = getIntent();

        // Retrieve the Set of available modules correctly
        Set<String> availableModules = (Set<String>) getIntent().getSerializableExtra("AVAILABLE_MODULES");
        String spid = getIntent().getStringExtra("SPID");
        String token = getIntent().getStringExtra("TOKEN");

        // Log the token to ensure it has been passed correctly
        if (token != null) {
            // Optionally show token if needed
            Log.e("Token in MainActivity", token);
        }

        // Display SPID in the UI
        user.setText(spid);

        // Initialize the cards
        card_1 = findViewById(R.id.card_1);
        card_2 = findViewById(R.id.card_2);
        card_3 = findViewById(R.id.card_3);
        card_4 = findViewById(R.id.card_4);
        card_5 = findViewById(R.id.card_5);
        card_6 = findViewById(R.id.card_6);
        card_7 = findViewById(R.id.card_7);
        card_8 = findViewById(R.id.card_8);

        // Update card visibility based on available modules
        updateCardVisibility(availableModules);

        // Set onClickListeners for the cards
        setCardOnClickListeners(spid, availableModules, token);
    }

    private void exitApp() {
        // Close all activities and exit the app
        finishAffinity(); // This closes all activities in the current task, effectively "logging out"
        System.exit(0); // Forcefully stops the application
    }

//    private boolean isRestrictedTime() {
//        // Get the current time
//        Calendar calendar = Calendar.getInstance();
//        int hour = calendar.get(Calendar.HOUR_OF_DAY);  // Get current hour in 24-hour format
//
//        // Define your restricted time range (9 AM to 6 PM)
//        int startAllowedHour = 9;   // 9 AM
//        int endAllowedHour = 18;    // 6 PM
//
//        // Check if the current hour is within the allowed time range
//        if (hour >= startAllowedHour && hour < endAllowedHour) {
//            return false;  // It's within the allowed time range
//        } else {
//            return true;   // It's outside the allowed time range (either before 9 AM or after 6 PM)
//        }
//    }

    private void updateCardVisibility(Set<String> availableModules) {
        // Enable or disable cards based on the available modules
        if (availableModules != null) {
            // Trim spaces from the module names and check if the user has access to each module
            if (!availableModules.contains("ORDER ENTRY".trim())) {
                card_4.setVisibility(View.GONE);  // Hide the Order Entry card
            } else {
                card_4.setVisibility(View.VISIBLE);  // Show the Order Entry card
            }

            if (!availableModules.contains("SALES RETURN".trim())) {
                card_1.setVisibility(View.GONE);  // Hide the Sales Return card
            } else {
                card_1.setVisibility(View.VISIBLE);  // Show the Sales Return card
            }

            if (!availableModules.contains("DEALER MASTER".trim())) {
                card_3.setVisibility(View.GONE);  // Hide the Dealer Code card
            } else {
                card_3.setVisibility(View.VISIBLE);  // Show the Dealer Code card
            }

            if (!availableModules.contains("PAYMENT ENTRY".trim())) {
                card_2.setVisibility(View.GONE);  // Hide the Payment Entry card
            } else {
                card_2.setVisibility(View.VISIBLE);  // Show the Payment Entry card
            }
            if (!availableModules.contains("OUSTNDING REPORT".trim())) {
                card_5.setVisibility(View.GONE);  // Hide the Payment Entry card
            } else {
                card_5.setVisibility(View.VISIBLE);  // Show the Payment Entry card
            }
            if (!availableModules.contains("LEDGER".trim())) {
                card_6.setVisibility(View.GONE);  // Hide the Payment Entry card
            } else {
                card_6.setVisibility(View.VISIBLE);  // Show the Payment Entry card
            }
            if (!availableModules.contains("PENDING ORDER".trim())) {
                card_7.setVisibility(View.GONE);  // Hide the Payment Entry card
            } else {
                card_7.setVisibility(View.VISIBLE);  // Show the Payment Entry card
            }
            if (!availableModules.contains("ITEM STOCK".trim())) {
                card_8.setVisibility(View.GONE);  // Hide the Payment Entry card
            } else {
                card_8.setVisibility(View.VISIBLE);  // Show the Payment Entry card
            }
        }
    }

    private void setCardOnClickListeners(String spid, Set<String> availableModules, String token) {
        // Set onClickListener for card_1 (Sales Return)
        card_1.setOnClickListener(v -> navigateToActivity(Sales_Return_Activity.class, spid, availableModules, token));

        // Set onClickListener for card_2 (Cash Entry)
        card_2.setOnClickListener(v -> navigateToActivity(Cash_Entry_Activity.class, spid, availableModules, token));

        // Set onClickListener for card_3 (Dealer Code)
        card_3.setOnClickListener(v -> navigateToActivity(Dealer_code_Activity.class, spid, availableModules, token));

        // Set onClickListener for card_4 (Order Entry)
        card_4.setOnClickListener(v -> navigateToActivity(Order_Entry_Activity.class, spid, availableModules, token));

        card_5.setOnClickListener(v -> navigateToActivity(Outstanding_report_activity.class, spid, availableModules, token));

        card_6.setOnClickListener(v -> navigateToActivity(Ledger_activity.class, spid, availableModules, token));

        card_7.setOnClickListener(v -> navigateToActivity(Pending_order_activity.class, spid, availableModules, token));

        card_8.setOnClickListener(v -> navigateToActivity(ReportActivity.class, spid, availableModules, token));
    }

    private void navigateToActivity(Class<?> activityClass, String spid, Set<String> availableModules, String token) {
        // Check if token is null or empty
//        if (token == null || token.isEmpty()) {
//            // Show a toast indicating the token has expired or is not available
//            Toast.makeText(MainActivity.this, "Token has expired or is not available", Toast.LENGTH_SHORT).show();
//            return; // Don't proceed with the activity transition
//        }

        // If token is valid, proceed with the activity navigation
        Intent intent = new Intent(MainActivity.this, activityClass);
        intent.putExtra("SPID", spid);  // Pass SPID

        // Ensure availableModules is not null before passing to avoid a potential NullPointerException
        if (availableModules != null) {
            intent.putExtra("AVAILABLE_MODULES", new HashSet<>(availableModules));  // Pass modules as HashSet
        } else {
            intent.putExtra("AVAILABLE_MODULES", new HashSet<String>());  // Pass empty HashSet if null
        }

        intent.putExtra("TOKEN", token);
        Log.e("Token in MainActivity", token);

        // Start the activity
        startActivity(intent);
    }

    @Override
    public void onBackPressed() {
        // Check if the activity is finishing to avoid leaking the dialog
        if (!isFinishing()) {
            // Create the alert dialog
            new AlertDialog.Builder(this)
                    .setMessage("Are you sure you want to exit?")
                    .setCancelable(false) // Disable dismissal by tapping outside
                    .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            // Handle "Yes" click
                            finish(); // Close the activity
                        }
                    })
                    .setNegativeButton("No", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            // Handle "No" click
                            dialog.dismiss(); // Dismiss the dialog and stay in the activity
                        }
                    })
                    .show(); // Show the dialog
        } else {
            // If the activity is finishing, call the default behavior
            super.onBackPressed();
        }
    }

    private void clearUserSession() {
        // Clear SharedPreferences or other session data if needed
        // Example:
        // SharedPreferences preferences = getSharedPreferences("your_pref_name", MODE_PRIVATE);
        // SharedPreferences.Editor editor = preferences.edit();
        // editor.clear(); // or editor.remove("some_key"); to remove specific data
        // editor.apply();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Start the flipping process when the activity comes to the foreground
        startFlipping();
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Stop the flipping process when the activity goes into the background
        stopFlipping();
    }

    private void startFlipping() {
        // You can trigger flipping with a delay (optional), but the ViewFlipper's auto start should work
        handler.postDelayed(flipRunnable, 2000);  // Adjust delay as needed
    }

    private void stopFlipping() {
        handler.removeCallbacks(flipRunnable);  // Stop auto-flipping when activity pauses
    }
}
