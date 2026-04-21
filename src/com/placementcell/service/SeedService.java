package com.placementcell.service;

import com.placementcell.database.Database;

/**
 * SeedService is intentionally empty.
 *
 * All sample data (students, companies, placement drives, applications)
 * is now embedded directly in database/schema.sql under SECTION 3.
 *
 * The schema runs DROP TABLE IF EXISTS before every CREATE TABLE, so the
 * tables are recreated with fresh seed data on every cold start.
 * No separate Java-side seeding is needed.
 *
 * The call site in Main.java (SeedService.seedDemoData(database)) is kept
 * as a no-op so no other files need to change.
 */
public final class SeedService {
    private SeedService() {
    }

    public static void seedDemoData(Database database) {
        // Seed data is now part of schema.sql — nothing to do here.
    }
}