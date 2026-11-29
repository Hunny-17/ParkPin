package com.tranquochuy.parkpin.data;

import org.junit.Test;
import static org.junit.Assert.*;

public class ParkingDurationTest {
    @Test public void legacyWithoutStartIsUnknownWhetherOpenOrClosed() {
        assertNull(ParkingDuration.elapsedMillis(null, null, true, 500));
        assertNull(ParkingDuration.elapsedMillis(null, 200L, false, 500));
    }

    @Test public void openSessionUsesSuppliedNow() {
        assertEquals(Long.valueOf(350), ParkingDuration.elapsedMillis(100L, null, true, 450));
        assertEquals(Long.valueOf(0), ParkingDuration.elapsedMillis(100L, null, true, 100));
    }

    @Test public void closedSessionUsesEndAndDistinguishesZeroFromUnknown() {
        assertEquals(Long.valueOf(25), ParkingDuration.elapsedMillis(100L, 125L, false, 999));
        assertEquals(Long.valueOf(0), ParkingDuration.elapsedMillis(100L, 100L, false, 999));
        assertNull(ParkingDuration.elapsedMillis(100L, null, false, 999));
    }

    @Test public void backwardsClockIsUnknownRatherThanNegativeOrZero() {
        assertNull(ParkingDuration.elapsedMillis(100L, null, true, 99));
        assertNull(ParkingDuration.elapsedMillis(100L, 99L, false, 999));
    }

    @Test public void durationCanExceedTwentyFourHoursAndDoesNotOverflow() {
        long fiftyHours = 50L * 60 * 60 * 1_000;
        assertEquals(Long.valueOf(fiftyHours),
                ParkingDuration.elapsedMillis(100L, null, true, 100 + fiftyHours));
        assertEquals(Long.valueOf(fiftyHours),
                ParkingDuration.elapsedMillis(100L, 100 + fiftyHours, false, 100));
        assertNull(ParkingDuration.elapsedMillis(Long.MIN_VALUE, null, true, Long.MAX_VALUE));
    }
}
