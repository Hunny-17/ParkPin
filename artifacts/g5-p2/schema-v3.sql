-- Read-only SQLite schema snapshot from dedicated QA APK test
-- Source user_version = 3
CREATE TABLE `parking_spots` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `placeName` TEXT NOT NULL, `floor` TEXT NOT NULL, `zone` TEXT NOT NULL, `columnLabel` TEXT NOT NULL, `note` TEXT NOT NULL, `active` INTEGER NOT NULL, `latitude` REAL, `longitude` REAL, `accuracyMeters` REAL, `locationCapturedAt` INTEGER, `photoPath` TEXT, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL);
CREATE INDEX `index_parking_spots_active` ON `parking_spots` (`active`);
