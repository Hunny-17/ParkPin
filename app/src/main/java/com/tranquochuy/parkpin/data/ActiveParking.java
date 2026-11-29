package com.tranquochuy.parkpin.data;

import androidx.annotation.NonNull;
import androidx.room.Embedded;

/** The open session and its saved location, read by one Room statement. */
public final class ActiveParking {
    @Embedded
    @NonNull public final ParkingSpot spot;
    @Embedded(prefix = "session_")
    @NonNull public final ParkingSession session;

    public ActiveParking(@NonNull ParkingSpot spot, @NonNull ParkingSession session) {
        this.spot = spot;
        this.session = session;
    }
}
