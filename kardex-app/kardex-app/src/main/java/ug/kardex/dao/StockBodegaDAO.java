package ug.kardex.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import ug.kardex.util.DBUtil;

public class StockBodegaDAO {

    public int getStock(int productoId, int bodegaId) throws SQLException {
        String sql = "SELECT stock FROM stock_bodega WHERE producto_id = ? AND bodega_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productoId);
            ps.setInt(2, bodegaId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("stock");
            }
        }
        return 0;
    }
    
    public int getStock(int productoId, int bodegaId, Connection conn) throws SQLException {
        String sql = "SELECT stock FROM stock_bodega WHERE producto_id = ? AND bodega_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productoId);
            ps.setInt(2, bodegaId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("stock");
            }
        }
        return 0;
    }

    public int getTotalStockByProducto(int productoId) throws SQLException {
        String sql = "SELECT SUM(stock) AS total FROM stock_bodega WHERE producto_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productoId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("total");
            }
        }
        return 0;
    }

    public void upsertStock(int productoId, int bodegaId, int nuevoStock, Connection conn) throws SQLException {
        String sql = "INSERT INTO stock_bodega (producto_id, bodega_id, stock) VALUES (?, ?, ?) " +
                     "ON CONFLICT(producto_id, bodega_id) DO UPDATE SET stock = excluded.stock";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productoId);
            ps.setInt(2, bodegaId);
            ps.setInt(3, nuevoStock);
            ps.executeUpdate();
        }
    }
}