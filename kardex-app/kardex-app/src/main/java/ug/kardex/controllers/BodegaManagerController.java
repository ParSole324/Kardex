package ug.kardex.controllers;

import java.sql.SQLException;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import ug.kardex.dao.BodegaDAO;
import ug.kardex.models.Bodega;
import ug.kardex.util.AlertUtil;

public class BodegaManagerController {

    @FXML private TableView<Bodega> bodegaTable;
    @FXML private TableColumn<Bodega, String> nombreCol;
    @FXML private TableColumn<Bodega, String> direccionCol;
    @FXML private TableColumn<Bodega, String> contactoCol;

    @FXML private TextField nombreField;
    @FXML private TextField direccionField;
    @FXML private TextField contactoField;
    @FXML private TextField filterField; 

    private Stage dialogStage;
    private final BodegaDAO bodegaDAO = new BodegaDAO();
    private final ObservableList<Bodega> bodegasData = FXCollections.observableArrayList();
    private Bodega bodegaSeleccionada;

    @FXML
    public void initialize() {
        nombreCol.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        direccionCol.setCellValueFactory(new PropertyValueFactory<>("direccion"));
        contactoCol.setCellValueFactory(new PropertyValueFactory<>("contacto"));
        bodegaTable.getColumns().forEach(column -> column.setReorderable(false));

        refreshTable();
        bodegaTable.setItems(bodegasData);

        bodegaTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> showBodegaDetails(newValue));
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    private void refreshTable() {
        
        bodegasData.setAll(bodegaDAO.getAll());

        FilteredList<Bodega> filteredData = new FilteredList<>(bodegasData, b -> true);
        filterField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(bodega -> {
                if (newValue == null || newValue.isEmpty()) return true;
                String filter = newValue.toLowerCase();
                if (bodega.getNombre().toLowerCase().contains(filter)) return true;
                if (bodega.getDireccion() != null && bodega.getDireccion().toLowerCase().contains(filter)) return true;
                if (bodega.getContacto() != null && bodega.getContacto().toLowerCase().contains(filter)) return true;
                return false;
            });
        });

        SortedList<Bodega> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(bodegaTable.comparatorProperty());
        bodegaTable.setItems(sortedData);
    }

    private void showBodegaDetails(Bodega bodega) {
        bodegaSeleccionada = bodega;
        if (bodega != null) {
            nombreField.setText(bodega.getNombre());
            direccionField.setText(bodega.getDireccion());
            contactoField.setText(bodega.getContacto());
        } else {
            handleClear();
        }
    }

    @FXML
    private void handleSave() {
        String nombre = nombreField.getText();
        if (nombre == null || nombre.trim().isEmpty()) {
            AlertUtil.showError("Campo Obligatorio", "El nombre de la bodega no puede estar vacío.");
            return;
        }

        try {
            if (bodegaSeleccionada == null) {
                Bodega nuevaBodega = new Bodega();
                nuevaBodega.setNombre(nombre);
                nuevaBodega.setDireccion(direccionField.getText());
                nuevaBodega.setContacto(contactoField.getText());
                bodegaDAO.insert(nuevaBodega);
                AlertUtil.showInfo("Bodega Creada", "La nueva bodega ha sido registrada con éxito.");
            } else {
                bodegaSeleccionada.setNombre(nombre);
                bodegaSeleccionada.setDireccion(direccionField.getText());
                bodegaSeleccionada.setContacto(contactoField.getText());
                bodegaDAO.update(bodegaSeleccionada);
                AlertUtil.showInfo("Bodega Actualizada", "La bodega ha sido actualizada con éxito.");
            }
            refreshTable();
            handleClear();
        } catch (SQLException e) {
             if (e.getMessage().contains("SQLITE_CONSTRAINT_UNIQUE")) {
                AlertUtil.showError("Error de Duplicado", "Ya existe una bodega con ese nombre.");
            } else {
                AlertUtil.showError("Error de Base de Datos", "No se pudo guardar la bodega. Error: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleDelete() {
        if (bodegaSeleccionada == null) {
            AlertUtil.showError("Ninguna Selección", "Por favor, seleccione una bodega de la tabla para eliminar.");
            return;
        }

        boolean confirmado = AlertUtil.showConfirmation("Confirmar Eliminación", 
                "¿Está seguro de que desea eliminar la bodega '" + bodegaSeleccionada.getNombre() + "'?");
        
        if (confirmado) {
            try {
                bodegaDAO.delete(bodegaSeleccionada.getId());
                AlertUtil.showInfo("Bodega Eliminada", "La bodega ha sido eliminada con éxito.");
                refreshTable();
                handleClear();
            } catch (SQLException e) {
                AlertUtil.showError("Error de Base de Datos", "No se pudo eliminar la bodega. Error: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleClear() {
        bodegaTable.getSelectionModel().clearSelection();
        nombreField.clear();
        filterField.clear();
        direccionField.clear();
        contactoField.clear();
        bodegaSeleccionada = null;
        nombreField.requestFocus();
    }
}