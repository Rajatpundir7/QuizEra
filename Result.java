import java.sql.Timestamp;
import java.util.Objects;

public class Result {
    private int id;
    private int userId;
    private int quizId;
    private int score;
    private Timestamp attemptTime;

    public Result(int userId, int quizId, int score) {
        setUserId(userId);
        setQuizId(quizId);
        setScore(score);
    }

    public Result(int id, int userId, int quizId, int score, Timestamp attemptTime) {
        this(userId, quizId, score);
        setId(id);
        setAttemptTime(attemptTime);
    }

    // Getters and Setters with validation
    public int getId() { return id; }
    public void setId(int id) {
        if (id < 0) throw new IllegalArgumentException("ID cannot be negative");
        this.id = id;
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) {
        if (userId <= 0) throw new IllegalArgumentException("User ID must be positive");
        this.userId = userId;
    }

    public int getQuizId() { return quizId; }
    public void setQuizId(int quizId) {
        if (quizId <= 0) throw new IllegalArgumentException("Quiz ID must be positive");
        this.quizId = quizId;
    }

    public int getScore() { return score; }
    public void setScore(int score) {
        if (score < 0) throw new IllegalArgumentException("Score cannot be negative");
        this.score = score;
    }

    public Timestamp getAttemptTime() { return attemptTime; }
    public void setAttemptTime(Timestamp attemptTime) {
        this.attemptTime = attemptTime != null ? attemptTime : new Timestamp(System.currentTimeMillis());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Result result = (Result) o;
        return id == result.id && userId == result.userId && quizId == result.quizId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, userId, quizId);
    }

    @Override
    public String toString() {
        return "Result{" +
                "id=" + id +
                ", userId=" + userId +
                ", quizId=" + quizId +
                ", score=" + score +
                ", attemptTime=" + attemptTime +
                '}';
    }
}