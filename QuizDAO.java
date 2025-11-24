import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
//import com.Quizera.exceptions.DataAccessException;
public class QuizDAO {
    private static final String CREATE_QUIZ_SQL =
            "INSERT INTO quizzes (title, description) VALUES (?, ?)";
    private static final String GET_ALL_QUIZZES_SQL =
            "SELECT id, title, description FROM quizzes ORDER BY title";
    private static final String UPDATE_QUIZ_SQL =
            "UPDATE quizzes SET title = ?, description = ? WHERE id = ?";
    private static final String DELETE_QUIZ_SQL =
            "DELETE FROM quizzes WHERE id = ?";
    private static final String GET_QUIZ_BY_ID_SQL =
            "SELECT id, title, description FROM quizzes WHERE id = ?";

    public Optional<Integer> createQuiz(Quiz quiz) {
        try (Connection conn = DatabaseConnection1.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "INSERT INTO quizzes (title, description) VALUES (?, ?)",
                     Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, quiz.getTitle());
            stmt.setString(2, quiz.getDescription());
            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) return Optional.empty();

            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) return Optional.of(keys.getInt(1));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }
    public Optional<Integer> createQuizWithConnection(Quiz quiz, Connection conn) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(
                CREATE_QUIZ_SQL,
                Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, quiz.getTitle());
            stmt.setString(2, quiz.getDescription());

            if (stmt.executeUpdate() > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return Optional.of(rs.getInt(1));
                    }
                }
            }
            return Optional.empty();
        }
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

    public List<Quiz> getAllQuizzes() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(GET_ALL_QUIZZES_SQL);
             ResultSet rs = stmt.executeQuery()) {

            List<Quiz> quizzes = new ArrayList<>();
            while (rs.next()) {
                quizzes.add(new Quiz(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description")
                ));
            }
            return quizzes;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to retrieve quizzes", e);
        }
    }

    public boolean updateQuiz(Quiz quiz) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_QUIZ_SQL)) {

            stmt.setString(1, quiz.getTitle());
            stmt.setString(2, quiz.getDescription());
            stmt.setInt(3, quiz.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update quiz", e);
        }
    }

    public boolean deleteQuiz(int id) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_QUIZ_SQL)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to delete quiz", e);
        }
    }

    public Optional<Quiz> getQuizById(int id) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(GET_QUIZ_BY_ID_SQL)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Quiz(
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("description")
                    ));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to get quiz by ID", e);
        }
    }



}