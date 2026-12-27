package com.xconn.search;

import java.util.ArrayList;
import java.util.List;

/** Pure logic: channel number -> remote keycode sequence (digits + OK). */
public final class TuneKeys {
    private TuneKeys() {}

    // android.view.KeyEvent values, duplicated so this class is unit-testable on JVM.
    public static final int KEYCODE_0 = 7;
    public static final int KEYCODE_DPAD_CENTER = 23;
    public static final int KEYCODE_ENTER = 66;

    public static int digitKeycode(int digit) {
        if (digit < 0 || digit > 9) return -1;
        return KEYCODE_0 + digit;
    }

    /** e.g. 101 -> [8, 7, 8, 23] (KEYCODE_1, KEYCODE_0, KEYCODE_1, DPAD_CENTER). */
    public static List<Integer> sequenceFor(int channelNumber) {
        List<Integer> out = new ArrayList<Integer>();
        if (channelNumber <= 0) return out;
        String s = String.valueOf(channelNumber);
        for (int i = 0; i < s.length(); i++) {
            out.add(digitKeycode(s.charAt(i) - '0'));
        }
        out.add(KEYCODE_DPAD_CENTER);
        return out;
    }
}
