# Phase 2 Changes

This document explains the changes made to bring the Lost and Found project in
line with `DBMS Project (Phase 2 Requirements).pdf`.

## Summary

The original project had a working Hibernate/JPA model, PostgreSQL connection,
and a seeding program that inserted two rows into each table. It was missing
several required Phase 2 database objects, the optional Flyway migrations, and
the optional Java update/delete operations.

The changes below add or fix those missing parts while keeping the existing
schema and entity design unchanged.

## Requirement Coverage

| Phase 2 requirement | Status | Where |
|---|---|---|
| Java Maven application connected to PostgreSQL | Existing, verified | `pom.xml`, `persistence.xml` |
| Hibernate automatically creates tables | Existing, kept | `hibernate.hbm2ddl.auto=update` |
| Seed at least two records per table | Existing, improved | `Lost_and_found_db.java` |
| View for complex joins | Added | `claim_details` in `lost_and_found.sql` |
| Materialized view for aggregation | Added | `item_claim_summary` |
| PL/pgSQL function returning a value | Added | `user_claim_count(...)` |
| PL/pgSQL stored procedure | Added | `approve_claim(...)` |
| At least one index | Added | Four lookup indexes |
| Bonus: Flyway migrations | Added | `pom.xml`, `DatabaseMigrator.java`, migration scripts |
| Bonus: Update/delete using `EntityManager` | Added | `UpdateDeleteOperations.java` |

## Java Entity Changes

### `Item.java`

- Added `@JdbcTypeCode(SqlTypes.ARRAY)` to the `color` field so Hibernate maps
  `String[]` to the PostgreSQL `VARCHAR(30)[]` column correctly.
- Added `@ColumnDefault("'open'")` to `status` so the Hibernate-generated schema
  matches the SQL schema.

### `Claim.java`

- Added `@ColumnDefault("CURRENT_DATE")` to `claimDate`.
- Added `@ColumnDefault("'pending'")` to `status`.

These defaults now match the PostgreSQL `DEFAULT` definitions in
`lost_and_found.sql`.

### `Report.java`

- Added `@ColumnDefault("CURRENT_DATE")` to `reportDate`.
- Added `getReportType()` and `setReportType(...)` convenience methods for the
  `reportType` field stored in the embedded `ReportId`.

### `Lost_and_found_db.java`

- Kept the original seeding data and the two-records-per-table guarantee.
- Wrapped seeding in explicit transaction handling with rollback on failure.
- Added a row-count summary after seeding.
- Added `refreshItemClaimSummary(EntityManager)`, which refreshes the
  `item_claim_summary` materialized view after data is inserted.
- The refresh is skipped when the materialized view has not been deployed, so
  the program still works with a database created only by Hibernate.

## Database Object Changes

### `lost_and_found.sql`

The script was updated to be safe to run more than once by using
`CREATE TABLE IF NOT EXISTS` and `CREATE OR REPLACE` where applicable.

It now includes:

1. **`claim_details` view**
   - Joins `claim`, `users`, `item`, and `location`.
   - Provides a single row per claim with claimant details, item details, and
     the delivery location.
   - Satisfies the "view for simplifying complex joins" requirement.

2. **`item_claim_summary` materialized view**
   - Aggregates claims per item.
   - Counts total, pending, approved, and rejected claims.
   - Satisfies the "materialized view for aggregating reporting data"
     requirement.

3. **`user_claim_count(p_user_id INT)` function**
   - Returns the number of claims submitted by a user.
   - Satisfies the "function returning a value" requirement.

4. **`approve_claim(p_claim_id INT)` procedure**
   - Sets an existing claim's status to `approved`.
   - Raises an exception when the claim does not exist.
   - Satisfies the "stored procedure" requirement.

5. **Indexes**
   - `idx_claim_user_id`
   - `idx_claim_item_id`
   - `idx_report_item_id`
   - `idx_item_status`
   - `ux_item_claim_summary_item_id` (unique index required for refreshing the
     materialized view efficiently)

6. **Materialized view refresh**
   - `REFRESH MATERIALIZED VIEW item_claim_summary;` is executed at the end of
     the script so the reporting data is current after the script runs.

## Flyway Migration Changes

### `pom.xml`

Added:

- `flyway-core`
- `flyway-database-postgresql`
- `flyway-maven-plugin`

The plugin reads the existing database URL/user/password properties:

