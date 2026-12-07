# Gym Management — ICS 321

Completed JDBC implementation of the supplied JavaFX prototype. The original
`GymManagementApp.java`, `GymData.java`, `MockGymData.java`, and `gym.css` are preserved.

## Windows setup

Prerequisites: JDK 21 and MySQL 8.4 (or MySQL 8.0.16+). The `lib` folder includes
JavaFX 21.0.2 Windows x64 and MySQL Connector/J 8.4.0. Set `JAVA_HOME` to your JDK
directory or put `java` and `javac` on PATH.

1. Start your MySQL server and open its command-line client as an administrator.
2. Create a NEW database and import the SQL files. Replace the source paths below
   with the extracted project folder; use forward slashes in MySQL paths.

```sql
CREATE DATABASE gym_project CHARACTER SET utf8mb4;
USE gym_project;
SOURCE C:/path/to/GymManagement/schema.sql;
SOURCE C:/path/to/GymManagement/seed.sql;
CREATE USER 'gym_app'@'localhost' IDENTIFIED BY 'choose-your-local-password';
GRANT SELECT, INSERT, UPDATE ON gym_project.* TO 'gym_app'@'localhost';
```

3. In PowerShell, from the project folder:

```powershell
$env:GYM_DB_URL = 'jdbc:mysql://localhost:3306/gym_project'
$env:GYM_DB_USER = 'gym_app'
$env:GYM_DB_PASSWORD = 'choose-your-local-password'
.\run.ps1
```

The sidebar must display **MYSQL MODE**. `run.ps1 -Mock` is the original in-memory
preview and does not prove database persistence. If local script execution policy
blocks `run.ps1`, use its documented `javac`/`java` commands directly; no system
policy change is needed.

SQL scripts create tables and seed data once; they do not drop existing data.
Do not rerun them on a populated database. Payments and subscriptions are seeded
through SQL because the supplied UI has no creation forms for them.

## zyBooks

Replace only `MySqlGymData.java` and `DatabaseConnection.java` with the completed
versions. Add `schema.sql` and `seed.sql`. In the lab MySQL client, select the
provided `zybooksdb` and source the two SQL files in an empty schema. The connection
defaults remain `localhost:3306`, database `zybooksdb`, user `root`, empty password,
matching the starter. No credentials are taken from a personal account.

Run `GymManagementApp` with the argument `--mysql` and ensure the environment's
JavaFX libraries and Connector/J are on its module path/classpath. The downloaded
`.envrc` selects the original Java 21 and MySQL 8.4 services. This delivery was
compiled and tested locally; the zyBooks copy was not replaced or submitted.

## Linux/macOS

Use JDK 21, OS-specific JavaFX 21 libraries, and Connector/J. Set `JAVAFX_LIB`,
`MYSQL_JAR`, and the three database environment variables, then `bash run.sh`.
The bundled JavaFX JARs contain Windows x64 native components, so use appropriate
JavaFX libraries on other operating systems.

## Verification

`TEST_RESULTS.txt` records 35 passing JDBC integration checks on MySQL 8.4.0 and
JDK 21. Tests include all six display contracts, joins, empty relationships,
invalid inputs, constraints, cancellation/history, persistence, and concurrent
enrollment into the final available seat. UI code compiles and the JavaFX process
launched; desktop tool access to javaw was denied, so a manual visual smoke test
is still required. Follow `DEMO_GUIDE.md`.

To rerun tests, create a fresh disposable database named `gym_project_test`, import
schema.sql and seed.sql, set GYM_DB_URL to that database, then:

```powershell
javac -cp build -d build IntegrationTest.java
java -cp 'build;lib/*' IntegrationTest
```

Run `run.ps1` once first to compile the main classes. The test changes only the
named test database and requires a user with CREATE/INSERT/UPDATE privileges
there. Create a fresh test schema before each run. The demo database is separate.

## Design notes

- Seven tables: member, trainer, gym_class, membership_plan, subscription, payment,
  enrollment. Entity relationships and attributes are in docs/Gym_ER.drawio.
- Names of members, trainers, and classes are unique because the fixed UI passes
  names rather than database IDs. This is a prototype constraint, not a general
  real-world rule about people's names.
- The UI shows the latest enrollment attempt for each member/class pair. Earlier
  cancelled attempts remain in the database. `audit_queries.sql` lists them.
- Subscription status is derived from dates and the cancellation flag. Expired
  subscriptions display Current Plan = None. Relative seed dates keep examples
  current on the day of setup.
- Enrollment requires an existing member and available seat, matching the mock;
  it does not require an active subscription or Premium plan.
- A generated unique key prevents duplicate active enrollments. Class capacity is
  enforced by the JDBC transaction, not by a cross-table CHECK. All writers must
  follow the same class-row lock protocol; direct SQL can bypass capacity checks.
- Overlapping subscription periods are not forbidden by the provided UI. If more
  than one subscription is current, the most recently started one is displayed.
- Currency is SAR; payments reference a subscription, not repeated member/plan
  text. Multiple payments per subscription are supported. Benefits is a single
  descriptive text field, not a separately managed benefit catalog.

## Included third-party libraries

MySQL Connector/J 8.4.0 and JavaFX 21.0.2 are unmodified Maven Central artifacts.
See THIRD_PARTY_NOTICES.md for their source locations and licensing references.
