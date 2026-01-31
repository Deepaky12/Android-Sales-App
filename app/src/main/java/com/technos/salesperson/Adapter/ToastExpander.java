package com.technos.salesperson.Adapter;

import android.os.Handler;
import android.widget.Toast;

public class ToastExpander {
    public static void showFor(Toast toast, long duration) {
        toast.show();
        // Use a Handler or Timer to dismiss the Toast after the specified duration.
        new Handler().postDelayed(toast::cancel, duration);
    }
}