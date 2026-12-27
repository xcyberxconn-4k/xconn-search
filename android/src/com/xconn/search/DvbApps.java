package com.xconn.search;

import java.util.Locale;

/** Ranking of DVB app labels. Hassan's device shows two names: LiveTV and DVBPlay. */
public final class DvbApps {
    private DvbApps() {}

    /** Lower is better; -1 = not a DVB candidate. */
    public static int rank(String label) {
        if (label == null) return -1;
        String s = label.trim().toLowerCase(Locale.ROOT).replaceAll("[\\s_-]+", "");
        if (s.equals("livetv")) return 0;
        if (s.equals("dvbplay")) return 1;
        if (s.contains("dvb")) return 2;
        if (s.contains("satellite")) return 3;
        if (s.contains("dtv")) return 4;
        if (s.contains("livetv")) return 5;
        return -1;
    }

    /** Known Amlogic / Chinese DVB packages, tried only if installed. */
    public static final String[] KNOWN_PACKAGES = {
        "com.droidlogic.tvinput",
        "com.amlogic.tv",
        "com.dtv.livetv",
        "com.android.tv",
        "org.droidtv.livetv",
        "com.mstar.tv.tvplayer.ui"
    };

    public static final String[] CHANNEL_EXTRA_KEYS = {
        "channel", "channelNumber", "channel_number", "number",
        "ch", "programNumber", "lcn"
    };
}
