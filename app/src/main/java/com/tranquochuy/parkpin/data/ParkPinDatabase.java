package com.tranquochuy.parkpin.data;

import android.content.Context;
import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

/** Explicit additive upgrades preserve every existing parking record. */
@Database(entities = {ParkingSpot.class, ParkingSession.class}, version = 4, exportSchema = false)
public abstract class ParkPinDatabase extends RoomDatabase {
    public static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE parking_spots ADD COLUMN latitude REAL");
            database.execSQL("ALTER TABLE parking_spots ADD COLUMN longitude REAL");
            database.execSQL("ALTER TABLE parking_spots ADD COLUMN accuracyMeters REAL");
            database.execSQL("ALTER TABLE parking_spots ADD COLUMN locationCapturedAt INTEGER");
        }
    };

    public static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE parking_spots ADD COLUMN photoPath TEXT");
        }
    };

    public static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override public void migrate(@NonNull SupportSQLiteDatabase database) {
            try (Cursor invalid = database.query("SELECT id FROM parking_spots WHERE active NOT IN (0, 1) LIMIT 1")) {
                if (invalid.moveToFirst()) {
                    throw new IllegalStateException("Room V4 migration blocked: invalid legacy active flag");
                }
            }
            try (Cursor active = database.query("SELECT id FROM parking_spots WHERE active = 1 LIMIT 2")) {
                if (active.getCount() > 1) {
                    throw new IllegalStateException("Room V4 migration blocked: multiple active parking spots");
                }
            }
            database.execSQL("CREATE TABLE parking_sessions ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, parkingSpotId INTEGER NOT NULL, "
                    + "startedAt INTEGER, endedAt INTEGER, endReason TEXT, openSlot INTEGER, "
                    + "FOREIGN KEY(parkingSpotId) REFERENCES parking_spots(id) ON UPDATE NO ACTION ON DELETE CASCADE)");
            database.execSQL("CREATE INDEX index_parking_sessions_parkingSpotId ON parking_sessions(parkingSpotId)");
            database.execSQL("CREATE UNIQUE INDEX index_parking_sessions_openSlot ON parking_sessions(openSlot)");
            database.execSQL("INSERT INTO parking_sessions (parkingSpotId, openSlot) "
                    + "SELECT id, 1 FROM parking_spots WHERE active = 1");
        }
    };

    private static volatile ParkPinDatabase instance;

    public abstract ParkingDao parkingDao();

    public ParkingSessionDao parkingSessionDao() {
        return parkingDao();
    }

    public static ParkPinDatabase get(Context context) {
        if (instance == null) {
            synchronized (ParkPinDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                            ParkPinDatabase.class, "parkpin.db")
                            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4).build();
                }
            }
        }
        return instance;
    }
}
