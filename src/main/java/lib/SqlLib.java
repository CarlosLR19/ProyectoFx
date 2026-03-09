
package lib;

/**
 *
 * @author cesar
 * @date 21/02/2026
 */


/**
 * Clase que proporciona métodos para interactuar con una base de datos SQL.
 * Permite realizar operaciones como la conexión a la base de datos, la gestión
 * de usuarios, la gestión de plantas, y la verificación de credenciales.
 *
 * @author dard
 */

import java.sql.Connection;
import org.mindrot.jbcrypt.BCrypt;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

public class SqlLib {

    private static SqlLib instance;
    private Connection connection;
    private final String url;
    private final String username;
    private final String password;


    // CONSTRUCTOR
    private SqlLib(String url, String username, String password) throws SQLException {
        if (url == null || url.isBlank() || username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Credenciales vacías");
        }

        this.url = url;
        this.username = username;
        this.password = password;

        connect();
    }

    private void connect() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(url, username, password);
            System.out.println("Conexión establecida.");
        } catch (Exception e) {
            throw new SQLException("Error al conectar: " + e.getMessage());
        }
    }

    public static SqlLib getInstance(String url, String username, String password) throws SQLException {
        if (instance == null) {
            instance = new SqlLib(url, username, password);
        }
        return instance;
    }
    
    

   /**
     * Genera un hash de la contraseña proporcionada utilizando BCrypt.
     *
     * @param password La contraseña a hashear.
     * @return El hash de la contraseña.
     */
    /**
     * Genera un hash de la contraseña proporcionada utilizando BCrypt.
     *
     * @param password La contraseña a hashear.
     * @return El hash de la contraseña.
     */
    public String generateHash(String password) {
        String salt = BCrypt.gensalt(12);
        return BCrypt.hashpw(password, salt);
    }

    // LOGIN
    public boolean isValidCredentials(String user, String pass) throws SQLException {

        String sql = "SELECT contrasena FROM usuario WHERE nombre = ? AND is_deleted = 0";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, user);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String storedHash = rs.getString("contrasena");
                return BCrypt.checkpw(pass, storedHash);
            }
        }

        return false;
    }

    public String getRole(String user) throws SQLException {

        String sql = "SELECT rol FROM usuario WHERE nombre = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, user);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("rol");
            }
        }

        return null;
    }

    // USUARIOS
    public boolean createUser(String rol, String user, String pass) {

        String hashed = generateHash(pass);

        String sql = "INSERT INTO usuario(nombre, contrasena, rol) VALUES (?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, user);
            ps.setString(2, hashed);
            ps.setString(3, rol);

            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            return false;
        }
    }

    public boolean removeUser(int id) {

        String sql = "UPDATE usuario SET is_deleted = 1 WHERE id_usuario = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    public List<String[]> cargarUsuarios() throws SQLException {

    List<String[]> lista = new ArrayList<>();

    String sql = "SELECT id_usuario, nombre, contrasena, rol FROM usuario WHERE is_deleted = 0";

    try (PreparedStatement ps = connection.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            String[] user = new String[4];

            user[0] = rs.getString("id_usuario");
            user[1] = rs.getString("rol");
            user[2] = rs.getString("nombre");
            user[3] = rs.getString("contrasena");

            lista.add(user);
        }
    }

    return lista;
}

    // CD
    public boolean addCD(String titulo, String artista, String genero,
                         double precio, int stock, String portada) {

        String sql = "INSERT INTO cd(titulo, artista, genero, precio, stock, portada_ruta) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, titulo);
            ps.setString(2, artista);
            ps.setString(3, genero);
            ps.setDouble(4, precio);
            ps.setInt(5, stock);
            ps.setString(6, portada);

            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
        e.printStackTrace(); // ← IMPORTANTE PARA DEBUG
        return false;
    }
    }

    // Borrado lógico
    public boolean removeCD(int id) {

        String sql = "UPDATE cd SET is_deleted = 1 WHERE id_cd = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    // EDITAR CAMPO POR CAMPO
    public boolean setTitulo(int id, String titulo) {
        return updateField("titulo", titulo, id);
    }

    public boolean setArtista(int id, String artista) {
        return updateField("artista", artista, id);
    }

    public boolean setGenero(int id, String genero) {
        return updateField("genero", genero, id);
    }

    public boolean setPrecio(int id, double precio) {
        return updateFieldDouble("precio", precio, id);
    }

    public boolean setStock(int id, int stock) {
        return updateFieldInt("stock", stock, id);
    }

    public boolean setPortada(int id, String portada) {
        return updateField("portada_ruta", portada, id);
    }

    private boolean updateField(String campo, String valor, int id) {

        String sql = "UPDATE cd SET " + campo + " = ? WHERE id_cd = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, valor);
            ps.setInt(2, id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private boolean updateFieldDouble(String campo, double valor, int id) {

        String sql = "UPDATE cd SET " + campo + " = ? WHERE id_cd = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDouble(1, valor);
            ps.setInt(2, id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private boolean updateFieldInt(String campo, int valor, int id) {

        String sql = "UPDATE cd SET " + campo + " = ? WHERE id_cd = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, valor);
            ps.setInt(2, id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    // CARGAR CDS
    public List<String[]> cargarDatosCDs() throws SQLException {

        List<String[]> lista = new ArrayList<>();

        String sql = "SELECT id_cd AS id,\n" + "       titulo,\n" +
            "       artista,\n" +
            "       genero,\n" +
            "       precio,\n" +
            "       stock,\n" +
            "       portada_ruta AS portada,\n" +
            "       is_deleted AS eliminado\n" +
            "FROM cd;";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String[] cd = new String[8];

                cd[0] = rs.getString("id");
                cd[1] = rs.getString("titulo");
                cd[2] = rs.getString("artista");
                cd[3] = rs.getString("genero");
                cd[4] = rs.getString("precio");
                cd[5] = rs.getString("stock");
                cd[6] = rs.getString("portada");
                cd[7] = rs.getString("eliminado");

                lista.add(cd);
            }
        }

        return lista;
    }
    
    public boolean setUsername(int id, String nuevoNombre) {

        String sql = "UPDATE usuario SET nombre = ? WHERE id_usuario = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, nuevoNombre);
            ps.setInt(2, id);

            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            return false;
        }
    }

    public boolean setUserPassword(int id, String nuevaPassword) {

        String hashed = generateHash(nuevaPassword);

        String sql = "UPDATE usuario SET contrasena = ? WHERE id_usuario = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, hashed);
            ps.setInt(2, id);

            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            return false;
        }
    }
    
    public void setRol(int id, String rol) {

    try {

        String sql = "UPDATE usuarios SET rol = ? WHERE id = ?";

        PreparedStatement ps = connection.prepareStatement(sql);

        ps.setString(1, rol);
        ps.setInt(2, id);

        ps.executeUpdate();

        ps.close();

    } catch (SQLException e) {

        System.out.println("Error al actualizar rol: " + e.getMessage());

    }
}

    public void close() throws SQLException {
        if (connection != null) {
            connection.close();
        }
    }

    public boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}