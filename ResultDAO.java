import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ResultDAO {
    // SQL queries as constants
    private static final String SAVE_RESULT_SQL =
            "INSERT INTO results (user_id, quiz_id, score) VALUES (?, ?, ?)";
    private static final String GET_RESULTS_BY_USER_SQL =
            "SELECT id, user_id, quiz_id, score, attempt_time FROM results " +
                    "WHERE user_id = ? ORDER BY attempt_time DESC";
    private static final String GET_RESULTS_BY_QUIZ_SQL =
            "SELECT id, user_id, quiz_id, score, attempt_time FROM results " +
                    "WHERE quiz_id = ? ORDER BY score DESC";
    private static final String GET_TOP_SCORES_SQL =
            "SELECT id, user_id, quiz_id, score, attempt_time FROM results " +
                    "WHERE quiz_id = ? ORDER BY score DESC LIMIT ?";
    private static final String GET_USER_QUIZ_RESULT_SQL =
            "SELECT id, user_id, quiz_id, score, attempt_time FROM results " +
                    "WHERE user_id = ? AND quiz_id = ? ORDER BY attempt_time DESC LIMIT 1";

    /**
     * Saves a quiz result and returns the generated ID
     *
     * @param result The result to save
     * @return Optional containing the generated ID if successful, empty otherwise
     * @throws DataAccessException if database access error occurs
     */
    public boolean saveResult(Result result) {
        validateResult(result);

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     SAVE_RESULT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            setResultParameters(stmt, result);

            if (stmt.executeUpdate() > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        result.setId(rs.getInt(1)); // Set the generated ID back to the result object
                        return true;
                    }
                }
            }
            return false;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to save result for user: " +
                    result.getUserId(), e);
        }
    }

    /**
     * Retrieves all results for a specific user
     * @param userId The user ID to search for
     * @return List of results, empty list if none found
     * @throws DataAccessException if database access error occurs
     */
    public List<Result> getResultsByUserId(int userId) {
        if (userId <= 0) {
            throw new IllegalArgumentException("User ID must be positive");
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(GET_RESULTS_BY_USER_SQL)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                return mapResultSetToResults(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to get results for user ID: " + userId, e);
        }
    }

    /**
     * Retrieves all results for a specific quiz
     * @param quizId The quiz ID to search for
     * @return List of results, empty list if none found
     * @throws DataAccessException if database access error occurs
     */
    public List<Result> getResultsByQuizId(int quizId) {
        if (quizId <= 0) {
            throw new IllegalArgumentException("Quiz ID must be positive");
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(GET_RESULTS_BY_QUIZ_SQL)) {

            stmt.setInt(1, quizId);

            try (ResultSet rs = stmt.executeQuery()) {
                return mapResultSetToResults(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to get results for quiz ID: " + quizId, e);
        }
    }

    /**
     * Gets top scores for a quiz
     * @param quizId The quiz ID
     * @param limit Maximum number of results to return
     * @return List of top results
     */
    public List<Result> getTopScoresForQuiz(int quizId, int limit) {
        if (quizId <= 0) throw new IllegalArgumentException("Quiz ID must be positive");
        if (limit <= 0) throw new IllegalArgumentException("Limit must be positive");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(GET_TOP_SCORES_SQL)) {

            stmt.setInt(1, quizId);
            stmt.setInt(2, limit);

            try (ResultSet rs = stmt.executeQuery()) {
                return mapResultSetToResults(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to get top scores for quiz: " + quizId, e);
        }
    }

    /**
     * Gets a user's latest result for a specific quiz
     * @param userId The user ID
     * @param quizId The quiz ID
     * @return Optional containing the result if found
     */
    public Optional<Result> getUserQuizResult(int userId, int quizId) {
        if (userId <= 0 || quizId <= 0) {
            throw new IllegalArgumentException("User ID and Quiz ID must be positive");
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(GET_USER_QUIZ_RESULT_SQL)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, quizId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToResult(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException(
                    "Failed to get user result for user: " + userId + " and quiz: " + quizId, e);
        }
    }

    // Helper methods
    private void validateResult(Result result) {
        if (result == null) {
            throw new IllegalArgumentException("Result cannot be null");
        }
        if (result.getUserId() <= 0) {
            throw new IllegalArgumentException("User ID must be positive");
        }
        if (result.getQuizId() <= 0) {
            throw new IllegalArgumentException("Quiz ID must be positive");
        }
        if (result.getScore() < 0) {
            throw new IllegalArgumentException("Score cannot be negative");
        }
    }

    private void setResultParameters(PreparedStatement stmt, Result result) throws SQLException {
        stmt.setInt(1, result.getUserId());
        stmt.setInt(2, result.getQuizId());
        stmt.setInt(3, result.getScore());
    }

    private List<Result> mapResultSetToResults(ResultSet rs) throws SQLException {
        List<Result> results = new ArrayList<>();
        while (rs.next()) {
            results.add(mapRowToResult(rs));
        }
        return results;
    }

    private Result mapRowToResult(ResultSet rs) throws SQLException {
        return new Result(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getInt("quiz_id"),
                rs.getInt("score"),
                rs.getTimestamp("attempt_time")
        );
    }
}