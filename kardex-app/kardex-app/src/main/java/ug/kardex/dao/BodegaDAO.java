package ug.kardex.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import ug.kardex.models.Bodega;
import ug.kardex.util.DBUtil;

public class BodegaDAO {

    private Bodega mapResultSetToBodega(ResultSet rs) throws SQLException {
        Bodega b = new Bodega();
        b.setId(rs.getInt("id"));
        b.setNombre(rs.getString("nombre"));
        b.setDireccion(rs.getString("direccion"));
        b.setContacto(rs.getString("contacto"));
        return b;
    }

    public List<Bodega> getAll() {
        List<Bodega> bodegas = new ArrayList<>();
        String sql = "SELECT * FROM bodegas ORDER BY nombre";
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                bodegas.add(mapResultSetToBodega(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bodegas;
    }

    public void insert(Bodega bodega) throws SQLException {
        String sql = "INSERT INTO bodegas(nombre, direccion, contacto) VALUES(?,?,?)";
        try (Connection conn = DBUtil.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bodega.getNombre());
            ps.setString(2, bodega.getDireccion());
            ps.setString(3, bodega.getContacto());
            ps.executeUpdate();
        }
    }

    public void update(Bodega bodega) throws SQLException {
        String sql = "UPDATE bodegas SET nombre = ?, direccion = ?, contacto = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bodega.getNombre());
            ps.setString(2, bodega.getDireccion());
            ps.setString(3, bodega.getContacto());
            ps.setInt(4, bodega.getId());
            ps.executeUpdate();
        }
    }
    
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM bodegas WHERE id = ?";
        try (Connection conn = DBUtil.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}