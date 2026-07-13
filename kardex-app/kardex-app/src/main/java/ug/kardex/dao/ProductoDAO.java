package ug.kardex.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import ug.kardex.models.Producto;
import ug.kardex.util.DBUtil;

public class ProductoDAO {

    private final StockBodegaDAO stockBodegaDAO = new StockBodegaDAO(); // <<< Necesitamos acceso al nuevo DAO

    private Producto mapResultSetToProducto(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setId(rs.getInt("id"));
        p.setCodigo(rs.getString("codigo"));
        p.setNombre(rs.getString("nombre"));
        p.setMarca(rs.getString("marca"));
        p.setCategoria(rs.getString("categoria"));
        p.setCostoUnitario(rs.getDouble("costo_unitario")); // <<< LEER LA NUEVA COLUMNA
        p.setUnidadesPorPaquete(rs.getInt("unidades_por_paquete"));
        p.setArchivado(rs.getInt("archivado") == 1);
        
        p.setTotalStock(stockBodegaDAO.getTotalStockByProducto(p.getId()));

        return p;
    }

    public List<Producto> getAll(boolean incluirArchivados) {
        List<Producto> productos = new ArrayList<>();
        String sql = "SELECT * FROM productos";
        if (!incluirArchivados) {
            sql += " WHERE archivado = 0";
        }
        sql += " ORDER BY nombre";

        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                productos.add(mapResultSetToProducto(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return productos;
    }

   public Producto getById(int id) {
        String sql = "SELECT * FROM productos WHERE id = ?";
        try (Connection conn = DBUtil.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToProducto(rs); 
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

     public void insert(Producto producto) throws SQLException {
        String sql = "INSERT INTO productos(codigo, nombre, marca, categoria, unidades_por_paquete, costo_unitario) VALUES(?,?,?,?,?,?)";
        try (Connection conn = DBUtil.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, producto.getCodigo());
            ps.setString(2, producto.getNombre());
            ps.setString(3, producto.getMarca());
            ps.setString(4, producto.getCategoria());
            ps.setInt(5, producto.getUnidadesPorPaquete());
            ps.setDouble(6, producto.getCostoUnitario());
            ps.executeUpdate();
        }
    }

    public void update(Producto producto) throws SQLException {
        String sql = "UPDATE productos SET codigo = ?, nombre = ?, marca = ?, categoria = ?, unidades_por_paquete = ?, costo_unitario = ?, archivado = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, producto.getCodigo());
            ps.setString(2, producto.getNombre());
            ps.setString(3, producto.getMarca());
            ps.setString(4, producto.getCategoria());
            ps.setInt(5, producto.getUnidadesPorPaquete());
            ps.setDouble(6, producto.getCostoUnitario());
            ps.setInt(7, producto.isArchivado() ? 1 : 0);
            ps.setInt(8, producto.getId());
            ps.executeUpdate();
        }
    }

    public void archive(int productoId) throws SQLException {
        String sql = "UPDATE productos SET archivado = 1 WHERE id = ?";
        try (Connection conn = DBUtil.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productoId);
            ps.executeUpdate();
        }
    }

    public Producto findByCodeOrName(String searchTerm) {
        String sqlByCode = "SELECT * FROM productos WHERE codigo = ?";
        try (Connection conn = DBUtil.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sqlByCode)) {
            ps.setString(1, searchTerm);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToProducto(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        String sqlByName = "SELECT * FROM productos WHERE nombre = ?";
        try (Connection conn = DBUtil.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sqlByName)) {
            ps.setString(1, searchTerm);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToProducto(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }
    public boolean hasMovements(int productoId) {
        String sql = "SELECT COUNT(*) FROM movimientos WHERE producto_id = ?";
        try (Connection conn = DBUtil.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productoId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public Producto findByName(String nombre) {
        String sql = "SELECT * FROM productos WHERE nombre = ?";
        try (Connection conn = DBUtil.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToProducto(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public void delete(int productoId) throws SQLException {
        String sqlDeleteMovements = "DELETE FROM movimientos WHERE producto_id = ?";
        String sqlDeleteProduct = "DELETE FROM productos WHERE id = ?";
        
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlDeleteMovements)) {
                ps.setInt(1, productoId);
                ps.executeUpdate();
            }
            
            try (PreparedStatement ps = conn.prepareStatement(sqlDeleteProduct)) {
                ps.setInt(1, productoId);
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
}