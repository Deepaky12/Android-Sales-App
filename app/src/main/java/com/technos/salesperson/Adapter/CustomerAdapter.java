package com.technos.salesperson.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.List;

public class CustomerAdapter extends ArrayAdapter<CashEntry_GET> {

    public CustomerAdapter(Context context, List<CashEntry_GET> customers) {
        super(context, 0, customers);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        // Get the data item for this position
        CashEntry_GET customer = getItem(position);

        // Check if an existing view is being reused, otherwise inflate the view
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(android.R.layout.simple_dropdown_item_1line, parent, false);
        }

        // Lookup view for data population
        TextView customerName = convertView.findViewById(android.R.id.text1);
        // Populate the data into the template view using the data object
        customerName.setText(customer.getNameCust());

        // Return the completed view to render on screen
        return convertView;
    }
}
