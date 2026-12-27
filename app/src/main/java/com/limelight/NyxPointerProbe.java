package com.limelight;

import android.os.Handler;
import android.os.Looper;

/** Aggregate unsigned movement only. A route describes code, not a physical device. */
public final class NyxPointerProbe {
    private static final int WINDOW_MS = 500;
    private static Handler handler;

    private NyxPointerProbe() {}

    public static void relative(float x, float y, short dx, short dy, boolean asPosition) {
        if (NyxDiagnostics.enabled() && (x != 0 || y != 0)) {
            (asPosition ? Route.RELATIVE_POSITION : Route.RELATIVE).add(x, y, dx, dy);
        }
    }

    public static void absolute() {
        if (NyxDiagnostics.enabled()) {
            Route.ABSOLUTE.add(0, 0, 0, 0);
        }
    }

    public static void move(boolean pad, int x, int y, short dx, short dy) {
        if (NyxDiagnostics.enabled()) {
            (pad ? Route.PAD : Route.SCREEN).add(x, y, dx, dy);
        }
    }

    public static void momentum(boolean pad, short dx, short dy) {
        if (NyxDiagnostics.enabled()) {
            (pad ? Route.PAD_MOMENTUM : Route.SCREEN_MOMENTUM).add(0, 0, dx, dy);
        }
    }

    public static void reset() {
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
            for (Route route : Route.values()) {
                route.clear();
            }
        }
    }

    // Game input and TrackpadContext momentum callbacks both run on the main looper.
    private enum Route implements Runnable {
        RELATIVE("relative"), RELATIVE_POSITION("relative_as_position"), ABSOLUTE("absolute"),
        PAD("pad"), SCREEN("screen"), PAD_MOMENTUM("pad_momentum"), SCREEN_MOMENTUM("screen_momentum");

        final String label;
        int count;
        double input;
        long output;

        Route(String label) {
            this.label = label;
        }

        void add(double x, double y, int dx, int dy) {
            if (count++ == 0) {
                if (handler == null) {
                    handler = new Handler(Looper.getMainLooper());
                }
                handler.postDelayed(this, WINDOW_MS);
            }
            input += Math.abs(x) + Math.abs(y);
            output += Math.abs(dx) + Math.abs(dy);
        }

        void clear() {
            count = 0;
            input = 0;
            output = 0;
        }

        @Override
        public void run() {
            if (count > 0 && NyxDiagnostics.enabled()) {
                NyxDiagnostics.log("pointer route=" + label + " count=" + count +
                        (this == ABSOLUTE ? "" : " in=" + Math.round(input * 100) / 100.0 + " out=" + output));
            }
            clear();
        }
    }
}
