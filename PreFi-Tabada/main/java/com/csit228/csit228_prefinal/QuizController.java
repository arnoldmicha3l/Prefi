package com.csit228.csit228_prefinal;

import com.csit228.csit228_prefinal.data.QuestionRow;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;

public class QuizController {

    @FXML
    private Button btnSaveBack;

    @FXML
    private TextField txtItemNumber;

    @FXML
    private Label lblTotalItems;

    @FXML
    private Label lblQuestionText;

    @FXML
    private TextArea txtAnswer;

    @FXML
    private Button btnPrevious;

    @FXML
    private Button btnNext;

    private final ObservableList<QuestionRow> questionList = FXCollections.observableArrayList();
    private final Map<Integer, String> studentAnswers = new HashMap<>();

    private int selectedQuizId = -1;
    private String selectedQuizTitle = "";
    private int currentIndex = 0;

    @FXML
    public void initialize() {
        btnPrevious.setDisable(true);
        btnNext.setDisable(true);
        txtItemNumber.setEditable(false);
        lblTotalItems.setText("of 0");
        lblQuestionText.setText("Question text here");
    }

    public void setQuizData(int quizId, String quizTitle, int numItems) {
        this.selectedQuizId = quizId;
        this.selectedQuizTitle = quizTitle;
        loadQuestions();
    }

    private void loadQuestions() {
        String sql = "SELECT id, question, answer FROM questions WHERE quiz_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, selectedQuizId);
            ResultSet rs = pstmt.executeQuery();

            questionList.clear();

            while (rs.next()) {
                questionList.add(new QuestionRow(
                        rs.getInt("id"),
                        rs.getString("question"),
                        rs.getString("answer")
                ));
            }

            if (!questionList.isEmpty()) {
                currentIndex = 0;
                displayQuestion();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void displayQuestion() {
        if (questionList.isEmpty()) return;

        QuestionRow currentQuestion = questionList.get(currentIndex);

        txtItemNumber.setText(String.valueOf(currentIndex + 1));
        lblTotalItems.setText("of " + questionList.size());
        lblQuestionText.setText(currentQuestion.getQuestion());

        String savedAnswer = studentAnswers.get(currentQuestion.getId());
        txtAnswer.setText(savedAnswer == null ? "" : savedAnswer);

        btnPrevious.setDisable(currentIndex == 0);
        btnNext.setText(currentIndex == questionList.size() - 1 ? "Finish" : "Next Question");
    }

    private void saveCurrentAnswer() {
        if (questionList.isEmpty()) return;

        QuestionRow currentQuestion = questionList.get(currentIndex);
        studentAnswers.put(currentQuestion.getId(), txtAnswer.getText().trim());
    }

    @FXML
    private void onPreviousClick() {
        saveCurrentAnswer();

        if (currentIndex > 0) {
            currentIndex--;
            displayQuestion();
        }
    }

    @FXML
    private void onNextClick() {
        saveCurrentAnswer();

        if (currentIndex < questionList.size() - 1) {
            currentIndex++;
            displayQuestion();
        } else {
            finishQuiz();
        }
    }

    private void finishQuiz() {
        int score = 0;

        for (QuestionRow question : questionList) {
            String studentAnswer = studentAnswers.get(question.getId());
            if (studentAnswer != null &&
                    studentAnswer.trim().equalsIgnoreCase(question.getAnswer().trim())) {
                score++;
            }
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Quiz Finished");
        alert.setHeaderText(selectedQuizTitle);
        alert.setContentText("Your score is " + score + " out of " + questionList.size());
        alert.showAndWait();

        goBackToStudentView();
    }

    @FXML
    private void onSaveAndBackClick() {
        saveCurrentAnswer();
        goBackToStudentView();
    }

    private void goBackToStudentView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("student-view.fxml"));
            Scene scene = new Scene(loader.load());

            Stage stage = (Stage) btnSaveBack.getScene().getWindow();
            stage.setTitle("Student Interface");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}