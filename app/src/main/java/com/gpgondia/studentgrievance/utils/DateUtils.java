package com.gpgondia.studentgrievance.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DateUtils {

    private static final SimpleDateFormat SDF =
            new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());

    public static String format(long timestamp) {
        return SDF.format(new Date(timestamp));
    }
}
