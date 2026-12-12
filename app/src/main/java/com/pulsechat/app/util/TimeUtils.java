package com.pulsechat.app.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Formats epoch millisecond timestamps for chat message bubbles.
 */
public final class TimeUtils {
    private static final String TIME_FORMAT = "hh:mm a";

    private TimeUtils() {
    }

    public static String formatMessageTime(long epochMillis) {
        if (epochMillis <= 0L) {
            return "";
        }
        SimpleDateFormat formatter = new SimpleDateFormat(TIME_FORMAT, Locale.getDefault());
        return formatter.format(new Date(epochMillis));
    }
}
