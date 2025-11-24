import java.util.List;
import java.util.Optional;

public class TestUserDAO {
    public static void main(String[] args) {
        UserDAO userDAO = new UserDAO();

        // 1. CREATE a new user
        User newUser = new User("rajat", "rajat@example.com", "pass123");
        Optional<Integer> created = userDAO.createUser(newUser);
        System.out.println(" User created: " + created);

        // 2. READ all users
        List<User> users = userDAO.getAllUsers();
        System.out.println(" All users:");
        for (User user : users) {
            System.out.println(user);
        }

        // 3. UPDATE user email
        if (!users.isEmpty()) {
            int userIdToUpdate = users.get(0).getId();
            boolean updated = userDAO.updateUserEmail(userIdToUpdate, "updated@example.com");
            System.out.println(" User email updated: " + updated);
        }

        // 4. DELETE user by ID
        if (!users.isEmpty()) {
            int userIdToDelete = users.get(0).getId();
            boolean deleted = userDAO.deleteUser(userIdToDelete);
            System.out.println("🗑 User deleted: " + deleted);
        }
    }
}
