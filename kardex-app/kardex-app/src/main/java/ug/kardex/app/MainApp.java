package ug.kardex.app;

import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ug.kardex.util.DBUtil;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        DBUtil.initializeDB(); 
        
        FXMLLoader fxmlLoader = new FXMLLoader(MainApp.class.getResource("/fxml/login.fxml"));
        
        Scene scene = new Scene(fxmlLoader.load()); 
        
        stage.setTitle("Sistema de Kardex - Login");
        
        stage.setMaximized(true); 
        
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}