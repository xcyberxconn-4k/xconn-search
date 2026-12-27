package com.xconn.search;

import android.content.Context;
import android.os.SystemClock;
import android.view.InputDevice;
import android.view.KeyEvent;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Best-effort remote-key injection into the DVB app.
 *
 * Honest limits: Android gives a normal app NO public API to inject hardware
 * keys into another app. AccessibilityService can only observe/filter keys and
 * perform global actions; InputManager.injectInputEvent needs the signature
 * INJECT_EVENTS permission; the `input` shell command needs shell/root.
 * On permissive Chinese TV firmware one of these routes may still work, so we
 * try both, in order, and report what happened. If both fail, the DVB app
 * simply stays open on its last channel (v0.3.1 behaviour).
 */
public final class KeyInjector {
    private KeyInjector() {}

    /** Pending tune request, shared between MainActivity and the accessibility service. */
    public static volatile int pendingChannel = -1;
    public static volatile String pendingPackage = null;
    public static volatile long pendingExpiryMs = 0;
    public static volatile boolean sequenceDone = false;

    public static void armPending(int channel, String pkg) {
        pendingChannel = channel;
        pendingPackage = pkg;
        pendingExpiryMs = System.currentTimeMillis() + 30000;
        sequenceDone = false;
    }

    public static boolean hasPendingFor(String pkg) {
        return pendingChannel > 0 && !sequenceDone
                && System.currentTimeMillis() < pendingExpiryMs
                && (pendingPackage == null || pendingPackage.equals(pkg)
                    || DvbApps.rank(pkg) >= 0);
    }

    /** Runs the digit+OK sequence on a background thread. Returns via callback. */
    public interface Done { void onDone(String method); }

    public static void sendChannelKeys(final Context ctx, final int channel, final Done done) {
        new Thread(new Runnable() {
            @Override public void run() {
                String method = "none";
                List<Integer> seq = TuneKeys.sequenceFor(channel);
                if (!seq.isEmpty()) {
                    if (tryShellInput(seq)) method = "shell-input";
                    else if (tryReflectInject(ctx, seq)) method = "inject";
                }
                sequenceDone = true;
                if (done != null) done.onDone(method);
            }
        }).start();
    }

    /** Route 1: `input keyevent` shell command (works only on permissive firmware). */
    static boolean tryShellInput(List<Integer> seq) {
        try {
            StringBuilder cmd = new StringBuilder();
            for (int i = 0; i < seq.size(); i++) {
                if (i > 0) cmd.append("; sleep 0.4; ");
                cmd.append("input keyevent ").append(seq.get(i));
            }
            Process p = Runtime.getRuntime().exec(new String[]{"sh", "-c", cmd.toString()});
            String err = readAll(p);
            int exit = p.waitFor();
            return exit == 0 && (err == null || err.trim().isEmpty()
                    || err.indexOf("SecurityException") < 0
                    && err.indexOf("Permission") < 0
                    && err.indexOf("INJECT") < 0);
        } catch (Exception e) {
            return false;
        }
    }

    private static String readAll(Process p) {
        StringBuilder sb = new StringBuilder();
        try {
            BufferedReader r = new BufferedReader(new InputStreamReader(p.getErrorStream()));
            char[] buf = new char[1024];
            int n;
            while ((n = r.read(buf)) != -1) sb.append(buf, 0, n);
            r.close();
        } catch (Exception ignored) {}
        return sb.toString();
    }

    /** Route 2: hidden InputManager.injectInputEvent via reflection (needs INJECT_EVENTS). */
    static boolean tryReflectInject(Context ctx, List<Integer> seq) {
        try {
            Object im = ctx.getSystemService(Context.INPUT_SERVICE);
            if (im == null) return false;
            Method inject = im.getClass().getMethod("injectInputEvent",
                    android.view.InputEvent.class, int.class);
            for (int code : seq) {
                long now = SystemClock.uptimeMillis();
                KeyEvent down = new KeyEvent(now, now, KeyEvent.ACTION_DOWN, code, 0, 0,
                        -1, 0, 0, InputDevice.SOURCE_KEYBOARD);
                KeyEvent up = new KeyEvent(now, now, KeyEvent.ACTION_UP, code, 0, 0,
                        -1, 0, 0, InputDevice.SOURCE_KEYBOARD);
                Object r1 = inject.invoke(im, down, 0);
                Object r2 = inject.invoke(im, up, 0);
                if (!Boolean.TRUE.equals(r1) || !Boolean.TRUE.equals(r2)) return false;
                Thread.sleep(400);
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
