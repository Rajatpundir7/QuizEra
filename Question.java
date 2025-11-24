import java.util.Objects;

public class Question {
    private int id;
    private int quizId;
    private String questionText;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private char correctOption;
    private String explanation; // Added for explanations
    private Quiz quiz; // Reference to parent Quiz

    // Constructor with explanation and quiz reference
    public Question(int quizId, String questionText, String optionA,
                    String optionB, String optionC, String optionD,
                    char correctOption, String explanation, Quiz quiz) {
        setQuizId(quizId);
        setQuestionText(questionText);
        setOptionA(optionA);
        setOptionB(optionB);
        setOptionC(optionC);
        setOptionD(optionD);
        setCorrectOption(correctOption);
        setExplanation(explanation);
        setQuiz(quiz);
    }

    // Overloaded constructor for backward compatibility
    public Question(int quizId, String questionText, String optionA,
                    String optionB, String optionC, String optionD, char correctOption) {
        this(quizId, questionText, optionA, optionB, optionC, optionD, correctOption, "", null);
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) {
        if (id < 0) throw new IllegalArgumentException("ID cannot be negative");
        this.id = id;
    }

    public int getQuizId() { return quizId; }
    public void setQuizId(int quizId) {
        if (quizId <= 0) throw new IllegalArgumentException("Quiz ID must be positive");
        this.quizId = quizId;
    }

    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) {
        if (questionText == null || questionText.trim().isEmpty()) {
            throw new IllegalArgumentException("Question text cannot be empty");
        }
        this.questionText = questionText.trim();
    }

    public String getOptionA() { return optionA; }
    public void setOptionA(String optionA) {
        validateOption(optionA, "Option A");
        this.optionA = optionA.trim();
    }

    public String getOptionB() { return optionB; }
    public void setOptionB(String optionB) {
        validateOption(optionB, "Option B");
        this.optionB = optionB.trim();
    }

    public String getOptionC() { return optionC; }
    public void setOptionC(String optionC) {
        validateOption(optionC, "Option C");
        this.optionC = optionC.trim();
    }

    public String getOptionD() { return optionD; }
    public void setOptionD(String optionD) {
        validateOption(optionD, "Option D");
        this.optionD = optionD.trim();
    }

    public char getCorrectOption() { return correctOption; }
    public void setCorrectOption(char correctOption) {
        correctOption = Character.toUpperCase(correctOption);
        if (correctOption < 'A' || correctOption > 'D') {
            throw new IllegalArgumentException("Correct option must be A, B, C, or D");
        }
        this.correctOption = correctOption;
    }

    public String getExplanation() {
        return explanation != null ? explanation : "";
    }
    public void setExplanation(String explanation) {
        this.explanation = (explanation != null) ? explanation.trim() : "";
    }

    public Quiz getQuiz() {
        return quiz;
    }
    public void setQuiz(Quiz quiz) {
        this.quiz = quiz;
    }

    private void validateOption(String option, String optionName) {
        if (option == null || option.trim().isEmpty()) {
            throw new IllegalArgumentException(optionName + " cannot be empty");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Question question = (Question) o;
        return id == question.id && quizId == question.quizId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, quizId);
    }

    @Override
    public String toString() {
        return "Question{" +
                "id=" + id +
                ", quizId=" + quizId +
                ", questionText='" +
                (questionText.length() > 30 ? questionText.substring(0, 27) + "..." : questionText) +
                "', correctOption=" + correctOption +
                '}';
    }
}
