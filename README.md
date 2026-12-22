# EcoTrack
Java 21, Spring Boot 3.3, Thymeleaf, Spring Data JPA, Spring Security, MySQL 8.

## Setup
1. Install JDK 21, Maven 3.9+, MySQL 8.
2. Create DB user: `CREATE USER 'ecotrack'@'localhost' IDENTIFIED BY 'yourpass'; GRANT ALL ON ecotrack.* TO 'ecotrack'@'localhost';`
3. Set env vars: `DB_USERNAME`, `DB_PASSWORD` (optional: `DB_URL`, `SERVER_PORT`, `ECOTRACK_OVERFLOW_THRESHOLD`).
4. Run: `mvn spring-boot:run` then open http://localhost:8080


---

# Full application (Phase 2)

**Status: written but NOT compiled or tested.** The environment used to generate this code had no Maven, no network and no `javac`, so `mvn test` has never been run on it. Run the commands below, and fix/report any compile or test failure.

## Setup
1. JDK 21+ (JDK 23 works with the Java 21 target) and Maven 3.9+.
2. MySQL 8: 
   ```sql
   CREATE DATABASE ecotrack CHARACTER SET utf8mb4;
   CREATE USER 'ecotrack'@'localhost' IDENTIFIED BY 'change_me';
   GRANT ALL ON ecotrack.* TO 'ecotrack'@'localhost';
   ```
3. Set the environment variables from `.env.example` (at minimum `DB_PASSWORD`).
4. Verify and run:
   ```
   mvn clean test        # uses H2, no MySQL needed
   mvn spring-boot:run
   ```
5. Open http://localhost:8080

## Development logins (seeded when the DB is empty; password `EcoTrack@123`)
| Role | Username |
|---|---|
| Administrator | `admin` |
| Supervisor | `supervisor` |
| Regulator | `regulator` |
| Facility operator | `operator` |
| Collection crew | `crew1` (Saddar), `crew2` |
| Citizen | `citizen1`, `citizen2` (or register) |

## Modules
- **Bin monitoring and pickups:** bins by zone with coordinates and 0-100% fill; citizen reports; crew inspections; geolocation with manual fallback; automatic task at the overflow threshold (default 80%, editable in Manage System); overdue detection (default 48 h).
- **Routes and dispatch:** vehicles, capacity checks, crew assignment, nearest-neighbour stop ordering (a heuristic, not a global optimum), Leaflet/OpenStreetMap map with an offline-safe ordered list, pickup confirmation and weights.
- **Classification and verification:** seven `WasteCategory` values, segregation guide, crew classification, facility verification, weight/category discrepancy flags (10% tolerance), zone mismatch report.
- **Recycling ledger:** `REPORTED -> SCHEDULED -> COLLECTED -> SORTED -> RECYCLED/DISPOSED`, validated transitions, append-only `LedgerEvent` (`@Immutable`, repository has no update/delete). Recycling rate = verified recycled kg / verified kg of batches with a final outcome; unverified material is never counted.
- **Disposal and analytics:** sites with capacity, vehicle intake records, capacity alerts (default 90%), dashboards for administrator/supervisor/regulator, CSV exports at `/reports/{ledger|recycling|disposal|requests|batches}.csv`.

## Known limitations
- Entities use public fields (kept short for the project); Thymeleaf and Hibernate field access are used.
- One driver per route (no separate crew list). Skipped stops return to the pending queue.
- Audit history = the ledger; admin configuration changes are not separately audit-logged.
- Residue left after recycling is not automatically routed to a disposal site.
- Dashboard figures are computed in Java from repository results (fine for demo volumes, not for large data).
- Pre-existing fix: `pom.xml` had `<n>EcoTrack</n>`; changed to `<name>`.
