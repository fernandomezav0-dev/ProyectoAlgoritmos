/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistencia;

import estructuras.AVLColaboradores;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import modelo.AreaOrganizacional;
import modelo.Colaborador;
import modelo.Organigrama;

/**
 *
 * @author FERNANDO
 */
public final class JdbcColaboradorRepository implements IColaboradorRepository {

    private final Connection conexion;

    public JdbcColaboradorRepository(Connection conexion) {
        this.conexion = conexion;
    }

    @Override
    public void insertar(Colaborador colaborador) throws SQLException {
        String sql = "INSERT INTO colaboradores (codigo, documento, nombres, apellidos, puesto, codigo_area, fecha_ingreso, activo) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, colaborador.codigo);
            ps.setString(2, colaborador.documento);
            ps.setString(3, colaborador.nombres);
            ps.setString(4, colaborador.apellidos);
            ps.setString(5, colaborador.puesto);
            ps.setString(6, colaborador.area.codigo);
            ps.setDate(7, Date.valueOf(colaborador.ingreso));
            ps.setBoolean(8, colaborador.activo);
            ps.executeUpdate();
        }
    }

    @Override
    public void actualizarEstadoLaboral(Colaborador colaborador) throws SQLException {
        String sql = "UPDATE colaboradores SET puesto = ?, codigo_area = ?, activo = ? WHERE codigo = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, colaborador.puesto);
            ps.setString(2, colaborador.area.codigo);
            ps.setBoolean(3, colaborador.activo);
            ps.setString(4, colaborador.codigo);
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM colaboradores WHERE codigo = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        }
    }

    @Override
    public int cargarTodos(AVLColaboradores avl, Organigrama organigrama) throws SQLException {
        String sql = "SELECT codigo, documento, nombres, apellidos, puesto, codigo_area, fecha_ingreso, activo FROM colaboradores ORDER BY codigo ASC";
        int total = 0;
        try (PreparedStatement ps = conexion.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                AreaOrganizacional area = organigrama.buscar(rs.getString("codigo_area"));
                Colaborador colaborador = new Colaborador(
                        rs.getString("codigo"),
                        rs.getString("documento"),
                        rs.getString("nombres"),
                        rs.getString("apellidos"),
                        rs.getString("puesto"),
                        area,
                        rs.getDate("fecha_ingreso").toLocalDate(),
                        rs.getBoolean("activo"));
                avl.insertar(colaborador);
                total++;
            }
        }
        return total;
    }
}
