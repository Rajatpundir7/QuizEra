import java.util.Optional;
import java.util.Scanner;

public class MainMenu {
    private final Scanner scanner;
    private final UserDAO userDAO;
    private final QuizManager quizManager;
    private User currentUser;

    public MainMenu() {
        this.scanner = new Scanner(System.in);
        this.userDAO = new UserDAO();
        this.quizManager = new QuizManager();
    }

    public void start() {
        while (true) {
            if (currentUser == null) {
                showAuthMenu();
            } else {
                showMainMenu();
            }
        }
    }

    private void showAuthMenu() {
        System.out.println("\n=== Quiz Application ===");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Exit");
        System.out.print("Choose an option: ");

        int choice = readIntInput(1, 3);
        switch (choice) {
            case 1 -> login();
            case 2 -> register();
            case 3 -> System.exit(0);
        }
    }

    private void showMainMenu() {
        System.out.println("\n=== Welcome, " + currentUser.getUsername() + " ===");
        System.out.println("1. Take a Quiz");
        System.out.println("2. View Results");
        System.out.println("3. View Profile");
        System.out.println("4. Logout");
        System.out.print("Choose an option: ");

        int choice = readIntInput(1, 4);
        switch (choice) {
            case 1 -> quizManager.startQuiz(currentUser);
            case 2 -> viewResults();
            case 3 -> viewProfile();
            case 4 -> currentUser = null;
        }
    }

    private void login() {
        System.out.print("\nEnter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        Optional<User> user = userDAO.getUserByUsername(username);
        if (user.isPresent() && PasswordUtil.verifyPassword(password, user.get().getPassword())) {
            currentUser = user.get();
            System.out.println("Login successful!");
        } else {
            System.out.println("Invalid credentials!");
        }
    }

    private void register() {
        System.out.print("\nEnter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        User newUser = new User(username, email, PasswordUtil.hashPassword(password));
        Optional<Integer> userId = userDAO.createUser(newUser);

        if (((java.util.Optional<?>) userId).isPresent()) {
            newUser.setId((int) ((Optional<?>) userId).get());
            currentUser = newUser;
            System.out.println("Registration successful!");
        } else {
            System.out.println("Registration failed!");
        }
    }

    private void viewResults() {
        // Implement results viewing
        System.out.println("\nYour Quiz Results:");
        // Add actual result fetching logic
    }

    private void viewProfile() {
        System.out.println("\nYour Profile:");
        System.out.println("Username: " + currentUser.getUsername());
        System.out.println("Email: " + currentUser.getEmail());
    }

    private int readIntInput(int min, int max) {
        while (true) {
            try {
                int input = Integer.parseInt(scanner.nextLine());
                if (input >= min && input <= max) {
                    return input;
                }
                System.out.print("Please enter between " + min + "-" + max + ": ");
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Please enter a number: ");
            }
        }
    }
}