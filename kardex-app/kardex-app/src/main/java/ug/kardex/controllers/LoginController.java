package ug.kardex.controllers;

import java.sql.Connection;
import java.sql.DriverManager;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import ug.kardex.util.DBUtil;

public class LoginController {
    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtContrasena;
    @FXML private Label lblMensaje;
    
    @FXML private ImageView logoImageView;

    @FXML
    public void initialize() {

        try {
            if (getClass().getResourceAsStream("/images/logo.png") == null) {
                System.out.println("ADVERTENCIA: No se pudo encontrar el recurso /images/logo.png. Verifique que el archivo exista en src/main/resources/images/");
            } else {
                Image logo = new Image(getClass().getResourceAsStream("/images/logo.png"));
                logoImageView.setImage(logo);
            }
        } catch (Exception e) {
            System.err.println("Error al cargar la imagen del logo.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLogin() {
        String usuario = txtUsuario.getText();
        String contrasena = txtContrasena.getText();

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:usuarios.sqlite")) {
            String sql = "SELECT basedatos FROM usuarios WHERE usuario = ? AND contrasena = ?";
            var stmt = conn.prepareStatement(sql);
            stmt.setString(1, usuario);
            stmt.setString(2, contrasena);
            var rs = stmt.executeQuery();

            if (rs.next()) {
                String baseDeDatos = rs.getString("basedatos");
                DBUtil.setActiveDatabase(baseDeDatos); 
                abrirVentanaPrincipal(usuario);
            } else {
                lblMensaje.setText("Usuario o contraseña incorrectos");
                lblMensaje.getStyleClass().setAll("info-label-error");
            }
        } catch (Exception e) {
            e.printStackTrace();
            lblMensaje.setText("Error al verificar el usuario");
            lblMensaje.getStyleClass().setAll("info-label-error");
        }
    }

    private void abrirVentanaPrincipal(String usuario) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/DashboardView.fxml"));
            Parent root = loader.load();
            DashboardController dashboardController = loader.getController();
            dashboardController.setUsuarioActivo(usuario);
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            Stage stage = new Stage();
            stage.setTitle("Sistema de Kardex - Dashboard [" + usuario + "]");
            stage.setScene(scene);
            stage.setMaximized(true);
            stage.show();
            Stage loginStage = (Stage) txtUsuario.getScene().getWindow();
            loginStage.close();
        } catch (Exception e) {
            e.printStackTrace();
            lblMensaje.setText("Error al cargar el dashboard principal");
            lblMensaje.getStyleClass().setAll("info-label-error");
        }
    }
    
    @FXML
    private void handleRegistro() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/registro.fxml"));
            Parent root = loader.load();
            
            Scene scene = new Scene(root);

            Stage stage = new Stage();
            stage.setTitle("Registro de Nuevo Usuario");
            stage.setScene(scene);

            stage.initModality(Modality.WINDOW_MODAL);
            
            stage.initOwner( (Stage) txtUsuario.getScene().getWindow() );
            stage.setResizable(false);
            
            stage.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
            lblMensaje.setText("Error al abrir la ventana de registro");
            lblMensaje.getStyleClass().setAll("info-label-error");
        }
    }
}