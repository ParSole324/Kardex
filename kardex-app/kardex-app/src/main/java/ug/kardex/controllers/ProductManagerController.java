package ug.kardex.controllers;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ug.kardex.app.MainApp;
import ug.kardex.util.AlertUtil;

public class ProductManagerController {

    @FXML private VBox contentArea;
    private Stage dialogStage;

    @FXML
    public void initialize() {
        showAddProductView();
    }
    
    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    @FXML
    private void showAddProductView() {
        loadView("/fxml/AddProductView.fxml");
    }

    @FXML
    private void showUpdateDeleteProductView() {
        loadView("/fxml/UpdateDeleteProductView.fxml");
    }

    private void loadView(String fxmlPath) {
        try {
            contentArea.getChildren().clear();
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource(fxmlPath));
            Node view = loader.load();

            Object controller = loader.getController();
            if (controller instanceof AddProductController) {
                ((AddProductController) controller).setDialogStage(this.dialogStage); 
            } else if (controller instanceof UpdateDeleteProductController) {
                 ((UpdateDeleteProductController) controller).setDialogStage(this.dialogStage);
            }

            contentArea.getChildren().add(view);
        } catch (IOException e) {
            e.printStackTrace();
            AlertUtil.showError("Error Crítico de Carga", 
                "No se pudo cargar la vista interna: " + fxmlPath + "\n\n" +
                "Causa: " + e.getMessage());
        }
    }
}