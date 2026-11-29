package com.tranquochuy.parkpin.data;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Embedded;

/** One saved location, with the latest session and session count from the same snapshot. */
public final class ParkingHistoryEntry {
    @Embedded
    @NonNull public final ParkingSpot spot;
    @Embedded(prefix = "session_")
    @Nullable public final ParkingSession latestSession;
    public final long sessionCount;

    public ParkingHistoryEntry(@NonNull ParkingSpot spot, @Nullable ParkingSession latestSession,
                               long sessionCount) {
        this.spot = spot;
        this.latestSession = latestSession;
        this.sessionCount = sessionCount;
    }
}
