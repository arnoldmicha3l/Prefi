package com.csit228.csit228_prefinal;

import com.csit228.csit228_prefinal.data.QuizRow;
import com.csit228.csit228_prefinal.data.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.util.Optional;

public class StudentController {

    @FXML
    private Label lblStudentName;

    @FXML
    private TableView<QuizRow> tblStudentQuizzes;

    @FXML
    private TableColumn<QuizRow, String> colQuizName;

    @FXML
    private TableColumn<QuizRow, String> colScore;

    @FXML
    private TableColumn<QuizRow, Void> colAnswer;

    private final ObservableList<QuizRow> quizList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        User user = getSerializedUser();

        if (user != null) {
            lblStudentName.setText(user.getLastName() + ", " + user.getFirstName());
        } else {
            lblStudentName.setText("Unknown Student");
        }

        colQuizName.setCellValueFactory(new PropertyValueFactory<>("quizName"));
        colScore.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty("Not Taken"));

        tblStudentQuizzes.setPlaceholder(new Label("No quizzes available."));
        addAnswerButton();
        loadQuizzes();
    }

    private void loadQuizzes() {
        String sql = "SELECT id, quiz_name, num_items FROM quizzes";

        try (java.sql.Connection conn = DatabaseConnection.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql);
             java.sql.ResultSet rs = pstmt.executeQuery()) {

            quizList.clear();

            while (rs.next()) {
                quizList.add(new QuizRow(
                        rs.getInt("id"),
                        rs.getString("quiz_name"),
                        rs.getInt("num_items")
                ));
            }

            tblStudentQuizzes.setItems(quizList);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addAnswerButton() {
        colAnswer.setCellFactory(param -> new TableCell<>() {
            private final Button btn = new Button("Answer");

            {
                btn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");

                btn.setOnMouseEntered(e ->
                        btn.setStyle("-fx-background-color: #1976D2; -fx-text-fill: white;"));

                btn.setOnMouseExited(e ->
                        btn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;"));

                btn.setOnAction(event -> {
                    QuizRow quiz = getTableView().getItems().get(getIndex());

                    try {
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("quiz-view.fxml"));
                        Scene scene = new Scene(loader.load());

                        QuizController controller = loader.getController();
                        controller.setQuizData(quiz.getId(), quiz.getQuizName(), quiz.getNumItems());

                        Stage stage = (Stage) tblStudentQuizzes.getScene().getWindow();
                        stage.setTitle("Quiz Interface");
                        stage.setScene(scene);
                        stage.setResizable(false);
                        stage.show();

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
    private void onLogoutClick() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Logout");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to logout?");

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                File file = new File("user.ser");
                if (file.exists()) {
                    file.delete();
                }

                FXMLLoader loader = new FXMLLoader(getClass().getResource("login-view.fxml"));
                Scene scene = new Scene(loader.load());

                Stage stage = (Stage) lblStudentName.getScene().getWindow();
                stage.setTitle("CSIT228 Prefinal");
                stage.setScene(scene);
                stage.setResizable(false);
                stage.show();

            } catch (Exception e) {
                e.printStackTrace();
            }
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