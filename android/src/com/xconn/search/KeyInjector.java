package com.xconn.search;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.view.InputDevice;
import android.view.KeyEvent;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Best-effort remote-key injection into the DVB app, with honest reporting.
 *
 * v0.4.3 device diagnostic (Hassan, 2026-12-27): channel=105
 * pkg=com.excellence.osd.gulf — every shell `input keyevent` attempt was
 * Killed (exit=137) on this firmware, wasting seconds; reflection inject
 * reported all-true yet the channel did not change and no toast was seen.
 * So v0.4.4: shell methods removed entirely, inject-first, and ALL inject
 * variants run spaced ~2s apart (a reported "true" is not proof of tuning,
 * and re-sending the same channel number is harmless if an earlier variant
 * already worked). Variants differ by input source, keypad vs numpad,
 * confirm key, deviceId, and explicit down/up timing. Every variant is
 * recorded in the diagnostic Hassan can screenshot. The Done callback is
 * always invoked so the caller always toasts.
 */
public final class KeyInjector {
    private KeyInjector() {}

    public static volatile int pendingChannel = -1;
    public static volatile String pendingPackage = null;
    public static volatile long pendingExpiryMs = 0;
    public static volatile boolean sequenceDone = false;
    public static volatile boolean sequenceStarted = false;
    public static volatile String lastDiagnostic = "";

    public static void armPending(int channel, String pkg) {
        pendingChannel = channel;
        pendingPackage = pkg;
        pendingExpiryMs = System.currentTimeMillis() + 60000;
        sequenceDone = false;
        sequenceStarted = false;
    }

    public static boolean hasPendingFor(String pkg) {
        return pendingChannel > 0 && !sequenceDone && !sequenceStarted
                && System.currentTimeMillis() < pendingExpiryMs
                && (pendingPackage == null || pendingPackage.equals(pkg)
                    || DvbApps.rank(pkg) >= 0);
    }

    public interface Done { void onDone(boolean reportedSuccess, String diagnostic); }

    private static class Attempt {
        final String name; final boolean ok; final String detail;
        Attempt(String n, boolean o, String d) { name = n; ok = o; detail = d; }
        public String toString() { return name + "=" + (ok ? "ok" : "fail") + "(" + detail + ")"; }
    }

