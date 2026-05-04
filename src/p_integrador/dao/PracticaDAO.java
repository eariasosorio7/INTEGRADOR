package p_integrador.dao;

import p_integrador.conexion.ConexionDB;
import p_integrador.modelo.Practica;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PracticaDAO {

    public boolean crear(Practica p) {
        String sql = "INSERT INTO practicas VALUES (?,?,?,?,?)";
        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getIdPractica());
            ps.setString(2, p.getNivel());
            ps.setInt(3, p.getHorasRequeridas());
            ps.setString(4, p.getEstado());
            ps.setString(5, p.getCodigoGrupo());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al crear práctica: " + e.getMessage());
            return false;
        }
    }

    public List<Practica> listarPorGrupo(String codigoGrupo) {
        List<Practica> lista = new ArrayList<>();
        String sql = "SELECT * FROM practicas WHERE codigo_grupo=? ORDER BY nivel";
        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigoGrupo);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new Practica(
                    rs.getString("id_practica"),
                    rs.getString("nivel"),
                    rs.getInt("horas_requeridas"),
                    rs.getString("estado"),
                    rs.getString("codigo_grupo")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar prácticas: " + e.getMessage());
        }
        return lista;
    }

    public boolean actualizarEstado(String idPractica, String estado) {
        String sql = "UPDATE practicas SET estado=? WHERE id_practica=?";
        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setString(2, idPractica);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al actualizar estado: " + e.getMessage());
            return false;
        }
    }

    public boolean existePractica(String idPractica) {
        String sql = "SELECT COUNT(*) FROM practicas WHERE id_practica=?";
        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, idPractica);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.err.println("Error al verificar práctica: " + e.getMessage());
        }
        return false;
    }
}