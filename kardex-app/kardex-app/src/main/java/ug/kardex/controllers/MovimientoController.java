package ug.kardex.controllers;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.stream.Collectors;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import ug.kardex.dao.BodegaDAO;
import ug.kardex.dao.MovimientoDAO;
import ug.kardex.dao.ProductoDAO;
import ug.kardex.models.Bodega;
import ug.kardex.models.Movimiento;
import ug.kardex.models.MovimientoTemporal;
import ug.kardex.models.Producto;
import ug.kardex.util.AlertUtil;


public class MovimientoController {

    @FXML private TextField searchField;
    @FXML private Label productInfoLabel;
    @FXML private DatePicker fechaPicker;
    @FXML private ComboBox<String> tipoMovimientoCombo;
    @FXML private ComboBox<Bodega> bodegaCombo;
    @FXML private TextField detalleField;
    @FXML private TextField paquetesField;
    @FXML private TextField unidadesField;
    @FXML private Label totalUnidadesLabel;

    @FXML private TableView<MovimientoTemporal> movimientosTable;
    @FXML private TableColumn<MovimientoTemporal, String> productoCol;
    @FXML private TableColumn<MovimientoTemporal, String> bodegaCol;
    @FXML private TableColumn<MovimientoTemporal, String> tipoCol;
    @FXML private TableColumn<MovimientoTemporal, Integer> cantidadCol;
    @FXML private TableColumn<MovimientoTemporal, String> detalleCol;

    private Stage dialogStage;
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final BodegaDAO bodegaDAO = new BodegaDAO();
    private final MovimientoDAO movimientoDAO = new MovimientoDAO();

    private Producto productoSeleccionado;
    private final ObservableList<MovimientoTemporal> movimientosTemporales = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        fechaPicker.setValue(LocalDate.now());
        
        tipoMovimientoCombo.getItems().addAll("ENTRADA", "SALIDA");
        bodegaCombo.getItems().setAll(bodegaDAO.getAll());
        
        paquetesField.textProperty().addListener((obs, oldV, newV) -> calculateTotalUnits());
        unidadesField.textProperty().addListener((obs, oldV, newV) -> calculateTotalUnits());
        
