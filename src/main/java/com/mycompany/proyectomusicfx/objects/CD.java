package com.mycompany.proyectomusicfx.objects;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 * La clase CD representa un disco musical con propiedades compatibles con JavaFX,
 * permitiendo el enlace de datos (data binding).
 * 
 * Atributos:
 * - id: Identificador único del CD.
 * - titulo: Título del CD.
 * - artista: Nombre del artista o banda.
 * - genero: Género musical.
 * - precio: Precio del CD.
 * - stock: Cantidad disponible en inventario.
 * - portada: Ruta de la imagen de la portada.
 * 
 * Métodos:
 * - Constructor: Inicializa todos los atributos.
 * - Getters: Obtienen el valor actual de cada atributo.
 * - Properties: Devuelven la propiedad JavaFX correspondiente para binding.
 * 
 * @author carlos / cesar / ninoa
 * @version 2.0
 * @since 23/02/2026
 */
public class CD {

    private final IntegerProperty id;
    private final StringProperty titulo;
    private final StringProperty artista;
    private final StringProperty genero;
    private final DoubleProperty precio;
    private final IntegerProperty stock;
    private final StringProperty portada;
    private final BooleanProperty eliminado;

    /**
     * Constructor de la clase CD.
     * 
     * @param id Identificador único del CD.
     * @param titulo Título del CD.
     * @param artista Nombre del artista o banda.
     * @param genero Género musical.
     * @param precio Precio del CD.
     * @param stock Cantidad disponible en inventario.
     * @param portada Ruta de la imagen de la portada.
     */
    public CD(int id, String titulo, String artista, String genero, double precio, int stock, String portada, boolean eliminado) {

    this.id = new SimpleIntegerProperty(id);
    this.titulo = new SimpleStringProperty(titulo);
    this.artista = new SimpleStringProperty(artista);
    this.genero = new SimpleStringProperty(genero);
    this.precio = new SimpleDoubleProperty(precio);
    this.stock = new SimpleIntegerProperty(stock);
    this.portada = new SimpleStringProperty(portada);
    this.eliminado = new SimpleBooleanProperty(eliminado);
}

    // =========================
    // Getters y Properties
    // =========================

    public int getId() {
        return id.get();
    }

    public IntegerProperty idProperty() {
        return id;
    }

    public String getTitulo() {
        return titulo.get();
    }

    public StringProperty tituloProperty() {
        return titulo;
    }

    public String getArtista() {
        return artista.get();
    }

    public StringProperty artistaProperty() {
        return artista;
    }

    public String getGenero() {
        return genero.get();
    }

    public StringProperty generoProperty() {
        return genero;
    }

    public double getPrecio() {
        return precio.get();
    }

    public DoubleProperty precioProperty() {
        return precio;
    }

    public int getStock() {
        return stock.get();
    }

    public IntegerProperty stockProperty() {
        return stock;
    }

    public String getPortada() {
        return portada.get();
    }

    public StringProperty portadaProperty() {
        return portada;
    }
    
    public boolean isEliminado() {
    return eliminado.get();
}

public void setEliminado(boolean eliminado) {
    this.eliminado.set(eliminado);
}

public BooleanProperty eliminadoProperty() {
    return eliminado;
}

    /**
     * Representación en texto del CD (usualmente usada en ComboBox o ListView).
     */
    @Override
    public String toString() {
        return getTitulo();
    }
}