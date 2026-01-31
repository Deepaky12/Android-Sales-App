package com.technos.salesperson.Activity;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;

public class AppLifecycleTracker implements Application.ActivityLifecycleCallbacks {

    private static boolean isInBackground = false;
    private static long lastActivityTime = 0;

    public static boolean isAppInBackground() {
        return isInBackground;
    }

    public static long getLastActivityTime() {
        return lastActivityTime;
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {}

    @Override
    public void onActivityStarted(Activity activity) {}

    @Override
    public void onActivityResumed(Activity activity) {
        // App is in the foreground
        isInBackground = false;
    }

    @Override
    public void onActivityPaused(Activity activity) {}

    @Override
    public void onActivityStopped(Activity activity) {
        // App is in the background
        isInBackground = true;
        lastActivityTime = System.currentTimeMillis(); // Record the last time an activity was visible
    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}

    @Override
    public void onActivityDestroyed(Activity activity) {}
}

