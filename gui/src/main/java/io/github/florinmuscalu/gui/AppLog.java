package io.github.florinmuscalu.gui;

import android.util.Log;

import androidx.annotation.Nullable;

import com.google.firebase.crashlytics.FirebaseCrashlytics;

/**
 * Single diagnostics seam for the apps.
 *
 * <p>Errors are written to Logcat and forwarded to Firebase Crashlytics, so failures that are
 * caught (and would otherwise be swallowed) are still visible in production. Uncaught crashes are
 * captured by Crashlytics automatically.
 *
 * <p>The app must include Crashlytics itself: the library only compiles against it.
 */
public final class AppLog {

    private AppLog() {
    }

    /** Log an error, optionally with the throwable that caused it. */
    public static void e(String tag, String message, @Nullable Throwable t) {
        if (t != null) {
            Log.e(tag, message, t);
        } else {
            Log.e(tag, message);
        }
        FirebaseCrashlytics crashlytics = FirebaseCrashlytics.getInstance();
        crashlytics.log("E/" + tag + ": " + message);
        if (t != null) {
            crashlytics.recordException(t);
        }
    }

    /** Log an error message. */
    public static void e(String tag, String message) {
        e(tag, message, null);
    }

    /** Log a non-fatal warning (best-effort paths that failed but shouldn't crash). */
    public static void w(String tag, String message, @Nullable Throwable t) {
        if (t != null) {
            Log.w(tag, message, t);
        } else {
            Log.w(tag, message);
        }
        FirebaseCrashlytics.getInstance().log("W/" + tag + ": " + message);
    }
}
