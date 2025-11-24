import javafx.application.Application;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class Main {
    public static void main(String[] args) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.println("Connection successful!");
        } catch (SQLException e) {
            System.err.println("Connection failed: " + e.getMessage());
        }
        try {
            // Step 1: Verify and initialize database
            DatabaseInitializer.verifyDatabase();
            DatabaseConnection1.initialize();

            // Step 2: Seed sample quiz and questions with transaction handling
            seedSampleData();

            // Step 3: Launch the JavaFX GUI
            Application.launch(QuizAppGUI.class, args);

        } catch (SQLException e) {
            System.err.println("Fatal database error: " + e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Application error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static void seedSampleData() throws SQLException {
        QuizDAO quizDAO = new QuizDAO();
        QuestionsDAO questionDAO = new QuestionsDAO();

        // Only seed if database is empty
        if (quizDAO.getAllQuizzes().isEmpty()) {
            Connection conn = null;
            try {
                conn = DatabaseConnection.getConnection();
                conn.setAutoCommit(false); // Start transaction

                // ===== QUIZ 1: General Knowledge =====
                Quiz sampleQuiz1 = new Quiz("General Knowledge", "A quiz about general facts and information.");
                Optional<Integer> quizIdOpt1 = quizDAO.createQuizWithConnection(sampleQuiz1, conn);

                if (quizIdOpt1.isPresent()) {
                    int quizId1 = quizIdOpt1.get();

                    List<Question> sampleQuestions1 = List.of(
                            new Question(quizId1, "What is the capital of France?", "Paris", "London", "Berlin", "Rome", 'A'),
                            new Question(quizId1, "Which planet is known as the Red Planet?", "Earth", "Mars", "Jupiter", "Saturn", 'B'),
                            new Question(quizId1, "Who wrote 'Romeo and Juliet'?", "Shakespeare", "Homer", "Dante", "Tolstoy", 'A'),
                            new Question(quizId1, "Which gas do plants absorb?", "Nitrogen", "Oxygen", "Carbon Dioxide", "Hydrogen", 'C'),
                            new Question(quizId1, "Largest mammal?", "Elephant", "Blue Whale", "Giraffe", "Hippo", 'B')
                    );

                    for (Question q : sampleQuestions1) {
                        questionDAO.createQuestionWithConnection(q, conn);
                    }
                }

                // ===== QUIZ 2: Computer Science =====
                Quiz sampleQuiz2 = new Quiz("Computer Science", "Test your knowledge of computer science fundamentals.");
                Optional<Integer> quizIdOpt2 = quizDAO.createQuizWithConnection(sampleQuiz2, conn);

                if (quizIdOpt2.isPresent()) {
                    int quizId2 = quizIdOpt2.get();

                    List<Question> sampleQuestions2 = List.of(
                            new Question(quizId2, "Java is a ___ language?", "Procedural", "Assembly", "Object-Oriented", "Functional", 'C'),
                            new Question(quizId2, "Which is a programming language?", "HTML", "Python", "Photoshop", "Excel", 'B'),
                            new Question(quizId2, "What does CPU stand for?", "Central Processing Unit", "Computer Processing Unit", "Central Process Unit", "Computer Process Unit", 'A'),
                            new Question(quizId2, "Which data structure uses FIFO?", "Stack", "Queue", "Array", "Tree", 'B'),
                            new Question(quizId2, "What is the binary representation of 10?", "1010", "1100", "1001", "1110", 'A')
                    );

                    for (Question q : sampleQuestions2) {
                        questionDAO.createQuestionWithConnection(q, conn);
                    }
                }

                // ===== QUIZ 3: World Geography =====
                Quiz sampleQuiz3 = new Quiz("World Geography", "Test your knowledge of world geography.");
                Optional<Integer> quizIdOpt3 = quizDAO.createQuizWithConnection(sampleQuiz3, conn);

                if (quizIdOpt3.isPresent()) {
                    int quizId3 = quizIdOpt3.get();

                    List<Question> sampleQuestions3 = List.of(
                            new Question(quizId3, "How many continents are there?", "5", "6", "7", "8", 'C'),
                            new Question(quizId3, "Which country has the largest population?", "India", "USA", "China", "Russia", 'C'),
                            new Question(quizId3, "The longest river in the world is?", "Amazon", "Nile", "Yangtze", "Mississippi", 'B'),
                            new Question(quizId3, "Mount Everest is located in which mountain range?", "Andes", "Alps", "Himalayas", "Rockies", 'C'),
                            new Question(quizId3, "Which of these is NOT a US state?", "Toronto", "California", "Texas", "Florida", 'A')
                    );

                    for (Question q : sampleQuestions3) {
                        questionDAO.createQuestionWithConnection(q, conn);
                    }
                }

                // ===== QUIZ 4: Animal Kingdom =====
                Quiz sampleQuiz4 = new Quiz("Animal Kingdom", "Questions about animals and wildlife.");
                Optional<Integer> quizIdOpt4 = quizDAO.createQuizWithConnection(sampleQuiz4, conn);

                if (quizIdOpt4.isPresent()) {
                    int quizId4 = quizIdOpt4.get();

                    List<Question> sampleQuestions4 = List.of(
                            new Question(quizId4, "Fastest land animal?", "Lion", "Cheetah", "Horse", "Leopard", 'B'),
                            new Question(quizId4, "Which animal is known as the 'King of the Jungle'?", "Tiger", "Lion", "Elephant", "Gorilla", 'B'),
                            new Question(quizId4, "How many hearts does an octopus have?", "1", "2", "3", "4", 'C'),
                            new Question(quizId4, "Which bird has the largest wingspan?", "Eagle", "Albatross", "Condor", "Pelican", 'B'),
                            new Question(quizId4, "What is a group of lions called?", "Herd", "Pack", "Pride", "Flock", 'C')
                    );

                    for (Question q : sampleQuestions4) {
                        questionDAO.createQuestionWithConnection(q, conn);
                    }
                }

                conn.commit();
                System.out.println("Successfully inserted all sample quizzes with questions.");
            } catch (SQLException e) {
                if (conn != null) conn.rollback();
                throw e;
            } finally {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            }
        }
    }
}
