package com.tranquochuy.parkpin.data;

import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** One parking period. A legacy open period can have an unknown start time. */
@Entity(tableName = "parking_sessions",
        foreignKeys = @ForeignKey(entity = ParkingSpot.class, parentColumns = "id",
                childColumns = "parkingSpotId", onDelete = ForeignKey.CASCADE),
        indices = {@Index("parkingSpotId"), @Index(value = "openSlot", unique = true)})
public final class ParkingSession {
    @PrimaryKey(autoGenerate = true)
    public final long id;
    public final long parkingSpotId;
    @Nullable public final Long startedAt;
    @Nullable public final Long endedAt;
    @Nullable public final String endReason;
    @Nullable public final Integer openSlot;

    public ParkingSession(long id, long parkingSpotId, @Nullable Long startedAt,
                          @Nullable Long endedAt, @Nullable String endReason,
                          @Nullable Integer openSlot) {
        this.id = id;
        this.parkingSpotId = parkingSpotId;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
        this.endReason = endReason;
        this.openSlot = openSlot;
    }
}
