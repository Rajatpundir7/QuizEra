import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class QuizManager {
    private final QuestionsDAO questionDAO;
    private final ResultDAO resultDAO;
    private final Scanner scanner;

    public QuizManager() {
        this.questionDAO = new QuestionsDAO();
        this.resultDAO = new ResultDAO();
        this.scanner = new Scanner(System.in);
    }

    public void startQuiz(User user) {
        System.out.println("\nAvailable Quizzes:");
        System.out.println("1. General Knowledge");
        System.out.print("Select quiz: ");
        int quizId = Integer.parseInt(scanner.nextLine());

        List<Question> questions = questionDAO.getQuestionsByQuizId(quizId);
        int score = 0;

        for (Question question : questions) {
            System.out.println("\n" + question.getQuestionText());
            System.out.println("A. " + question.getOptionA());
            System.out.println("B. " + question.getOptionB());
            System.out.println("C. " + question.getOptionC());
            System.out.println("D. " + question.getOptionD());

            System.out.print("Your answer (A-D): ");
            String answer = scanner.nextLine().toUpperCase();

            if (!answer.isEmpty() && answer.charAt(0) == question.getCorrectOption()) {
                score++;
            }
        }

        System.out.println("\nQuiz completed! Your score: " + score + "/" + questions.size());
        Result result = new Result(user.getId(), quizId, score);
        resultDAO.saveResult(result);
    }
}