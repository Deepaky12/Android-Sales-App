package com.technos.salesperson.Activity;

import android.app.Application;

public class MyApplications extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // Register the AppLifecycleTracker to listen to activity lifecycle events
        registerActivityLifecycleCallbacks(new AppLifecycleTracker());
    }
}