-- Read-only SQLite schema snapshot from dedicated QA APK test
-- Source user_version = 4
CREATE TABLE parking_sessions (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, parkingSpotId INTEGER NOT NULL, startedAt INTEGER, endedAt INTEGER, endReason TEXT, openSlot INTEGER, FOREIGN KEY(parkingSpotId) REFERENCES parking_spots(id) ON UPDATE NO ACTION ON DELETE CASCADE);
CREATE TABLE `parking_spots` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `placeName` TEXT NOT NULL, `floor` TEXT NOT NULL, `zone` TEXT NOT NULL, `columnLabel` TEXT NOT NULL, `note` TEXT NOT NULL, `active` INTEGER NOT NULL, `latitude` REAL, `longitude` REAL, `accuracyMeters` REAL, `locationCapturedAt` INTEGER, `photoPath` TEXT, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL);
CREATE UNIQUE INDEX index_parking_sessions_openSlot ON parking_sessions(openSlot);
CREATE INDEX index_parking_sessions_parkingSpotId ON parking_sessions(parkingSpotId);
CREATE INDEX `index_parking_spots_active` ON `parking_spots` (`active`);
