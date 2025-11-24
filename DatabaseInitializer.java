import java.sql.*;

public class DatabaseInitializer {
    public static void verifyDatabase() throws SQLException {
        try (Connection conn = DatabaseConnection1.getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();

            // Check if tables exist
            if (!tableExists(conn, "quizzes") || !tableExists(conn, "questions")) {
                initializeDatabase(conn);
            }
        }
    }

    private static boolean tableExists(Connection conn, String tableName) throws SQLException {
        try (ResultSet rs = conn.getMetaData().getTables(null, null, tableName, null)) {
            return rs.next();
        }
    }

    private static void initializeDatabase(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            // Execute all creation scripts
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS quizzes (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "title VARCHAR(100) NOT NULL, " +
                    "description TEXT)");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS questions (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "quiz_id INT NOT NULL, " +
                    "question_text TEXT NOT NULL, " +
                    "option_a VARCHAR(255) NOT NULL, " +
                    "option_b VARCHAR(255) NOT NULL, " +
                    "option_c VARCHAR(255) NOT NULL, " +
                    "option_d VARCHAR(255) NOT NULL, " +
                    "correct_option CHAR(1) NOT NULL, " +
                    "FOREIGN KEY (quiz_id) REFERENCES quizzes(id) ON DELETE CASCADE)");
        }
    }
}