package ug.kardex.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
 
import ug.kardex.models.Movimiento;
import ug.kardex.models.MovimientoHistorial;
import ug.kardex.models.Producto;
import ug.kardex.util.DBUtil;

public class MovimientoDAO {

    private final StockBodegaDAO stockBodegaDAO = new StockBodegaDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();

    
    public List<Movimiento> getByProductoId(int productoId) {
        List<Movimiento> movimientos = new ArrayList<>();
        String sql = "SELECT * FROM movimientos WHERE producto_id = ? ORDER BY fecha, id";
        try (Connection conn = DBUtil.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productoId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Movimiento m = new Movimiento();
                m.setId(rs.getInt("id"));
                m.setProductoId(rs.getInt("producto_id"));
                m.setBodegaId(rs.getInt("bodega_id"));
                m.setFecha(rs.getString("fecha"));
                m.setTipo(rs.getString("tipo"));
                m.setDetalle(rs.getString("detalle"));
                m.setCantidad(rs.getInt("cantidad"));
                movimientos.add(m);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return movimientos;
    }

    public void registrarMultiplesMovimientos(List<Movimiento> movimientos) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            Map<String, Integer> stockProyectado = new HashMap<>();
            for (Movimiento m : movimientos) {
                String clave = m.getProductoId() + "-" + m.getBodegaId();
                int cambio = m.getTipo().equals("ENTRADA") ? m.getCantidad() : -m.getCantidad();
                stockProyectado.put(clave, stockProyectado.getOrDefault(clave, 0) + cambio);
            }

            for (Map.Entry<String, Integer> entry : stockProyectado.entrySet()) {
                String[] ids = entry.getKey().split("-");
                int productoId = Integer.parseInt(ids[0]);
                int bodegaId = Integer.parseInt(ids[1]);
                int cambioNeto = entry.getValue();

                int stockActual = stockBodegaDAO.getStock(productoId, bodegaId, conn);
                
                if (stockActual + cambioNeto < 0) {
                    Producto p = productoDAO.getById(productoId);
                    String nombreProducto = (p != null) ? p.getNombre() : "ID " + productoId;
                    throw new SQLException("Stock insuficiente para el producto '" + nombreProducto + "'. " +
                                           "Stock actual: " + stockActual + ", se intenta modificar en: " + cambioNeto);
                }
            }

            String sqlInsertMovimiento = "INSERT INTO movimientos (producto_id, bodega_id, fecha, tipo, detalle, cantidad) VALUES (?,?,?,?,?,?)";
            for (Movimiento m : movimientos) {
                try (PreparedStatement ps = conn.prepareStatement(sqlInsertMovimiento)) {
                    ps.setInt(1, m.getProductoId());
                    ps.setInt(2, m.getBodegaId());
                    ps.setString(3, m.getFecha());
                    ps.setString(4, m.getTipo());
                    ps.setString(5, m.getDetalle());
                    ps.setInt(6, m.getCantidad());
                    ps.executeUpdate();
                }

                int stockActual = stockBodegaDAO.getStock(m.getProductoId(), m.getBodegaId(), conn);
                int nuevoStock = stockActual + (m.getTipo().equals("ENTRADA") ? m.getCantidad() : -m.getCantidad());
                stockBodegaDAO.upsertStock(m.getProductoId(), m.getBodegaId(), nuevoStock, conn);
            }

            conn.commit();

        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }
    
    public void registrarMovimientoYActualizarStock(Movimiento movimiento) throws SQLException {
        String sqlInsertMovimiento = "INSERT INTO movimientos (producto_id, bodega_id, fecha, tipo, detalle, cantidad) VALUES (?,?,?,?,?,?)";
        
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            int stockActualEnBodega = stockBodegaDAO.getStock(movimiento.getProductoId(), movimiento.getBodegaId(), conn);

            int nuevoStockEnBodega;
            if ("ENTRADA".equals(movimiento.getTipo())) {
                nuevoStockEnBodega = stockActualEnBodega + movimiento.getCantidad();
            } else {
                if (movimiento.getCantidad() > stockActualEnBodega) {
                    throw new SQLException("Stock insuficiente en la bodega. Stock actual: " + stockActualEnBodega + ", se intentó sacar: " + movimiento.getCantidad());
                }
                nuevoStockEnBodega = stockActualEnBodega - movimiento.getCantidad();
            }
            
            stockBodegaDAO.upsertStock(movimiento.getProductoId(), movimiento.getBodegaId(), nuevoStockEnBodega, conn);

            try (PreparedStatement ps = conn.prepareStatement(sqlInsertMovimiento)) {
                ps.setInt(1, movimiento.getProductoId());
                ps.setInt(2, movimiento.getBodegaId());
                ps.setString(3, movimiento.getFecha());
                ps.setString(4, movimiento.getTipo());
                ps.setString(5, movimiento.getDetalle());
                ps.setInt(6, movimiento.getCantidad());
                ps.executeUpdate();
            }

            conn.commit();

        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback(); 
            }
            throw e; 
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public List<MovimientoHistorial> getMovimientosEntreFechas(String fechaInicio, String fechaFin) {
        List<MovimientoHistorial> historialCompleto = new ArrayList<>();
        String sql = "SELECT m.fecha, p.nombre AS producto_nombre, b.nombre AS bodega_nombre, m.tipo, m.cantidad, m.detalle " +
                     "FROM movimientos m " +
                     "JOIN productos p ON m.producto_id = p.id " +
                     "JOIN bodegas b ON m.bodega_id = b.id " +
                     "WHERE m.fecha >= ? AND m.fecha <= ? " +
                     "ORDER BY m.fecha DESC, m.id DESC";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, fechaInicio);
            ps.setString(2, fechaFin);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                MovimientoHistorial hist = new MovimientoHistorial();
                hist.setFecha(rs.getString("fecha"));
                hist.setProductoNombre(rs.getString("producto_nombre"));
                hist.setBodegaNombre(rs.getString("bodega_nombre"));
                hist.setTipo(rs.getString("tipo"));
                hist.setCantidad(rs.getInt("cantidad"));
                hist.setDetalle(rs.getString("detalle"));
                historialCompleto.add(hist);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return historialCompleto;
    }
}