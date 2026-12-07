import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** JDBC implementation for the unmodified instructor-supplied GymData contract. */
public class MySqlGymData implements GymData {
    private static final String SUB_STATUS = "CASE WHEN s.cancelled = 1 THEN 'Cancelled' "
        + "WHEN CURRENT_DATE < s.start_date THEN 'Upcoming' WHEN CURRENT_DATE > s.end_date "
        + "THEN 'Expired' ELSE 'Active' END";

    private List<String[]> query(String sql, String... values) {
        try (Connection c = DatabaseConnection.open(); PreparedStatement p = c.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) p.setString(i + 1, values[i]);
            try (ResultSet r = p.executeQuery()) {
                List<String[]> rows = new ArrayList<>();
                int columns = r.getMetaData().getColumnCount();
                while (r.next()) {
                    String[] row = new String[columns];
                    for (int i = 0; i < columns; i++) row[i] = r.getString(i + 1);
                    rows.add(row);
                }
                return rows;
            }
        } catch (SQLException ex) { throw failure(ex); }
    }

    @Override public List<String[]> rows(String page) {
        String sql = switch (page) {
            case "Classes" -> """
                SELECT c.name, t.name, CONCAT(c.weekday, ' ', TIME_FORMAT(c.start_time, '%H:%i')),
                       c.capacity, COUNT(e.enrollment_id)
                FROM gym_class c JOIN trainer t ON t.trainer_id = c.trainer_id
                LEFT JOIN enrollment e ON e.class_id = c.class_id AND e.status = 'Confirmed'
                GROUP BY c.class_id, c.name, t.name, c.weekday, c.start_time, c.capacity
                ORDER BY c.class_id
                """;
            case "Members" -> """
                SELECT m.name, m.email,
                       CASE WHEN s.cancelled = 0 AND CURRENT_DATE BETWEEN s.start_date AND s.end_date
                            THEN p.name ELSE 'None' END,
                """ + "CASE WHEN s.subscription_id IS NULL THEN 'None' ELSE " + SUB_STATUS + " END " + """
                FROM member m
                LEFT JOIN subscription s ON s.subscription_id = (
                    SELECT s2.subscription_id FROM subscription s2 WHERE s2.member_id = m.member_id
                    ORDER BY (s2.cancelled = 0 AND CURRENT_DATE BETWEEN s2.start_date AND s2.end_date) DESC,
                             s2.start_date DESC, s2.subscription_id DESC LIMIT 1)
                LEFT JOIN membership_plan p ON p.plan_id = s.plan_id ORDER BY m.member_id
                """;
            case "Trainers" -> "SELECT name, specialty, contact FROM trainer ORDER BY trainer_id";
            // cancel() accepts a member/class pair, not an enrollment ID: show the latest attempt.
            case "Enrollments" -> """
                SELECT m.name, c.name, e.enrolled_on, e.status
                FROM enrollment e JOIN member m ON m.member_id = e.member_id
                JOIN gym_class c ON c.class_id = e.class_id
                WHERE NOT EXISTS (SELECT 1 FROM enrollment newer
                    WHERE newer.member_id = e.member_id AND newer.class_id = e.class_id
                      AND newer.enrollment_id > e.enrollment_id)
                ORDER BY e.enrollment_id
                """;
            case "Memberships" -> """
                SELECT name, CONCAT(duration_months, IF(duration_months = 1, ' month', ' months')),
                       price, benefits FROM membership_plan ORDER BY plan_id
                """;
            case "Payments" -> """
                SELECT m.name, p.name, s.start_date, pay.amount, pay.paid_on, pay.method
                FROM payment pay JOIN subscription s ON s.subscription_id = pay.subscription_id
                JOIN member m ON m.member_id = s.member_id
                JOIN membership_plan p ON p.plan_id = s.plan_id ORDER BY pay.payment_id
                """;
            default -> throw new IllegalArgumentException("Unknown page: " + page);
        };
        return query(sql);
    }

    private List<String> lines(String sql, String value) {
        return query(sql, value).stream().map(row -> row[0]).toList();
    }
    @Override public List<String> registeredMembers(String className) {
        return lines("""
            SELECT m.name FROM enrollment e JOIN member m ON m.member_id = e.member_id
            JOIN gym_class c ON c.class_id = e.class_id
            WHERE c.name = ? AND e.status = 'Confirmed' ORDER BY m.name
            """, className);
    }
    @Override public List<String> subscriptionHistory(String memberName) {
        return lines("SELECT CONCAT(p.name, ' | ', s.start_date, ' to ', s.end_date, ' | ', "
            + SUB_STATUS + ") FROM subscription s JOIN membership_plan p ON p.plan_id = s.plan_id "
            + "JOIN member m ON m.member_id = s.member_id WHERE m.name = ? "
            + "ORDER BY s.start_date, s.subscription_id", memberName);
    }
    @Override public List<String> trainerClasses(String trainerName) {
        return lines("""
            SELECT CONCAT(c.name, ' (', c.weekday, ' ', TIME_FORMAT(c.start_time, '%H:%i'), ')')
            FROM gym_class c JOIN trainer t ON t.trainer_id = c.trainer_id
            WHERE t.name = ? ORDER BY c.class_id
            """, trainerName);
    }

    private static Long memberId(Connection c, String name) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("SELECT member_id FROM member WHERE name = ?")) {
            p.setString(1, name);
            try (ResultSet r = p.executeQuery()) { return r.next() ? r.getLong(1) : null; }
        }
    }
    @Override public String enroll(String memberName, String className) {
        return changeEnrollment(memberName, className, false);
    }
    @Override public String cancel(String memberName, String className) {
        return changeEnrollment(memberName, className, true);
    }
    private String changeEnrollment(String memberName, String className, boolean cancel) {
        if (memberName == null || className == null) return "Invalid member or class.";
        try (Connection c = DatabaseConnection.open()) {
            // All writers lock the same class row; READ COMMITTED sees preceding commits.
            c.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            c.setAutoCommit(false);
            try {
                long classId; int capacity;
                try (PreparedStatement p = c.prepareStatement(
                        "SELECT class_id, capacity FROM gym_class WHERE name = ? FOR UPDATE")) {
                    p.setString(1, className);
                    try (ResultSet r = p.executeQuery()) {
                        if (!r.next()) { c.rollback(); return "Invalid member or class."; }
                        classId = r.getLong(1); capacity = r.getInt(2);
                    }
                }
                Long memberId = memberId(c, memberName);
                if (memberId == null) { c.rollback(); return "Invalid member or class."; }
                if (cancel) {
                    try (PreparedStatement p = c.prepareStatement("""
                            UPDATE enrollment SET status = 'Cancelled', cancelled_on = CURRENT_DATE
                            WHERE member_id = ? AND class_id = ? AND status = 'Confirmed'
                            """)) {
                        p.setLong(1, memberId); p.setLong(2, classId);
                        int changed = p.executeUpdate(); c.commit();
                        return changed == 0 ? "This enrollment is already cancelled or was not found."
                            : "Enrollment cancelled. History has been retained.";
                    }
                }
                try (PreparedStatement p = c.prepareStatement("""
                        SELECT COUNT(*), COALESCE(SUM(member_id = ?), 0) FROM enrollment
                        WHERE class_id = ? AND status = 'Confirmed'
                        """)) {
                    p.setLong(1, memberId); p.setLong(2, classId);
                    try (ResultSet r = p.executeQuery()) {
                        r.next();
                        if (r.getInt(2) > 0) { c.rollback(); return "This member is already enrolled in this class."; }
                        if (r.getInt(1) >= capacity) { c.rollback(); return "This class is full."; }
                    }
                }
                try (PreparedStatement p = c.prepareStatement("""
                        INSERT INTO enrollment(member_id, class_id, enrolled_on, status)
                        VALUES (?, ?, CURRENT_DATE, 'Confirmed')
                        """)) {
                    p.setLong(1, memberId); p.setLong(2, classId); p.executeUpdate();
                }
                c.commit(); return "Enrollment added successfully.";
            } catch (SQLException ex) { c.rollback(); throw ex; }
        } catch (SQLException ex) { throw failure(ex); }
    }
    private static IllegalStateException failure(SQLException ex) {
        return new IllegalStateException("Database operation failed (SQL state " + ex.getSQLState()
            + "). Check database setup and connection settings.", ex);
    }
}
