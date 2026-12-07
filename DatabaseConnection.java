import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Defaults match zyBooks; environment variables support a separate local database. */
public final class DatabaseConnection {
    private DatabaseConnection() { }
    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null ? fallback : value;
    }
    public static Connection open() throws SQLException {
        return DriverManager.getConnection(
            env("GYM_DB_URL", "jdbc:mysql://localhost:3306/zybooksdb"),
            env("GYM_DB_USER", "root"), env("GYM_DB_PASSWORD", ""));
    }
}
