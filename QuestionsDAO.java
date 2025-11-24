import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QuestionsDAO {

    private static final String GET_QUESTIONS_SQL =
            "SELECT * FROM questions WHERE quiz_id = ? ORDER BY id";

    private static final String ADD_QUESTION_SQL =
            "INSERT INTO questions (quiz_id, question_text, option_a, option_b, option_c, option_d, correct_option) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String UPDATE_QUESTION_SQL =
            "UPDATE questions SET question_text=?, option_a=?, option_b=?, option_c=?, option_d=?, correct_option=? " +
                    "WHERE id=?";

    private static final String DELETE_QUESTION_SQL =
            "DELETE FROM questions WHERE id=?";

    // Get all questions for a specific quiz
    public List<Question> getQuestionsByQuizId(int quizId) {
        List<Question> questions = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(GET_QUESTIONS_SQL)) {

            stmt.setInt(1, quizId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Question q = new Question(
                        rs.getInt("quiz_id"),
                        rs.getString("question_text"),
                        rs.getString("option_a"),
                        rs.getString("option_b"),
                        rs.getString("option_c"),
                        rs.getString("option_d"),
                        rs.getString("correct_option").charAt(0)
                );
                q.setId(rs.getInt("id"));
                questions.add(q);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching questions: " + e.getMessage());
            e.printStackTrace();
            return Collections.emptyList();
        }

        return questions;
    }
    public void createQuestionWithConnection(Question question, Connection conn) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO questions (quiz_id, question_text, option_a, option_b, option_c, option_d, correct_option) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)")) {

            char correctOption = Character.toUpperCase(question.getCorrectOption());
            if (correctOption < 'A' || correctOption > 'D') {
                throw new IllegalArgumentException("Correct option must be A-D");
            }

            stmt.setInt(1, question.getQuizId());
            stmt.setString(2, question.getQuestionText());
            stmt.setString(3, question.getOptionA());
            stmt.setString(4, question.getOptionB());
            stmt.setString(5, question.getOptionC());
            stmt.setString(6, question.getOptionD());
            stmt.setString(7, String.valueOf(correctOption));

            if (stmt.executeUpdate() == 0) {
                throw new SQLException("Failed to insert question");
            }
        }
    }

    //  Add a new question
    public void createQuestion(Question question) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(ADD_QUESTION_SQL)) {

            // Validate correct option is uppercase
            char correctOption = Character.toUpperCase(question.getCorrectOption());
            if (correctOption < 'A' || correctOption > 'D') {
                throw new IllegalArgumentException("Correct option must be A-D");
            }

            stmt.setInt(1, question.getQuizId());
            stmt.setString(2, question.getQuestionText());
            stmt.setString(3, question.getOptionA());
            stmt.setString(4, question.getOptionB());
            stmt.setString(5, question.getOptionC());
            stmt.setString(6, question.getOptionD());
            stmt.setString(7, String.valueOf(correctOption));

            if (stmt.executeUpdate() == 0) {
                throw new SQLException("Failed to insert question");
            }
        }
    }


    //  Update an existing question
    public void updateQuestion(Question question) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_QUESTION_SQL)) {

            stmt.setString(1, question.getQuestionText());
            stmt.setString(2, question.getOptionA());
            stmt.setString(3, question.getOptionB());
            stmt.setString(4, question.getOptionC());
            stmt.setString(5, question.getOptionD());
            stmt.setString(6, String.valueOf(question.getCorrectOption()));
            stmt.setInt(7, question.getId());

            stmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error updating question: " + e.getMessage());
            e.printStackTrace();
        }
    }

    //  Delete a question
    public void deleteQuestion(int questionId) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_QUESTION_SQL)) {

            stmt.setInt(1, questionId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error deleting question: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
