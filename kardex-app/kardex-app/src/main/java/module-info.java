module ug.kardex {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.sql;
    requires org.xerial.sqlitejdbc;
    requires de.jensd.fx.glyphs.commons;
    requires de.jensd.fx.glyphs.fontawesome;

    opens ug.kardex.app to javafx.graphics, javafx.fxml;
    
    opens ug.kardex.controllers to javafx.fxml;
    
    opens ug.kardex.models to javafx.base;
}