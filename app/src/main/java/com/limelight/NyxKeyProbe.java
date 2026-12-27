package com.limelight;

import android.view.KeyEvent;

/** Observes only test keys. Never retain events or inspect character data. */
final class NyxKeyProbe {
    // Linux input-event-codes.h KEY_HANGEUL, not an Android key code.
    private static final int SCAN_HANGEUL = 122;

    private NyxKeyProbe() {}

    static void enter(KeyEvent event) {
        record(event, "enter", -1);
    }

    static void special(KeyEvent event) {
        record(event, "special", -1);
    }

    static void translated(KeyEvent event, short translated) {
        record(event, "translated", translated & 0xffff);
    }

    static void send(KeyEvent event, short translated) {
        record(event, "send", translated & 0xffff);
    }

    private static void record(KeyEvent event, String stage, int packetKey) {
        if (!NyxDiagnostics.enabled()) {
            return;
        }

        int code = event.getKeyCode();
        if (code != KeyEvent.KEYCODE_LANGUAGE_SWITCH && code != KeyEvent.KEYCODE_ALT_RIGHT
                && code != KeyEvent.KEYCODE_F8
                && !(code == KeyEvent.KEYCODE_UNKNOWN && event.getScanCode() == SCAN_HANGEUL)) {
            return;
        }

        int action = event.getAction();
        // Keep the first repeat for long-press diagnosis, and always keep the release.
        if (action != KeyEvent.ACTION_UP
                && (action != KeyEvent.ACTION_DOWN || event.getRepeatCount() > 1)) {
            return;
        }

        NyxDiagnostics.log("key stage=" + stage
                + " action=" + (action == KeyEvent.ACTION_DOWN ? "down" : "up")
                + " keyCode=" + code + " scanCode=" + event.getScanCode()
                + " repeat=" + event.getRepeatCount() + " meta=" + event.getMetaState()
                + " source=" + event.getSource()
                + (packetKey < 0 ? "" : " packetKey=0x" + Integer.toHexString(packetKey)));
    }
}
