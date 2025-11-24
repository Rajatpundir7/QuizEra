import java.util.List;
import java.util.Optional;

public class TestQuizDAO {
    private static final String TEST_QUIZ_TITLE = "Java Advanced Concepts";
    private static final String TEST_QUIZ_DESCRIPTION = "Test your knowledge of advanced Java features";
    private static final String UPDATED_TITLE = "Java Expert Level";

    public static void main(String[] args) {
        QuizDAO quizDAO = new QuizDAO();

        try {
            // 1. Test Quiz Creation
            testCreateQuiz(quizDAO);

            // 2. Test Retrieving All Quizzes
            List<Quiz> quizzes = testGetAllQuizzes(quizDAO);

            if (!quizzes.isEmpty()) {
                // 3. Test Quiz Update
                testUpdateQuiz(quizDAO, quizzes.get(0).getId());

                // 4. Test Quiz Deletion
                testDeleteQuiz(quizDAO, quizzes.get(0).getId());
            }

            // 5. Test Edge Cases
            testEdgeCases(quizDAO);

        } catch (Exception e) {
            System.err.println(" Test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void testCreateQuiz(QuizDAO quizDAO) {
        System.out.println("\n=== Testing Quiz Creation ===");

        Quiz newQuiz = new Quiz(TEST_QUIZ_TITLE, TEST_QUIZ_DESCRIPTION);
        Optional<Integer> quizId = quizDAO.createQuiz(newQuiz);

        if (quizId.isPresent()) {
            System.out.println(" Quiz created successfully. ID: " + quizId.get());

            // Verify creation by retrieving the quiz
            Optional<Quiz> createdQuiz = quizDAO.getQuizById(quizId.get());
            if (createdQuiz.isPresent()) {
                System.out.println(" Verification: Found created quiz: " + createdQuiz.get());
            } else {
                System.out.println(" Verification failed: Could not find created quiz");
            }
        } else {
            System.out.println(" Failed to create quiz");
        }
    }

    private static List<Quiz> testGetAllQuizzes(QuizDAO quizDAO) {
        System.out.println("\n=== Testing Retrieving All Quizzes ===");

        List<Quiz> quizzes = quizDAO.getAllQuizzes();

        if (quizzes.isEmpty()) {
            System.out.println(" No quizzes found in database");
        } else {
            System.out.println(" Retrieved " + quizzes.size() + " quizzes:");
            quizzes.forEach(quiz ->
                    System.out.printf(" - ID: %d, Title: %s, Description: %s%n",
                            quiz.getId(), quiz.getTitle(),
                            quiz.getDescription().length() > 30 ?
                                    quiz.getDescription().substring(0, 27) + "..." :
                                    quiz.getDescription()));
        }

        return quizzes;
    }

    private static void testUpdateQuiz(QuizDAO quizDAO, int quizId) {
        System.out.println("\n=== Testing Quiz Update ===");

        Quiz updatedQuiz = new Quiz(quizId, UPDATED_TITLE, "Updated description");
        boolean updateResult = quizDAO.updateQuiz(updatedQuiz);

        if (updateResult) {
            System.out.println(" Quiz updated successfully");

            // Verify update
            Optional<Quiz> retrievedQuiz = quizDAO.getQuizById(quizId);
            if (retrievedQuiz.isPresent() && retrievedQuiz.get().getTitle().equals(UPDATED_TITLE)) {
                System.out.println(" Verification: Quiz title updated to: " + retrievedQuiz.get().getTitle());
            } else {
                System.out.println("Verification failed: Update not reflected in database");
            }
        } else {
            System.out.println(" Failed to update quiz");
        }
    }

    private static void testDeleteQuiz(QuizDAO quizDAO, int quizId) {
        System.out.println("\n=== Testing Quiz Deletion ===");

        boolean deleteResult = quizDAO.deleteQuiz(quizId);

        if (deleteResult) {
            System.out.println(" Quiz deleted successfully");

            // Verify deletion
            Optional<Quiz> deletedQuiz = quizDAO.getQuizById(quizId);
            if (deletedQuiz.isEmpty()) {
                System.out.println(" Verification: Quiz no longer exists in database");
            } else {
                System.out.println(" Verification failed: Quiz still exists after deletion");
            }
        } else {
            System.out.println(" Failed to delete quiz");
        }
    }

    private static void testEdgeCases(QuizDAO quizDAO) {
        System.out.println("\n=== Testing Edge Cases ===");

        // Test creating quiz with empty title
        try {
            Quiz invalidQuiz = new Quiz("", "Invalid quiz");
            quizDAO.createQuiz(invalidQuiz);
            System.out.println(" Should have thrown exception for empty title");
        } catch (IllegalArgumentException e) {
            System.out.println("Properly handled empty title: " + e.getMessage());
        }

        // Test getting non-existent quiz
        Optional<Quiz> nonExistentQuiz = quizDAO.getQuizById(-1);
        System.out.println(" Handling of non-existent quiz: " +
                (nonExistentQuiz.isEmpty() ? "Correct" : "Incorrect"));

        // Test updating non-existent quiz
        Quiz fakeQuiz = new Quiz(-1, "Fake", "Fake quiz");
        boolean updateResult = quizDAO.updateQuiz(fakeQuiz);
        System.out.println(" Handling of updating non-existent quiz: " +
                (!updateResult ? "Correct" : "Incorrect"));
    }
}