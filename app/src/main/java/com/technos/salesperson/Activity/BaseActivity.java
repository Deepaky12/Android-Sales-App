package com.technos.salesperson.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.technos.salesperson.ONLINEQC.QCLogin;
import com.technos.salesperson.R;

public class BaseActivity extends AppCompatActivity {

    private static final long INACTIVITY_TIMEOUT = 5 * 60 * 1000; // 5 minutes
    private Handler inactivityHandler = new Handler();
    private Runnable inactivityRunnable;
    // private static final long APP_BACKGROUND_TIMEOUT =15 * 60 * 1000; // 2 minutes
    private long appLastBackgroundTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize the inactivity check
        setupInactivityCheck();

        // Set a listener to detect user interaction (touch events)
        findViewById(android.R.id.content).setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                resetInactivityTimer();  // Reset inactivity timer on any user touch
                return false;
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        resetInactivityTimer();  // Reset the inactivity timer whenever the activity resumes

        // Check if app has been in the background for too long
        long lastActivityTime = AppLifecycleTracker.getLastActivityTime();
//        if (System.currentTimeMillis() - lastActivityTime > APP_BACKGROUND_TIMEOUT) {
//            logoutUser();
//        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        inactivityHandler.removeCallbacks(inactivityRunnable);  // Remove any pending timeout callbacks
    }

    private void setupInactivityCheck() {
        inactivityRunnable = new Runnable() {
            @Override
            public void run() {
                logoutUser();
            }
        };
    }

    private void resetInactivityTimer() {
        inactivityHandler.removeCallbacks(inactivityRunnable);  // Remove any previous scheduled actions
        inactivityHandler.postDelayed(inactivityRunnable, INACTIVITY_TIMEOUT);  // Schedule a logout after timeout
    }

//    private void logoutUser() {
//        // Show a dialog indicating logout due to inactivity
//        AlertDialog.Builder builder = new AlertDialog.Builder(this);
//        builder.setMessage("Logout due to inactivity")
//                .setCancelable(false) // User cannot dismiss the dialog by tapping outside of it
//                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
//                    public void onClick(DialogInterface dialog, int id) {
//                        // Dismiss the dialog
//                        dialog.dismiss();
//                        // Exit the app after the dialog is dismissed
//                        finishAffinity();  // This will close all activities and exit the app
//                    }
//                });
//
//        // Show the AlertDialog
//        AlertDialog alert = builder.create();
//        alert.show();
//    }
private void logoutUser() {
    // Show a Toast message indicating logout due to inactivity
    Toast.makeText(this, "Logged out due to inactivity", Toast.LENGTH_SHORT).show();

    Intent intent = new Intent(this, QCLogin.class);
    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
    startActivity(intent);

    // Optionally finish the current activity if needed
    finish();
}

}