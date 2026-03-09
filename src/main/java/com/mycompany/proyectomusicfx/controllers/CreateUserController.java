package com.mycompany.proyectomusicfx.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Button;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import lib.SqlLib;
import java.io.IOException;

public class CreateUserController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private ComboBox<String> roleBox;

    @FXML
    private Button backButton;

    // ⚠️ Cambia estos datos por los tuyos reales
    private final String URL = "jdbc:mysql://localhost:3306/CDS";
    private final String USER = "root";
    private final String PASS = "cesar1734";

    @FXML
    public void initialize() {
        roleBox.getItems().addAll("admin", "user");
    }

    @FXML
    private void handleCreateUser() {

        String username = usernameField.getText();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        String role = roleBox.getValue();

        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() || role == null) {
            System.out.println("Todos los campos son obligatorios");
            return;
        }

        if (!password.equals(confirmPassword)) {
            System.out.println("Las contraseñas no coinciden");
            return;
        }

        try {
            SqlLib sql = SqlLib.getInstance(URL, USER, PASS);
            sql.createUser(role, username, password);

            System.out.println("Usuario creado correctamente");

            usernameField.clear();
            passwordField.clear();
            confirmPasswordField.clear();
            roleBox.getSelectionModel().clearSelection();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBack(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/scenes/login.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) backButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}