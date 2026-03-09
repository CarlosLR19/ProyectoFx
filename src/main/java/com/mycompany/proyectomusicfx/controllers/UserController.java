/**
 * Controlador para la vista de usuario en la aplicación.
 * Este controlador maneja la interacción del usuario con la lista de plantas,
 * mostrando los detalles de la planta seleccionada y permitiendo la navegación
 * de regreso a la pantalla de inicio de sesión.
 *
 * @author dard
 */
package com.mycompany.proyectomusicfx.controllers;

import com.mycompany.proyectomusicfx.objects.CD;
import java.io.IOException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import lib.SqlLib;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

import java.util.stream.Collectors;

public class UserController implements Initializable {

   @FXML 
   private ListView<String> listaCDs;
   
    @FXML 
    private Label tituloLabel;
    
    @FXML 
    private Label artistaLabel;
    
    @FXML 
    private Label generoLabel;
    
    @FXML 
    private Label precioLabel;
    
    @FXML 
    private Label stockLabel;
    
    @FXML 
    private ImageView portadaImage;
    
    @FXML 
    private TextField buscadorTextField;
    
    @FXML 
    private Button buscarButton;

    private ObservableList<CD> cdsList;
    
    private ObservableList<String> nombresCDs;

    /**
     * Inicializa el controlador después de que se haya cargado su elemento
     * raíz.
     *
     * @param url La ubicación utilizada para resolver rutas relativas para el
     * objeto raíz.
     * @param resourceBundle Los recursos utilizados para localizar el objeto
     * raíz.
     */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        try {
            cargarDatos();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        listaCDs.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                mostrarDetalleCD(newVal);
            }
        });

        buscarButton.setOnAction(e -> buscarCD());
    }

    /**
     * Carga los datos de las plantas desde la base de datos y los muestra en la
     * lista.
     *
     * @throws SQLException Si ocurre un error al acceder a la base de datos.
     */
   private void cargarDatos() throws SQLException {

    cdsList = FXCollections.observableArrayList();
    nombresCDs = FXCollections.observableArrayList();

    SqlLib db = SqlLib.getInstance("jdbc:mysql://localhost:3306/db", "root", "contraseña");

    List<String[]> datos = db.cargarDatosCDs();

    for (String[] cd : datos) {

        boolean eliminado = cd[7].equals("1");

        CD nuevo = new CD(
                Integer.parseInt(cd[0]),
                cd[1],
                cd[2],
                cd[3],
                Double.parseDouble(cd[4]),
                Integer.parseInt(cd[5]),
                cd[6],
                eliminado
        );

        if (!eliminado) {
            cdsList.add(nuevo);
            nombresCDs.add(cd[1]);
        }
    }

    listaCDs.setItems(nombresCDs);
}

    /**
     * Muestra los detalles de la planta seleccionada en la interfaz de usuario.
     *
     * @param nombrePlantaSeleccionada El nombre de la planta seleccionada.
     */
    private void mostrarDetalleCD(String tituloSeleccionado) {

        CD seleccionado = cdsList.stream()
                .filter(cd -> cd.getTitulo().equals(tituloSeleccionado))
                .findFirst()
                .orElse(null);

        if (seleccionado != null) {

            tituloLabel.setText(seleccionado.getTitulo());
            artistaLabel.setText("Artista: " + seleccionado.getArtista());
            generoLabel.setText("Género: " + seleccionado.getGenero());
            precioLabel.setText("Precio: $" + seleccionado.getPrecio());
            stockLabel.setText("Stock: " + seleccionado.getStock());

            if (seleccionado.getPortada() != null && !seleccionado.getPortada().isEmpty()) {
                portadaImage.setImage(new Image(seleccionado.getPortada()));
            } else {
                portadaImage.setImage(null);
            }
        }
    }

    /**
     * Filtra la lista de plantas según el texto ingresado en el buscador.
     */
    @FXML
    private void buscarCD() {

        String texto = buscadorTextField.getText().toLowerCase();

        List<String> filtrados = nombresCDs.stream()
                .filter(nombre -> nombre.toLowerCase().contains(texto))
                .collect(Collectors.toList());

        listaCDs.setItems(FXCollections.observableArrayList(filtrados));
    }

    /**
     * Cambia la escena actual a la pantalla de inicio de sesión.
     */
    @FXML
    private void switchToLogin() {

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/scenes/login.fxml"));
            Parent root = loader.load();
            Scene scene = listaCDs.getScene();
            scene.setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