        setupTable();
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }
    
    private void setupTable() {
        productoCol.setCellValueFactory(new PropertyValueFactory<>("productoNombre"));
        bodegaCol.setCellValueFactory(new PropertyValueFactory<>("bodegaNombre"));
        tipoCol.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        cantidadCol.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        detalleCol.setCellValueFactory(new PropertyValueFactory<>("detalle"));
        movimientosTable.setItems(movimientosTemporales);
    }

    @FXML
    private void handleSearchProduct() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            AlertUtil.showError("Búsqueda Vacía", "Por favor, ingrese un código o nombre de producto.");
            return;
        }
        productoSeleccionado = productoDAO.findByCodeOrName(searchTerm);

        if (productoSeleccionado != null) {
            productInfoLabel.setText(String.format("Producto: %s (%s) | Stock Total: %d | Unidades/Paquete: %d",
                    productoSeleccionado.getNombre(),
                    productoSeleccionado.getCodigo(),
                    productoSeleccionado.getTotalStock(), 
                    productoSeleccionado.getUnidadesPorPaquete()));
            productInfoLabel.setStyle("-fx-text-fill: green;");
        } else {
            productInfoLabel.setText("Producto no encontrado. Verifique el código o nombre.");
            productInfoLabel.setStyle("-fx-text-fill: red;");
            productoSeleccionado = null;
        }
    }

    private void calculateTotalUnits() {
        int paquetes = 0, unidades = 0;
        try { paquetes = Integer.parseInt(paquetesField.getText()); } catch (NumberFormatException e) { /* ignore */ }
        try { unidades = Integer.parseInt(unidadesField.getText()); } catch (NumberFormatException e) { /* ignore */ }

        if (productoSeleccionado != null) {
            int total = (paquetes * productoSeleccionado.getUnidadesPorPaquete()) + unidades;
            totalUnidadesLabel.setText(String.valueOf(total));
        }
    }

    @FXML
    private void handleAddMovementToList() {
        if (fechaPicker.getValue() == null) {
            AlertUtil.showError("Fecha Requerida", "Por favor, seleccione una fecha para el lote de movimientos antes de añadir items.");
            return;
        }
        if (!isInputValid()) return;

        int totalUnidades = Integer.parseInt(totalUnidadesLabel.getText());
        Bodega bodegaSeleccionada = bodegaCombo.getValue();

        Movimiento mov = new Movimiento();
        mov.setProductoId(productoSeleccionado.getId());
        mov.setBodegaId(bodegaSeleccionada.getId());
        mov.setFecha(fechaPicker.getValue().toString()); 
        mov.setTipo(tipoMovimientoCombo.getValue());
        mov.setDetalle(detalleField.getText());
        mov.setCantidad(totalUnidades);

        MovimientoTemporal mt = new MovimientoTemporal(mov, productoSeleccionado.getNombre(), bodegaSeleccionada.getNombre());
        movimientosTemporales.add(mt);
        
        clearMovementInputFields();
    }

    @FXML
    private void handleSaveAll() {
        if (movimientosTemporales.isEmpty()) {
            AlertUtil.showError("Lista Vacía", "No hay movimientos para registrar.");
            return;
        }
        if (fechaPicker.getValue() == null) {
            AlertUtil.showError("Fecha Requerida", "La fecha para el lote de movimientos no puede estar vacía.");
            return;
        }

        try {
            var listaDeMovimientos = movimientosTemporales.stream()
                .map(MovimientoTemporal::getMovimientoOriginal)
                .collect(Collectors.toList());
            
            movimientoDAO.registrarMultiplesMovimientos(listaDeMovimientos);

            AlertUtil.showInfo("Registro Exitoso", "Se registraron " + listaDeMovimientos.size() + " movimientos correctamente.");
            dialogStage.close();

        } catch (SQLException e) {
            AlertUtil.showError("Error de Validación de Stock", e.getMessage() + "\nPor favor, corrija la lista antes de volver a intentar.");
        }
    }

    @FXML
    private void handleRemoveSelected() {
        MovimientoTemporal seleccionado = movimientosTable.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            movimientosTemporales.remove(seleccionado);
        } else {
            AlertUtil.showError("Sin Selección", "Por favor, seleccione un movimiento de la tabla para quitarlo.");
        }
    }
    
    @FXML
    private void handleCancel() {
        movimientosTemporales.clear();
        dialogStage.close();
    }

    private void clearMovementInputFields() {
        tipoMovimientoCombo.getSelectionModel().clearSelection();
        bodegaCombo.getSelectionModel().clearSelection();
        detalleField.clear();
        paquetesField.setText("0");
        unidadesField.setText("0");
        totalUnidadesLabel.setText("0");
        tipoMovimientoCombo.requestFocus();
    }

    private boolean isInputValid() {
        String errorMessage = "";
        if (productoSeleccionado == null) errorMessage += "Debe seleccionar un producto válido.\n";
        if (tipoMovimientoCombo.getValue() == null) errorMessage += "Debe seleccionar un tipo de movimiento.\n";
        if (bodegaCombo.getValue() == null) errorMessage += "Debe seleccionar una bodega.\n";
        
        int totalUnidades = 0;
        try {
            totalUnidades = Integer.parseInt(totalUnidadesLabel.getText());
            if (totalUnidades <= 0) errorMessage += "La cantidad total a mover debe ser mayor que cero.\n";
        } catch (NumberFormatException e) {
             errorMessage += "La cantidad total no es válida.\n";
        }
        
        if (errorMessage.isEmpty()) {
            return true;
        } else {
            AlertUtil.showError("Campos Inválidos", errorMessage);
            return false;
        }
    }
}