package com.technos.salesperson.OnilneQCAdapter;

import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import com.technos.salesperson.R;

import java.util.ArrayList;

public class Bolt_Screw_Adapter {

    private ArrayList<Bolt_screw_class> boltScrewList;
    private TableLayout tableLayout;

    // Constructor to initialize the data and the TableLayout
    public Bolt_Screw_Adapter(ArrayList<Bolt_screw_class> boltScrewList, TableLayout tableLayout) {
        this.boltScrewList = boltScrewList;
        this.tableLayout = tableLayout;
    }

    // Method to add data to the TableLayout
    public void addDataToTable() {
        // Loop through the data and add each row to the TableLayout
        for (int i = 0; i < boltScrewList.size(); i++) {
            Bolt_screw_class boltScrew = boltScrewList.get(i);

            // Create a new TableRow for each row of data
            TableRow tableRow = new TableRow(tableLayout.getContext());
            tableRow.setLayoutParams(new TableRow.LayoutParams(
                    TableRow.LayoutParams.MATCH_PARENT, TableRow.LayoutParams.WRAP_CONTENT));

            // Add TextViews for each column of data (SrNo, TaskID, TaskDesc, Min, Max, ActMin, ActMax, Remark, Time)
            addTextViewToRow(tableRow, String.valueOf(boltScrew.getSrNo()));   // SrNo
            addTextViewToRow(tableRow, boltScrew.getTaskid());                // TaskID
            addTextViewToRow(tableRow, boltScrew.getTaskdesc());              // TaskDesc
            addTextViewToRow(tableRow, String.format("%.2f", boltScrew.getK_min())); // Min
            addTextViewToRow(tableRow, String.format("%.2f", boltScrew.getK_max())); // Max
           // addTextViewToRow(tableRow, String.format("%.2f", boltScrew.getAct_min())); // ActMin
            //addTextViewToRow(tableRow, String.format("%.2f", boltScrew.getAct_max())); // ActMax
            addTextViewToRow(tableRow, boltScrew.getRemark_box());           // Remark
            addTextViewToRow(tableRow, boltScrew.getTime_box());                 // Time

            // Add the TableRow to the TableLayout
            tableLayout.addView(tableRow);
        }
    }

    // Helper method to create and add a TextView to a TableRow
    private void addTextViewToRow(TableRow row, String text) {
        // Create a new TextView for each cell
        TextView textView = new TextView(row.getContext());
        textView.setText(text);
        textView.setPadding(8, 8, 8, 8);
        textView.setBackgroundResource(R.drawable.border_style); // Optional: Add border style
        row.addView(textView); // Add the TextView to the TableRow
    }
}
