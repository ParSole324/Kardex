package ug.kardex.controllers;

import java.util.Collections;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import ug.kardex.dao.MovimientoDAO;
import ug.kardex.dao.ProductoDAO;
import ug.kardex.models.KardexFila;
import ug.kardex.models.Movimiento;
import ug.kardex.models.Producto;

public class KardexViewController {

    @FXML private Label productLabel;
    @FXML private TableView<KardexFila> kardexTable;

    @FXML private TableColumn<KardexFila, String> fechaCol;
    @FXML private TableColumn<KardexFila, String> detalleCol;

    @FXML private TableColumn<KardexFila, Integer> entradaCantCol;
    @FXML private TableColumn<KardexFila, Double> entradaUnitCol;
    @FXML private TableColumn<KardexFila, Double> entradaTotalCol;

    @FXML private TableColumn<KardexFila, Integer> salidaCantCol;
    @FXML private TableColumn<KardexFila, Double> salidaUnitCol;
    @FXML private TableColumn<KardexFila, Double> salidaTotalCol;
    
    @FXML private TableColumn<KardexFila, Integer> saldoCantCol;
    @FXML private TableColumn<KardexFila, Double> saldoPromCol;
    @FXML private TableColumn<KardexFila, Double> saldoTotalCol;

    private final MovimientoDAO movimientoDAO = new MovimientoDAO();
    private final ProductoDAO productoDAO = new ProductoDAO(); 

    @FXML
    public void initialize() {
        setupTableColumns();
    }

    private void setupTableColumns() {
        fechaCol.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        detalleCol.setCellValueFactory(new PropertyValueFactory<>("detalle"));
        
        entradaCantCol.setCellValueFactory(new PropertyValueFactory<>("entradaCantidad"));
        entradaUnitCol.setCellValueFactory(new PropertyValueFactory<>("entradaCostoUnitario"));
        entradaTotalCol.setCellValueFactory(new PropertyValueFactory<>("entradaCostoTotal"));
       
        salidaCantCol.setCellValueFactory(new PropertyValueFactory<>("salidaCantidad"));
        salidaUnitCol.setCellValueFactory(new PropertyValueFactory<>("salidaCostoUnitario"));
        salidaTotalCol.setCellValueFactory(new PropertyValueFactory<>("salidaCostoTotal"));
        
        saldoCantCol.setCellValueFactory(new PropertyValueFactory<>("saldoCantidad"));
        saldoPromCol.setCellValueFactory(new PropertyValueFactory<>("saldoCostoPromedio"));
        saldoTotalCol.setCellValueFactory(new PropertyValueFactory<>("saldoValorTotal"));
    }

    public void setProducto(Producto producto) {
        if (producto == null) return;
        productLabel.setText("Kardex de: " + producto.getNombre().toUpperCase());
        loadKardexData(producto);
    }

    
    private void loadKardexData(Producto producto) {
        List<Movimiento> movimientos = movimientoDAO.getByProductoId(producto.getId());
        Collections.sort(movimientos, (m1, m2) -> m1.getFecha().compareTo(m2.getFecha()));
        
        ObservableList<KardexFila> filasKardex = FXCollections.observableArrayList();

        int saldoCantidad = 0;
        double saldoValorTotal = 0;
        double costoPromedio = 0;

        for (Movimiento m : movimientos) {
            KardexFila fila = new KardexFila();
            fila.setFecha(m.getFecha());
            fila.setDetalle(m.getDetalle());

            if ("ENTRADA".equals(m.getTipo())) {
            
                Producto p = productoDAO.getById(m.getProductoId());
                double costoUnitarioEntrada = (p != null) ? p.getCostoUnitario() : 0;
                double costoTotalEntrada = m.getCantidad() * costoUnitarioEntrada;

                fila.setEntradaCantidad(m.getCantidad());
                fila.setEntradaCostoUnitario(costoUnitarioEntrada);
                fila.setEntradaCostoTotal(costoTotalEntrada);

                saldoCantidad += m.getCantidad();
                saldoValorTotal += costoTotalEntrada;
                costoPromedio = (saldoCantidad > 0) ? saldoValorTotal / saldoCantidad : 0;

            } else {
                double costoTotalSalida = m.getCantidad() * costoPromedio;

                fila.setSalidaCantidad(m.getCantidad());
                fila.setSalidaCostoUnitario(costoPromedio);
                fila.setSalidaCostoTotal(costoTotalSalida);

                saldoCantidad -= m.getCantidad();
                saldoValorTotal -= costoTotalSalida;
            }

            fila.setSaldoCantidad(saldoCantidad);
            fila.setSaldoCostoPromedio(costoPromedio);
            fila.setSaldoValorTotal(saldoValorTotal);
            
            filasKardex.add(fila);
        }
        kardexTable.setItems(filasKardex);
    }
}