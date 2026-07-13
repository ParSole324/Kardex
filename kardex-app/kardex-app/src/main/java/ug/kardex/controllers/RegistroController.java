package ug.kardex.controllers;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import ug.kardex.util.AlertUtil;

public class RegistroController {
    @FXML private TextField txtNuevoUsuario;
    @FXML private PasswordField txtNuevaContrasena;
    @FXML private Label lblMensajeRegistro;

    @FXML
    private void handleRegistroUsuario() {
        String usuario = txtNuevoUsuario.getText().trim();
        String contrasena = txtNuevaContrasena.getText().trim();

        if (usuario.isEmpty() || contrasena.isEmpty()) {
            AlertUtil.showError("Campos Vacíos", "El nombre de usuario y la contraseña no pueden estar vacíos.");
            return;
        }

        String dbFileName = "kardex_" + usuario.replaceAll("[^a-zA-Z0-9_]", "") + ".sqlite";

        try (Connection connUsuarios = DriverManager.getConnection("jdbc:sqlite:usuarios.sqlite")) {
            
            var checkStmt = connUsuarios.prepareStatement("SELECT usuario FROM usuarios WHERE usuario = ?");
            checkStmt.setString(1, usuario);
            if (checkStmt.executeQuery().next()) {
                AlertUtil.showError("Usuario Existente", "El nombre de usuario '" + usuario + "' ya está en uso.");
                return;
            }

            crearBaseDeDatosParaUsuario(dbFileName);

            var insertStmt = connUsuarios.prepareStatement("INSERT INTO usuarios (usuario, contrasena, basedatos) VALUES (?, ?, ?)");
            insertStmt.setString(1, usuario);
            insertStmt.setString(2, contrasena);
            insertStmt.setString(3, dbFileName);
            insertStmt.executeUpdate();

            AlertUtil.showInfo("Registro Exitoso", "El usuario '" + usuario + "' ha sido registrado con éxito.");
            
            Stage stage = (Stage) txtNuevoUsuario.getScene().getWindow();
            stage.close();

        } catch (SQLException e) {
            e.printStackTrace();
            AlertUtil.showError("Error de Base de Datos", "Ocurrió un error durante el registro: " + e.getMessage());
        }
    }

    private void crearBaseDeDatosParaUsuario(String dbFileName) throws SQLException {
        String urlNuevaDB = "jdbc:sqlite:" + dbFileName;
        
        String sqlProductos = "CREATE TABLE IF NOT EXISTS productos (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "codigo TEXT NOT NULL UNIQUE," +
                "nombre TEXT NOT NULL," +
                "marca TEXT," +
                "categoria TEXT," +
                "costo_unitario REAL NOT NULL DEFAULT 0.0," +
                "unidades_por_paquete INTEGER NOT NULL DEFAULT 1," +
                "archivado INTEGER NOT NULL DEFAULT 0);";

        String sqlBodegas = "CREATE TABLE IF NOT EXISTS bodegas (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "nombre TEXT NOT NULL UNIQUE," +
                "direccion TEXT," +
                "contacto TEXT);";

        String sqlMovimientos = "CREATE TABLE IF NOT EXISTS movimientos (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "producto_id INTEGER NOT NULL," +
                "bodega_id INTEGER NOT NULL, " +
                "fecha TEXT NOT NULL," +
                "tipo TEXT NOT NULL," +
                "detalle TEXT," +
                "cantidad INTEGER NOT NULL," +
                "FOREIGN KEY (producto_id) REFERENCES productos(id) ON DELETE CASCADE," +
                "FOREIGN KEY (bodega_id) REFERENCES bodegas(id) ON DELETE CASCADE);";
        
        String sqlStockBodega = "CREATE TABLE IF NOT EXISTS stock_bodega (" +
                "producto_id INTEGER NOT NULL," +
                "bodega_id INTEGER NOT NULL," +
                "stock INTEGER NOT NULL DEFAULT 0," +
                "PRIMARY KEY (producto_id, bodega_id)," +
                "FOREIGN KEY (producto_id) REFERENCES productos(id) ON DELETE CASCADE," +
                "FOREIGN KEY (bodega_id) REFERENCES bodegas(id) ON DELETE CASCADE);";

        try (Connection conn = DriverManager.getConnection(urlNuevaDB);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sqlProductos);
            stmt.execute(sqlBodegas);
            stmt.execute(sqlMovimientos);
            stmt.execute(sqlStockBodega);
        }
    }
    
    @FXML
    private void handleCancel() {
        Stage stage = (Stage) txtNuevoUsuario.getScene().getWindow();
        stage.close();
    }
}