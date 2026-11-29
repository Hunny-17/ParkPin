package com.tranquochuy.parkpin.data;

import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;
import android.graphics.Bitmap;
import android.os.Looper;
import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import java.io.File;
import java.io.FileOutputStream;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ParkingLifecycleRepositoryTest {
    private Context context;
    private ParkPinDatabase db;
    private ParkingDao dao;
    private ExecutorService worker;
    private ParkingRepository repository;
    private File photo;

    @Before public void open() {
        context = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(context, ParkPinDatabase.class).build();
        dao = db.parkingDao();
        worker = Executors.newSingleThreadExecutor();
        repository = new ParkingRepository(context, dao, worker);
    }

    @After public void close() throws InterruptedException {
        worker.shutdownNow();
        assertTrue(worker.awaitTermination(5, TimeUnit.SECONDS));
        db.close();
        if (photo != null) photo.delete();
    }

    @Test public void readsOpenSessionWithSameActiveSpot() throws Exception {
        long id = save("First", null);
        ActiveParking current = success(repository::getActiveParking);
        assertEquals(id, current.spot.id);
        assertEquals("First", current.spot.placeName);
        assertTrue(current.spot.active);
        assertEquals(id, current.session.parkingSpotId);
        assertEquals(Integer.valueOf(1), current.session.openSlot);
    }

    @Test public void noActiveSessionReturnsNullAndEmptyHistory() throws Exception {
        assertNull(success(repository::getActiveParking));
        assertTrue(success(repository::getHistoryEntries).isEmpty());
    }

    @Test public void validEndUsesUserEndedAndKeepsPlaceAndPhoto() throws Exception {
        String photoPath = createPhoto();
        long id = save("Has photo", photoPath);
        ActiveParking active = success(repository::getActiveParking);
        assertTrue(this.<Boolean>success(callback -> repository.endSession(active.session.id, callback)));
        assertNull(success(repository::getActiveParking));
        ParkingSession ended = success(callback -> repository.getLatestSession(id, callback));
        assertEquals(active.session.id, ended.id);
        assertEquals(ParkingSessionDao.USER_ENDED, ended.endReason);
        assertNull(ended.openSlot);
        assertTrue(ended.endedAt >= ended.startedAt);
        ParkingSpot kept = success(callback -> repository.getById(id, callback));
        assertEquals(photoPath, kept.photoPath);
        assertFalse(kept.active);
        assertTrue(photo.length() > 0);
    }

    @Test public void repeatedEndDoesNotRewriteEndedSession() throws Exception {
        long id = save("First", null);
        ActiveParking active = success(repository::getActiveParking);
        assertTrue(this.<Boolean>success(callback -> repository.endSession(active.session.id, callback)));
        ParkingSession ended = success(callback -> repository.getLatestSession(id, callback));
        assertFalse(this.<Boolean>success(callback -> repository.endSession(active.session.id, callback)));
        ParkingSession unchanged = success(callback -> repository.getLatestSession(id, callback));
        assertEquals(ended.endedAt, unchanged.endedAt);
        assertEquals(ended.endReason, unchanged.endReason);
    }

    @Test public void oldIdFromDelayedCallbackCannotEndNewSession() throws Exception {
        save("First", null);
        ActiveParking captured = success(repository::getActiveParking);
        long next = save("Next", null);
        assertFalse(this.<Boolean>success(callback -> repository.endSession(captured.session.id, callback)));
        ActiveParking current = success(repository::getActiveParking);
        assertEquals(next, current.spot.id);
        assertNotEquals(captured.session.id, current.session.id);
        ParkingSession switched = success(
                callback -> repository.getLatestSession(captured.spot.id, callback));
        assertEquals(ParkingSessionDao.SWITCHED, switched.endReason);
    }

    @Test public void endFailureRollsBackBothRowsAndReportsErrorOnMain() throws Exception {
        long id = save("First", null);
        ParkingSession original = dao.getOpenSession();
        db.getOpenHelper().getWritableDatabase().execSQL(
                "CREATE TRIGGER qa_fail_deactivate BEFORE UPDATE OF active ON parking_spots "
                        + "WHEN OLD.active = 1 AND NEW.active = 0 "
                        + "BEGIN SELECT RAISE(ABORT, 'QA deactivation failure'); END");
        Reply<Boolean> reply = request(callback -> repository.endSession(original.id, callback));
        assertTrue(reply.error instanceof SQLiteConstraintException);
        assertNull(reply.value);
        assertEquals(1, reply.deliveries.get());
        assertTrue(reply.onMain);
        ActiveParking retained = success(repository::getActiveParking);
        assertEquals(id, retained.spot.id);
        assertTrue(retained.spot.active);
        assertEquals(original.id, retained.session.id);
        assertNull(retained.session.endedAt);
        assertNull(retained.session.endReason);
        assertEquals(Integer.valueOf(1), retained.session.openSlot);
    }

    @Test public void reactivationAppendsAndHistoryReadsLatestCountAndAllSessions() throws Exception {
        long first = save("First", null);
        ActiveParking original = success(repository::getActiveParking);
        long second = save("Second", null);
        assertTrue(this.<Boolean>success(callback -> repository.activate(first, callback)));
        ParkingSession latest = success(callback -> repository.getLatestSession(first, callback));
        List<ParkingSession> history = success(callback -> repository.getSessionsForSpot(first, callback));
        assertEquals(2, history.size());
        assertEquals(latest.id, history.get(0).id);
        assertEquals(original.session.id, history.get(1).id);
        assertEquals(ParkingSessionDao.SWITCHED, history.get(1).endReason);
        assertEquals(Long.valueOf(2), this.<Long>success(callback -> repository.countSessionsForSpot(first, callback)));
        assertEquals(Long.valueOf(1), this.<Long>success(callback -> repository.countSessionsForSpot(second, callback)));
        long legacy = db.getOpenHelper().getWritableDatabase().compileStatement(
                "INSERT INTO parking_spots (placeName,floor,zone,columnLabel,note,active,createdAt,updatedAt) "
                        + "VALUES ('History without sessions','','','','',0,10,10)").executeInsert();
        List<ParkingHistoryEntry> entries = success(repository::getHistoryEntries);
        assertEquals(3, entries.size());
        ParkingHistoryEntry entry = entryFor(entries, first);
        assertEquals(2, entry.sessionCount);
        assertEquals(latest.id, entry.latestSession.id);
        ParkingHistoryEntry legacyEntry = entryFor(entries, legacy);
        assertEquals(0, legacyEntry.sessionCount);
        assertNull(legacyEntry.latestSession);
    }

    @Test public void legacyUnknownStartStaysUnknownAfterRepositoryEnd() throws Exception {
        long id = save("Legacy shape", null);
        db.getOpenHelper().getWritableDatabase().execSQL(
                "UPDATE parking_sessions SET startedAt = NULL WHERE parkingSpotId = ?",
                new Object[]{id});
        ActiveParking active = success(repository::getActiveParking);
        assertNull(active.session.startedAt);
        assertTrue(this.<Boolean>success(callback -> repository.endSession(active.session.id, callback)));
        ParkingSession ended = success(callback -> repository.getLatestSession(id, callback));
        assertNull(ended.startedAt);
        assertNotNull(ended.endedAt);
        assertNull(ParkingDuration.elapsedMillis(ended.startedAt, ended.endedAt, false, 1_000));
    }

    @Test public void editingSpotLeavesOriginalStartAndSessionId() throws Exception {
        long id = save("Before", null);
        ActiveParking before = success(repository::getActiveParking);
        assertTrue(this.<Boolean>success(callback -> repository.updateDetails(
                id, "Edited", "B2", "A", "05", "QA", callback)));
        ActiveParking after = success(repository::getActiveParking);
        assertEquals("Edited", after.spot.placeName);
        assertEquals(before.session.id, after.session.id);
        assertEquals(before.session.startedAt, after.session.startedAt);
    }

    @Test public void deletionCascadesSessionsAndMissingRequestsReturnSafely() throws Exception {
        long id = save("To delete", createPhoto());
        long currentId = dao.getOpenSession().id;
        assertTrue(this.<Boolean>success(callback -> repository.endSession(currentId, callback)));
        assertTrue(this.<Boolean>success(callback -> repository.activate(id, callback)));
        ActiveParking again = success(repository::getActiveParking);
        assertTrue(this.<Boolean>success(callback -> repository.delete(id, callback)));
        assertFalse(this.<Boolean>success(callback -> repository.endSession(again.session.id, callback)));
        assertNull(success(repository::getActiveParking));
        assertNull(this.<ParkingSession>success(callback -> repository.getLatestSession(id, callback)));
        List<ParkingSession> history = success(callback -> repository.getSessionsForSpot(id, callback));
        assertTrue(history.isEmpty());
        assertEquals(Long.valueOf(0), this.<Long>success(callback -> repository.countSessionsForSpot(id, callback)));
        assertTrue(success(repository::getHistoryEntries).isEmpty());
        assertFalse(photo.exists());
    }

    @Test public void callbackFromMainCallerWaitsForWorkerAndIsDeliveredOnceOnMain() throws Exception {
        CountDownLatch unblock = new CountDownLatch(1);
        Future<?> barrier = worker.submit(() -> {
            assertTrue(unblock.await(5, TimeUnit.SECONDS));
            return null;
        });
        Reply<ActiveParking> reply = new Reply<>();
        try {
            InstrumentationRegistry.getInstrumentation().runOnMainSync(
                    () -> repository.getActiveParking(reply));
            assertEquals(1L, reply.done.getCount());
        } finally {
            unblock.countDown();
        }
        barrier.get(5, TimeUnit.SECONDS);
        reply.await();
        assertNull(reply.error);
        assertTrue(reply.onMain);
        assertEquals(1, reply.deliveries.get());
    }

    @Test public void concurrentSwitchesNeverReturnMixedActiveOrHistorySnapshots() throws Exception {
        long first = dao.saveActive(ParkingSpot.create("First", "", "", "", "", 100));
        long second = dao.saveActive(ParkingSpot.create("Second", "", "", "", "", 200));
        ExecutorService writer = Executors.newSingleThreadExecutor();
        try {
            for (int i = 0; i < 40; i++) {
                long destination = i % 2 == 0 ? first : second;
                long now = 300 + i;
                CountDownLatch start = new CountDownLatch(1);
                Future<Boolean> switchResult = writer.submit(() -> {
                    assertTrue(start.await(5, TimeUnit.SECONDS));
                    return dao.setActive(destination, now);
                });
                Reply<ActiveParking> active = new Reply<>();
                Reply<List<ParkingHistoryEntry>> history = new Reply<>();
                start.countDown();
                repository.getActiveParking(active);
                repository.getHistoryEntries(history);
                active.await();
                history.await();
                assertNull(active.error);
                assertNull(history.error);
                assertTrue(active.onMain);
                assertTrue(history.onMain);
                assertTrue(active.value.spot.active);
                assertEquals(active.value.spot.id, active.value.session.parkingSpotId);
                assertEquals(Integer.valueOf(1), active.value.session.openSlot);
                assertEquals(2, history.value.size());
                int opened = 0;
                for (ParkingHistoryEntry entry : history.value) {
                    assertEquals(entry.spot.id, entry.latestSession.parkingSpotId);
                    assertTrue(entry.sessionCount >= 1);
                    assertEquals(entry.spot.active, Integer.valueOf(1).equals(entry.latestSession.openSlot));
                    if (entry.spot.active) opened++;
                }
                assertEquals(1, opened);
                assertTrue(switchResult.get(5, TimeUnit.SECONDS));
            }
        } finally {
            writer.shutdownNow();
            assertTrue(writer.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    private long save(String name, String photoPath) throws Exception {
        return this.<Long>success(callback -> repository.saveActive(
                name, "", "", "", "", null, photoPath, callback));
    }

    private String createPhoto() throws Exception {
        File directory = new File(context.getFilesDir(), "parking_photos");
        assertTrue(directory.isDirectory() || directory.mkdirs());
        photo = new File(directory, UUID.randomUUID() + ".jpg");
        Bitmap bitmap = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888);
        try (FileOutputStream output = new FileOutputStream(photo)) {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.JPEG, 80, output));
        } finally {
            bitmap.recycle();
        }
        return photo.getName();
    }

    private static ParkingHistoryEntry entryFor(List<ParkingHistoryEntry> entries, long id) {
        for (ParkingHistoryEntry entry : entries) {
            if (entry.spot.id == id) return entry;
        }
        throw new AssertionError("History did not return spot " + id);
    }

    private <T> T success(Request<T> operation) throws InterruptedException {
        Reply<T> reply = request(operation);
        assertNull(reply.error);
        return reply.value;
    }

    private <T> Reply<T> request(Request<T> operation) throws InterruptedException {
        Reply<T> reply = new Reply<>();
        operation.send(reply);
        reply.await();
        return reply;
    }

    private interface Request<T> {
        void send(ParkingRepository.Callback<T> callback);
    }

    private static final class Reply<T> implements ParkingRepository.Callback<T> {
        final CountDownLatch done = new CountDownLatch(1);
        final AtomicInteger deliveries = new AtomicInteger();
        T value;
        Exception error;
        boolean onMain;

        @Override public void onResult(T result) {
            value = result;
            finish();
        }

        @Override public void onError(Exception failure) {
            error = failure;
            finish();
        }

        private void finish() {
            onMain = Looper.myLooper() == Looper.getMainLooper();
            deliveries.incrementAndGet();
            done.countDown();
        }

        void await() throws InterruptedException {
            assertTrue("Repository callback timed out", done.await(5, TimeUnit.SECONDS));
            assertTrue("Callback was not delivered on the main thread", onMain);
            assertEquals("More than one callback delivered", 1, deliveries.get());
        }
    }
}