    public static void sendChannelKeys(final Context ctx, final int channel, final Done done) {
        if (sequenceStarted) {
            if (done != null) done.onDone(false, diagnostic(ctx));
            return;
        }
        sequenceStarted = true;
        new Thread(new Runnable() {
            @Override public void run() {
                StringBuilder diag = new StringBuilder();
                diag.append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date()));
                diag.append(" channel=").append(channel);
                diag.append(" pkg=").append(pendingPackage == null ? "?" : pendingPackage);
                diag.append(" v0.4.4 inject-only");
                boolean anyOk = false;
                try {
                    // (a) SOURCE_KEYBOARD digits 600ms spacing + DPAD_CENTER, deviceId -1
                    Attempt a = reflectInject(ctx, TuneKeys.sequenceFor(channel),
                            InputDevice.SOURCE_KEYBOARD, -1, 600, "inject-kbd-ok");
                    diag.append("\n").append(a); anyOk |= a.ok;
                    // (b) SOURCE_DPAD digits + DPAD_CENTER
                    Thread.sleep(2000);
                    a = reflectInject(ctx, TuneKeys.sequenceFor(channel),
                            InputDevice.SOURCE_DPAD, -1, 600, "inject-dpad-ok");
                    diag.append("\n").append(a); anyOk |= a.ok;
                    // (c) SOURCE_KEYBOARD numpad + NUMPAD_ENTER
                    Thread.sleep(2000);
                    a = reflectInject(ctx, TuneKeys.numpadSequenceFor(channel),
                            InputDevice.SOURCE_KEYBOARD, -1, 600, "inject-kbd-numpad");
                    diag.append("\n").append(a); anyOk |= a.ok;
                    // (d) no explicit source (0) digits + ENTER
                    Thread.sleep(2000);
                    a = reflectInject(ctx, TuneKeys.sequenceEnterFor(channel),
                            0, -1, 600, "inject-src0-enter");
                    diag.append("\n").append(a); anyOk |= a.ok;
                    // (e) SOURCE_KEYBOARD digits + DPAD_CENTER, deviceId 0,
                    //     explicit down/up pairs with hold time
                    Thread.sleep(2000);
                    a = reflectInject(ctx, TuneKeys.sequenceFor(channel),
                            InputDevice.SOURCE_KEYBOARD, 0, 600, "inject-kbd-dev0");
                    diag.append("\n").append(a); anyOk |= a.ok;
                    // (f) digits only, no confirm (some DVB apps auto-tune)
                    Thread.sleep(2000);
                    a = reflectInject(ctx, TuneKeys.digitsOnlyFor(channel),
                            InputDevice.SOURCE_KEYBOARD, -1, 600, "inject-kbd-noconfirm");
                    diag.append("\n").append(a); anyOk |= a.ok;
                } catch (Exception e) {
                    diag.append("\nexception=").append(e.getClass().getSimpleName());
                }
                diag.append("\nresult=").append(anyOk ? "inject-reported-ok" : "all-failed");
                lastDiagnostic = diag.toString();
                try {
                    SharedPreferences p = ctx.getSharedPreferences("xconn", Context.MODE_PRIVATE);
                    p.edit().putString("lastTuneDiag", lastDiagnostic).apply();
                } catch (Exception ignored) {}
                sequenceDone = true;
                if (done != null) {
                    try { done.onDone(anyOk, lastDiagnostic); } catch (Exception ignored) {}
                }
            }
        }).start();
    }

    public static String diagnostic(Context ctx) {
        if (lastDiagnostic != null && lastDiagnostic.length() > 0) return lastDiagnostic;
        try {
            return ctx.getSharedPreferences("xconn", Context.MODE_PRIVATE)
                    .getString("lastTuneDiag", "");
        } catch (Exception e) { return ""; }
    }

    /**
     * Reflection InputManager.injectInputEvent with explicit ACTION_DOWN/UP
     * pairs (80ms hold), given source and deviceId, spacingMs between keys.
     * Success = inject returned true for every down and up.
     */
    static Attempt reflectInject(Context ctx, List<Integer> seq, int source,
                                 int deviceId, int spacingMs, String name) {
        String detail = "src=" + source + " dev=" + deviceId;
        try {
            if (seq.isEmpty()) return new Attempt(name, false, detail + " empty");
            Object im = ctx.getSystemService(Context.INPUT_SERVICE);
            if (im == null) return new Attempt(name, false, detail + " no-input-service");
            Method inject = im.getClass().getMethod("injectInputEvent",
                    android.view.InputEvent.class, int.class);
            for (int code : seq) {
                long downTime = SystemClock.uptimeMillis();
                KeyEvent down = new KeyEvent(downTime, downTime, KeyEvent.ACTION_DOWN,
                        code, 0, 0, deviceId, 0, 0, source);
                Object r1 = inject.invoke(im, down, 0);
                Thread.sleep(80);
                long upTime = SystemClock.uptimeMillis();
                KeyEvent up = new KeyEvent(downTime, upTime, KeyEvent.ACTION_UP,
                        code, 0, 0, deviceId, 0, 0, source);
                Object r2 = inject.invoke(im, up, 0);
                if (!Boolean.TRUE.equals(r1) || !Boolean.TRUE.equals(r2)) {
                    return new Attempt(name, false,
                            detail + " inject=false code=" + code);
                }
                Thread.sleep(spacingMs);
            }
            return new Attempt(name, true, detail + " all-true");
        } catch (Exception e) {
            Throwable c = e.getCause() != null ? e.getCause() : e;
            return new Attempt(name, false, detail + " " + c.getClass().getSimpleName());
        }
    }
}
