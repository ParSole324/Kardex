package ug.kardex.controllers;

import java.io.IOException;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseButton;
import javafx.stage.Modality;
import javafx.stage.Stage;
import ug.kardex.app.MainApp;
import ug.kardex.dao.ProductoDAO;
import ug.kardex.models.Producto;
import ug.kardex.util.AlertUtil;

public class MainController {

    @FXML private TableView<Producto> productTable;
    @FXML private TableColumn<Producto, String> codigoCol;
    @FXML private TableColumn<Producto, String> nombreCol;
    @FXML private TableColumn<Producto, String> categoriaCol;
    @FXML private TableColumn<Producto, String> marcaCol;
    @FXML private TableColumn<Producto, Double> costoCol;
    @FXML private TableColumn<Producto, Integer> stockCol;
    @FXML private TextField filterField;

    private final ProductoDAO productoDAO = new ProductoDAO();
    private ObservableList<Producto> productosList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupTable();
        setupContextMenu();
    }

    public void setUsuarioActivo(String usuario) {
        loadProducts();
    }

    private void setupTable() {
        codigoCol.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        nombreCol.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        categoriaCol.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        marcaCol.setCellValueFactory(new PropertyValueFactory<>("marca"));
        costoCol.setCellValueFactory(new PropertyValueFactory<>("costoUnitario"));
        stockCol.setCellValueFactory(new PropertyValueFactory<>("totalStock"));
        productTable.getColumns().forEach(column -> column.setReorderable(false));
    }

    private void setupContextMenu() {
        ContextMenu contextMenu = new ContextMenu();
        MenuItem kardexMenuItem = new MenuItem("Ver Kardex del Producto");

        kardexMenuItem.setOnAction(event -> {
            Producto selectedProduct = productTable.getSelectionModel().getSelectedItem();
            if (selectedProduct != null) {
                showKardexDialog(selectedProduct);
            }
        });

        contextMenu.getItems().add(kardexMenuItem);
        productTable.setContextMenu(contextMenu);

        productTable.setOnMouseClicked(event -> {
            if (event.getButton().equals(MouseButton.PRIMARY) && event.getClickCount() == 2) {
                Producto selectedProduct = productTable.getSelectionModel().getSelectedItem();
                if (selectedProduct != null) {
                    showKardexDialog(selectedProduct);
                }
            }
        });
    }

    private void showKardexDialog(Producto producto) {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/fxml/KardexView.fxml"));
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Kardex de: " + producto.getNombre());
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(productTable.getScene().getWindow());
            
            Scene scene = new Scene(loader.load(), 1200, 600);
            dialogStage.setScene(scene);

            KardexViewController controller = loader.getController();
            controller.setProducto(producto);

            dialogStage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            AlertUtil.showError("Error de Carga", "No se pudo abrir la ventana del Kardex.");
        }
    }

    private void loadProducts() {
        productosList.setAll(productoDAO.getAll(false));
        FilteredList<Producto> filteredData = new FilteredList<>(productosList, p -> true);

        filterField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(producto -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String lowerCaseFilter = newValue.toLowerCase();

                if (producto.getCodigo().toLowerCase().contains(lowerCaseFilter)) return true;
                if (producto.getNombre().toLowerCase().contains(lowerCaseFilter)) return true;
                if (producto.getCategoria() != null && producto.getCategoria().toLowerCase().contains(lowerCaseFilter)) return true;
                if (producto.getMarca() != null && producto.getMarca().toLowerCase().contains(lowerCaseFilter)) return true;
                
                return false;
            });
        });

        SortedList<Producto> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(productTable.comparatorProperty());
        productTable.setItems(sortedData);
    }
}