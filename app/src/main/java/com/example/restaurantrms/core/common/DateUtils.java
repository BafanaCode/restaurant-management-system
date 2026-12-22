package com.example.restaurantrms.core.common;

import androidx.annotation.NonNull;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Date and time formatting and validation helpers.
 */
public final class DateUtils {

    private DateUtils() {}

    @NonNull
    public static String formatTimestamp(long millis) {
        if (millis <= 0) {
            return "—";
        }
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());
        return sdf.format(new Date(millis));
    }

    @NonNull
    public static String formatTimeOnly(long millis) {
        if (millis <= 0) {
            return "—";
        }
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        return sdf.format(new Date(millis));
    }

    @NonNull
    public static String formatDateForReservation(int year, int monthZeroBased, int dayOfMonth) {
        return String.format(Locale.US, "%04d-%02d-%02d", year, monthZeroBased + 1, dayOfMonth);
    }

    @NonNull
    public static String formatTimeForReservation(int hourOfDay, int minute) {
        return String.format(Locale.US, "%02d:%02d", hourOfDay, minute);
    }

    public static boolean isToday(long millis) {
        if (millis <= 0) {
            return false;
        }
        Calendar target = Calendar.getInstance();
        target.setTimeInMillis(millis);
        Calendar now = Calendar.getInstance();
        return target.get(Calendar.YEAR) == now.get(Calendar.YEAR)
                && target.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR);
    }

    public static boolean isFutureOrNow(long millis) {
        return millis >= System.currentTimeMillis() - 60_000L;
    }
}
