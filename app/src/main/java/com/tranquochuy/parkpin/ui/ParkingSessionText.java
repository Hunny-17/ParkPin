package com.tranquochuy.parkpin.ui;

import java.text.DateFormat;
import java.util.Date;
import java.util.Locale;

final class ParkingSessionText {
    private ParkingSessionText() {}

    static String time(Long millis) {
        return millis == null ? "Không rõ" : DateFormat.getDateTimeInstance(
                DateFormat.SHORT, DateFormat.MEDIUM).format(new Date(millis));
    }

    static String duration(Long millis) {
        if (millis == null) return "Không xác định";
        long seconds = millis / 1_000;
        return String.format(Locale.US, "%02d:%02d:%02d", seconds / 3_600,
                seconds / 60 % 60, seconds % 60);
    }
}
