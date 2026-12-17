package id.rmpt.mobile.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class DateFormats {
    private static final Locale INDONESIAN = new Locale("id", "ID");
    private static final String ISO_DATE = "yyyy-MM-dd";

    private DateFormats() {}

    public static String todayLong() {
        return new SimpleDateFormat("EEEE, d MMMM yyyy", INDONESIAN).format(new Date());
    }

    public static String todayIso() {
        return new SimpleDateFormat(ISO_DATE, Locale.US).format(new Date());
    }

    public static String longDate(String isoDate) {
        Calendar calendar = parseDate(isoDate);
        if (calendar == null) return safe(isoDate);
        return new SimpleDateFormat("EEEE, d MMMM yyyy", INDONESIAN).format(calendar.getTime());
    }

    public static String shortDate(String isoDate) {
        Calendar calendar = parseDate(isoDate);
        if (calendar == null) return safe(isoDate);
        return new SimpleDateFormat("d MMM yyyy", INDONESIAN).format(calendar.getTime());
    }

    public static String relativeDay(String isoDate) {
        Calendar target = parseDate(isoDate);
        if (target == null) return safe(isoDate);
        Calendar today = Calendar.getInstance();
        clearTime(target);
        clearTime(today);
        long day = 24L * 60L * 60L * 1000L;
        long difference = Math.round((target.getTimeInMillis() - today.getTimeInMillis()) / (double) day);
        if (difference == 0) return "Hari ini";
        if (difference == 1) return "Besok";
        if (difference == -1) return "Kemarin";
        return shortDate(isoDate);
    }

    public static String dayNumber(String isoDate) {
        Calendar calendar = parseDate(isoDate);
        if (calendar == null) return "?";
        return new SimpleDateFormat("d", INDONESIAN).format(calendar.getTime());
    }

    public static String monthShort(String isoDate) {
        Calendar calendar = parseDate(isoDate);
        if (calendar == null) return "";
        return new SimpleDateFormat("MMM", INDONESIAN).format(calendar.getTime());
    }

    public static String time(String value) {
        if (value == null) return "";
        String trimmed = value.trim();
        if (trimmed.matches("\\d{2}:\\d{2}")) return trimmed.replace(':', '.');
        return trimmed;
    }

    public static boolean isPastDate(String isoDate) {
        Calendar target = parseDate(isoDate);
        if (target == null) return false;
        Calendar today = Calendar.getInstance();
        clearTime(target);
        clearTime(today);
        return target.getTimeInMillis() < today.getTimeInMillis();
    }

    private static Calendar parseDate(String isoDate) {
        if (isoDate == null || !isoDate.trim().matches("\\d{4}-\\d{2}-\\d{2}")) return null;
        try {
            SimpleDateFormat parser = new SimpleDateFormat(ISO_DATE, Locale.US);
            parser.setLenient(false);
            Date date = parser.parse(isoDate.trim());
            if (date == null) return null;
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            return calendar;
        } catch (Exception ignored) {
            return null;
        }
    }

    private static void clearTime(Calendar calendar) {
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
