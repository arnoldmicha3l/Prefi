package com.csit228.csit228_prefinal;

import com.csit228.csit228_prefinal.data.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.FileOutputStream;
import java.io.ObjectOutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginController {

    @FXML
    private AnchorPane rootPane;

    @FXML
    private TextField txtUsername;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Label lblError;

    @FXML
    public void initialize() {
        lblError.setVisible(false);

        txtUsername.textProperty().addListener((obs, oldVal, newVal) -> lblError.setVisible(false));
        txtPassword.textProperty().addListener((obs, oldVal, newVal) -> lblError.setVisible(false));
    }

    @FXML
    private void onLoginClick() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            lblError.setText("Username and password are required.");
            lblError.setVisible(true);
            return;
        }

        User user = getUser(username, password);

        if (user == null) {
            lblError.setText("Invalid username or password.");
            lblError.setVisible(true);
            return;
        }

        serializeUser(user);

        try {
            if (user.getType() == 1) {
                openScene("teacher-view.fxml", "Teacher Interface");
            } else {
                openScene("student-view.fxml", "Student Interface");
            }
        } catch (Exception e) {
            lblError.setText("Unable to open next screen.");
            lblError.setVisible(true);
            e.printStackTrace();
        }
    }

    private User getUser(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getInt("type")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    private void serializeUser(User user) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("user.ser"))) {
            oos.writeObject(user);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openScene(String fxmlFile, String title) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
        Scene scene = new Scene(loader.load());

        Stage stage = (Stage) rootPane.getScene().getWindow();
        stage.setTitle(title);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }
}