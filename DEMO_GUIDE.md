# 6-minute presentation and live demo

Before presenting: start MySQL, import a fresh demo schema (schema.sql then
seed.sql), and launch `run.ps1`. Confirm MYSQL MODE. Have Figure 1 of the report
(or docs/Gym_ER.drawio) and audit_queries.sql open in other windows so no time is
spent searching.

1. **0:00–0:45 — Scope.** The app has six pages backed by seven normalized
   tables. The pages show joined display rows; the tables store each fact once.
2. **0:45–1:45 — Model.** Show Figure 1. Seven entities, all relationships
   one-to-many (crow's foot). Enrollment and Subscription resolve the
   Member–Class and Member–Plan many-to-many relationships. R = required,
   U = unique; names are unique because the UI identifies rows by name.
3. **1:45–2:30 — SQL design.** Primary/foreign keys, CHECK constraints, the
   generated active-enrollment key that blocks duplicate confirmed enrollments,
   and prepared statements for every query.
4. **2:30–3:45 — Read operations.** Classes: select Yoga → View registered
   members (Ali and Reem). Members: point out Omar's expired and Zaid's missing
   subscription; select Ali → both subscription periods. Trainers: select Sara →
   three classes.
5. **3:45–5:15 — Write operations.** Enrollments: enroll Zaid in Boxing, repeat
   it to show the duplicate rejection, then cancel it. Enroll Reem in Small Group
   Yoga to show the class-full rejection. Point out that class counts refresh.
6. **5:15–5:45 — Concurrency and tests.** Enrollment locks the class row
   (`SELECT … FOR UPDATE`) inside one transaction, so two requests for the last
   seat cannot both succeed. TEST_RESULTS.txt: all 35 integration tests pass.
7. **5:45–6:00 — Conclusion.** The provided UI has no forms to add members,
   plans or payments, so those are seeded; a future UI would use IDs instead of
   unique names.

If time is short, skip the Trainers step in 4 and the duplicate retry in 5.

## Manual visual check still required

The desktop automation tool denied access to javaw during preparation. Verify all
six pages render, selection-required messages appear, each detail dialog opens,
enrollment/cancellation messages display, and counts update. The underlying JDBC
methods and SQL have already passed the automated integration tests.
