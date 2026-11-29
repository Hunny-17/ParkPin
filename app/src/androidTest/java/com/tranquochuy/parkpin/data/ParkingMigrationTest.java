package com.tranquochuy.parkpin.data;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.UUID;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ParkingMigrationTest {
    private final Context context = ApplicationProvider.getApplicationContext();
    private final String name = "g5-migration-" + UUID.randomUUID() + ".db";

    @After public void removeFixture() {
        context.deleteDatabase(name);
    }

    @Test public void freshInstallCreatesEmptyV4() {
        ParkPinDatabase db = Room.inMemoryDatabaseBuilder(context, ParkPinDatabase.class)
                .allowMainThreadQueries().build();
        try {
            assertEquals(4, db.getOpenHelper().getWritableDatabase().getVersion());
            assertTrue(db.parkingDao().getAll().isEmpty());
            assertNull(db.parkingSessionDao().getOpenSession());
            try (Cursor index = db.getOpenHelper().getReadableDatabase()
                    .query("PRAGMA index_list(parking_sessions)")) {
                boolean spotIndex = false;
                boolean uniqueSlot = false;
                while (index.moveToNext()) {
                    String indexName = index.getString(index.getColumnIndexOrThrow("name"));
                    int unique = index.getInt(index.getColumnIndexOrThrow("unique"));
                    if ("index_parking_sessions_parkingSpotId".equals(indexName)) {
                        spotIndex = unique == 0;
                    }
                    if ("index_parking_sessions_openSlot".equals(indexName)) {
                        uniqueSlot = unique == 1;
                    }
                }
                assertTrue(spotIndex);
                assertTrue(uniqueSlot);
            }
        } finally {
            db.close();
        }
    }

    @Test public void migratesV3ActiveAndPreservesGpsMetadataAndPhotoBytes() throws Exception {
        String photoName = UUID.randomUUID() + ".jpg";
        File photoDir = new File(context.getFilesDir(), "parking_photos");
        assertTrue(photoDir.isDirectory() || photoDir.mkdirs());
        File photo = new File(photoDir, photoName);
        Bitmap fixture = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888);
        fixture.eraseColor(0xff087060);
        try {
            try (FileOutputStream out = new FileOutputStream(photo)) {
                assertTrue(fixture.compress(Bitmap.CompressFormat.JPEG, 85, out));
            }
            byte[] original = photoBytes(photoName);
            seed(3, 1, 0, photoName);
            ParkPinDatabase db = migrate();
            try {
                ParkingSpot active = db.parkingDao().getActive();
                assertSpot(active, 42, true, 3, photoName);
                assertSpot(db.parkingDao().getById(43), 43, false, 3, null);
                assertLegacySession(db, 42);
                assertTrue(db.parkingSessionDao().getSessionsForSpot(43).isEmpty());
                assertArrayEquals(original, photoBytes(photoName));
            } finally {
                db.close();
            }
        } finally {
            fixture.recycle();
            photo.delete();
        }
    }

    @Test public void migratesV3WithoutActiveAndDoesNotInventHistory() {
        seed(3, 0, 0, null);
        ParkPinDatabase db = migrate();
        try {
            assertEquals(2, db.parkingDao().getAll().size());
            assertNull(db.parkingDao().getActive());
            assertNull(db.parkingSessionDao().getOpenSession());
            assertTrue(db.parkingSessionDao().getSessionsForSpot(42).isEmpty());
            assertTrue(db.parkingSessionDao().getSessionsForSpot(43).isEmpty());
        } finally {
            db.close();
        }
    }

    @Test public void migratesV1ThroughV4() {
        assertChain(1);
    }

    @Test public void migratesV2ThroughV4() {
        assertChain(2);
    }

    @Test public void multipleActiveRowsBlockUpgradeWithoutChangingLegacyDatabase() {
        seed(3, 1, 1, null);
        ParkPinDatabase db = migrate();
        try {
            IllegalStateException failure = assertThrows(IllegalStateException.class,
                    () -> db.getOpenHelper().getWritableDatabase());
            assertTrue(failure.getMessage(), failure.getMessage().contains("multiple active"));
        } finally {
            db.close();
        }
        try (SQLiteDatabase legacy = SQLiteDatabase.openDatabase(
                context.getDatabasePath(name).getPath(), null, SQLiteDatabase.OPEN_READONLY)) {
            assertEquals(3, legacy.getVersion());
            try (Cursor rows = legacy.rawQuery(
                    "SELECT id, active FROM parking_spots ORDER BY id", null)) {
                assertTrue(rows.moveToNext());
                assertEquals(42, rows.getLong(0));
                assertEquals(1, rows.getInt(1));
                assertTrue(rows.moveToNext());
                assertEquals(43, rows.getLong(0));
                assertEquals(1, rows.getInt(1));
                assertFalse(rows.moveToNext());
            }
            try (Cursor tables = legacy.rawQuery(
                    "SELECT name FROM sqlite_master WHERE name = 'parking_sessions'", null)) {
                assertFalse(tables.moveToFirst());
            }
        }
    }

    @Test public void closingLegacySessionKeepsUnknownStart() {
        seed(3, 1, 0, null);
        ParkPinDatabase db = migrate();
        try {
            ParkingSessionDao sessions = db.parkingSessionDao();
            ParkingSession legacy = sessions.getOpenSession();
            assertTrue(sessions.endSession(legacy.id, 500));
            ParkingSession ended = sessions.getSessionsForSpot(42).get(0);
            assertNull(ended.startedAt);
            assertEquals(Long.valueOf(500), ended.endedAt);
            assertEquals("USER_ENDED", ended.endReason);
            assertNull(ended.openSlot);
        } finally {
            db.close();
        }
    }

    private void assertChain(int version) {
        seed(version, 1, 0, null);
        ParkPinDatabase db = migrate();
        try {
            assertSpot(db.parkingDao().getActive(), 42, true, version, null);
            assertSpot(db.parkingDao().getById(43), 43, false, version, null);
            assertLegacySession(db, 42);
            assertTrue(db.parkingSessionDao().getSessionsForSpot(43).isEmpty());
        } finally {
            db.close();
        }
    }

    private static void assertLegacySession(ParkPinDatabase db, long spotId) {
        assertEquals(4, db.getOpenHelper().getReadableDatabase().getVersion());
        ParkingSession session = db.parkingSessionDao().getOpenSession();
        assertNotNull(session);
        assertEquals(spotId, session.parkingSpotId);
        assertEquals(Integer.valueOf(1), session.openSlot);
        assertNull(session.startedAt);
        assertNull(session.endedAt);
        assertNull(session.endReason);
        assertEquals(1, db.parkingSessionDao().getSessionsForSpot(spotId).size());
    }

    private static void assertSpot(ParkingSpot spot, long id, boolean active, int legacyVersion,
                                   String photo) {
        assertNotNull(spot);
        assertEquals(id, spot.id);
        assertEquals("QA " + id, spot.placeName);
        assertEquals("B2", spot.floor);
        assertEquals("A", spot.zone);
        assertEquals("12", spot.columnLabel);
        assertEquals("Preserve", spot.note);
        assertEquals(active, spot.active);
        assertEquals(100, spot.createdAt);
        assertEquals(200, spot.updatedAt);
        assertEquals(photo, spot.photoPath);
        assertEquals(legacyVersion >= 2 ? Double.valueOf(10.125) : null, spot.latitude);
        assertEquals(legacyVersion >= 2 ? Double.valueOf(106.5) : null, spot.longitude);
        assertEquals(legacyVersion >= 2 ? Float.valueOf(5) : null, spot.accuracyMeters);
        assertEquals(legacyVersion >= 2 ? Long.valueOf(95) : null, spot.locationCapturedAt);
    }

    private ParkPinDatabase migrate() {
        return Room.databaseBuilder(context, ParkPinDatabase.class, name)
                .addMigrations(ParkPinDatabase.MIGRATION_1_2, ParkPinDatabase.MIGRATION_2_3,
                        ParkPinDatabase.MIGRATION_3_4)
                .allowMainThreadQueries().build();
    }

    private void seed(int version, int firstActive, int secondActive, String photo) {
        String gps = ", latitude REAL, longitude REAL, accuracyMeters REAL, locationCapturedAt INTEGER";
        try (SQLiteDatabase db = context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null)) {
            db.execSQL("CREATE TABLE parking_spots (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                    + "placeName TEXT NOT NULL, floor TEXT NOT NULL, zone TEXT NOT NULL, "
                    + "columnLabel TEXT NOT NULL, note TEXT NOT NULL, active INTEGER NOT NULL, "
                    + "createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL"
                    + (version >= 2 ? gps : "") + (version >= 3 ? ", photoPath TEXT" : "") + ")");
            db.execSQL("CREATE INDEX index_parking_spots_active ON parking_spots(active)");
            seedSpot(db, version, 42, firstActive, photo);
            seedSpot(db, version, 43, secondActive, null);
            db.setVersion(version);
        }
    }

    private static void seedSpot(SQLiteDatabase db, int version, int id, int active, String photo) {
        android.content.ContentValues values = new android.content.ContentValues();
        values.put("id", id);
        values.put("placeName", "QA " + id);
        values.put("floor", "B2");
        values.put("zone", "A");
        values.put("columnLabel", "12");
        values.put("note", "Preserve");
        values.put("active", active);
        values.put("createdAt", 100);
        values.put("updatedAt", 200);
        if (version >= 2) {
            values.put("latitude", 10.125);
            values.put("longitude", 106.5);
            values.put("accuracyMeters", 5f);
            values.put("locationCapturedAt", 95);
        }
        if (version >= 3) values.put("photoPath", photo);
        db.insertOrThrow("parking_spots", null, values);
    }

    private byte[] photoBytes(String photo) throws Exception {
        File path = new File(new File(context.getFilesDir(), "parking_photos"), photo);
        try (InputStream input = new java.io.FileInputStream(path);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024];
            int count;
            while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
            return output.toByteArray();
        }
    }
}
