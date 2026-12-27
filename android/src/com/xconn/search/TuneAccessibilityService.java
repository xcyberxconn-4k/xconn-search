package com.xconn.search;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;

/**
 * Watches for the DVB app (LiveTV/DVBPlay) coming to the foreground after
 * Xconn Search launched it, then triggers the channel-number key sequence
 * at the right moment. The service itself cannot inject keys (no public API);
 * KeyInjector tries the firmware-dependent routes. User enables this once in
 * Settings > Accessibility — no developer options needed.
 */
public class TuneAccessibilityService extends AccessibilityService {
    public static volatile TuneAccessibilityService instance;

    @Override
    protected void onServiceConnected() {
        instance = this;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return;
        CharSequence pkgCs = event.getPackageName();
        if (pkgCs == null) return;
        final String pkg = pkgCs.toString();
        if (!KeyInjector.hasPendingFor(pkg)) return;
        final int channel = KeyInjector.pendingChannel;
        // Wait until DVB app is fully foreground (+2s) before digits arrive (v0.4.4).
        new android.os.Handler(getMainLooper()).postDelayed(new Runnable() {
            @Override public void run() {
                if (KeyInjector.sequenceDone) return;
                KeyInjector.sendChannelKeys(TuneAccessibilityService.this, channel,
                        new KeyInjector.Done() {
                            @Override public void onDone(final boolean ok, String diag) {
                                new android.os.Handler(getMainLooper()).post(new Runnable() {
                                    @Override public void run() {
                                        Toast.makeText(getApplicationContext(),
                                                ok ? "أرسلنا رقم القناة " + channel + " بعدة طرق — إذا ما تغيّرت القناة فالسوفتوير ما قبل كتابة الرقم"
                                                   : "فتحنا LiveTV/DVBPlay بس السوفتوير ما قبل كتابة الرقم — يحتاج ربط رسمي من المصنع",
                                                Toast.LENGTH_LONG).show();
                                    }
                                });
                            }
                        });
            }
        }, 2000);
    }

    @Override
    public void onInterrupt() {}

    @Override
    public boolean onUnbind(android.content.Intent intent) {
        if (instance == this) instance = null;
        return super.onUnbind(intent);
    }
}
