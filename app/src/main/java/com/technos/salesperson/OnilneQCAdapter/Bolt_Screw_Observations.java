package com.technos.salesperson.OnilneQCAdapter;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;

import com.technos.salesperson.R;
import java.math.BigDecimal;
import java.util.ArrayList;

public class Bolt_Screw_Observations extends AppCompatActivity {

    private TableLayout tableLayout;
    private ImageView arrow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bolt_screw_observations);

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
        ArrayList<Bolt_screw_class> boltScrewList = getIntent().getParcelableArrayListExtra("productList");

        if (boltScrewList != null && !boltScrewList.isEmpty()) {
            int srNo = 1;  // Start SrNo from 1
            for (Bolt_screw_class boltScrew : boltScrewList) {
                // Check data before adding it
                Log.d("Bolt_Screw_Observations", "Adding row for TaskID: " + boltScrew.getTaskid());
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
        addTextCell(headerRow, "TaskID");
        addTextCell(headerRow, "TaskDesc");
        addTextCell(headerRow, "Min");
        addTextCell(headerRow, "Max");
        addTextCell(headerRow, "Qty. in pcs");
        addTextCell(headerRow, "Min");
        addTextCell(headerRow, "Max");
        addTextCell(headerRow, "Result");
        addTextCell(headerRow, "Remark");
        addTextCell(headerRow, "Time");

        // Add the header row to the TableLayout
        tableLayout.addView(headerRow);
    }

    private void addRowToTable(Bolt_screw_class boltScrew, int srNo) {
        // Create a new TableRow for each row of data
        TableRow tableRow = new TableRow(this);
        tableRow.setLayoutParams(new TableLayout.LayoutParams(
                TableLayout.LayoutParams.MATCH_PARENT,
                TableLayout.LayoutParams.WRAP_CONTENT));

        // Log values to ensure correct data is passed
        Log.d("Bolt_Screw_Observations", "Row for SrNo: " + srNo + " TaskID: " + boltScrew.getTaskid());

        // Add each cell to the row, in the correct column order
        addTextCell(tableRow, String.valueOf(srNo));         // SrNo
        addTextCell(tableRow, boltScrew.getTaskid());        // TaskID
        addTextCell(tableRow, boltScrew.getTaskdesc());      // TaskDesc
        addTextCell(tableRow, formatBigDecimal(boltScrew.getK_min()));  // Min
        addTextCell(tableRow, formatBigDecimal(boltScrew.getK_max()));  // Max
        addTextCell(tableRow,  boltScrew.getQty());   // qty
        addTextCell(tableRow, formatBigDecimal(boltScrew.getAct_max1())); // ActMin
        addTextCell(tableRow, formatBigDecimal(boltScrew.getAct_max2())); // ActMax
        addTextCell(tableRow, boltScrew.getRemark_box());     // Remark (Ensure this is the correct data)
        addTextCell(tableRow, formatTime(boltScrew.getTime_box()));       // Time (Ensure this is the correct data)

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

    // Helper method to add an editable EditText with border style
    private void addEditableCell(TableRow tableRow, String text) {
        EditText editText = new EditText(this);
        editText.setText(text);
        editText.setPadding(8, 8, 8, 8);
        editText.setBackgroundResource(R.drawable.border_style); // Apply the border style
        tableRow.addView(editText);
    }

    // Helper method to format BigDecimal values
    private String formatBigDecimal(BigDecimal value) {
        return value != null ? value.toString() : "";
    }

    // Helper method to format time values (Ensure that time is displayed correctly)
    private String formatTime(String time) {
        if (time == null || time.isEmpty()) {
            return "No Time";  // Default text if time is null or empty
        }
        return time;  // Return the time as-is
    }
}