```xml
<db.url>jdbc:postgresql://localhost:5432/lost_and_found_db</db.url>
<db.user>postgres</db.user>
<db.password>Ghada862007</db.password>
```

The migration location is:

```text
src/main/resources/db/migration
```

### `src/main/resources/db/migration/V1__initial_schema.sql`

Creates the complete base schema:

- `users`
- `location`
- `item`
- `report`
- `claim`
- `user_age` view

The script uses `IF NOT EXISTS` / `CREATE OR REPLACE` so it is safe when
Hibernate has already generated the tables.

### `src/main/resources/db/migration/V2__advanced_objects.sql`

Deploys the Phase 2 database objects:

- `claim_details` view
- `item_claim_summary` materialized view
- Supporting unique index
- `user_claim_count` function
- `approve_claim` procedure
- Lookup indexes

### `DatabaseMigrator.java`

Added a Java entry point for Flyway:

```bash
java -cp ... com.team84.lost_and_found_db.DatabaseMigrator
```

It supports environment-variable overrides:

- `DB_URL`
- `DB_USER`
- `DB_PASSWORD`

It also supports matching system properties. Flyway is configured with
`baselineOnMigrate=true` and `baselineVersion=0`, so the migrations can be
applied to an existing Hibernate-created schema as well as to an empty
database.

The Maven plugin can also be used directly:

```bash
mvn flyway:migrate
```

## Bonus Task 2: Update and Delete Operations

### `UpdateDeleteOperations.java`

Added a class with two `EntityManager` operations:

```java
updateClaimStatus(EntityManager em, int claimId, String newStatus)
deleteClaim(EntityManager em, int claimId)
```

Both methods handle their own transactions and roll back on failure. The
update method validates status values against `pending`, `approved`, and
`rejected`.

Command-line usage:

```bash
# Update a claim
java -cp ... com.team84.lost_and_found_db.UpdateDeleteOperations update 1 approved

# Delete a claim
java -cp ... com.team84.lost_and_found_db.UpdateDeleteOperations delete 2
```

## Verification Performed

The project was tested against a temporary PostgreSQL 18 instance.

Verified:

- `mvn clean package` completes successfully.
- `lost_and_found.sql` runs without errors.
- Flyway applies both migrations on a fresh database.
- Flyway also applies the migrations to a database already created by
  Hibernate.
- Hibernate creates the tables and seeds two rows in each table.
- The `claim_details` view returns joined claim data.
- `item_claim_summary` returns aggregated claim counts.
- `user_claim_count(...)` returns the expected count.
- `CALL approve_claim(...)` updates the claim status.
- The indexes are created.
- `UpdateDeleteOperations` successfully updates and deletes claims.
- The materialized view refreshes after seeding when it exists.

## How to Run

1. Create the PostgreSQL database:

```sql
CREATE DATABASE lost_and_found_db;
```

2. Adjust the credentials in:

```text
src/main/resources/META-INF/persistence.xml
```

and, if using the Maven Flyway plugin, the `db.*` properties in `pom.xml`.

3. Build the project and generate a runtime classpath file:

```bash
mvn clean package
mvn -q dependency:build-classpath -Dmdep.outputFile=classpath.txt
```

4. Run the seeding application:

```bash
java -cp "target/classes:$(cat classpath.txt)" \
  com.team84.lost_and_found_db.Lost_and_found_db
```

Or run `Lost_and_found_db` from NetBeans.

5. Apply the Phase 2 database objects with either:

```bash
mvn flyway:migrate
```

or run the existing SQL script:

```bash
psql -U postgres -d lost_and_found_db -f lost_and_found.sql
```

6. Test the bonus update/delete operations:

```bash
java -cp "target/classes:$(cat classpath.txt)" \
  com.team84.lost_and_found_db.UpdateDeleteOperations update 1 approved

java -cp "target/classes:$(cat classpath.txt)" \
  com.team84.lost_and_found_db.UpdateDeleteOperations delete 2
```

## Notes

- The existing `target/` directory is build output. Run `mvn clean package`
  before using compiled classes or the JAR.
- The deliverables that still require manual work are the cover page PDF,
  pgAdmin screenshots for tables, seeded data, database objects, migrations,
  and the final ZIP submission.
- The database credentials are currently the pre-existing hardcoded values from
  the original project. Update them for your local PostgreSQL installation.
