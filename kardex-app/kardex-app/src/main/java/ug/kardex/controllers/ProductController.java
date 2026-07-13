package ug.kardex.controllers;

import java.sql.SQLException;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import ug.kardex.dao.ProductoDAO;
import ug.kardex.models.Producto;
import ug.kardex.util.AlertUtil;


public class ProductController {

    @FXML private TextField nombreField;
    @FXML private TextField descripcionField;
    @FXML private TextField unidadMedidaField;

    private Stage dialogStage;
    private Producto producto;
    private final ProductoDAO productoDAO = new ProductoDAO();

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
        if (producto != null) {
            nombreField.setText(producto.getNombre());
        }
    }

    @FXML
    private void handleSave() {
        if (isInputValid()) {
        String nombre = nombreField.getText();

        Producto existente = productoDAO.findByName(nombre);
        
        if (existente != null && (producto == null || existente.getId() != producto.getId())) {
            if (existente.isArchivado()) {
                boolean reactivar = AlertUtil.showConfirmation(
                        "Producto Archivado",
                        "Ya existe un producto con este nombre, pero está archivado.\n¿Desea reactivarlo con los nuevos datos?"
                );
                if (reactivar) {
                    this.producto = existente; 
                    producto.setArchivado(false);
                } else {
                    return;
                }
            } else {
                AlertUtil.showError("Nombre Duplicado", "Ya existe un producto activo con este nombre.");
                return;
            }
        }
        
        boolean isNew = (producto == null);
        if (isNew) {
            producto = new Producto();
        }
        
        producto.setNombre(nombre);

        try {
            if (isNew) {
                productoDAO.insert(producto);
                AlertUtil.showInfo("Producto Creado", "El nuevo producto ha sido creado con éxito.");
            } else {
                productoDAO.update(producto);
                AlertUtil.showInfo("Producto Actualizado", "El producto ha sido actualizado/reactivado con éxito.");
            }
            dialogStage.close();
        } catch (SQLException e) {
            AlertUtil.showError("Error de Base de Datos", "No se pudo guardar el producto. Error: " + e.getMessage());
        }
    }
}

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }

    private boolean isInputValid() {
        String errorMessage = "";
        if (nombreField.getText() == null || nombreField.getText().isEmpty()) {
            errorMessage += "Nombre no válido.\n";
        }
        if (unidadMedidaField.getText() == null || unidadMedidaField.getText().isEmpty()) {
            errorMessage += "Unidad de medida no válida.\n";
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            AlertUtil.showError("Campos Inválidos", errorMessage);
            return false;
        }
    }
}