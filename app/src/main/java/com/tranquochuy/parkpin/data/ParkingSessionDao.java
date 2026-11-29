package com.tranquochuy.parkpin.data;

import androidx.annotation.Nullable;
import androidx.room.Dao;
import androidx.room.Query;
import androidx.room.Transaction;
import java.util.List;

/** Session operations shared by the existing parking DAO and future lifecycle callers. */
@Dao
public abstract class ParkingSessionDao {
    public static final String SWITCHED = "SWITCHED";
    public static final String USER_ENDED = "USER_ENDED";

    @Nullable
    @Query("SELECT * FROM parking_sessions WHERE openSlot = 1")
    public abstract ParkingSession getOpenSession();

    @Query("SELECT * FROM parking_sessions WHERE parkingSpotId = :spotId ORDER BY id DESC")
    public abstract List<ParkingSession> getSessionsForSpot(long spotId);

    @Nullable
    @Query("SELECT * FROM parking_spots WHERE id = :id LIMIT 1")
    public abstract ParkingSpot getById(long id);

    @Query("SELECT id FROM parking_spots WHERE active <> 0 LIMIT 2")
    protected abstract List<Long> activeSpotIds();

    @Query("UPDATE parking_spots SET active = 1, updatedAt = :now WHERE id = :id")
    protected abstract int activateOne(long id, long now);

    @Query("UPDATE parking_spots SET active = 0 WHERE id = :id AND active = 1")
    protected abstract int deactivateOne(long id);

    // Only these statements can write the slot through the DAOs. Callers cannot supply a value.
    @Query("INSERT INTO parking_sessions (parkingSpotId, startedAt, openSlot) VALUES (:id, :now, 1)")
    protected abstract void insertOpenSession(long id, long now);

    @Query("UPDATE parking_sessions SET endedAt = :now, endReason = :reason, openSlot = NULL "
            + "WHERE id = :sessionId AND openSlot = 1")
    protected abstract int closeOpenSession(long sessionId, long now, String reason);

    /** Start at a saved spot, closing the previous session if it belongs to another spot. */
    @Transaction
    public boolean startSession(long spotId, long now) {
        if (getById(spotId) == null) return false;
        ParkingSession open = requireConsistentOpenSession();
        if (open != null && open.parkingSpotId == spotId) return true;
        if (open != null) finishSession(open, now, SWITCHED);
        if (activateOne(spotId, now) != 1) {
            throw new IllegalStateException("Parking spot was not activated");
        }
        insertOpenSession(spotId, now);
        return true;
    }

    /** An old or repeated request cannot end a newer session. */
    @Transaction
    public boolean endSession(long sessionId, long now) {
        ParkingSession open = requireConsistentOpenSession();
        if (open == null || open.id != sessionId) return false;
        finishSession(open, now, USER_ENDED);
        return true;
    }

    @Nullable
    protected ParkingSession requireConsistentOpenSession() {
        ParkingSession open = getOpenSession();
        List<Long> activeSpots = activeSpotIds();
        if (open == null ? !activeSpots.isEmpty()
                : activeSpots.size() != 1 || activeSpots.get(0) != open.parkingSpotId) {
            throw new IllegalStateException("Active parking spot and open session disagree");
        }
        return open;
    }

    protected void finishSession(ParkingSession open, long now, String reason) {
        // A backwards wall clock cannot produce a trustworthy end time.
        if (open.startedAt != null && now < open.startedAt) {
            throw new IllegalArgumentException("Session end precedes its start");
        }
        if (closeOpenSession(open.id, now, reason) != 1 || deactivateOne(open.parkingSpotId) != 1) {
            throw new IllegalStateException("Parking session and spot were not deactivated together");
        }
    }
}
