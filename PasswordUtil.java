
import org.mindrot.jbcrypt.BCrypt;
import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {
    private static final int WORKLOAD = 12;

    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }
        try {
            return BCrypt.hashpw(plainPassword, BCrypt.gensalt(WORKLOAD));
        } catch (Exception e) {
            throw new RuntimeException("Failed to hash password", e);
        }
    }

    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        try {
            if (plainPassword == null || hashedPassword == null) {
                return false;
            }
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (Exception e) {
            return false;
        }
    }
}