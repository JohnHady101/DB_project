package com.team84.lost_and_found_db;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.output.MigrateResult;

/**
 * Applies the versioned migrations in {@code src/main/resources/db/migration}.
 * Connection settings can be overridden with the DB_URL, DB_USER and
 * DB_PASSWORD environment variables (or with matching system properties).
 */
public final class DatabaseMigrator {

    private static final String DEFAULT_URL = "jdbc:postgresql://localhost:5432/lost_and_found_db";
    private static final String DEFAULT_USER = "postgres";
    private static final String DEFAULT_PASSWORD = "Ghada862007";

    private DatabaseMigrator() {
    }

    public static void main(String[] args) {
        migrate();
    }

    public static void migrate() {
        Flyway flyway = Flyway.configure()
                .dataSource(
                        setting("DB_URL", DEFAULT_URL),
                        setting("DB_USER", DEFAULT_USER),
                        setting("DB_PASSWORD", DEFAULT_PASSWORD))
                .locations("classpath:db/migration")
                .baselineOnMigrate(true)
                .baselineVersion("0")
                .cleanDisabled(true)
                .load();

        MigrateResult result = flyway.migrate();
        System.out.printf("Flyway applied %d migration(s); schema version: %s%n",
                result.migrationsExecuted, result.targetSchemaVersion);
    }

    private static String setting(String name, String fallback) {
        String value = System.getProperty(name);
        if (value == null || value.isBlank()) {
            value = System.getenv(name);
        }
        return (value == null || value.isBlank()) ? fallback : value;
    }
}
