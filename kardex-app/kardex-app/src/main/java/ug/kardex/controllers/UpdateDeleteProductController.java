package ug.kardex.controllers;

import java.sql.SQLException;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import ug.kardex.dao.ProductoDAO;
import ug.kardex.models.Producto;
import ug.kardex.util.AlertUtil;

public class UpdateDeleteProductController {

    @FXML private TextField searchField;
    @FXML private Label resultLabel;
    @FXML private GridPane detailsGrid;
    @FXML private HBox actionsBox;

    @FXML private TextField codigoField;
    @FXML private TextField nombreField;
    @FXML private TextField marcaField;
    @FXML private ComboBox<String> categoriaField;
    @FXML private TextField unidadesField;
    @FXML private TextField costoUnitarioField;

    private Stage dialogStage;
    private final ProductoDAO productoDAO = new ProductoDAO();
    private Producto productoSeleccionado;

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    @FXML
    public void initialize() {
        categoriaField.getItems().addAll(
            "Ropa",
            "Alimentos",
            "Electronica",
            "Jugueteria",
            "Limpieza"
        );
    }

    @FXML
    private void handleSearch() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            AlertUtil.showError("Búsqueda Vacía", "Por favor, ingrese un código o nombre para buscar.");
            return;
        }

        productoSeleccionado = productoDAO.findByCodeOrName(searchTerm);

        if (productoSeleccionado != null) {
            resultLabel.setText("Producto encontrado: " + productoSeleccionado.getNombre());
            resultLabel.setStyle("-fx-text-fill: green;");
            loadProductData();
            detailsGrid.setVisible(true);
            actionsBox.setVisible(true);
        } else {
            resultLabel.setText("No se encontró ningún producto con ese código o nombre.");
            resultLabel.setStyle("-fx-text-fill: red;");
            clearForm();
            detailsGrid.setVisible(false);
            actionsBox.setVisible(false);
        }
    }

    private void loadProductData() {
        codigoField.setText(productoSeleccionado.getCodigo());
        nombreField.setText(productoSeleccionado.getNombre());
        marcaField.setText(productoSeleccionado.getMarca());
        categoriaField.setValue(productoSeleccionado.getCategoria());
        unidadesField.setText(String.valueOf(productoSeleccionado.getUnidadesPorPaquete()));
        costoUnitarioField.setText(String.format("%.2f", productoSeleccionado.getCostoUnitario()));
    }

    @FXML
    private void handleUpdate() {
        if (!isInputValid()) {
            return;
        }

        productoSeleccionado.setCodigo(codigoField.getText());
        productoSeleccionado.setNombre(nombreField.getText());
        productoSeleccionado.setMarca(marcaField.getText());
        productoSeleccionado.setCategoria(categoriaField.getValue());
        productoSeleccionado.setUnidadesPorPaquete(Integer.parseInt(unidadesField.getText()));
        productoSeleccionado.setCostoUnitario(Double.parseDouble(costoUnitarioField.getText()));

        try {
            productoDAO.update(productoSeleccionado);
            AlertUtil.showInfo("Actualización Exitosa", "El producto ha sido actualizado correctamente.");
            clearFormAndSearch();
        } catch (SQLException e) {
            AlertUtil.showError("Error de Base de Datos", "No se pudo actualizar el producto. Error: " + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        boolean confirmado = AlertUtil.showConfirmation("Confirmar Eliminación",
                "¿Está seguro de que desea eliminar permanentemente el producto '" + productoSeleccionado.getNombre() + "'?\n" +
                "Esta acción no se puede deshacer y eliminará todos sus movimientos asociados.");
        
        if (confirmado) {
            try {
                productoDAO.delete(productoSeleccionado.getId());
                AlertUtil.showInfo("Eliminación Exitosa", "El producto ha sido eliminado.");
                clearFormAndSearch();
            } catch (SQLException e) {
                AlertUtil.showError("Error de Base de Datos", "No se pudo eliminar el producto. Error: " + e.getMessage());
            }
        }
    }
    
    private void clearForm() {
        codigoField.clear();
        nombreField.clear();
        marcaField.clear();
        categoriaField.getSelectionModel().clearSelection();
        unidadesField.clear();
        costoUnitarioField.clear();
    }
    
    private void clearFormAndSearch() {
        clearForm();
        searchField.clear();
        detailsGrid.setVisible(false);
        actionsBox.setVisible(false);
        resultLabel.setText("Ningún producto seleccionado.");
        resultLabel.setStyle("-fx-text-fill: #868686;");
        productoSeleccionado = null;
    }

    private boolean isInputValid() {
        String errorMessage = "";
        if (codigoField.getText() == null || codigoField.getText().trim().isEmpty()) {
            errorMessage += "El código del producto es obligatorio.\n";
        }
        if (nombreField.getText() == null || nombreField.getText().trim().isEmpty()) {
            errorMessage += "El nombre del producto es obligatorio.\n";
        }
        try {
            int unidades = Integer.parseInt(unidadesField.getText());
            if (unidades <= 0) {
                errorMessage += "Las unidades por paquete deben ser un número positivo.\n";
            }
        } catch (NumberFormatException e) {
            errorMessage += "Las unidades por paquete deben ser un número entero.\n";
        }
        
        try {
            double costo = Double.parseDouble(costoUnitarioField.getText());
            if (costo < 0) {
                errorMessage += "El costo unitario no puede ser negativo.\n";
            }
        } catch (NumberFormatException e) {
            errorMessage += "El costo unitario debe ser un número válido (ej: 15.50).\n";
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            AlertUtil.showError("Campos Inválidos", "Por favor, corrija los siguientes errores:\n" + errorMessage);
            return false;
        }
    }
}