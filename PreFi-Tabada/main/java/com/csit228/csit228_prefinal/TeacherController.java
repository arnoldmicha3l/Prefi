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
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class TeacherController {

    @FXML
    private Label lblTeacherName;

    @FXML
    private TableView<QuizRow> tblTeacherQuizzes;

    @FXML
    private TableColumn<QuizRow, String> colQuizName;

    @FXML
    private TableColumn<QuizRow, Integer> colNumItems;

    @FXML
    private TableColumn<QuizRow, Void> colView;

    private final ObservableList<QuizRow> quizList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        User user = getSerializedUser();

        if (user != null) {
            lblTeacherName.setText(user.getLastName() + ", " + user.getFirstName());
        } else {
            lblTeacherName.setText("Unknown Teacher");
        }

        colQuizName.setCellValueFactory(new PropertyValueFactory<>("quizName"));
        colNumItems.setCellValueFactory(new PropertyValueFactory<>("numItems"));

        addViewButton();
        loadQuizzes();
    }

    private void loadQuizzes() {
        String sql = "SELECT id, quiz_name, num_items FROM quizzes";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            quizList.clear();

            while (rs.next()) {
                quizList.add(new QuizRow(
                        rs.getInt("id"),
                        rs.getString("quiz_name"),
                        rs.getInt("num_items")
                ));
            }

            tblTeacherQuizzes.setItems(quizList);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addViewButton() {
        colView.setCellFactory(param -> new TableCell<>() {
            private final Button btn = new Button("View");

            {
                btn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");

                btn.setOnMouseEntered(e ->
                        btn.setStyle("-fx-background-color: #1976D2; -fx-text-fill: white;"));

                btn.setOnMouseExited(e ->
                        btn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;"));

                btn.setOnAction(event -> {
                    QuizRow quiz = getTableView().getItems().get(getIndex());

                    try {
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("edit-view.fxml"));
                        Scene scene = new Scene(loader.load());

                        EditController controller = loader.getController();
                        controller.setQuizData(quiz.getId(), quiz.getQuizName());

                        Stage stage = (Stage) tblTeacherQuizzes.getScene().getWindow();
                        stage.setTitle("Edit Interface");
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
        try {
            File file = new File("user.ser");
            if (file.exists()) {
                file.delete();
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("login-view.fxml"));
            Scene scene = new Scene(loader.load());

            Stage stage = (Stage) lblTeacherName.getScene().getWindow();
            stage.setTitle("CSIT228 Prefinal");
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