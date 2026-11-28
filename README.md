# School Event Registration System

Java console application (N-Tier OOP) with SQLite persistence, role-based access control and system-wide audit logging.

## Package structure (N-Tier)

| Package | Purpose |
|---|---|
| `com.scc.model` | Plain data classes (records / enum): `User`, `Event`, `Registration`, `ActivityLog`, `EventReportRow`, `RegisterResult`, `StatusResult` |
| `com.scc.dao` | All SQL lives here (PreparedStatement only): `DatabaseConnection`, `DatabaseInitializer`, `UserDao`, `EventDao`, `RegistrationDao`, `ActivityLogDao`, `ReportDao` |
| `com.scc.ui` | Console menus, forms and views. **No SQL in this package.** |
| `com.scc.util` | Shared helpers: `PasswordHasher` (PBKDF2), `Permissions` (role guard), `ReportExporter` (CSV) |

## Database (event_registration.db)

Tables: `users`, `events`, `registrations`, `activity_logs` (full definition in `schema.sql`).
Created automatically at startup by `DatabaseInitializer.initializeDatabase()`.

## Roles

* **ADMIN** - manage users (approve, create, update role/status, reset password), manage events, view reports and audit logs.
* **STAFF** - approve / reject / update registrations, view participant lists.
* **STUDENT** - browse events, register, cancel own pending registration, edit own profile.

New accounts are `PENDING` until an admin approves them (status becomes `ACTIVE`). Default admin on first run: `admin` / `admin123` (change it after the first login).

## Audit logging

`ActivityLogDao.logAction(...)` records logins, logouts, registrations, account approvals / updates, event changes and registration status changes into `activity_logs`. Admins can view all logs or filter them (by User ID, username, event, registration, action keyword).

## Run

Requires JDK 21+ and Maven (the sqlite-jdbc dependency is in `pom.xml`).

```
mvn compile exec:java -Dexec.mainClass=com.scc.Main
```
or run `com.scc.Main` from your IDE.

## Changes in this version (compliance update)

* Added the missing `util/` package (`PasswordHasher`, `Permissions`, `ReportExporter` moved out of `dao/` and `ui/`).
* `DatabaseInitializer.initialize()` renamed to `initializeDatabase()`; schema creation now runs through `PreparedStatement`.
* Every remaining `Statement` in the DAO layer was replaced by `PreparedStatement`.
* `TablePrinter` now prints table lines with `printf`.
* Added `schema.sql` and this `README.md`.
