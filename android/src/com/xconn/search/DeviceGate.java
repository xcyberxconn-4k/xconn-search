package com.xconn.search;

import java.util.Locale;

/**
 * v0.6.2 device gate (same idea as XconnTube): Xconn Search is for
 * Xconn / Aceconn receivers only. Pure helpers, unit-testable.
 * The bridge in MainActivity fails open on any exception.
 */
public final class DeviceGate {
    private DeviceGate() {}

    /** Normalized markers: lowercase, alphanumerics only. */
    public static final String[] MARKERS = {
        "xconn", "aceconn", "acecon", "xcyber", "acemax", "xray"
    };

    /** DVB package shipped on Hassan's Xconn receivers. */
    public static final String DVB_PACKAGE = "com.excellence.osd.gulf";

    public static String normalize(String s) {
        if (s == null) return "";
        return s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "");
    }

    /** True if any Build field contains an allowed marker. */
    public static boolean matchesBuild(String... fields) {
        if (fields == null) return false;
        for (String f : fields) {
            String n = normalize(f);
            if (n.isEmpty()) continue;
            for (String m : MARKERS) {
                if (n.contains(m)) return true;
            }
        }
        return false;
    }

    /** True for the receiver's own channel apps: LiveTV / DVBPlay. */
    public static boolean isDvbLabel(String label) {
        String n = normalize(label);
        return n.equals("livetv") || n.equals("dvbplay");
    }
}
