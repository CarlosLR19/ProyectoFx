package com.mycompany.proyectomusicfx.controllers;

import com.mycompany.proyectomusicfx.objects.CD;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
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
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

public class UsuarioController implements Initializable {

    private SqlLib db;
    private String rutaImagen;

    @FXML private TableView<CD> TV1;

    @FXML private TableColumn<CD, Integer> columnaId;
    @FXML private TableColumn<CD, String> columnaTitulo;
    @FXML private TableColumn<CD, String> columnaArtista;
    @FXML private TableColumn<CD, String> columnaGenero;
    @FXML private TableColumn<CD, Double> columnaPrecio;
    @FXML private TableColumn<CD, Integer> columnaStock;
    
    @FXML private TextField tituloField;
    @FXML private TextField artistaField;
    @FXML private TextField generoField;
    @FXML private TextField precioField;
    
    @FXML
    private javafx.scene.image.ImageView imagePortada;


    @FXML private Spinner<Integer> spinnerCantidad;

    private CD cdSeleccionado;
    

   @Override
    public void initialize(URL url, ResourceBundle rb) {

        try {
            db = SqlLib.getInstance("", "", "");
        } catch (SQLException e) {
            System.out.println("Error conexión BD");
        }

        columnaId.setCellValueFactory(new PropertyValueFactory<>("id"));
        columnaTitulo.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        columnaArtista.setCellValueFactory(new PropertyValueFactory<>("artista"));
        columnaGenero.setCellValueFactory(new PropertyValueFactory<>("genero"));
        columnaPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        columnaStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        spinnerCantidad.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1)
        );

        cargarDatosCDs();

        TV1.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {

            if (newSel != null) {

                cdSeleccionado = newSel;

                try {

                    String ruta = newSel.getPortada();

                    if (ruta != null && !ruta.isEmpty()) {

                        javafx.scene.image.Image img =
                                new javafx.scene.image.Image("file:" + ruta);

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

                if (!eliminado) {

                    TV1.getItems().add(
                            new CD(id, titulo, artista, genero, precio, stock, portada, eliminado)
                    );

                }
            }

        } catch (Exception e) {
            System.out.println("Error cargando CDs");
        }
    }

    @FXML
    private void venderCD() {

        if (cdSeleccionado == null) {
            mostrarError("Selecciona un CD primero.");
            return;
        }

        int cantidad = spinnerCantidad.getValue();
        int stockActual = cdSeleccionado.getStock();

        if (cantidad > stockActual) {
            mostrarError("No hay suficiente stock.");
            return;
        }

        int nuevoStock = stockActual - cantidad;

        db.setStock(cdSeleccionado.getId(), nuevoStock);

        mostrarInfo("Venta realizada correctamente.");

        cargarDatosCDs();
    }

    private void mostrarError(String mensaje) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarInfo(String mensaje) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Venta");
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    
    @FXML
    private void salir(ActionEvent event) throws IOException {

        Parent root = FXMLLoader.load(
            getClass().getResource("/scenes/login.fxml")
        );

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }
}