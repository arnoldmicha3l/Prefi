package com.csit228.csit228_prefinal;

import com.csit228.csit228_prefinal.data.QuestionRow;
import com.csit228.csit228_prefinal.data.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class EditController {

    @FXML
    private Label lblTeacherName;

    @FXML
    private Label lblQuizTitle;

    @FXML
    private TableView<QuestionRow> tblQuestions;

    @FXML
    private TableColumn<QuestionRow, String> colQuestion;

    @FXML
    private TableColumn<QuestionRow, String> colAnswer;

    @FXML
    private TableColumn<QuestionRow, Void> colDelete;

    private final ObservableList<QuestionRow> questionList = FXCollections.observableArrayList();

    private int selectedQuizId = -1;
    private String selectedQuizTitle = "";

    @FXML
    public void initialize() {
        User user = getSerializedUser();

        if (user != null) {
            lblTeacherName.setText(user.getLastName() + ", " + user.getFirstName());
        } else {
            lblTeacherName.setText("Unknown Teacher");
        }

        colQuestion.setCellValueFactory(new PropertyValueFactory<>("question"));
        colAnswer.setCellValueFactory(new PropertyValueFactory<>("answer"));

        addDeleteButton();
    }

    public void setQuizData(int quizId, String quizTitle) {
        this.selectedQuizId = quizId;
        this.selectedQuizTitle = quizTitle;
        lblQuizTitle.setText(quizTitle);
        loadQuestions();
    }

    private void loadQuestions() {
        if (selectedQuizId == -1) return;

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

            tblQuestions.setItems(questionList);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onAddQuestionClick() {
        TextInputDialog questionDialog = new TextInputDialog();
        questionDialog.setTitle("Add Question");
        questionDialog.setHeaderText("Enter Question:");

        questionDialog.showAndWait().ifPresent(question -> {
            TextInputDialog answerDialog = new TextInputDialog();
            answerDialog.setTitle("Add Answer");
            answerDialog.setHeaderText("Enter Answer:");

            answerDialog.showAndWait().ifPresent(answer -> {
                String sql = "INSERT INTO questions (quiz_id, question, answer) VALUES (?, ?, ?)";

                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement pstmt = conn.prepareStatement(sql)) {

                    pstmt.setInt(1, selectedQuizId);
                    pstmt.setString(2, question);
                    pstmt.setString(3, answer);

                    pstmt.executeUpdate();
                    loadQuestions();

                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        });
    }

    private void addDeleteButton() {
        colDelete.setCellFactory(param -> new TableCell<>() {
            private final Button btn = new Button("Delete");

            {
                btn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");

                btn.setOnAction(event -> {
                    QuestionRow row = getTableView().getItems().get(getIndex());

                    String sql = "DELETE FROM questions WHERE id = ?";

                    try (Connection conn = DatabaseConnection.getConnection();
                         PreparedStatement pstmt = conn.prepareStatement(sql)) {

                        pstmt.setInt(1, row.getId());
                        pstmt.executeUpdate();
                        loadQuestions();

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });
    }

    @FXML
    private void onBackClick() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("teacher-view.fxml"));
            Scene scene = new Scene(loader.load());

            Stage stage = (Stage) lblTeacherName.getScene().getWindow();
            stage.setTitle("Teacher Interface");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private User getSerializedUser() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("user.ser"))) {
            return (User) ois.readObject();
        } catch (Exception e) {
            return null;
        }
    }
}