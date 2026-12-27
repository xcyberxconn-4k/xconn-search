package com.xconn.search;

import java.util.ArrayList;
import java.util.List;

/** Pure logic: channel number -> remote keycode sequences (digits + confirm). */
public final class TuneKeys {
    private TuneKeys() {}

    // android.view.KeyEvent values, duplicated so this class is unit-testable on JVM.
    public static final int KEYCODE_0 = 7;
    public static final int KEYCODE_DPAD_CENTER = 23;
    public static final int KEYCODE_ENTER = 66;
    public static final int KEYCODE_NUMPAD_0 = 144;
    public static final int KEYCODE_NUMPAD_ENTER = 160;

    public static int digitKeycode(int digit) {
        if (digit < 0 || digit > 9) return -1;
        return KEYCODE_0 + digit;
    }

    public static int numpadDigitKeycode(int digit) {
        if (digit < 0 || digit > 9) return -1;
        return KEYCODE_NUMPAD_0 + digit;
    }

    private static List<Integer> build(int channelNumber, boolean numpad, int confirm) {
        List<Integer> out = new ArrayList<Integer>();
        if (channelNumber <= 0) return out;
        String s = String.valueOf(channelNumber);
        for (int i = 0; i < s.length(); i++) {
            int d = s.charAt(i) - '0';
            out.add(numpad ? numpadDigitKeycode(d) : digitKeycode(d));
        }
        if (confirm > 0) out.add(confirm);
        return out;
    }

    /** e.g. 101 -> [8, 7, 8, 23] (KEYCODE_1, KEYCODE_0, KEYCODE_1, DPAD_CENTER). */
    public static List<Integer> sequenceFor(int channelNumber) {
        return build(channelNumber, false, KEYCODE_DPAD_CENTER);
    }

    /** Digits + ENTER (some DVB apps confirm with ENTER, not DPAD_CENTER). */
    public static List<Integer> sequenceEnterFor(int channelNumber) {
        return build(channelNumber, false, KEYCODE_ENTER);
    }

    /** Numpad digits + NUMPAD_ENTER (keyboard-style receivers). */
    public static List<Integer> numpadSequenceFor(int channelNumber) {
        return build(channelNumber, true, KEYCODE_NUMPAD_ENTER);
    }

    /** Digits only, no confirm (some DVB apps auto-tune after entry). */
    public static List<Integer> digitsOnlyFor(int channelNumber) {
        return build(channelNumber, false, 0);
    }

    /** Numpad digits + DPAD_CENTER. */
    public static List<Integer> numpadCenterSequenceFor(int channelNumber) {
        return build(channelNumber, true, KEYCODE_DPAD_CENTER);
    }
}
