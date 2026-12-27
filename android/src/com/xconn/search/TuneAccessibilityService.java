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
        // Small delay so the DVB app finishes opening before digits arrive.
        new android.os.Handler(getMainLooper()).postDelayed(new Runnable() {
            @Override public void run() {
                if (KeyInjector.sequenceDone) return;
                KeyInjector.sendChannelKeys(TuneAccessibilityService.this, channel,
                        new KeyInjector.Done() {
                            @Override public void onDone(final String method) {
                                new android.os.Handler(getMainLooper()).post(new Runnable() {
                                    @Override public void run() {
                                        Toast.makeText(TuneAccessibilityService.this,
                                                "none".equals(method)
                                                    ? "فتح تطبيق القنوات — التحويل للرقم غير متاح على هذا السوفتوير"
                                                    : "حوّلنا على قناة " + channel,
                                                Toast.LENGTH_SHORT).show();
                                    }
                                });
                            }
                        });
            }
        }, 1200);
    }

    @Override
    public void onInterrupt() {}

    @Override
    public boolean onUnbind(android.content.Intent intent) {
        if (instance == this) instance = null;
        return super.onUnbind(intent);
    }
}
