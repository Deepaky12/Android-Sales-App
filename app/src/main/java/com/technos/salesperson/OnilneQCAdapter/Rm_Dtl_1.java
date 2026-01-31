package com.technos.salesperson.OnilneQCAdapter;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.technos.salesperson.R;

import java.util.ArrayList;

public class Rm_Dtl_1 extends AppCompatActivity {

    private TableLayout tableLayout;
    private ImageView arrow;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rm_dtl1);

        // Get reference to the TableLayout
        tableLayout = findViewById(R.id.tableLayout);
        arrow = findViewById(R.id.arrow);

        // Set click listener to close the activity when arrow is clicked
        arrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Add header row to table
        addHeaderRow();

        // Get the list of data passed from the previous activity
        ArrayList<Rm_insp_1> boltScrewList = getIntent().getParcelableArrayListExtra("productList");

        if (boltScrewList != null && !boltScrewList.isEmpty()) {
            int srNo = 1;  // Start SrNo from 1
            for (Rm_insp_1 boltScrew : boltScrewList) {
                // Check data before adding it
                //  Log.d("Bolt_Screw_Observations", "Adding row for TaskID: " + boltScrew.getTaskid());
                addRowToTable(boltScrew, srNo++);
            }
        } else {
            Log.e("Bolt_Screw_Observations", "No data available to display.");
        }
    }

    private void addHeaderRow() {
        // Create a new TableRow for the header
        TableRow headerRow = new TableRow(this);

        // Create and add TextViews for each column header
        addTextCell(headerRow, "SrNo");
        addTextCell(headerRow, "Size Min");
        addTextCell(headerRow, "Size Max");
        addTextCell(headerRow, "Cr");
        addTextCell(headerRow, "Ni");
        addTextCell(headerRow, "Mo");

        // Add the header row to the TableLayout
        tableLayout.addView(headerRow);
    }

    private void addRowToTable(Rm_insp_1 boltScrew, int srNo) {
        // Create a new TableRow for each row of data
        TableRow tableRow = new TableRow(this);
        tableRow.setLayoutParams(new TableLayout.LayoutParams(
                TableLayout.LayoutParams.MATCH_PARENT,
                TableLayout.LayoutParams.WRAP_CONTENT));

        // Log values to ensure correct data is passed
        // Log.d("Bolt_Screw_Observations", "Row for SrNo: " + srNo + " TaskID: " + boltScrew.getTaskid());

        // Add each cell to the row, in the correct column order
        addTextCell(tableRow, String.valueOf(srNo));         // SrNo
        addTextCell(tableRow, boltScrew.getSizeMin());        // TaskID
        addTextCell(tableRow, boltScrew.getSizeMax());      // TaskDesc
        addTextCell(tableRow, boltScrew.getCr());      // TaskDesc
        addTextCell(tableRow, boltScrew.getNi());  // No of Coils
        addTextCell(tableRow, boltScrew.getMo());      // TaskDesc

        // Add the row to the TableLayout
        tableLayout.addView(tableRow);
    }

    // Helper method to add a TextView with border style
    private void addTextCell(TableRow tableRow, String text) {
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setPadding(8, 8, 8, 8);
        textView.setBackgroundResource(R.drawable.border_style); // Apply the border style
        textView.setGravity(android.view.Gravity.CENTER); // Center align the text
        tableRow.addView(textView);


    }
}