package io.github.florinmuscalu.gui;
import android.app.Activity;
import android.content.SharedPreferences;

import com.google.android.gms.tasks.Task;
import com.google.android.play.core.review.ReviewInfo;
import com.google.android.play.core.review.ReviewManager;
import com.google.android.play.core.review.ReviewManagerFactory;

public class AppRate {
    private static boolean AlreadyRan = false;

    public static void Start(Activity mContext, int DaysUntilPrompt, int LaunchesUntilPrompt) {
        if (AlreadyRan) return;
        AlreadyRan = true;
        SharedPreferences prefs = mContext.getSharedPreferences("AppRate", 0);
        if (prefs.getBoolean("dontshowagain", false)) return;

        SharedPreferences.Editor editor = prefs.edit();

        long launch_count = prefs.getLong("launch_count", 0) + 1;
        editor.putLong("launch_count", launch_count);

        long date_firstLaunch = prefs.getLong("date_firstlaunch", 0);
        if (date_firstLaunch == 0) {
            date_firstLaunch = System.currentTimeMillis();
            editor.putLong("date_firstlaunch", date_firstLaunch);
        }
        editor.apply();

        if (launch_count >= LaunchesUntilPrompt || System.currentTimeMillis() >= date_firstLaunch + ((long) DaysUntilPrompt * 24 * 60 * 60 * 1000)) {
            defaultRateDialog(mContext);
        }
    }

    public static void defaultRateDialog(final Activity mContext) {
        SharedPreferences prefs = mContext.getSharedPreferences("AppRate", 0);
        SharedPreferences.Editor editor = prefs.edit();

        ReviewManager manager = ReviewManagerFactory.create(mContext);
        Task<ReviewInfo> request = manager.requestReviewFlow();
        request.addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                ReviewInfo reviewInfo = task.getResult();
                Task<Void> launch = manager.launchReviewFlow(mContext, reviewInfo);
                launch.addOnCompleteListener(task1 -> {
                    editor.putBoolean("dontshowagain", true);
                    editor.apply();
                });
            } else {
                //Reset all details
                editor.putLong("launch_count", 1);
                long date_firstLaunch = System.currentTimeMillis();
                editor.putLong("date_firstlaunch", date_firstLaunch);
                editor.apply();
            }
        });
    }
}
