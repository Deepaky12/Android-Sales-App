//package com.technos.salesperson.Adapter;
//
//import android.content.Context;
//import android.content.Intent;
//
//import com.technos.salesperson.Activity.Main_Menu;
//import com.technos.salesperson.ONLINEQC.QCLogin;
//
//public class MyExceptionHandler implements Thread.UncaughtExceptionHandler {
//
//    private final Context context;
//
//    public MyExceptionHandler(Context context) {
//        this.context = context;
//    }
//
//    @Override
//    public void uncaughtException(Thread thread, Throwable throwable) {
//        // Optional: Log the error
//        throwable.printStackTrace();
//
//        Intent intent = new Intent(context, QCLogin.class);
//        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
//        intent.putExtra("crash", true);
//        context.startActivity(intent);
//
//        // Finish the current process
//        android.os.Process.killProcess(android.os.Process.myPid());
//        System.exit(1);
//    }
//}
//

package com.technos.salesperson.Adapter;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Looper;
import android.widget.Toast;

public class MyExceptionHandler implements Thread.UncaughtExceptionHandler {

    private final Activity activity;

    public MyExceptionHandler(Activity activity) {
        this.activity = activity;
    }

    @Override
    public void uncaughtException(Thread thread, Throwable throwable) {
        throwable.printStackTrace();

        // Show toast on the main thread using runOnUiThread
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(activity, "Something went wrong,please wait...", Toast.LENGTH_LONG).show();
            }
        });

        // Restart the same activity
        Intent intent = new Intent(activity, activity.getClass());
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        activity.startActivity(intent);

        // Kill current process
        android.os.Process.killProcess(android.os.Process.myPid());
        System.exit(1);
    }
}
