package com.xconn.search;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.view.InputDevice;
import android.view.KeyEvent;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Best-effort remote-key injection into the DVB app, with honest reporting.
 *
 * Hassan's v0.4.2 device test: toast claimed "switched to channel 105" but
 * the channel never changed — the shell command reported success while the
 * keys never landed. So (a) success is now strict (exit 0 AND empty stderr
 * AND empty stdout), (b) several spaced variants are tried (timing, numpad,
 * ENTER vs DPAD_CENTER, `input keyboard text`, reflection inject), stopping
 * at the first method that reports success, and (c) every attempt is recorded
 * in a diagnostic string Hassan can screenshot from the subscriptions panel.
 * Even a reported success is not proof the DVB app tuned — the toast says
 * the number was sent, not that the channel changed.
 */
public final class KeyInjector {
    private KeyInjector() {}

    public static volatile int pendingChannel = -1;
    public static volatile String pendingPackage = null;
    public static volatile long pendingExpiryMs = 0;
    public static volatile boolean sequenceDone = false;
    public static volatile String lastDiagnostic = "";

    public static void armPending(int channel, String pkg) {
        pendingChannel = channel;
        pendingPackage = pkg;
        pendingExpiryMs = System.currentTimeMillis() + 60000;
        sequenceDone = false;
    }

    public static boolean hasPendingFor(String pkg) {
        return pendingChannel > 0 && !sequenceDone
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
        new Thread(new Runnable() {
            @Override public void run() {
                StringBuilder diag = new StringBuilder();
                diag.append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date()));
                diag.append(" channel=").append(channel);
                diag.append(" pkg=").append(pendingPackage == null ? "?" : pendingPackage);
                boolean success = false;
                try {
                    // Attempt 1 (caller already waited ~1.2s): shell digits+OK, strict.
                    Attempt a = shellKeyevents(TuneKeys.sequenceFor(channel), "shell-digits-ok");
                    diag.append("\n").append(a); success = a.ok;
                    // Attempt 2 after longer settle (total ~2.5s+): shell digits+ENTER.
                    if (!success) {
                        Thread.sleep(1300);
                        a = shellKeyevents(TuneKeys.sequenceEnterFor(channel), "shell-digits-enter");
                        diag.append("\n").append(a); success = a.ok;
                    }
                    // Attempt 3: numpad digits + numpad enter via shell.
                    if (!success) {
                        Thread.sleep(900);
                        a = shellKeyevents(TuneKeys.numpadSequenceFor(channel), "shell-numpad");
                        diag.append("\n").append(a); success = a.ok;
                    }
                    // Attempt 4: `input keyboard text "105"` + enter keyevent.
                    if (!success) {
                        Thread.sleep(900);
                        a = shellKeyboardText(channel);
                        diag.append("\n").append(a); success = a.ok;
                    }
                    // Attempt 5: reflection inject, SOURCE_KEYBOARD, digits+OK.
                    if (!success) {
                        Thread.sleep(900);
                        a = reflectInject(ctx, TuneKeys.sequenceFor(channel), InputDevice.SOURCE_KEYBOARD, "inject-keyboard");
                        diag.append("\n").append(a); success = a.ok;
                    }
                    // Attempt 6: reflection inject numpad, SOURCE_KEYBOARD.
                    if (!success) {
                        Thread.sleep(900);
                        a = reflectInject(ctx, TuneKeys.numpadCenterSequenceFor(channel), InputDevice.SOURCE_KEYBOARD, "inject-numpad");
                        diag.append("\n").append(a); success = a.ok;
                    }
                } catch (Exception e) {
                    diag.append("\nexception=").append(e.getClass().getSimpleName());
                }
                diag.append("\nresult=").append(success ? "reported-success" : "all-failed");
                lastDiagnostic = diag.toString();
                try {
                    SharedPreferences p = ctx.getSharedPreferences("xconn", Context.MODE_PRIVATE);
                    p.edit().putString("lastTuneDiag", lastDiagnostic).apply();
                } catch (Exception ignored) {}
                sequenceDone = true;
                if (done != null) done.onDone(success, lastDiagnostic);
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

    private static class ShellResult {
        int exit = -1; String out = ""; String err = "";
    }

    private static ShellResult shell(String cmd) {
        ShellResult r = new ShellResult();
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"sh", "-c", cmd});
            r.err = readAll(p, true);
            r.out = readAll(p, false);
            r.exit = p.waitFor();
        } catch (Exception e) {
            r.err = e.getClass().getSimpleName();
        }
        return r;
    }

    private static String snippet(String s) {
        if (s == null) return "";
        s = s.trim().replace("\n", " ");
        return s.length() > 80 ? s.substring(0, 80) : s;
    }

    /** Strict success: exit 0 and BOTH streams empty (v0.4.2 false-positive fix). */
    private static boolean strictOk(ShellResult r) {
        return r.exit == 0 && r.err.trim().isEmpty() && r.out.trim().isEmpty();
    }

    static Attempt shellKeyevents(List<Integer> seq, String name) {
        if (seq.isEmpty()) return new Attempt(name, false, "empty");
        StringBuilder cmd = new StringBuilder();
        for (int i = 0; i < seq.size(); i++) {
            if (i > 0) cmd.append("; sleep 0.4; ");
            cmd.append("input keyevent ").append(seq.get(i));
        }
        ShellResult r = shell(cmd.toString());
        return new Attempt(name, strictOk(r),
                "exit=" + r.exit + " err=" + snippet(r.err) + " out=" + snippet(r.out));
    }

    static Attempt shellKeyboardText(int channel) {
        ShellResult r = shell("input keyboard text \"" + channel + "\"; sleep 0.4; input keyevent "
                + TuneKeys.KEYCODE_ENTER);
        return new Attempt("shell-keyboard-text", strictOk(r),
                "exit=" + r.exit + " err=" + snippet(r.err) + " out=" + snippet(r.out));
    }

    static Attempt reflectInject(Context ctx, List<Integer> seq, int source, String name) {
        try {
            Object im = ctx.getSystemService(Context.INPUT_SERVICE);
            if (im == null) return new Attempt(name, false, "no-input-service");
            Method inject = im.getClass().getMethod("injectInputEvent",
                    android.view.InputEvent.class, int.class);
            for (int code : seq) {
                long now = SystemClock.uptimeMillis();
                KeyEvent down = new KeyEvent(now, now, KeyEvent.ACTION_DOWN, code, 0, 0,
                        -1, 0, 0, source);
                KeyEvent up = new KeyEvent(now, now, KeyEvent.ACTION_UP, code, 0, 0,
                        -1, 0, 0, source);
                Object r1 = inject.invoke(im, down, 0);
                Object r2 = inject.invoke(im, up, 0);
                if (!Boolean.TRUE.equals(r1) || !Boolean.TRUE.equals(r2)) {
                    return new Attempt(name, false, "inject=false code=" + code);
                }
                Thread.sleep(400);
            }
            return new Attempt(name, true, "all-true");
        } catch (Exception e) {
            Throwable c = e.getCause() != null ? e.getCause() : e;
            return new Attempt(name, false, c.getClass().getSimpleName());
        }
    }

    private static String readAll(Process p, boolean error) {
        StringBuilder sb = new StringBuilder();
        try {
            BufferedReader r = new BufferedReader(new InputStreamReader(
                    error ? p.getErrorStream() : p.getInputStream()));
            char[] buf = new char[1024];
            int n;
            while ((n = r.read(buf)) != -1) sb.append(buf, 0, n);
            r.close();
        } catch (Exception ignored) {}
        return sb.toString();
    }
}
