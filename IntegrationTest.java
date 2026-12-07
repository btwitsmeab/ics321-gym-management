import java.sql.*;
import java.util.*;
import java.util.concurrent.*;

/** Run only against a freshly seeded disposable gym_project_test database. */
public class IntegrationTest {
    private static int checks;
    private static final MySqlGymData data = new MySqlGymData();
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
        checks++; System.out.println("PASS " + message);
    }
    private static void sql(String query) throws SQLException {
        try (Connection c = DatabaseConnection.open(); Statement s = c.createStatement()) { s.execute(query); }
    }
    private static int count(String query) throws SQLException {
        try (Connection c = DatabaseConnection.open(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(query)) {
            r.next(); return r.getInt(1);
        }
    }
    private static void rejected(String query, String message) throws SQLException {
        try { sql(query); throw new AssertionError(message); }
        catch (SQLException expected) { check(true, message); }
    }
    public static void main(String[] args) throws Exception {
        String url = System.getenv("GYM_DB_URL");
        if (url == null || !url.matches(".*[/]gym_project_test([?].*)?"))
            throw new IllegalStateException("Use a disposable database named gym_project_test.");
        String[] pages = {"Classes","Members","Trainers","Enrollments","Memberships","Payments"};
        int[] widths = {5,4,3,4,4,6};
        for (int i=0;i<pages.length;i++) {
            final int width=widths[i]; List<String[]> rows=data.rows(pages[i]);
            check(!rows.isEmpty() && rows.stream().allMatch(r -> r.length==width && Arrays.stream(r).noneMatch(Objects::isNull)), pages[i]+" display column contract");
        }
        check(data.registeredMembers("Yoga").equals(List.of("Ali Hassan","Reem Saleh")), "registered member join");
        check(!data.registeredMembers("Pilates").contains("Omar Fahad"), "cancelled members excluded");
        check(data.subscriptionHistory("Ali Hassan").size()==2, "subscription history retained");
        check(data.trainerClasses("Sara").size()==3, "one trainer has multiple classes");
        check(data.rows("Members").stream().anyMatch(r -> r[0].equals("Zaid Noor") && r[2].equals("None") && r[3].equals("None")), "member without subscription visible");
        check(data.rows("Members").stream().anyMatch(r -> r[0].equals("Omar Fahad") && r[2].equals("None") && r[3].equals("Expired")), "expired subscription is not current plan");
        check(data.rows("Classes").stream().anyMatch(r -> r[0].equals("Advanced Boxing") && r[4].equals("0")), "empty class retained by left join");
        check(data.enroll("Ali Hassan","Yoga").contains("already"), "duplicate enrollment rejected");
        check(data.enroll("Reem Saleh","Small Group Yoga").contains("full"), "full class rejected");
        check(data.enroll("Missing","Yoga").contains("Invalid"), "unknown member rejected");
        check(data.enroll("Ali Hassan","Missing").contains("Invalid"), "unknown class rejected");
        check(data.enroll(null,"Yoga").contains("Invalid"), "null input rejected");
        check(data.registeredMembers("Yoga' OR 1=1 -- ").isEmpty(), "query parameters resist SQL injection");
        check(data.enroll("Zaid Noor","Boxing").contains("successfully"), "new enrollment succeeds");
        check(new MySqlGymData().registeredMembers("Boxing").contains("Zaid Noor"), "enrollment persists across instances");
        check(data.cancel("Zaid Noor","Boxing").contains("retained"), "cancellation succeeds");
        check(data.cancel("Zaid Noor","Boxing").contains("already"), "repeated cancellation is harmless");
        check(data.enroll("Zaid Noor","Boxing").contains("successfully"), "reenrollment succeeds");
        check(count("SELECT COUNT(*) FROM enrollment WHERE member_id=5 AND class_id=3")==2, "reenrollment preserves earlier attempt");
        check(data.rows("Enrollments").stream().filter(r -> r[0].equals("Zaid Noor") && r[1].equals("Boxing")).count()==1, "UI shows only latest pair attempt");
        check(data.cancel("Zaid Noor","Boxing").contains("retained"), "latest enrollment cancels");
        rejected("INSERT INTO enrollment(member_id,class_id,enrolled_on,status) VALUES(1,1,CURRENT_DATE,'Confirmed')", "database unique active enrollment");
        rejected("INSERT INTO gym_class(name,trainer_id,weekday,start_time,capacity) VALUES('Bad',1,'Mon','10:00',0)", "positive capacity constraint");
        rejected("INSERT INTO payment(subscription_id,amount,paid_on,method) VALUES(1,-1,CURRENT_DATE,'Cash')", "positive payment constraint");
        rejected("INSERT INTO payment(subscription_id,amount,paid_on,method) VALUES(999,10,CURRENT_DATE,'Cash')", "payment foreign key constraint");
        rejected("INSERT INTO subscription(member_id,plan_id,start_date,end_date) VALUES(5,1,'2026-12-03','2026-12-02')", "subscription date constraint");
        sql("INSERT INTO member(name,email) VALUES('D''Angelo','angelo@example.com')");
        check(data.enroll("D'Angelo","Boxing").contains("successfully"), "apostrophe in member name works");
        sql("INSERT INTO gym_class(name,trainer_id,weekday,start_time,capacity) VALUES('Concurrent seat',1,'Sun','12:00',1)");
        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            CountDownLatch gate=new CountDownLatch(1);
            Future<String> a=pool.submit(() -> {gate.await();return data.enroll("Omar Fahad","Concurrent seat");});
            Future<String> b=pool.submit(() -> {gate.await();return data.enroll("Reem Saleh","Concurrent seat");});
            gate.countDown(); List<String> results=List.of(a.get(15,TimeUnit.SECONDS),b.get(15,TimeUnit.SECONDS));
            check(results.stream().filter(s -> s.contains("successfully")).count()==1 && results.stream().filter(s -> s.equals("This class is full.")).count()==1, "concurrent requests cannot oversubscribe last seat");
        }
        check(data.registeredMembers("Concurrent seat").size()==1, "concurrent seat count remains one");
        System.out.println("ALL " + checks + " CHECKS PASSED");
    }
}

