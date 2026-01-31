package com.technos.salesperson.Activity;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

public class MyApplication extends Application {

    private static final String APP_PREFERENCES = "AppPreferences";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn"; // Track login status globally

    @Override
    public void onCreate() {
        super.onCreate();

        // Register an ActivityLifecycleCallbacks to listen for activity lifecycle changes
        registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {}

            @Override
            public void onActivityStarted(Activity activity) {
                // When the app comes to the foreground, check the login status
                if (!isUserLoggedIn()) {
                    // If the user is not logged in, redirect to LoginActivity
                    redirectToLoginActivity(activity);
                }
            }

            @Override
            public void onActivityResumed(Activity activity) {}

            @Override
            public void onActivityPaused(Activity activity) {}

            @Override
            public void onActivityStopped(Activity activity) {}

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}

            @Override
            public void onActivityDestroyed(Activity activity) {}
        });
    }

    // Check if the user is logged in by reading from SharedPreferences
    public static boolean isUserLoggedIn() {
        SharedPreferences prefs = getContext().getSharedPreferences(APP_PREFERENCES, MODE_PRIVATE);
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    // Redirect to LoginActivity
    private void redirectToLoginActivity(Activity activity) {
        Intent intent = new Intent(activity, LoginActivity.class);
        activity.startActivity(intent);
        activity.finish(); // Finish the current activity to prevent the user from going back to it
    }

    // Get the Application context (no need for recursion)
    private static Application getContext() {
        return (Application) MyApplication.getInstance().getApplicationContext();
    }

    // Utility to get instance of Application context
    private static MyApplication getInstance() {
        return (MyApplication) getContext();
    }
}


