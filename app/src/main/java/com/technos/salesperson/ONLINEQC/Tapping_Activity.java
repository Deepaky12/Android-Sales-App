package com.technos.salesperson.ONLINEQC;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.technos.salesperson.OnilneQCAdapter.Rm_Dtl;
import com.technos.salesperson.OnilneQCAdapter.Screw_Class;
import com.technos.salesperson.OnilneQCAdapter.Tapping_dtls;
import com.technos.salesperson.R;

import java.util.ArrayList;

public class Tapping_Activity extends AppCompatActivity {
    private ImageView arrow;
    private TableLayout tableLayout;
    private ImageView addRowImage, deleteRowImage;
    private boolean isDataAdded = false; // To check if data is already added
    ArrayList<Screw_Class> finalList = new ArrayList<>();
    private ImageView addImageButton, invoiceButton;
    private int rowCount = 1;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tapping);

        arrow = findViewById(R.id.arrow);
        addRowImage = findViewById(R.id.addRowImage);
        deleteRowImage = findViewById(R.id.deleteRowImage); // Add reference for the delete image
        addImageButton = findViewById(R.id.add_image); // Replace with your TextView ID
        invoiceButton = findViewById(R.id.invoice_btn); // Replace with your TextView ID

        // Set OnClickListener to the ImageView for adding rows
        addRowImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addNewRow();
            }
        });

        // Set OnClickListener to the ImageView for deleting the last row
        deleteRowImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteLastRow();
            }
        });

        arrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        addImageButton.setOnClickListener(v -> {
            // First check if all fields are filled
//            if (!areAllFieldsFilled()) {
//                Toast.makeText(Bolt_Screw_Activity.this, "Please fill all fields in every row", Toast.LENGTH_SHORT).show();
//                return;
//            }

//            // Then check our specific validation
//            if (!validateQtyAndMeasurements()) {
//                return; // Validation failed, error message already shown
//            }

            // If both validations pass, proceed
            collectDataAndSend();
        });

        // Set up invoice button click listener
        invoiceButton.setOnClickListener(v -> {
            // Check if the list is empty
            if (finalList.isEmpty()) {
                // Show a Toast message if the list is empty
                Toast.makeText(Tapping_Activity.this, "No list is added yet.", Toast.LENGTH_SHORT).show();
            } else {
                // If the list is not empty, proceed with collecting data and navigating
                collectDataAndGoToObservations();
            }
        });

    }

    private void addNewRow() {
        // Create a new TableRow dynamically
        TableRow newRow = new TableRow(this);
        newRow.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.MATCH_PARENT, TableRow.LayoutParams.WRAP_CONTENT));

        // Calculate the SrNo as the next number
        int nextSrNo = tableLayout.getChildCount();  // Number of rows, which corresponds to the SrNo

        // Create EditTexts for the new row (for user input)
        TextView srNo = new TextView(this);
        srNo.setText(String.valueOf(nextSrNo));  // Use the nextSrNo
        srNo.setPadding(8, 8, 8, 8);
        srNo.setBackgroundResource(R.drawable.border_style);
        srNo.setGravity(Gravity.CENTER);
        srNo.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.WRAP_CONTENT));

        EditText m_c_no = new EditText(this);
        m_c_no.setText("");  // Allow the user to enter text for Grade
        m_c_no.setPadding(8, 8, 8, 8);
        m_c_no.setBackgroundResource(R.drawable.border_style);
        m_c_no.setGravity(Gravity.CENTER);
        m_c_no.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.WRAP_CONTENT));

        EditText item_desc = new EditText(this);
        item_desc.setText("");  // Allow the user to enter text for Size
        item_desc.setPadding(8, 8, 8, 8);
        item_desc.setBackgroundResource(R.drawable.border_style);
        item_desc.setGravity(Gravity.CENTER);
        item_desc.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.WRAP_CONTENT));

        EditText grade = new EditText(this);
        grade.setText("");  // Allow the user to enter text for Heat No
        grade.setPadding(8, 8, 8, 8);
        grade.setBackgroundResource(R.drawable.border_style);
        grade.setGravity(Gravity.CENTER);
        grade.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.WRAP_CONTENT));

        EditText go = new EditText(this);
        go.setText("");  // Allow the user to enter text for No of Coils
        go.setPadding(8, 8, 8, 8);
        go.setBackgroundResource(R.drawable.border_style);
        go.setGravity(Gravity.CENTER);
        go.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.WRAP_CONTENT));

        EditText nogo = new EditText(this);
        nogo.setText("");  // Allow the user to enter text for Qty
        nogo.setPadding(8, 8, 8, 8);
        nogo.setBackgroundResource(R.drawable.border_style);
        nogo.setGravity(Gravity.CENTER);
        nogo.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.WRAP_CONTENT));

        EditText length = new EditText(this);
        length.setText("");  // Allow the user to enter text for Qty
        length.setPadding(8, 8, 8, 8);
        length.setBackgroundResource(R.drawable.border_style);
        length.setGravity(Gravity.CENTER);
        length.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.WRAP_CONTENT));

        TextView time = new TextView(this);
        time.setText("");  // Allow the user to enter text for Qty
        time.setPadding(8, 8, 8, 8);
        time.setBackgroundResource(R.drawable.border_style);
        time.setGravity(Gravity.CENTER);
        time.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.WRAP_CONTENT));

        EditText remarks = new EditText(this);
        remarks.setText("");  // Allow the user to enter text for Qty
        remarks.setPadding(8, 8, 8, 8);
        remarks.setBackgroundResource(R.drawable.border_style);
        remarks.setGravity(Gravity.CENTER);
        remarks.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.WRAP_CONTENT));

        // Add the EditTexts to the new TableRow
        newRow.addView(srNo);
        newRow.addView(m_c_no);
        newRow.addView(item_desc);
        newRow.addView(grade);
        newRow.addView(go);
        newRow.addView(nogo);
        newRow.addView(length);
        newRow.addView(time);
        newRow.addView(remarks);

        // Add the new row to the TableLayout
        tableLayout.addView(newRow);
    }

    private void collectDataAndGoToObservations() {
        // Now, pass the collected data to the next activity
        goToBoltScrewObservations(finalList); // Send finalList to the next activity
    }

    private void collectDataAndSend() {
        // Check if data has already been added, if yes, don't add again
        if (isDataAdded) {
            return; // Exit if data has already been added
        }

        // Loop through all the rows in the table layout and collect user input
        for (int i = 1; i < tableLayout.getChildCount(); i++) {  // Start from index 1 to skip the header row
            TableRow row = (TableRow) tableLayout.getChildAt(i);
            Log.d("CollectData", "Row " + i + " being processed");  // Log each row being processed

            // Extract the TextViews for Grade, Size, HeatNo, NoOfCoils, Qty
            TextView mc_no = (TextView) row.getChildAt(1);  // grade column
            TextView item_desc = (TextView) row.getChildAt(2);  // size column
            TextView grade = (TextView) row.getChildAt(3);  // heatno column
            TextView go = (TextView) row.getChildAt(4);  // noofcoils column
            TextView nogo = (TextView) row.getChildAt(5);  // qty input field
            TextView length = (TextView) row.getChildAt(6);  // qty input field
            TextView time = (TextView) row.getChildAt(7);  // qty input field
            TextView remarks = (TextView) row.getChildAt(8);  // qty input field

            // Create a new Screw_Class object with the collected data
//            Screw_Class item = new Screw_Class(
//                    i,  // Use `i` directly as `SrNo` (starts from 1)
//                    grade.getText().toString(),
//                    size.getText().toString(),
//                    heatno.getText().toString(),  // Make sure to get text from the TextView
//                    Integer.parseInt(noofcoils.getText().toString()), // Convert noOfCoils to Integer
//                    qty.getText().toString()          // Default quantity (or provide your actual value)
//            );

            // Add this item to the list
            // finalList.add(item);
        }

        // Remove all data rows (starting from index 1) but keep the header
        for (int i = tableLayout.getChildCount() - 1; i > 0; i--) {
            tableLayout.removeViewAt(i);
        }

        // Show a Toast indicating the data was added
        Toast.makeText(Tapping_Activity.this, "Added to the list", Toast.LENGTH_SHORT).show();
    }

    private void deleteLastRow() {
        int childCount = tableLayout.getChildCount();
        if (childCount > 1) { // Ensure that there is more than one row (excluding the header row)
            tableLayout.removeViewAt(childCount - 1); // Remove the last row
            rowCount--;  // Decrement the row count
        }
    }

    private void goToBoltScrewObservations(ArrayList<Screw_Class> finalList) {
        Intent intent = new Intent(Tapping_Activity.this, Tapping_dtls.class);
        intent.putParcelableArrayListExtra("productList", finalList);  // Passing the list to the next activity
        startActivity(intent);
    }
}

