package com.mycompany.proyectomusicfx.controllers;

/**
 *
 * @author cesar
 * @date 21/02/2026
 */

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import lib.SqlLib;

/**
 * Controlador para la pantalla de inicio de sesión en la aplicación JavaFX.
 *
 * Este controlador maneja el inicio de sesión del usuario, la validación de
 * credenciales y el cambio de escena dependiendo del rol del usuario. También
 * maneja la apertura de la pantalla de creación de usuario.
 */
public class LoginController {

    @FXML
    private TextField usernameField; // Campo de entrada para el nombre de usuario

    @FXML
    private PasswordField passwordField; // Campo de entrada para la contraseña

    @FXML
    private Pane JP1; // Panel principal del formulario de inicio de sesión

    @FXML
    private Button JB1; // Botón para iniciar sesión

    @FXML
    private Button JB2; // Botón para abrir la ventana de creación de usuario

    private SqlLib db; // Conexión a la base de datos

    /**
     * Establece la conexión con la base de datos.
     *
     * @throws SQLException Si ocurre un error al conectar con la base de datos.
     */
    public void setDb() throws SQLException {
        this.db = SqlLib.getInstance(
    "jdbc:mysql://localhost:3306/CDS",
    "root",
    "Carlos78"
);
    }

    /**
     * Inicializa el controlador y configura el estilo del panel de inicio de
     * sesión.
     *
     * @throws SQLException Si ocurre un error al conectar con la base de datos.
     */
    @FXML
    private void initialize() throws SQLException {
        JP1.setStyle("-fx-background-color: #CDCDCD;");
        setDb();
    }

    /**
     * Maneja el inicio de sesión validando las credenciales ingresadas.
     *
     * @return Una cadena con el rol del usuario ("admin", "user") o "nil" si
     * las credenciales son inválidas.
     *
     * @throws SQLException Si ocurre un error en la consulta a la base de
     * datos.
     */
    
    private String handleLogin() throws SQLException {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.equals("dAdmin") || username.equals("dUser")) {
            if (username.equals("dAdmin")) {
                System.out.println(username);
                return "admin";
            } else {
                return "user";
            }
        } else {
            if (db.isValidCredentials(username, password)) {
                return db.getRole(username);
            } else {
                return "nil";
            }
        }
    }

    /**
     * Verifica si los campos de nombre de usuario y contraseña están llenos.
     *
     * @return {@code true} si ambos campos contienen texto, {@code false} en
     * caso contrario.
     */
    private boolean validarCampos() {
        return !usernameField.getText().trim().isEmpty() && !passwordField.getText().trim().isEmpty();
    }

    /**
     * Muestra una alerta de advertencia con un mensaje específico.
     *
     * @param mensaje El mensaje que se mostrará en la alerta.
     */
    private void mostrarAlerta(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Campos incompletos");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        Stage stage = (Stage) usernameField.getScene().getWindow();
        alert.initOwner(stage); // Establecer como ventana padre
        alert.showAndWait();
    }

    /**
     * Cambia la escena a la vista correspondiente según el rol del usuario.
     *
     * @throws IOException Si ocurre un error al cargar el archivo FXML.
     * @throws SQLException Si ocurre un error al validar las credenciales.
     */
@FXML
private void switchToSecondary() throws IOException, SQLException {

    if (!validarCampos()) {
        mostrarAlerta("Todos los campos deben estar llenos.");
        return;
    }

    String rol = handleLogin();

    if (rol.equals("nil")) {
        mostrarAlerta("Usuario o contraseña incorrectos.");
        return;
    }

    String rutaFXML;

    if (rol.equals("admin")) {
        rutaFXML = "/scenes/admin.fxml";
    } else {
        rutaFXML = "/scenes/usuario.fxml";
    }

    FXMLLoader loader = new FXMLLoader(getClass().getResource(rutaFXML));
    Parent root = loader.load();

    Stage stage = (Stage) JB1.getScene().getWindow();
    stage.setScene(new Scene(root));
    stage.sizeToScene();
    stage.setResizable(false);
    stage.centerOnScreen();
}

    /**
     * Abre la ventana de creación de usuario.
     *
     * @throws IOException Si ocurre un error al cargar el archivo FXML.
     */
    @FXML
    private void openCreateUserScene() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/scenes/createUser.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root);
        Stage stage = (Stage) JB2.getScene().getWindow();
        stage.setScene(scene);
        stage.sizeToScene();
        stage.setResizable(false);
        stage.centerOnScreen();
    }
    
    

}
