package ug.kardex.controllers;

import java.sql.SQLException;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import ug.kardex.dao.ProductoDAO;
import ug.kardex.models.Producto;
import ug.kardex.util.AlertUtil;
import ug.kardex.util.IconUtil;

public class AddProductController {

    @FXML private TextField codigoField;
    @FXML private TextField nombreField;
    @FXML private TextField marcaField;
    @FXML private ComboBox<String> categoriaField;
    @FXML private TextField unidadesField;
    @FXML private TextField costoUnitarioField;
    @FXML private TableView<Producto> productTable;
    @FXML private TableColumn<Producto, String> codigoCol;
    @FXML private TableColumn<Producto, String> nombreCol;
    @FXML private TableColumn<Producto, String> marcaCol;
    @FXML private TableColumn<Producto, String> categoriaCol;
    @FXML private TableColumn<Producto, Integer> unidadesCol;
    @FXML private TableColumn<Producto, Double> costoCol;
    @FXML private Button addToListButton;
    @FXML private Button removeButton;
    @FXML private Button saveAllButton;
    @FXML private Button cancelButton;

    private Stage dialogStage;
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final ObservableList<Producto> productosTemporales = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        categoriaField.getItems().addAll("Ropa", "Alimentos", "Electronica", "Jugueteria", "Limpieza");
        setupTable();
        setupButtons();
    }
    
    private void setupButtons() {
        addToListButton.setGraphic(IconUtil.createIcon(FontAwesomeIcon.PLUS_CIRCLE));
        removeButton.setGraphic(IconUtil.createIcon(FontAwesomeIcon.TRASH));
        removeButton.getStyleClass().add("button-danger");
        saveAllButton.setGraphic(IconUtil.createIcon(FontAwesomeIcon.SAVE));
        saveAllButton.getStyleClass().add("button-success");
        cancelButton.setGraphic(IconUtil.createIcon(FontAwesomeIcon.TIMES));
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    private void setupTable() {
        codigoCol.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        nombreCol.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        marcaCol.setCellValueFactory(new PropertyValueFactory<>("marca"));
        categoriaCol.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        unidadesCol.setCellValueFactory(new PropertyValueFactory<>("unidadesPorPaquete"));
        costoCol.setCellValueFactory(new PropertyValueFactory<>("costoUnitario"));
        productTable.setItems(productosTemporales);
    }

    @FXML
    private void handleAddProductToList() {
        if (isInputValid()) {
            Producto nuevoProducto = new Producto();
            nuevoProducto.setCodigo(codigoField.getText());
            nuevoProducto.setNombre(nombreField.getText());
            nuevoProducto.setMarca(marcaField.getText());
            nuevoProducto.setCategoria(categoriaField.getValue());
            nuevoProducto.setUnidadesPorPaquete(Integer.parseInt(unidadesField.getText()));
            nuevoProducto.setCostoUnitario(Double.parseDouble(costoUnitarioField.getText()));

            productosTemporales.add(nuevoProducto);
            clearInputFields();
        }
    }

    @FXML
    private void handleSaveAll() {
        if (productosTemporales.isEmpty()) {
            AlertUtil.showInfo("Lista Vacía", "No hay productos en la lista para grabar.");
            return;
        }

        try {
            for (Producto producto : productosTemporales) {
                productoDAO.insert(producto);
            }
            AlertUtil.showInfo("Éxito", "Se han registrado " + productosTemporales.size() + " productos nuevos.");
            dialogStage.close();

        } catch (SQLException e) {
            if (e.getMessage().contains("SQLITE_CONSTRAINT_UNIQUE")) {
                AlertUtil.showError("Error de Duplicado", "Uno de los códigos de producto ya existe.");
            } else {
                AlertUtil.showError("Error de Base de Datos", "No se pudieron guardar los productos: " + e.getMessage());
            }
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRemoveSelected() {
        Producto selectedProduct = productTable.getSelectionModel().getSelectedItem();
        if (selectedProduct != null) {
            productosTemporales.remove(selectedProduct);
        } else {
            AlertUtil.showError("Sin Selección", "Por favor, seleccione un producto de la tabla para borrarlo.");
        }
    }
    @FXML
    private void handleCancel() {
        productTable.getSelectionModel().clearSelection();
        
        clearInputFields();
    }
    
    private void clearInputFields() {
        codigoField.clear();
        nombreField.clear();
        marcaField.clear();
        categoriaField.getSelectionModel().clearSelection();
        unidadesField.clear();
        costoUnitarioField.clear();
        codigoField.requestFocus();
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
            if (unidades <= 0) errorMessage += "Las unidades por paquete deben ser un número positivo.\n";
        } catch (NumberFormatException e) {
            errorMessage += "Las unidades por paquete deben ser un número entero.\n";
        }
        try {
            double costo = Double.parseDouble(costoUnitarioField.getText());
            if (costo < 0) errorMessage += "El costo unitario no puede ser negativo.\n";
        } catch (NumberFormatException e) {
            errorMessage += "El costo unitario debe ser un número válido (ej: 15.50).\n";
        }
        for (Producto p : productosTemporales) {
            if (p.getCodigo().equalsIgnoreCase(codigoField.getText().trim())) {
                errorMessage += "El código '" + p.getCodigo() + "' ya ha sido añadido a la lista.\n";
                break;
            }
        }
        if (errorMessage.isEmpty()) {
            return true;
        } else {
            AlertUtil.showError("Campos Inválidos", "Por favor, corrija los siguientes errores:\n" + errorMessage);
            return false;
        }
    }
}