package com.technos.salesperson.Adapter;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;

import java.util.Arrays;
import java.util.List;

public class InvoiceStorage {

    private static final String PREFS_NAME = "InvoicePrefs";
    private static final String INVOICE_LIST_KEY = "InvoiceList";

    // Save invoices list to SharedPreferences
    public static void saveInvoices(Context context, List<INVfetch> invoiceList) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        // Convert the list to JSON using Gson
        Gson gson = new Gson();
        String json = gson.toJson(invoiceList);
        editor.putString(INVOICE_LIST_KEY, json);

        editor.apply();
    }

    // Load invoices list from SharedPreferences
    public static List<INVfetch> loadInvoices(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String json = sharedPreferences.getString(INVOICE_LIST_KEY, null);

        if (json == null) {
            return null;  // Return null if no invoices are found
        }

        // Convert the JSON string back to a list using Gson
        Gson gson = new Gson();
        INVfetch[] invoiceArray = gson.fromJson(json, INVfetch[].class);
        return Arrays.asList(invoiceArray);  // Convert the array back to a list
    }

    // Clear invoices from SharedPreferences
    public static void clearInvoices(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove(INVOICE_LIST_KEY);
        editor.apply();
    }
}
