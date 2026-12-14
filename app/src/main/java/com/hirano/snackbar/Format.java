package com.hirano.snackbar;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Formatting for prices and for the date/time keys used in the database. */
final class Format {

    private Format() {
    }

    static String price(float value) {
        return String.format(Locale.US, "U$ %.2f", value);
    }

    /** Database key for a day, e.g. {@code 12-3-2021} (month-day-year, no padding). */
    static String dateKey(Calendar calendar) {
        return (calendar.get(Calendar.MONTH) + 1) + "-"
                + calendar.get(Calendar.DAY_OF_MONTH) + "-"
                + calendar.get(Calendar.YEAR);
    }

    static String dateKey(int year, int month, int dayOfMonth) {
        return (month + 1) + "-" + dayOfMonth + "-" + year;
    }

    static String today() {
        return dateKey(Calendar.getInstance());
    }

    /** Current time as {@code HH:mm:ss}. */
    static String now() {
        return new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
    }

    /** Turns a date key into something readable, e.g. {@code 12/3/2021}. */
    static String displayDate(String dateKey) {
        return dateKey == null ? "" : dateKey.replace('-', '/');
    }
}
