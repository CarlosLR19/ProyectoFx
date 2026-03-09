package com.mycompany.proyectomusicfx.controllers;

import com.mycompany.proyectomusicfx.objects.CD;
import java.io.File;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.TableCell;
import javafx.scene.control.TextField;

import lib.SqlLib;

import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;



public class AdminController implements Initializable {

    private SqlLib db;
    private CD cdSeleccionado;
    private String rutaImagen;
    
    @FXML private TableView<CD> TV1;

    @FXML private TableColumn<CD, Integer> columnaId;
    @FXML private TableColumn<CD, String> columnaTitulo;
    @FXML private TableColumn<CD, String> columnaArtista;
    @FXML private TableColumn<CD, String> columnaGenero;
    @FXML private TableColumn<CD, Double> columnaPrecio;
    @FXML private TableColumn<CD, Integer> columnaStock;
    @FXML private TableColumn<CD, String> columnaPortada;
    @FXML private TableColumn<CD, Boolean> columnaEstatus;

    @FXML private TextField tituloField;
    @FXML private TextField artistaField;
    @FXML private TextField generoField;
    @FXML private TextField precioField;
    @FXML private TextField stockField;

    
    @FXML
    private ImageView imagePortada;
    
    
     @FXML
    private Button JB2; // Botón para abrir la ventana de creación de usuario
    

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        try {
            db = SqlLib.getInstance("", "", "");
        } catch (SQLException e) {
            System.err.println("Error al conectar BD: " + e.getMessage());
        }

        // Configuración de columnas
        columnaId.setCellValueFactory(new PropertyValueFactory<>("id"));
        columnaTitulo.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        columnaArtista.setCellValueFactory(new PropertyValueFactory<>("artista"));
        columnaGenero.setCellValueFactory(new PropertyValueFactory<>("genero"));
        columnaPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        columnaStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        columnaPortada.setCellValueFactory(new PropertyValueFactory<>("portada"));
        columnaEstatus.setCellValueFactory(new PropertyValueFactory<>("eliminado"));

        // Mostrar Activo / Eliminado en vez de true/false
        columnaEstatus.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Boolean eliminado, boolean empty) {
                super.updateItem(eliminado, empty);
                if (empty || eliminado == null) {
                    setText(null);
                } else {
                    setText(eliminado ? "Eliminado" : "Activo");
                }
            }
        });

        cargarDatosCDs();

        // Detectar selección en la tabla
        // Detectar selección en la tabla
    TV1.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {

        if (newSelection != null) {

            cdSeleccionado = newSelection;

            tituloField.setText(newSelection.getTitulo());
            artistaField.setText(newSelection.getArtista());
            generoField.setText(newSelection.getGenero());
            precioField.setText(String.valueOf(newSelection.getPrecio()));
            stockField.setText(String.valueOf(newSelection.getStock()));
            rutaImagen = newSelection.getPortada();

            // Cargar imagen de portada
            try {

                String ruta = newSelection.getPortada();

                if (ruta != null && !ruta.isEmpty()) {

                    Image img = new Image("file:" + ruta);
                    imagePortada.setImage(img);

                } else {
                    imagePortada.setImage(null);
                }

            } catch (Exception e) {
                System.out.println("Error cargando imagen");
            }
        }
     });
    }
    

    // CARGAR DATOS
    private void cargarDatosCDs() {
        try {
            List<String[]> cds = db.cargarDatosCDs();
            TV1.getItems().clear();

            for (String[] cd : cds) {

                int id = Integer.parseInt(cd[0]);
                String titulo = cd[1];
                String artista = cd[2];
                String genero = cd[3];
                double precio = Double.parseDouble(cd[4]);
                int stock = Integer.parseInt(cd[5]);
                String portada = cd[6];
                boolean eliminado = cd[7].equals("1");

                TV1.getItems().add(
                        new CD(id, titulo, artista, genero, precio, stock, portada, eliminado)
                );
            }

        } catch (SQLException e) {
            System.err.println("Error al cargar CDs: " + e.getMessage());
        }
    }

    // AGREGAR
    @FXML
    private void addCD() {
        try {

            String titulo = tituloField.getText();
            String artista = artistaField.getText();
            String genero = generoField.getText();
            double precio = Double.parseDouble(precioField.getText());
            int stock = Integer.parseInt(stockField.getText());
            String portada = rutaImagen;
            db.addCD(titulo, artista, genero, precio, stock, portada);

            limpiarCampos();
            cargarDatosCDs();

        } catch (Exception e) {
            mostrarError("Error al agregar CD");
        }
    }

    // BORRADO LÓGICO
    @FXML
    private void removeCD() {

        CD seleccionado = TV1.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarError("Selecciona un CD primero.");
            return;
        }

        db.removeCD(seleccionado.getId());
        cargarDatosCDs();
    }

    // GUARDAR CAMBIOS
    @FXML
    private void guardarCambios() {

        if (cdSeleccionado == null) {
            mostrarError("Selecciona un CD primero.");
            return;
        }

        try {

            String titulo = tituloField.getText();
            String artista = artistaField.getText();
            String genero = generoField.getText();
            double precio = Double.parseDouble(precioField.getText());
            int stock = Integer.parseInt(stockField.getText());
            String portada = rutaImagen;

            db.setTitulo(cdSeleccionado.getId(), titulo);
            db.setArtista(cdSeleccionado.getId(), artista);
            db.setGenero(cdSeleccionado.getId(), genero);
            db.setPrecio(cdSeleccionado.getId(), precio);
            db.setStock(cdSeleccionado.getId(), stock);
            db.setPortada(cdSeleccionado.getId(), portada);

            limpiarCampos();
            cargarDatosCDs();

            cdSeleccionado = null;

        } catch (Exception e) {
            mostrarError("Error al guardar cambios.");
        }
    }

    // UTILIDADES
    private void limpiarCampos() {

        tituloField.clear();
        artistaField.clear();
        generoField.clear();
        precioField.clear();
        stockField.clear();
        rutaImagen = null;
        imagePortada.setImage(null);
    }

    private void mostrarError(String mensaje) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    
    @FXML
    private void salir(javafx.event.ActionEvent event) {

        try {

            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/scenes/login.fxml")
            );

            javafx.scene.Parent root = loader.load();

            javafx.stage.Stage stage = (javafx.stage.Stage) 
                    ((javafx.scene.Node) event.getSource()).getScene().getWindow();

            stage.setScene(new javafx.scene.Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void seleccionarImagen() {

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Seleccionar portada");

        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg")
        );

        File archivo = fileChooser.showOpenDialog(null);

        if (archivo != null) {

            rutaImagen = archivo.getAbsolutePath();

            Image img = new Image("file:" + archivo.getAbsolutePath());
            imagePortada.setImage(img);
        }
    }
    
        @FXML
    private void openAdminUserEdit(ActionEvent event) throws IOException {

        Parent root = FXMLLoader.load(getClass().getResource("/scenes/adminUserEdit.fxml"));

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

        stage.setScene(new Scene(root));
        stage.show();
    }
}