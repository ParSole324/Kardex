package ug.kardex.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBUtil {
    
    private static String dbUrl = "jdbc:sqlite:default.sqlite";

    /**
     * @param dbFileName
     */
    public static void setActiveDatabase(String dbFileName) {
        dbUrl = "jdbc:sqlite:" + dbFileName;
        System.out.println("Base de datos activa cambiada a: " + dbUrl);
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(dbUrl);
    }

    public static void initializeDB() {
        String urlUsuarios = "jdbc:sqlite:usuarios.sqlite";
        
        String sqlUsuarios = "CREATE TABLE IF NOT EXISTS usuarios (" +
                "usuario TEXT PRIMARY KEY, " +
                "contrasena TEXT NOT NULL, " +
                "basedatos TEXT NOT NULL UNIQUE" +
                ");";

        try (Connection conn = DriverManager.getConnection(urlUsuarios);
             Statement stmt = conn.createStatement()) {
            
            stmt.execute(sqlUsuarios);
            System.out.println("Base de datos de usuarios inicializada correctamente.");

        } catch (SQLException e) {
            System.err.println("Error al inicializar la base de datos de usuarios: " + e.getMessage());
            e.printStackTrace();
        }
    }
}