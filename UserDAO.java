import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDAO {
    private static final String CREATE_USER_SQL =
            "INSERT INTO users (username, email, password) VALUES (?, ?, ?)";
    private static final String GET_USER_SQL =
            "SELECT * FROM users WHERE username = ?";
    private static final String GET_ALL_USERS_SQL =
            "SELECT * FROM users";
    private static final String UPDATE_EMAIL_SQL =
            "UPDATE users SET email = ? WHERE id = ?";
    private static final String DELETE_USER_SQL =
            "DELETE FROM users WHERE id = ?";

    public Optional<Integer> createUser(User user) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     CREATE_USER_SQL, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPassword());

            if (stmt.executeUpdate() > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return Optional.of(rs.getInt(1));
                    }
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            System.err.println("Error creating user: " + e.getMessage());
            return Optional.empty();
        }
    }

    public Optional<User> getUserByUsername(String username) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(GET_USER_SQL)) {

            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("email"),
                            rs.getString("password")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching user: " + e.getMessage());
        }
        return Optional.empty();
    }

    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(GET_ALL_USERS_SQL)) {

            while (rs.next()) {
                users.add(new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("password")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving users: " + e.getMessage());
        }
        return users;
    }

    public boolean updateUserEmail(int userId, String newEmail) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_EMAIL_SQL)) {

            stmt.setString(1, newEmail);
            stmt.setInt(2, userId);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating user email: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteUser(int userId) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_USER_SQL)) {

            stmt.setInt(1, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting user: " + e.getMessage());
            return false;
        }
    }

    @Deprecated
    public int saveUser(User user) {
        return createUser(user).orElse(-1);
    }
}