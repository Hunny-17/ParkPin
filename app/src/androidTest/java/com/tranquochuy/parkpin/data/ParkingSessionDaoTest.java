package com.tranquochuy.parkpin.data;

import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;
import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import java.util.List;
import java.util.UUID;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ParkingSessionDaoTest {
    private final Context context = ApplicationProvider.getApplicationContext();
    private ParkPinDatabase db;
    private ParkingDao spots;
    private ParkingSessionDao sessions;

    @Before public void open() {
        db = Room.inMemoryDatabaseBuilder(context, ParkPinDatabase.class)
                .allowMainThreadQueries().build();
        spots = db.parkingDao();
        sessions = db.parkingSessionDao();
    }

    @After public void close() {
        db.close();
    }

    @Test public void uniqueSlotRejectsAnotherOpenSession() {
        long id = save("First", 100);
        assertThrows(SQLiteConstraintException.class, () -> db.getOpenHelper().getWritableDatabase()
                .execSQL("INSERT INTO parking_sessions(parkingSpotId,openSlot) VALUES(?,1)",
                        new Object[]{id}));
        assertEquals(1, sessions.getSessionsForSpot(id).size());
        assertOpen(id, 100);
    }

    @Test public void saveCreatesFirstOpenSession() {
        long id = save("First", 100);
        assertOpen(id, 100);
        assertEquals(1, sessions.getSessionsForSpot(id).size());
    }

    @Test public void savingAnotherSpotSwitchesAndClosesPreviousSession() {
        long first = save("First", 100);
        long next = save("Next", 200);
        assertOpen(next, 200);
        assertClosed(sessions.getSessionsForSpot(first).get(0), 100, 200, "SWITCHED");
        assertFalse(spots.getById(first).active);
    }

    @Test public void endingRetainsSpotAndPhotoAndClearsActive() {
        ParkingSpot spot = newSpot("First", 100);
        spot.photoPath = "qa.jpg";
        long id = spots.saveActive(spot);
        assertTrue(sessions.endSession(sessions.getOpenSession().id, 160));
        assertNull(sessions.getOpenSession());
        assertNull(spots.getActive());
        assertEquals("qa.jpg", spots.getById(id).photoPath);
        assertClosed(sessions.getSessionsForSpot(id).get(0), 100, 160, "USER_ENDED");
    }

    @Test public void endingTwiceDoesNotRewriteOrEndAnotherSession() {
        long id = save("First", 100);
        long sessionId = sessions.getOpenSession().id;
        assertTrue(sessions.endSession(sessionId, 160));
        assertFalse(sessions.endSession(sessionId, 200));
        assertTrue(spots.setActive(id, 210));
        assertFalse(sessions.endSession(sessionId, 260));
        assertOpen(id, 210);
        assertClosed(sessions.getSessionsForSpot(id).get(1), 100, 160, "USER_ENDED");
    }

    @Test public void settingSameActiveIsIdempotent() {
        long id = save("First", 100);
        long sessionId = sessions.getOpenSession().id;
        assertTrue(spots.setActive(id, 250));
        assertEquals(sessionId, sessions.getOpenSession().id);
        assertOpen(id, 100);
        assertEquals(100, spots.getById(id).updatedAt);
        assertEquals(1, sessions.getSessionsForSpot(id).size());
    }

    @Test public void reactivatingOldSpotAppendsSessionAndSwitches() {
        long first = save("First", 100);
        long next = save("Next", 200);
        assertTrue(spots.setActive(first, 300));
        assertOpen(first, 300);
        assertFalse(spots.getById(next).active);
        List<ParkingSession> previous = sessions.getSessionsForSpot(first);
        assertEquals(2, previous.size());
        assertClosed(previous.get(1), 100, 200, "SWITCHED");
        assertClosed(sessions.getSessionsForSpot(next).get(0), 200, 300, "SWITCHED");
    }

    @Test public void insertFailureRollsBackNewSpotAndSwitch() {
        long first = save("First", 100);
        long other = save("Other", 200);
        long sessionId = sessions.getOpenSession().id;
        db.getOpenHelper().getWritableDatabase().execSQL(
                "CREATE TRIGGER fail_session BEFORE INSERT ON parking_sessions "
                        + "BEGIN SELECT RAISE(ABORT, 'synthetic session insert failure'); END");
        assertThrows(SQLiteConstraintException.class, () -> save("Failed", 300));
        assertThrows(SQLiteConstraintException.class, () -> spots.setActive(first, 300));
        assertEquals(2, spots.getAll().size());
        assertEquals(sessionId, sessions.getOpenSession().id);
        assertOpen(other, 200);
        assertEquals(1, sessions.getSessionsForSpot(other).size());
        assertFalse(spots.getById(first).active);
    }

    @Test public void deletingSpotCascadesItsOpenAndClosedSessionsOnly() {
        long first = save("First", 100);
        long next = save("Next", 200);
        assertTrue(spots.setActive(first, 300));
        assertEquals(2, sessions.getSessionsForSpot(first).size());
        assertEquals(1, spots.deleteById(first));
        assertNull(spots.getActive());
        assertNull(sessions.getOpenSession());
        assertTrue(sessions.getSessionsForSpot(first).isEmpty());
        assertEquals(1, sessions.getSessionsForSpot(next).size());
        assertEquals(0, spots.deleteById(first));
        assertThrows(SQLiteConstraintException.class, () -> db.getOpenHelper().getWritableDatabase()
                .execSQL("INSERT INTO parking_sessions(parkingSpotId) VALUES(?)", new Object[]{first}));
    }

    @Test public void closeAndReopenPreservesSessionAndSpot() {
        String name = "g5-session-" + UUID.randomUUID() + ".db";
        try {
            long id;
            long sessionId;
            {
                ParkPinDatabase disk = diskDatabase(name);
                try {
                    id = disk.parkingDao().saveActive(newSpot("Persist", 100));
                    sessionId = disk.parkingSessionDao().getOpenSession().id;
                } finally {
                    disk.close();
                }
            }
            {
                ParkPinDatabase disk = diskDatabase(name);
                try {
                    ParkingSession retained = disk.parkingSessionDao().getOpenSession();
                    assertEquals(sessionId, retained.id);
                    assertEquals(id, retained.parkingSpotId);
                    assertEquals(Long.valueOf(100), retained.startedAt);
                    assertEquals(id, disk.parkingDao().getActive().id);
                } finally {
                    disk.close();
                }
            }
        } finally {
            context.deleteDatabase(name);
        }
    }

    @Test public void editsOfMetadataGpsAndPhotoDoNotRewriteSession() {
        long id = save("First", 100);
        long sessionId = sessions.getOpenSession().id;
        assertTrue(spots.updateWithPhoto(id, "Updated", "B1", "C", "14", "QA",
                new GpsFix(10, 106, 5f, 145), true, "synthetic.jpg", 150));
        assertEquals("Updated", spots.getById(id).placeName);
        assertEquals("synthetic.jpg", spots.getById(id).photoPath);
        assertEquals(sessionId, sessions.getOpenSession().id);
        assertEquals(1, sessions.getSessionsForSpot(id).size());
        assertOpen(id, 100);
    }

    @Test public void clockRollbackDoesNotInventDurationOrChangeOpenState() {
        long id = save("First", 200);
        long sessionId = sessions.getOpenSession().id;
        assertThrows(IllegalArgumentException.class, () -> sessions.endSession(sessionId, 199));
        assertThrows(IllegalArgumentException.class, () -> save("Too early", 199));
        assertEquals(1, spots.getAll().size());
        assertEquals(sessionId, sessions.getOpenSession().id);
        assertOpen(id, 200);
        assertTrue(sessions.endSession(sessionId, 200));
        assertClosed(sessions.getSessionsForSpot(id).get(0), 200, 200, "USER_ENDED");
    }

    private ParkPinDatabase diskDatabase(String name) {
        return Room.databaseBuilder(context, ParkPinDatabase.class, name)
                .allowMainThreadQueries().build();
    }

    private long save(String name, long now) {
        return spots.saveActive(newSpot(name, now));
    }

    private static ParkingSpot newSpot(String name, long now) {
        return ParkingSpot.create(name, "", "", "", "", now);
    }

    private void assertOpen(long id, long start) {
        ParkingSession open = sessions.getOpenSession();
        assertNotNull(open);
        assertEquals(id, open.parkingSpotId);
        assertEquals(Long.valueOf(start), open.startedAt);
        assertEquals(Integer.valueOf(1), open.openSlot);
        assertNull(open.endedAt);
        assertNull(open.endReason);
        assertEquals(id, spots.getActive().id);
        assertEquals(1, spots.getAll().stream().filter(item -> item.active).count());
    }

    private static void assertClosed(ParkingSession session, long start, long end, String reason) {
        assertEquals(Long.valueOf(start), session.startedAt);
        assertEquals(Long.valueOf(end), session.endedAt);
        assertEquals(reason, session.endReason);
        assertNull(session.openSlot);
    }
}
