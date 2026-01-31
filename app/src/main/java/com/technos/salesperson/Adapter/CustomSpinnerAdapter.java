package com.technos.salesperson.Adapter;

import android.content.Context;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.technos.salesperson.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CustomSpinnerAdapter extends ArrayAdapter<String> {
    private final List<String> sections;
    private String selectedItem;

    public CustomSpinnerAdapter(Context context, Map<String, List<String>> data) {
        super(context, R.layout.spinner_item);
        this.sections = new ArrayList<>(data.keySet());
        this.selectedItem = sections.get(0);
    }

    @Override
    public int getCount() {
        return sections.size();
    }

    @Override
    public String getItem(int position) {
        return sections.get(position);
    }

    @Override
    public View getDropDownView(int position, View convertView, ViewGroup parent) {
        return createViewFromResource(position, convertView, parent);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        return createViewFromResource(position, convertView, parent);
    }

    private View createViewFromResource(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            LayoutInflater inflater = LayoutInflater.from(getContext());
            convertView = inflater.inflate(R.layout.spinner_item, parent, false);
        }

        TextView textView = convertView.findViewById(R.id.spinner_item_text);
        textView.setText(sections.get(position));

        // Highlight the selected item
        if (sections.get(position).equals(selectedItem)) {
            textView.setTypeface(null, Typeface.BOLD);
        } else {
            textView.setTypeface(null, Typeface.NORMAL);
        }

        return convertView;
    }

    public void setSelectedItem(String item) {
        this.selectedItem = item;
        notifyDataSetChanged(); // Refresh the views
    }

    public void remove(String item) {
        sections.remove(item);
        notifyDataSetChanged();
    }

    public void insert(String item, int position) {
        sections.add(position, item);
        notifyDataSetChanged();
    }

    public List<String> getSections() {
        return new ArrayList<>(sections);
    }

}
