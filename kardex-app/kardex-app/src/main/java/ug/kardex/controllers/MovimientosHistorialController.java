package ug.kardex.controllers;

import java.time.LocalDate;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import ug.kardex.dao.MovimientoDAO;
import ug.kardex.models.MovimientoHistorial;
import ug.kardex.util.AlertUtil;

public class MovimientosHistorialController {

    @FXML private DatePicker fechaInicioPicker;
    @FXML private DatePicker fechaFinPicker;
    @FXML private TableView<MovimientoHistorial> movimientosTable;
    @FXML private TableColumn<MovimientoHistorial, String> fechaCol;
    @FXML private TableColumn<MovimientoHistorial, String> productoCol;
    @FXML private TableColumn<MovimientoHistorial, String> bodegaCol;
    @FXML private TableColumn<MovimientoHistorial, String> tipoCol;
    @FXML private TableColumn<MovimientoHistorial, Integer> cantidadCol;
    @FXML private TableColumn<MovimientoHistorial, String> detalleCol;
    @FXML private TextField filterField;

    private final MovimientoDAO movimientoDAO = new MovimientoDAO();
    private final ObservableList<MovimientoHistorial> movimientosData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupTableColumns();
        setupFilterAndSorting();

        fechaFinPicker.setValue(LocalDate.now());
        fechaInicioPicker.setValue(LocalDate.now().withDayOfMonth(1));
        
    }

    private void setupFilterAndSorting() {
        FilteredList<MovimientoHistorial> filteredData = new FilteredList<>(movimientosData, p -> true);

        filterField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(movimiento -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }

                String lowerCaseFilter = newValue.toLowerCase();

                if (movimiento.getProductoNombre().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (movimiento.getBodegaNombre().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (movimiento.getTipo().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (movimiento.getDetalle() != null && movimiento.getDetalle().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }
                
                return false;
            });
        });

        SortedList<MovimientoHistorial> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(movimientosTable.comparatorProperty());
        movimientosTable.setItems(sortedData);
    }

    private void setupTableColumns() {
        fechaCol.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        productoCol.setCellValueFactory(new PropertyValueFactory<>("productoNombre"));
        bodegaCol.setCellValueFactory(new PropertyValueFactory<>("bodegaNombre"));
        tipoCol.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        cantidadCol.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        detalleCol.setCellValueFactory(new PropertyValueFactory<>("detalle"));

        movimientosTable.getColumns().forEach(column -> column.setReorderable(false));
        
        tipoCol.setCellFactory(column -> new javafx.scene.control.TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if (item.equals("ENTRADA")) {
                        setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                    } else if (item.equals("SALIDA")) {
                        setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                    } else {
                        setStyle("");
                    }
                }
            }
        });
    }

    @FXML
    private void handleBuscarMovimientos() {
        LocalDate fechaInicio = fechaInicioPicker.getValue();
        LocalDate fechaFin = fechaFinPicker.getValue();


        List<MovimientoHistorial> resultado = movimientoDAO.getMovimientosEntreFechas(
            fechaInicio.toString(),
            fechaFin.toString()
        );
        movimientosData.setAll(resultado);

        if (resultado.isEmpty()) {
            AlertUtil.showInfo("Sin Resultados", "No se encontraron movimientos en el rango de fechas seleccionado.");
        }
    }
}