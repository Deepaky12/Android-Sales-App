package com.technos.salesperson.ONLINEQC;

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
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.technos.salesperson.Activity.Trial_Activity;
import com.technos.salesperson.R;

public class QCMainActivity extends AppCompatActivity {
    private CardView card_1, card_2, card_3, card_4,card_5,card_6,card_7,card_8;
    private ViewFlipper viewFlipper;
    private Handler handler;
    private Runnable flipRunnable;
    Button qc_logout_button;
    private TextView user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qcmain);

        // Initialize the cards
        card_1 = findViewById(R.id.card_1);
        card_2 = findViewById(R.id.card_2);
        card_3 = findViewById(R.id.card_3);
        card_4 = findViewById(R.id.card_4);
        card_5 = findViewById(R.id.card_5);
        card_6 = findViewById(R.id.card_6);
        card_7 = findViewById(R.id.card_7);
        card_8 = findViewById(R.id.card_8);
        // Initialize the ViewFlipper and Handler
        viewFlipper = findViewById(R.id.viewFlipper);
        qc_logout_button = findViewById(R.id.qc_logout_button);
        user = findViewById(R.id.user);

        String itemNo = getIntent().getStringExtra("ITEM_NO");
        String itemDesc = getIntent().getStringExtra("ITEM_DESC");
        String issueQty = getIntent().getStringExtra("ISSUE_QTY");
        String jobCardNo = getIntent().getStringExtra("JOB_CARD_NO");
        String token = getIntent().getStringExtra("TOKEN");
        String spid = getIntent().getStringExtra("SPID");
        String selectedDepartment = getIntent().getStringExtra("SELECTED_DEPARTMENT");

        // Log the token to ensure it has been passed correctly
        if (token != null) {
            // Optionally show token if needed
            Log.e("Token in MainActivity", token);
        }

        // Display SPID in the UI
        user.setText(spid);

        handler = new Handler();

        // Set flip interval for auto-scrolling (in milliseconds)
        viewFlipper.setFlipInterval(3000);  // Flip every 3 seconds
        viewFlipper.startFlipping();         // Start flipping immediately

        // Inside your onCreate method or where you're setting up the button
        qc_logout_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create an AlertDialog to ask for confirmation
                new AlertDialog.Builder(QCMainActivity.this)
                        .setTitle("Logout")
                        .setMessage("Are you sure you want to logout?")
                        .setCancelable(false) // This makes sure the dialog cannot be dismissed by tapping outside
                        .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                // Step 1: Clear session or user data
                                // clearUserSession();

                                // Step 2: Navigate to LoginActivity
                                Intent intent = new Intent(QCMainActivity.this, QCLogin.class);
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

        // Hide/Show cards based on the department
        showModulesBasedOnDepartment(selectedDepartment);
        
        setCardOnClickListeners(token);
    }

    private void showModulesBasedOnDepartment(String selectedDepartment) {
        if ("BF".equals(selectedDepartment)) {
            // Only show card_3 for "BF" department
            card_1.setVisibility(View.GONE);
            card_2.setVisibility(View.GONE);
            card_3.setVisibility(View.VISIBLE);
            card_4.setVisibility(View.GONE);
            card_5.setVisibility(View.GONE);
            card_6.setVisibility(View.GONE);
            card_7.setVisibility(View.GONE);
            card_8.setVisibility(View.GONE);
        } else if ("TT".equals(selectedDepartment)) {
            // If it's not BF, show all the cards (or add other department-specific logic here)
            card_1.setVisibility(View.GONE);
            card_2.setVisibility(View.GONE);
            card_3.setVisibility(View.GONE);
            card_4.setVisibility(View.GONE);
            card_5.setVisibility(View.GONE);
            card_6.setVisibility(View.VISIBLE);
            card_7.setVisibility(View.GONE);
            card_8.setVisibility(View.GONE);
        }
        else if ("NF".equals(selectedDepartment)) {
            // If it's not BF, show all the cards (or add other department-specific logic here)
            card_1.setVisibility(View.GONE);
            card_2.setVisibility(View.GONE);
            card_3.setVisibility(View.GONE);
            card_4.setVisibility(View.GONE);
            card_5.setVisibility(View.GONE);
            card_6.setVisibility(View.GONE);
            card_7.setVisibility(View.GONE);
            card_8.setVisibility(View.VISIBLE);
        }
        else if ("SC".equals(selectedDepartment)) {
            // If it's not BF, show all the cards (or add other department-specific logic here)
            card_1.setVisibility(View.GONE);
            card_2.setVisibility(View.VISIBLE);
            card_3.setVisibility(View.GONE);
            card_4.setVisibility(View.GONE);
            card_5.setVisibility(View.GONE);
            card_6.setVisibility(View.GONE);
            card_7.setVisibility(View.GONE);
            card_8.setVisibility(View.GONE);
        }
        else if ("WD".equals(selectedDepartment)) {
            // If it's not BF, show all the cards (or add other department-specific logic here)
            card_1.setVisibility(View.GONE);
            card_2.setVisibility(View.GONE);
            card_3.setVisibility(View.GONE);
            card_4.setVisibility(View.VISIBLE);
            card_5.setVisibility(View.GONE);
            card_6.setVisibility(View.GONE);
            card_7.setVisibility(View.GONE);
            card_8.setVisibility(View.GONE);
        }
        else if ("RM".equals(selectedDepartment)) {
            // If it's not BF, show all the cards (or add other department-specific logic here)
            card_1.setVisibility(View.VISIBLE);
            card_2.setVisibility(View.GONE);
            card_3.setVisibility(View.GONE);
            card_4.setVisibility(View.GONE);
            card_5.setVisibility(View.GONE);
            card_6.setVisibility(View.GONE);
            card_7.setVisibility(View.GONE);
            card_8.setVisibility(View.GONE);
        }
    }

    private void setCardOnClickListeners(String token) {
        card_1.setOnClickListener(v -> navigateToActivity(Raw_Mat_Ins.class,token,3));

        // Set onClickListener for card_2 (Cash Entry)
        card_2.setOnClickListener(v -> navigateToActivity(Screw_Activity.class,token,4));

        // Set onClickListener for card_3 (Dealer Code)
        card_3.setOnClickListener(v -> navigateToActivity(Bolt_Screw_Activity.class,token,1));

        // Set onClickListener for card_4 (Order Entry)
        card_4.setOnClickListener(v -> navigateToActivity(Wire_Drawing_Activity.class,token,8));

        //card_5.setOnClickListener(v -> navigateToActivity(Outstanding_report_activity.class));

        card_6.setOnClickListener(v -> navigateToActivity(Threading_Activity.class,token,6));

        card_7.setOnClickListener(v -> navigateToActivity(Tapping_Activity.class,token,5));

        card_8.setOnClickListener(v -> navigateToActivity(Nut_Activity.class,token,2));

    }

    private void navigateToActivity(Class<?> activityClass,String token, int dockey){

        String spid = getIntent().getStringExtra("SPID");
        String itemNo = getIntent().getStringExtra("ITEM_NO");
        String itemDesc = getIntent().getStringExtra("ITEM_DESC");
        String issueQty = getIntent().getStringExtra("ISSUE_QTY");
        String jobCardNo = getIntent().getStringExtra("JOB_CARD_NO");
        String specreq = getIntent().getStringExtra("SPECIAL REQUIREMENT");
        String deptid = getIntent().getStringExtra("SELECTED_DEPARTMENT");

        Intent intent = new Intent(QCMainActivity.this, activityClass);
        // Start the activity
        intent.putExtra("TOKEN", token);
        intent.putExtra("DOCKEY", dockey);
        intent.putExtra("SPID", spid);
        intent.putExtra("ITEM_NO", itemNo);
        intent.putExtra("ITEM_DESC", itemDesc);
        intent.putExtra("ISSUE_QTY", issueQty); // Pass jobCardNo as extra
        intent.putExtra("JOB_CARD_NO", jobCardNo); // Pass jobCardNo as extra
        intent.putExtra("SPECIAL REQUIREMENT", specreq); // Pass jobCardNo as extra
        intent.putExtra("SELECTED_DEPARTMENT", deptid); // Pass jobCardNo as extra
        startActivity(intent);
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