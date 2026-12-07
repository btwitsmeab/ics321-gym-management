import java.util.List;
/** UI-facing data contract. Row arrays are DISPLAY values, not database tables. */
public interface GymData {
    List<String[]> rows(String page);
    List<String> registeredMembers(String className);
    List<String> subscriptionHistory(String memberName);
    List<String> trainerClasses(String trainerName);
    String enroll(String memberName, String className);
    String cancel(String memberName, String className);
}
