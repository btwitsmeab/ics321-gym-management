import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MockGymData implements GymData {
    private final List<String[]> classes = new ArrayList<>();
    private final List<String[]> members = new ArrayList<>();
    private final List<String[]> trainers = new ArrayList<>();
    private final List<String[]> enrollments = new ArrayList<>();
    private final List<String[]> plans = new ArrayList<>();
    private final List<String[]> subscriptions = new ArrayList<>();
    private final List<String[]> payments = new ArrayList<>();

    private void seedDemoData() {
        Collections.addAll(this.members, new String[][]{{"Ali Hassan", "ali@example.com"}, {"Reem Saleh", "reem@example.com"}, {"Omar Fahad", "omar@example.com"}, {"Lina Ahmed", "lina@example.com"}});
        Collections.addAll(this.trainers, new String[][]{{"Sara", "Yoga", "sara@gym.example"}, {"Nora", "Pilates", "nora@gym.example"}, {"Ahmed", "Boxing", "ahmed@gym.example"}});
        Collections.addAll(this.classes, new String[][]{{"Yoga", "Sara", "Mon 17:00", "20"}, {"Pilates", "Nora", "Tue 18:00", "15"}, {"Boxing", "Ahmed", "Wed 19:00", "12"}, {"Morning Yoga", "Sara", "Thu 08:00", "18"}, {"Advanced Boxing", "Ahmed", "Fri 17:00", "10"}});
        Collections.addAll(this.enrollments, new String[][]{{"Ali Hassan", "Yoga", "2026-10-12", "Confirmed"}, {"Ali Hassan", "Boxing", "2026-10-15", "Confirmed"}, {"Reem Saleh", "Yoga", "2026-10-13", "Confirmed"}, {"Lina Ahmed", "Pilates", "2026-10-17", "Confirmed"}, {"Reem Saleh", "Morning Yoga", "2026-10-19", "Confirmed"}});
        Collections.addAll(this.plans, new String[][]{{"Basic", "1 month", "150", "Gym access"}, {"Premium", "1 month", "260", "Gym + classes"}, {"Student", "1 month", "110", "Discounted access"}});
        Collections.addAll(this.subscriptions, new String[][]{{"Ali Hassan", "Basic", "2026-09-01", "2026-09-30", "Expired"}, {"Ali Hassan", "Premium", "2026-10-01", "2026-10-31", "Active"}, {"Reem Saleh", "Basic", "2026-10-02", "2026-11-01", "Active"}, {"Omar Fahad", "Student", "2026-09-01", "2026-09-30", "Expired"}, {"Lina Ahmed", "Premium", "2026-10-03", "2026-11-02", "Active"}});
        Collections.addAll(this.payments, new String[][]{{"Ali Hassan", "Premium", "2026-10-01", "260", "2026-10-01", "Card"}, {"Reem Saleh", "Basic", "2026-10-02", "150", "2026-10-02", "Cash"}, {"Lina Ahmed", "Premium", "2026-10-03", "260", "2026-10-03", "Card"}});
    }

    private List<String[]> copy(List<String[]> var1) {
        ArrayList<String[]> var2 = new ArrayList<>();

        for(String[] var4 : var1) {
            var2.add((String[])var4.clone());
        }

        return var2;
    }

    private List<String[]> named(String var1) {
        switch (var1) {
            case "Trainers":
                return this.copy(this.trainers);
            case "Enrollments":
                return this.copy(this.enrollments);
            case "Memberships":
                return this.copy(this.plans);
            case "Payments":
                return this.copy(this.payments);
            case "Classes":
                ArrayList<String[]> var11 = new ArrayList<>();

                for(String[] var13 : this.classes) {
                    int var14 = 0;

                    for(String[] var16 : this.enrollments) {
                        if (var16[1].equals(var13[0]) && var16[3].equals("Confirmed")) {
                            ++var14;
                        }
                    }

                    var11.add(new String[]{var13[0], var13[1], var13[2], var13[3], String.valueOf(var14)});
                }

                return var11;
            case "Members":
                ArrayList<String[]> var4 = new ArrayList<>();

                for(String[] var6 : this.members) {
                    String var7 = "None";
                    String var8 = "None";

                    for(String[] var10 : this.subscriptions) {
                        if (var10[0].equals(var6[0])) {
                            var7 = var10[1];
                            var8 = var10[4];
                        }
                    }

                    var4.add(new String[]{var6[0], var6[1], var7, var8});
                }

                return var4;
            default:
                throw new IllegalArgumentException("Unknown page: " + var1);
        }
    }

    public MockGymData() {
        this.seedDemoData();
    }

    public List<String[]> rows(String var1) {
        return this.named(var1);
    }

    public List<String> registeredMembers(String var1) {
        ArrayList<String> var2 = new ArrayList<>();

        for(String[] var4 : this.enrollments) {
            if (var4[1].equals(var1) && var4[3].equals("Confirmed")) {
                var2.add(var4[0]);
            }
        }

        return var2;
    }

    public List<String> subscriptionHistory(String var1) {
        ArrayList<String> var2 = new ArrayList<>();

        for(String[] var4 : this.subscriptions) {
            if (var4[0].equals(var1)) {
                var2.add(var4[1] + " | " + var4[2] + " to " + var4[3] + " | " + var4[4]);
            }
        }

        return var2;
    }

    public List<String> trainerClasses(String var1) {
        ArrayList<String> var2 = new ArrayList<>();

        for(String[] var4 : this.classes) {
            if (var4[1].equals(var1)) {
                var2.add(var4[0] + " (" + var4[2] + ")");
            }
        }

        return var2;
    }

    public String enroll(String var1, String var2) {
        for(String[] var4 : this.enrollments) {
            if (var4[0].equals(var1) && var4[1].equals(var2) && var4[3].equals("Confirmed")) {
                return "This member is already enrolled in this class.";
            }
        }

        int var7 = -1;
        int var8 = 0;

        for(String[] var6 : this.classes) {
            if (var6[0].equals(var2)) {
                var7 = Integer.parseInt(var6[3]);
            }
        }

        if (var7 >= 0 && !this.members.stream().noneMatch((var1x) -> var1x[0].equals(var1))) {
            for(String[] var10 : this.enrollments) {
                if (var10[1].equals(var2) && var10[3].equals("Confirmed")) {
                    ++var8;
                }
            }

            if (var8 >= var7) {
                return "This class is full.";
            } else {
                this.enrollments.add(new String[]{var1, var2, LocalDate.now().toString(), "Confirmed"});
                return "Enrollment added to the mock session.";
            }
        } else {
            return "Invalid member or class.";
        }
    }

    public String cancel(String var1, String var2) {
        for(String[] var4 : this.enrollments) {
            if (var4[0].equals(var1) && var4[1].equals(var2) && var4[3].equals("Confirmed")) {
                var4[3] = "Cancelled";
                return "Enrollment cancelled in the mock session.";
            }
        }

        return "This enrollment is already cancelled or was not found.";
    }
}
