# 15-minute presentation and live demo

Before presenting: add both students' names/IDs to the report, review the design,
start MySQL, import a fresh demo schema, and launch `run.ps1`. Confirm MYSQL MODE.

1. **0:00–2:00 — Scope and requirements.** Explain the six UI pages and the
   distinction between display rows and normalized database tables.
2. **2:00–5:00 — Model.** Open docs/Gym_ER.drawio in draw.io. Explain the seven
   entities, member-to-class enrollment relationship, and subscription-to-payment
   relationship. Explain the prototype's unique-name limitation.
3. **5:00–7:00 — SQL design.** Show primary/foreign keys, CHECK constraints,
   the generated active-enrollment key, and the use of prepared statements.
4. **7:00–10:00 — Read operations.** Visit all six pages. In Classes, select Yoga
   and click View registered members (Ali and Reem). In Members select Ali and
   view both subscription periods. Select Sara in Trainers to view three classes.
   Show Omar's expired subscription and Zaid's missing subscription. Show Payments.
5. **10:00–13:00 — Write operations.** In Enrollments, enroll Zaid in Boxing.
   Repeat it to demonstrate duplicate rejection. Cancel Zaid's Boxing enrollment.
   Enroll again and show retained attempts with audit_queries.sql. Try enrolling
   Reem in Small Group Yoga, which is full. Confirm class counts refresh.
6. **13:00–14:00 — Persistence and concurrency.** Restart the app to show retained
   records. Show TEST_RESULTS.txt and explain why locking the class row protects
   the last available seat when two requests arrive together.
7. **14:00–15:00 — Limitations and conclusion.** The provided UI has no CRUD forms
   for members/plans/payments. The current implementation intentionally retains
   that UI. A future UI would use immutable IDs, not unique display names.

## Manual visual check still required

The desktop automation tool denied access to javaw during preparation. Verify all
six pages render, selection-required messages appear, each detail dialog opens,
enrollment/cancellation messages display, and counts update. The underlying JDBC
methods and SQL have already passed the automated integration tests.
