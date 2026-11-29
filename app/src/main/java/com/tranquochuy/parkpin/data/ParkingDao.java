package com.tranquochuy.parkpin.data;

import androidx.annotation.Nullable;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import java.util.List;

/** All mutating operations are intended to run on the repository's background executor. */
@Dao
public abstract class ParkingDao extends ParkingSessionDao {
    private static final String SESSION_COLUMNS =
            "s.id AS session_id, s.parkingSpotId AS session_parkingSpotId, "
            + "s.startedAt AS session_startedAt, s.endedAt AS session_endedAt, "
            + "s.endReason AS session_endReason, s.openSlot AS session_openSlot";

    @Insert
    protected abstract long insert(ParkingSpot spot);

    @Transaction
    public long saveActive(ParkingSpot spot) {
        long now = spot.updatedAt;
        ParkingSession open = requireConsistentOpenSession();
        if (open != null) finishSession(open, now, SWITCHED);
        spot.active = true;
        long id = insert(spot);
        insertOpenSession(id, now);
        return id;
    }

    public boolean setActive(long id, long now) {
        return startSession(id, now);
    }

    @Nullable
    @Query("SELECT * FROM parking_spots WHERE active = 1 LIMIT 1")
    public abstract ParkingSpot getActive();

    @Query("SELECT * FROM parking_spots ORDER BY createdAt DESC, id DESC")
    public abstract List<ParkingSpot> getAll();

    @Query("SELECT * FROM parking_spots WHERE active = 0 ORDER BY createdAt DESC, id DESC")
    public abstract List<ParkingSpot> getHistory();

    @Nullable
    @Query("SELECT p.*, " + SESSION_COLUMNS + " FROM parking_sessions s "
            + "JOIN parking_spots p ON p.id = s.parkingSpotId WHERE s.openSlot = 1")
    public abstract ActiveParking getActiveParking();

    @Nullable
    @Query("SELECT * FROM parking_sessions WHERE parkingSpotId = :spotId ORDER BY id DESC LIMIT 1")
    public abstract ParkingSession getLatestSession(long spotId);

    @Query("SELECT COUNT(*) FROM parking_sessions WHERE parkingSpotId = :spotId")
    public abstract long countSessionsForSpot(long spotId);

    @Query("SELECT p.*, " + SESSION_COLUMNS + ", COALESCE(t.sessionCount, 0) AS sessionCount "
            + "FROM parking_spots p LEFT JOIN ("
            + "SELECT parkingSpotId, MAX(id) AS latestId, COUNT(*) AS sessionCount "
            + "FROM parking_sessions GROUP BY parkingSpotId"
            + ") t ON t.parkingSpotId = p.id LEFT JOIN parking_sessions s ON s.id = t.latestId "
            + "ORDER BY p.createdAt DESC, p.id DESC")
    public abstract List<ParkingHistoryEntry> getHistoryEntries();

    @Query("UPDATE parking_spots SET placeName = :name, floor = :floor, zone = :zone, " +
           "columnLabel = :columnLabel, note = :note, updatedAt = :now WHERE id = :id")
    public abstract int updateDetails(long id, String name, String floor, String zone,
                                      String columnLabel, String note, long now);

    /** Replaces GPS only when the user explicitly captured a fresh fix. */
    @Query("UPDATE parking_spots SET placeName=:name, floor=:floor, zone=:zone, " +
           "columnLabel=:columnLabel, note=:note, latitude=:latitude, longitude=:longitude, " +
           "accuracyMeters=:accuracy, locationCapturedAt=:capturedAt, updatedAt=:now WHERE id=:id")
    public abstract int updateDetailsAndGps(long id, String name, String floor, String zone,
            String columnLabel, String note, double latitude, double longitude,
            Float accuracy, long capturedAt, long now);

    @Query("DELETE FROM parking_spots WHERE id = :id")
    protected abstract int deleteSpot(long id);

    @Transaction
    public int deleteById(long id) {
        requireConsistentOpenSession();
        return deleteSpot(id); // The FK also deletes all sessions for this spot.
    }

    @Query("UPDATE parking_spots SET photoPath=:path, updatedAt=:now WHERE id=:id")
    public abstract int updatePhoto(long id, @Nullable String path, long now);

    @Query("SELECT COUNT(*) FROM parking_spots WHERE photoPath=:path")
    public abstract int photoReferences(String path);

    @Query("SELECT photoPath FROM parking_spots WHERE photoPath IS NOT NULL")
    public abstract List<String> photoPaths();

    @Transaction
    public boolean updateWithPhoto(long id, String name, String floor, String zone,
            String column, String note, @Nullable GpsFix fix, boolean changePhoto,
            @Nullable String path, long now) {
        int changed = fix == null ? updateDetails(id,name,floor,zone,column,note,now)
                : updateDetailsAndGps(id,name,floor,zone,column,note,fix.latitude,
                        fix.longitude,fix.accuracyMeters,fix.capturedAt,now);
        if (changed == 1 && changePhoto) updatePhoto(id,path,now);
        return changed == 1;
    }
}
