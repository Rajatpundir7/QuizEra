import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection1 {
    // In DatabaseConnection.java
        private static final String URL =  "jdbc:mysql://localhost:3306/quiz_db?" +
            "useSSL=false&" +
            "allowPublicKeyRetrieval=true&" +  // Bypass MySQL 8+ auth issue
            "useUnicode=true&" +
            "characterEncoding=UTF-8&" +
            "serverTimezone=UTC";  // Critical for timezone sync
        private static final String USER = "root";
        private static final String PASSWORD = "new_password";

        static {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                throw new RuntimeException("MySQL Driver not found", e);
            }
        }


    public static void initialize() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found");
            System.exit(1);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    }