//package com.technos.salesperson.OnilneQCAdapter;
//
//import android.os.Parcel;
//import android.os.Parcelable;
//
//import java.math.BigDecimal;
//
//public class Tapping_dtl implements Parcelable {
//
//    private int srNo; // SrNo
//    private String grade; // Grade
//    private String size; // Size
//    private String heatNo; // Heat No
//    private int noOfCoils; // No of Coils
//    private String qty; // Quantity
//
//    // Updated constructor
//    public Tapping_dtl(int srNo, String grade, String size, String heatNo, int noOfCoils, String qty) {
//        this.srNo = srNo;
//        this.grade = grade != null ? grade : "Unknown Grade";
//        this.size = size != null ? size : "Unknown Size";
//        this.heatNo = heatNo != null ? heatNo : "Unknown Heat No";
//        this.noOfCoils = noOfCoils;
//        this.qty = qty != null ? qty : "0"; // Default quantity to "0" if null
//    }
//
//    // Getter and setter methods
//    public int getSrNo() {
//        return srNo;
//    }
//
//    public void setSrNo(int srNo) {
//        this.srNo = srNo;
//    }
//
//    public String getGrade() {
//        return grade;
//    }
//
//    public void setGrade(String grade) {
//        this.grade = grade != null ? grade : "Unknown Grade";
//    }
//
//    public String getSize() {
//        return size;
//    }
//
//   public void setSize(String size) {
//        this.size = size != null ? size : "Unknown Size";
//    }
//
//    public String getHeatNo() {
//        return heatNo;
//    }
//
//    public void setHeatNo(String heatNo) {
//        this.heatNo = heatNo != null ? heatNo : "Unknown Heat No";
//    }
//
//    public int getNoOfCoils() {
//        return noOfCoils;
//    }
//
//    public void setNoOfCoils(int noOfCoils) {
//        this.noOfCoils = noOfCoils;
//    }
//
//    public String getQty() {
//        return qty;
//    }
//
//    public void setQty(String qty) {
//        this.qty = qty != null ? qty : "0";
//    }
//
//    // Parcelable implementation
//    protected Screw_Class(Parcel in) {
//        srNo = in.readInt();
//        grade = in.readString();
//        size = in.readString();
//        heatNo = in.readString();
//        noOfCoils = in.readInt();
//        qty = in.readString();
//    }
//
//    @Override
//    public void writeToParcel(Parcel dest, int flags) {
//        dest.writeInt(srNo);
//        dest.writeString(grade != null ? grade : "Unknown Grade");
//        dest.writeString(size != null ? size : "Unknown Size");
//        dest.writeString(heatNo != null ? heatNo : "Unknown Heat No");
//        dest.writeInt(noOfCoils);
//        dest.writeString(qty != null ? qty : "0");
//    }
//
//    @Override
//    public int describeContents() {
//        return 0;
//    }
//
//    public static final Parcelable.Creator<Screw_Class> CREATOR = new Parcelable.Creator<Screw_Class>() {
//        @Override
//        public Screw_Class createFromParcel(Parcel in) {
//            return new Screw_Class(in);
//        }
//
//        @Override
//        public Screw_Class[] newArray(int size) {
//            return new Screw_Class[size];
//        }
//    };
//}
//
//chaneg all the fields as per the below
//
//srno, mc_no, item desc, grade, go, nogo, length, time, remarks