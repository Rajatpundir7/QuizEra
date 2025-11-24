import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.util.List;
import java.util.Optional;

public class QuizAppGUI extends Application {
    private final UserDAO userDAO = new UserDAO();
    private final QuizDAO quizDAO = new QuizDAO();
    private final QuestionsDAO questionDAO = new QuestionsDAO();
    private final ResultDAO resultDAO = new ResultDAO();
    private User currentUser;
    private Stage primaryStage;

    // Color scheme
    private final String PRIMARY_COLOR = "#336699";
    private final String SECONDARY_COLOR = "#f4f4f4";
    private final String ACCENT_COLOR = "#ff8c00";

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Quiz Application");
        setupPrimaryStage();
        showAuthScreen();
    }

    private void setupPrimaryStage() {
        primaryStage.setMinWidth(600);
        primaryStage.setMinHeight(500);
        primaryStage.setOnCloseRequest(e -> {
            e.consume();
            confirmExit();
        });
    }

    private void confirmExit() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Exit Quiz Application");
        alert.setHeaderText("Are you sure you want to exit?");
        alert.setContentText("Any unsaved progress will be lost.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            primaryStage.close();
        }
    }

    private void showAuthScreen() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(30));
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: " + SECONDARY_COLOR + ";");

        // Title
        Label titleLabel = new Label("Quiz Application");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.web(PRIMARY_COLOR));

        // TabPane for Login/Register
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        // Login Tab
        Tab loginTab = new Tab("Login");
        loginTab.setContent(createLoginForm());

        // Register Tab
        Tab registerTab = new Tab("Register");
        registerTab.setContent(createRegisterForm());

        tabPane.getTabs().addAll(loginTab, registerTab);

        layout.getChildren().addAll(titleLabel, tabPane);

        Scene scene = new Scene(layout);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private GridPane createLoginForm() {
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(25));

        // Username
        Label usernameLabel = new Label("Username:");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        grid.add(usernameLabel, 0, 0);
        grid.add(usernameField, 1, 0);

        // Password
        Label passwordLabel = new Label("Password:");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        grid.add(passwordLabel, 0, 1);
        grid.add(passwordField, 1, 1);

        // Login Button
        Button loginButton = new Button("Login");
        loginButton.setStyle("-fx-background-color: " + PRIMARY_COLOR + "; -fx-text-fill: white;");
        HBox hbBtn = new HBox(10);
        hbBtn.setAlignment(Pos.BOTTOM_RIGHT);
        hbBtn.getChildren().add(loginButton);
        grid.add(hbBtn, 1, 2);

        // Status message
        final Label messageLabel = new Label();
        grid.add(messageLabel, 1, 3);

        loginButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();

            if (username.isEmpty() || password.isEmpty()) {
                messageLabel.setText("Please fill all fields");
                messageLabel.setTextFill(Color.RED);
                return;
            }

            Optional<User> user = userDAO.getUserByUsername(username);
            if (user.isPresent() && PasswordUtil.verifyPassword(password, user.get().getPassword())) {
                currentUser = user.get();
                showMainScreen();
            } else {
                messageLabel.setText("Invalid username or password");
                messageLabel.setTextFill(Color.RED);
            }
        });

        return grid;
    }

    private GridPane createRegisterForm() {
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(25));

        // Username
        Label usernameLabel = new Label("Username:");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Choose a username");
        grid.add(usernameLabel, 0, 0);
        grid.add(usernameField, 1, 0);

        // Email
        Label emailLabel = new Label("Email:");
        TextField emailField = new TextField();
        emailField.setPromptText("Enter your email");
        grid.add(emailLabel, 0, 1);
        grid.add(emailField, 1, 1);

        // Password
        Label passwordLabel = new Label("Password:");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Choose a password");
        grid.add(passwordLabel, 0, 2);
        grid.add(passwordField, 1, 2);

        // Register Button
        Button registerButton = new Button("Register");
        registerButton.setStyle("-fx-background-color: " + ACCENT_COLOR + "; -fx-text-fill: white;");
        HBox hbBtn = new HBox(10);
        hbBtn.setAlignment(Pos.BOTTOM_RIGHT);
        hbBtn.getChildren().add(registerButton);
        grid.add(hbBtn, 1, 3);

        // Status message
        final Label messageLabel = new Label();
        grid.add(messageLabel, 1, 4);

        registerButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String password = passwordField.getText().trim();

            if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                messageLabel.setText("Please fill all fields");
                messageLabel.setTextFill(Color.RED);
                return;
            }

            if (password.length() < 6) {
                messageLabel.setText("Password must be at least 6 characters");
                messageLabel.setTextFill(Color.RED);
                return;
            }

            User newUser = new User(
                    username,
                    email,
                    PasswordUtil.hashPassword(password)
            );

            Optional<Integer> userId = userDAO.createUser(newUser);
            if (userId.isPresent()) {
                messageLabel.setText("Registration successful!");
                messageLabel.setTextFill(Color.GREEN);
                usernameField.clear();
                emailField.clear();
                passwordField.clear();
            } else {
                messageLabel.setText("Registration failed. Username may be taken.");
                messageLabel.setTextFill(Color.RED);
            }
        });

        return grid;
    }

    private void showMainScreen() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + SECONDARY_COLOR + ";");

        // Header
        HBox header = new HBox(15);
        header.setPadding(new Insets(15));
        header.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");

        Label welcomeLabel = new Label("Welcome, " + currentUser.getUsername());
        welcomeLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px;");

        HBox rightHeader = new HBox(10);
        rightHeader.setAlignment(Pos.CENTER_RIGHT);

        Button resultsButton = new Button("My Results");
        resultsButton.setStyle("-fx-background-color: " + ACCENT_COLOR + "; -fx-text-fill: white;");
        resultsButton.setOnAction(e -> showUserResults());

        Button logoutButton = new Button("Logout");
        logoutButton.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white;");
        logoutButton.setOnAction(e -> {
            currentUser = null;
            showAuthScreen();
        });

        rightHeader.getChildren().addAll(resultsButton, logoutButton);

        HBox.setHgrow(rightHeader, Priority.ALWAYS);
        header.getChildren().addAll(welcomeLabel, rightHeader);
        root.setTop(header);

        // Quiz List
        ListView<Quiz> quizList = new ListView<>();
        quizList.setStyle("-fx-control-inner-background: white;");
        List<Quiz> quizzes = quizDAO.getAllQuizzes();
        quizList.getItems().addAll(quizzes);
        quizList.setCellFactory(lv -> new ListCell<Quiz>() {
            @Override
            protected void updateItem(Quiz quiz, boolean empty) {
                super.updateItem(quiz, empty);
                if (empty || quiz == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    VBox box = new VBox(5);
                    Label title = new Label(quiz.getTitle());
                    title.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
                    Label desc = new Label(quiz.getDescription());
                    desc.setStyle("-fx-text-fill: #555;");
                    desc.setWrapText(true);
                    box.getChildren().addAll(title, desc);
                    setGraphic(box);
                }
            }
        });

        Button startButton = new Button("Start Quiz");
        startButton.setStyle("-fx-background-color: " + PRIMARY_COLOR + "; -fx-text-fill: white; -fx-font-size: 14px;");
        startButton.setPrefWidth(150);
        startButton.setOnAction(e -> {
            Quiz selected = quizList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                startQuiz(selected);
            } else {
                showAlert("Selection Required", "Please select a quiz to start");
            }
        });

        VBox center = new VBox(20);
        center.setPadding(new Insets(20));
        center.setAlignment(Pos.CENTER);

        Label quizLabel = new Label("Available Quizzes");
        quizLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + PRIMARY_COLOR + ";");

        center.getChildren().addAll(quizLabel, quizList, startButton);
        root.setCenter(center);

        primaryStage.setScene(new Scene(root));
    }

    private void startQuiz(Quiz quiz) {
        List<Question> questions = questionDAO.getQuestionsByQuizId(quiz.getId());
        if (questions == null || questions.isEmpty()) {
            showAlert("Error", "No questions available for this quiz");
            return;
        }

        BorderPane quizLayout = new BorderPane();
        quizLayout.setStyle("-fx-background-color: " + SECONDARY_COLOR + ";");
        quizLayout.setPadding(new Insets(20));

        // Header with quiz info and progress
        HBox header = new HBox(20);
        header.setStyle("-fx-background-color: " + PRIMARY_COLOR + "; -fx-padding: 15;");

        Label quizTitleLabel = new Label(quiz.getTitle());
        quizTitleLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 16px;");

        Label progressLabel = new Label();
        progressLabel.setStyle("-fx-text-fill: white;");

        HBox rightHeader = new HBox(10);
        Button quitButton = new Button("Quit Quiz");
        quitButton.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white;");
        quitButton.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Quit Quiz");
            alert.setHeaderText("Are you sure you want to quit?");
            alert.setContentText("Your progress will not be saved.");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                showMainScreen();
            }
        });
        rightHeader.getChildren().add(quitButton);
        HBox.setHgrow(rightHeader, Priority.ALWAYS);

        header.getChildren().addAll(quizTitleLabel, progressLabel, rightHeader);
        quizLayout.setTop(header);

        // Question area
        VBox questionArea = new VBox(20);
        questionArea.setPadding(new Insets(20));
        questionArea.setAlignment(Pos.TOP_CENTER);

        Label questionLabel = new Label();
        questionLabel.setStyle("-fx-font-size: 16px; -fx-wrap-text: true;");
        questionLabel.setMaxWidth(Double.MAX_VALUE);

        ToggleGroup optionsGroup = new ToggleGroup();
        VBox optionsBox = new VBox(10);
        optionsBox.setStyle("-fx-padding: 10; -fx-background-color: white; -fx-border-radius: 5;");

        Label explanationLabel = new Label();
        explanationLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #007700;");
        explanationLabel.setWrapText(true);
        explanationLabel.setVisible(false);

        // Navigation buttons
        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);

        Button previousButton = new Button("Previous");
        previousButton.setStyle("-fx-background-color: " + PRIMARY_COLOR + "; -fx-text-fill: white;");

        Button nextButton = new Button("Next");
        nextButton.setStyle("-fx-background-color: " + PRIMARY_COLOR + "; -fx-text-fill: white;");

        Button submitButton = new Button("Submit");
        submitButton.setStyle("-fx-background-color: " + ACCENT_COLOR + "; -fx-text-fill: white;");
        submitButton.setVisible(false);

        buttonBox.getChildren().addAll(previousButton, nextButton, submitButton);

        questionArea.getChildren().addAll(questionLabel, optionsBox, explanationLabel, buttonBox);
        quizLayout.setCenter(questionArea);

        // Quiz state
        int[] currentIndex = {0};
        int[] score = {0};
        int totalQuestions = questions.size();
        String[] userAnswers = new String[totalQuestions];

        // Update progress label
        Runnable updateProgress = () -> {
            progressLabel.setText("Question " + (currentIndex[0] + 1) + " of " + totalQuestions);
        };

        // Show question
        Runnable showCurrentQuestion = () -> {
            updateProgress.run();
            Question currentQuestion = questions.get(currentIndex[0]);
            questionLabel.setText((currentIndex[0] + 1) + ". " + currentQuestion.getQuestionText());
            optionsBox.getChildren().clear();
            explanationLabel.setVisible(false);

            RadioButton[] options = {
                    new RadioButton("A. " + currentQuestion.getOptionA()),
                    new RadioButton("B. " + currentQuestion.getOptionB()),
                    new RadioButton("C. " + currentQuestion.getOptionC()),
                    new RadioButton("D. " + currentQuestion.getOptionD())
            };

            for (RadioButton option : options) {
                option.setToggleGroup(optionsGroup);
                option.setStyle("-fx-font-size: 14px; -fx-padding: 5;");
                optionsBox.getChildren().add(option);
            }

            // Restore previous answer if exists
            if (userAnswers[currentIndex[0]] != null) {
                for (RadioButton option : options) {
                    if (option.getText().startsWith(userAnswers[currentIndex[0]])) {
                        option.setSelected(true);
                        break;
                    }
                }
            }

            previousButton.setDisable(currentIndex[0] == 0);
            nextButton.setVisible(currentIndex[0] < totalQuestions - 1);
            submitButton.setVisible(currentIndex[0] == totalQuestions - 1);
        };

        // Navigation logic`
        nextButton.setOnAction(e -> {
            if (optionsGroup.getSelectedToggle() == null) {
                showAlert("Answer Required", "Please select an answer before proceeding");
                return;
            }
            RadioButton selected = (RadioButton) optionsGroup.getSelectedToggle();
            userAnswers[currentIndex[0]] = selected.getText().substring(0, 1);

            // Show explanation
            char correctOption = questions.get(currentIndex[0]).getCorrectOption();
            String explanation = questions.get(currentIndex[0]).getExplanation();
            if (selected.getText().charAt(0) == correctOption) {
                score[0]++;
                explanationLabel.setText("Correct! " + explanation);
                explanationLabel.setTextFill(Color.GREEN);
            } else {
                explanationLabel.setText("Incorrect. Correct answer: " + correctOption + ". " + explanation);
                explanationLabel.setTextFill(Color.RED);
            }
            explanationLabel.setVisible(true);

            // Move to next question after a short delay
            new Thread(() -> {
                try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
                javafx.application.Platform.runLater(() -> {
                    currentIndex[0]++;
                    if (currentIndex[0] < totalQuestions) {
                        showCurrentQuestion.run();
                    }
                });
            }).start();
        });

        previousButton.setOnAction(e -> {
            if (currentIndex[0] > 0) {
                currentIndex[0]--;
                showCurrentQuestion.run();
            }
        });

        submitButton.setOnAction(e -> {
            if (optionsGroup.getSelectedToggle() == null) {
                showAlert("Answer Required", "Please select an answer before submitting");
                return;
            }
            RadioButton selected = (RadioButton) optionsGroup.getSelectedToggle();
            userAnswers[currentIndex[0]] = selected.getText().substring(0, 1);

            // Final explanation
            char correctOption = questions.get(currentIndex[0]).getCorrectOption();
            String explanation = questions.get(currentIndex[0]).getExplanation();
            if (selected.getText().charAt(0) == correctOption) {
                score[0]++;
                explanationLabel.setText("Correct! " + explanation);
                explanationLabel.setTextFill(Color.GREEN);
            } else {
                explanationLabel.setText("Incorrect. Correct answer: " + correctOption + ". " + explanation);
                explanationLabel.setTextFill(Color.RED);
            }
            explanationLabel.setVisible(true);

            // Show result after a short delay
            new Thread(() -> {
                try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
                javafx.application.Platform.runLater(() -> {
                    Result result = new Result(currentUser.getId(), quiz.getId(), score[0]);
                    resultDAO.saveResult(result);
                    showQuizResult(quiz, score[0], totalQuestions);
                });
            }).start();
        });

        showCurrentQuestion.run();
        primaryStage.setScene(new Scene(quizLayout));
    }

    private void showQuizResult(Quiz quiz, int score, int totalQuestions) {
        VBox resultLayout = new VBox(20);
        resultLayout.setPadding(new Insets(40));
        resultLayout.setAlignment(Pos.CENTER);
        resultLayout.setStyle("-fx-background-color: " + SECONDARY_COLOR + ";");

        Label resultLabel = new Label("Quiz Completed!");
        resultLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + PRIMARY_COLOR + ";");

        Label scoreLabel = new Label("Your Score: " + score + " out of " + totalQuestions);
        scoreLabel.setStyle("-fx-font-size: 18px;");

        double percentage = (double) score / totalQuestions * 100;
        String performance;
        Color performanceColor;

        if (percentage >= 80) {
            performance = "Excellent!";
            performanceColor = Color.GREEN;
        } else if (percentage >= 60) {
            performance = "Good job!";
            performanceColor = Color.DARKGREEN;
        } else if (percentage >= 40) {
            performance = "Not bad!";
            performanceColor = Color.ORANGE;
        } else {
            performance = "Keep practicing!";
            performanceColor = Color.RED;
        }

        Label performanceLabel = new Label(performance);
        performanceLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        performanceLabel.setTextFill(performanceColor);

        Button mainMenuButton = new Button("Return to Main Menu");
        mainMenuButton.setStyle("-fx-background-color: " + PRIMARY_COLOR + "; -fx-text-fill: white; -fx-font-size: 14px;");
        mainMenuButton.setOnAction(e -> showMainScreen());

        resultLayout.getChildren().addAll(resultLabel, scoreLabel, performanceLabel, mainMenuButton);
        primaryStage.setScene(new Scene(resultLayout));
    }

    private void showUserResults() {
        List<Result> results = resultDAO.getResultsByUserId(currentUser.getId());
        if (results == null || results.isEmpty()) {
            showAlert("No Results", "You haven't completed any quizzes yet.");
            return;
        }

        VBox resultsLayout = new VBox(20);
        resultsLayout.setPadding(new Insets(20));
        resultsLayout.setStyle("-fx-background-color: " + SECONDARY_COLOR + ";");

        Label titleLabel = new Label("Your Quiz Results");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + PRIMARY_COLOR + ";");

        ListView<Result> resultsList = new ListView<>();
        resultsList.setStyle("-fx-control-inner-background: white;");
        resultsList.getItems().addAll(results);

        resultsList.setCellFactory(lv -> new ListCell<Result>() {
            @Override
            protected void updateItem(Result result, boolean empty) {
                super.updateItem(result, empty);
                if (empty || result == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Optional<Quiz> quiz = quizDAO.getQuizById(result.getQuizId());
                    if (quiz.isPresent()) {
                        VBox box = new VBox(5);
                        Label quizLabel = new Label(quiz.get().getTitle());
                        quizLabel.setStyle("-fx-font-weight: bold;");

                        int totalQuestions = questionDAO.getQuestionsByQuizId(quiz.get().getId()).size();
                        double percentage = (double) result.getScore() / totalQuestions * 100;
                        String percentageText = String.format("Score: %d/%d (%.1f%%)",
                                result.getScore(), totalQuestions, percentage);

                        Label scoreLabel = new Label(percentageText);
                        scoreLabel.setStyle("-fx-text-fill: " + (percentage >= 50 ? "green" : "red") + ";");

                        box.getChildren().addAll(quizLabel, scoreLabel);
                        setGraphic(box);
                    }
                }
            }
        });

        Button backButton = new Button("Back to Main Menu");
        backButton.setStyle("-fx-background-color: " + PRIMARY_COLOR + "; -fx-text-fill: white;");
        backButton.setOnAction(e -> showMainScreen());

        resultsLayout.getChildren().addAll(titleLabel, resultsList, backButton);
        resultsLayout.setAlignment(Pos.CENTER);

        primaryStage.setScene(new Scene(resultsLayout));
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
