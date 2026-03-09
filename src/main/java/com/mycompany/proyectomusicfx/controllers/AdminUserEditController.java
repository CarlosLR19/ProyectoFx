package com.mycompany.proyectomusicfx.controllers;

import com.mycompany.proyectomusicfx.objects.Usuario;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import lib.SqlLib;

public class AdminUserEditController implements Initializable {

    private SqlLib db;
    private Usuario usuarioSeleccionado;

    @FXML
    private TableView<Usuario> TV1;

    @FXML
    private TableColumn<Usuario, Integer> columnaId;

    @FXML
    private TableColumn<Usuario, String> columnaNombre;

    @FXML
    private TableColumn<Usuario, String> columnaRol;
    
    @FXML
    private TableColumn<Usuario, String> columnaContrasena;
    

    @FXML
    private TextField nombreField;

    @FXML
    private TextField contrasenaField;

    @FXML
    private TextField rolField ;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        try {
            db = SqlLib.getInstance("", "", "");
        } catch (SQLException e) {
            System.out.println("Error conexión BD");
        }

        columnaId.setCellValueFactory(new PropertyValueFactory<>("id"));
        columnaNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        columnaRol.setCellValueFactory(new PropertyValueFactory<>("rol"));
        columnaContrasena.setCellValueFactory(new PropertyValueFactory<>("contrasena"));

        cargarUsuarios();

        // Cuando se selecciona un usuario en la tabla
        TV1.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {

            if (newSel != null) {

                usuarioSeleccionado = newSel;

                nombreField.setText(newSel.getNombre());
                contrasenaField.setText(newSel.getContrasena());
                rolField.setText(newSel.getRol());

            }

        });
    }

    private void cargarUsuarios() {

        try {

            List<String[]> usuarios = db.cargarUsuarios();

            TV1.getItems().clear();

            for (String[] u : usuarios) {

                int id = Integer.parseInt(u[0]);
                String rol = u[1];
                String nombre = u[2];
                String contrasena = u[3];

                TV1.getItems().add(new Usuario(id, nombre, contrasena, rol));

            }

        } catch (Exception e) {
        System.out.println("Error cargando usuarios");
        e.printStackTrace();
        }
    }

    // AGREGAR USUARIO
    @FXML
    private void agregarUsuario() {

        try {

            String nombre = nombreField.getText();
            String password = contrasenaField.getText();
            String rol = rolField.getText();

            db.createUser(nombre, password, rol);

            limpiarCampos();
            cargarUsuarios();
            
            if(!rol.equalsIgnoreCase("admin") && !rol.equalsIgnoreCase("usuario")){
            mostrarError("El rol debe ser 'admin' o 'usuario'");
            return;
    }

        } catch (Exception e) {
            mostrarError("Error al agregar usuario");
        }
    }

    // GUARDAR CAMBIOS
    @FXML
    private void guardarCambios() {

        if (usuarioSeleccionado == null) {
            mostrarError("Selecciona un usuario primero");
            return;
        }

        try {

            String nombre = nombreField.getText();
            String password = contrasenaField.getText();
            String rol = rolField.getText();

            db.setUsername(usuarioSeleccionado.getId(), nombre);
            db.setUserPassword(usuarioSeleccionado.getId(), password);
            db.setRol(usuarioSeleccionado.getId(), rol);

            limpiarCampos();
            cargarUsuarios();

            usuarioSeleccionado = null;

        } catch (Exception e) {
            mostrarError("Error guardando cambios");
        }
    }

    private void limpiarCampos() {

        nombreField.clear();
        contrasenaField.clear();
        rolField.clear();
    }

    private void mostrarError(String mensaje) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    
    @FXML
    private void eliminarUsuario() {

        if (usuarioSeleccionado == null) {
            mostrarError("Selecciona un usuario primero.");
            return;
        }

        db.removeUser(usuarioSeleccionado.getId());

        mostrarInfo("Usuario eliminado correctamente.");

        limpiarCampos();
        cargarUsuarios();

        usuarioSeleccionado = null;
    }

    private void mostrarInfo(String mensaje) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Información");
        alert.setContentText(mensaje);
        alert.showAndWait();
    }      
    
    @FXML
    private void salir(ActionEvent event) throws IOException {

        Parent root = FXMLLoader.load(
            getClass().getResource("/scenes/admin.fxml")
        );

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }
}