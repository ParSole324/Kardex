package ug.kardex.controllers;

import java.io.IOException;
import java.util.List;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import javafx.stage.Modality;
import javafx.stage.Stage;
import ug.kardex.app.MainApp;
import ug.kardex.util.AlertUtil;

public class DashboardController {

    @FXML private VBox cardTablaProductos, cardAgregarProducto, cardRegistrarMovimiento;
    @FXML private VBox cardVerMovimientos, cardRegistroBodegas, cardAcercaDe, cardCerrarSesion;
    @FXML private Label lblWelcome;

    private String usuarioActivo;

    @FXML
    public void initialize() {
        setupCard(cardTablaProductos, FontAwesomeIcon.TABLE, "Tabla de Productos", this::handleTablaProductos);
        setupCard(cardAgregarProducto, FontAwesomeIcon.PLUS_SQUARE, "Gestionar Producto", this::handleAgregarProducto);
        setupCard(cardRegistrarMovimiento, FontAwesomeIcon.EXCHANGE, "Registrar Entrada/Salida", this::handleRegistrarMovimiento);
        setupCard(cardVerMovimientos, FontAwesomeIcon.HISTORY, "Historial de Movimientos", this::handleVerMovimientos);
        setupCard(cardRegistroBodegas, FontAwesomeIcon.ARCHIVE, "Registro de Bodegas", this::handleRegistroBodegas);
        setupCard(cardAcercaDe, FontAwesomeIcon.INFO_CIRCLE, "Acerca del Proyecto", this::handleAcercaDe);
        setupCard(cardCerrarSesion, FontAwesomeIcon.SIGN_OUT, "Cerrar Sesión", this::handleCerrarSesion);
        
        aplicarEstilosDinamicos();
    }

    public void setUsuarioActivo(String usuario) {
        this.usuarioActivo = usuario;
        if (lblWelcome != null) {
            lblWelcome.setText("Bienvenido, " + usuario);
        }
    }

    private void setupCard(VBox card, FontAwesomeIcon icon, String text, Runnable action) {
        if (card == null) {
            System.err.println("Advertencia: Se intentó configurar una tarjeta VBox que es null.");
            return;
        }
        FontAwesomeIconView iconView = new FontAwesomeIconView(icon);
        iconView.setSize("5em");
        iconView.getStyleClass().add("card-icon");
        
        Label label = new Label(text);
        label.getStyleClass().add("card-label");
        label.setWrapText(true);
        label.setTextAlignment(TextAlignment.CENTER);
        
        card.getStyleClass().add("dashboard-card");
        card.getChildren().setAll(iconView, label);
        card.setOnMouseClicked(event -> action.run());
    }
    
    private void aplicarEstilosDinamicos() {
        Color colorInicio = Color.web("#A1887F");
        Color colorFin = Color.web("#5D4037");
        List<VBox> tarjetasPrincipales = List.of(
            cardTablaProductos, cardAgregarProducto, cardRegistrarMovimiento,
            cardVerMovimientos, cardRegistroBodegas, cardAcercaDe
        );
        for (int i = 0; i < tarjetasPrincipales.size(); i++) {
            VBox tarjeta = tarjetasPrincipales.get(i);
            if (tarjeta == null) continue;
            double posicion = (double) i / (tarjetasPrincipales.size() - 1);
            Color colorInterpolado = colorInicio.interpolate(colorFin, posicion);
            String estiloCss = String.format("-fx-background-color: linear-gradient(to bottom, %s, %s);",
                toWebColor(colorInterpolado.deriveColor(0, 1, 1.2, 1)),
                toWebColor(colorInterpolado.deriveColor(0, 1, 0.8, 1))
            );
            tarjeta.setStyle(estiloCss);
        }
        if (cardCerrarSesion != null) {
            cardCerrarSesion.getStyleClass().add("card-secondary");
        }
    }

    private String toWebColor(Color color) {
        return String.format("#%02X%02X%02X",
            (int) (color.getRed() * 255),
            (int) (color.getGreen() * 255),
            (int) (color.getBlue() * 255));
    }

    private void openWindow(String fxmlFile, String title, boolean isModal, ControllerSetup setup) {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource(fxmlFile));
            Parent page = loader.load();
            Stage stage = new Stage();
            stage.setTitle(title);
            Scene scene = new Scene(page);
            stage.setScene(scene);
            if (isModal) {
                stage.initModality(Modality.WINDOW_MODAL);
                stage.initOwner(lblWelcome.getScene().getWindow());
            }
            if (setup != null) {
                setup.setup(loader.getController(), stage);
            }
            if (isModal) {
                stage.showAndWait();
            } else {
                stage.show();
            }
        } catch (IOException e) {
            e.printStackTrace();
            AlertUtil.showError("Error de Carga", "No se pudo abrir la ventana: " + title);
        }
    }

    private void handleTablaProductos() {
        openWindow("/fxml/MainView.fxml", "Tabla de Productos - Usuario: " + this.usuarioActivo, false, (controller, stage) -> {
            ((MainController) controller).setUsuarioActivo(this.usuarioActivo);
        });
    }

    private void handleAgregarProducto() {
        openWindow("/fxml/ProductManagerView.fxml", "Gestionar Productos", true, (controller, stage) -> {
            ((ProductManagerController) controller).setDialogStage(stage);
        });
    }

    private void handleRegistrarMovimiento() {
        openWindow("/fxml/MovimientoView.fxml", "Registrar Movimiento de Inventario", true, (controller, stage) -> {
            ((MovimientoController) controller).setDialogStage(stage);
        });
    }

    private void handleVerMovimientos() {
        openWindow("/fxml/MovimientosHistorialView.fxml", "Historial de Movimientos", true, null);
    }
    
    private void handleRegistroBodegas() {
        openWindow("/fxml/BodegaManagerView.fxml", "Gestión de Bodegas", true, (controller, stage) -> {
            ((BodegaManagerController) controller).setDialogStage(stage);
        });
    }

    private void handleAcercaDe() {
        AlertUtil.showInfo("Acerca de", "Sistema de Kardex v1.0\nDesarrollado para gestionar inventarios.");
    }

    private void handleCerrarSesion() {
        boolean confirmado = AlertUtil.showConfirmation("Cerrar Sesión", "¿Está seguro de que desea cerrar la sesión actual?");
        if (confirmado) {
            try {
                FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/fxml/login.fxml"));
                Parent loginRoot = loader.load();
                Stage loginStage = new Stage();
                loginStage.setTitle("Sistema de Kardex - Login");
                Scene loginScene = new Scene(loginRoot);
                loginStage.setMaximized(true);
                loginStage.show();
                Stage dashboardStage = (Stage) lblWelcome.getScene().getWindow();
                dashboardStage.close();
            } catch (IOException e) {
                e.printStackTrace();
                AlertUtil.showError("Error", "No se pudo volver a la pantalla de inicio.");
            }
        }
    }

    @FunctionalInterface
    interface ControllerSetup {
        void setup(Object controller, Stage stage);
    }
}