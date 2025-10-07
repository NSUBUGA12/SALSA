package salsa;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    // Absolute path to your Access database file
    private static final String DB_PATH = "C:/Users/M/Desktop/VU_Exhibition.accdb";
    private static final String URL = "jdbc:ucanaccess://" + DB_PATH;

    public static Connection connect() throws SQLException {
        // Ensure UCanAccess and its dependency JARs are added to the project classpath
        return DriverManager.getConnection(URL);
    }

    // Quick test method — run this class alone to check your connection
    public static void main(String[] args) {
        try (Connection conn = connect()) {
            System.out.println("✅ Connected successfully to Access DB at: " + DB_PATH);
        } catch (SQLException e) {
            System.out.println("❌ Connection failed! Please check:");
            System.out.println("1️⃣ UCanAccess JARs are added in Libraries.");
            System.out.println("2️⃣ The database path exists: " + DB_PATH);
            e.printStackTrace();
        }
    }
}
