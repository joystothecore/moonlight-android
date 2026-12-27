package com.limelight;

import android.os.SystemClock;
import android.util.Log;

/** Debug-only, explicitly armed at stream entry. No retained input or persistent output. */
public final class NyxDiagnostics {
    private static final String TAG = "NyxDiag";
    private static volatile long deadline;
    private static int remaining;

    private NyxDiagnostics() {}

    static void start(android.content.Context context) {
        deadline = 0;
        if (BuildConfig.DEBUG && Log.isLoggable(TAG, Log.DEBUG) &&
                new java.io.File(context.getCacheDir(), "nyx-diag-once").delete()) {
            NyxPointerProbe.reset();
            remaining = 400;
            deadline = SystemClock.elapsedRealtime() + 60_000;
            log("session start duration=60s");
        }
    }

    static void stop() {
        deadline = 0;
    }

    public static boolean enabled() {
        if (!BuildConfig.DEBUG || deadline == 0) return false;
        if (SystemClock.elapsedRealtime() >= deadline || !Log.isLoggable(TAG, Log.DEBUG)) {
            stop();
            return false;
        }
        return true;
    }

    public static synchronized void log(String message) {
        if (enabled() && remaining > 0) {
            Log.i(TAG, message);
            if (--remaining == 0) stop();
        }
    }
}