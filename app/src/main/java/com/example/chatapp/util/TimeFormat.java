package com.example.chatapp.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class TimeFormat {

    /** "14:05" for today, "3 Mar 14:05" for this year, "3 Mar 2019" for older. */
    public static String format(Date date) {
        if (date == null) return "";
        Calendar now = Calendar.getInstance();
        Calendar then = Calendar.getInstance();
        then.setTime(date);
        String pattern;
        if (now.get(Calendar.YEAR) != then.get(Calendar.YEAR)) {
            pattern = "d MMM yyyy";
        } else if (now.get(Calendar.DAY_OF_YEAR) != then.get(Calendar.DAY_OF_YEAR)) {
            pattern = "d MMM HH:mm";
        } else {
            pattern = "HH:mm";
        }
        return new SimpleDateFormat(pattern, Locale.getDefault()).format(date);
    }
}
