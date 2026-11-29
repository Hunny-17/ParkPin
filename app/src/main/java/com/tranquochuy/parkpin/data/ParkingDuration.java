package com.tranquochuy.parkpin.data;

/** Calculates elapsed milliseconds from session timestamps without reading a device clock. */
public final class ParkingDuration {
    private ParkingDuration() {}

    /**
     * Returns null when the recorded timestamps cannot establish a duration.
     * A known duration of zero returns 0.
     */
    public static Long elapsedMillis(Long startedAt, Long endedAt, boolean open, long now) {
        Long end = open ? Long.valueOf(now) : endedAt;
        if (startedAt == null || end == null || end < startedAt) return null;
        try {
            return Math.subtractExact(end, startedAt);
        } catch (ArithmeticException overflow) {
            return null;
        }
    }
}
