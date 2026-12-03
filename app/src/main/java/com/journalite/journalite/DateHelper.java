// Hecho por Gael
package com.journalite.journalite;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.FormatStyle;
import java.util.Date;
import java.util.Locale;

public final class DateHelper {

    private static final String EXIF_DATE_FORMAT = "yyyy:MM:dd HH:mm:ss";

    private DateHelper() {
    }

    public static String toDisplay(String isoDate) {
        if (isoDate == null || isoDate.isEmpty()) return "";
        try {
            LocalDateTime dateTime = LocalDateTime.parse(isoDate);
            return dateTime.format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT));
        } catch (DateTimeParseException e) {
            return isoDate;
        }
    }

    public static String millisToIso(long millis) {
        return new SimpleDateFormat(Constants.DATE_FORMAT_ISO, Locale.US).format(new Date(millis));
    }

    public static String exifToIso(String exifDate) {
        if (exifDate == null) return null;
        try {
            Date date = new SimpleDateFormat(EXIF_DATE_FORMAT, Locale.US).parse(exifDate.trim());
            return date == null ? null : millisToIso(date.getTime());
        } catch (ParseException e) {
            return null;
        }
    }
}
