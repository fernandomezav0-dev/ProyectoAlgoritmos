/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistencia;

import estructuras.AVLColaboradores;
import estructuras.Pila;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import modelo.AreaOrganizacional;
import modelo.Colaborador;
import modelo.Movimiento;
import modelo.Organigrama;

/**
 *
 * @author FERNANDO
 */
public final class JdbcMovimientoRepository implements IMovimientoRepository {

    private final Connection conexion;

    public JdbcMovimientoRepository(Connection conexion) {
        this.conexion = conexion;
    }

    @Override
    public void insertar(Movimiento movimiento) throws SQLException {
        String sql = "INSERT INTO movimientos (id, codigo_colaborador, tipo, area_anterior, area_nueva, puesto_anterior, puesto_nuevo, activo_anterior, activo_nuevo, fecha, revertido) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, movimiento.id);
            ps.setString(2, movimiento.colaborador.codigo);
            ps.setString(3, movimiento.tipo);
            ps.setString(4, movimiento.areaAnterior.codigo);
            ps.setString(5, movimiento.areaNueva.codigo);
            ps.setString(6, movimiento.puestoAnterior);
            ps.setString(7, movimiento.puestoNuevo);
            ps.setBoolean(8, movimiento.activoAnterior);
            ps.setBoolean(9, movimiento.activoNuevo);
            ps.setTimestamp(10, Timestamp.valueOf(movimiento.fecha));
            ps.setBoolean(11, movimiento.revertido);
            ps.executeUpdate();
        }
    }

    @Override
    public void marcarRevertido(int id) throws SQLException {
        String sql = "UPDATE movimientos SET revertido = TRUE WHERE id = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public int cargarTodos(Pila<Movimiento> pila, AVLColaboradores avl, Organigrama organigrama) throws SQLException {
        String sql = "SELECT id, codigo_colaborador, tipo, area_anterior, area_nueva, puesto_anterior, puesto_nuevo, activo_anterior, activo_nuevo, fecha, revertido FROM movimientos ORDER BY id ASC";
        int maxId = 0;
        try (PreparedStatement ps = conexion.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                Colaborador colaborador = avl.buscar(rs.getString("codigo_colaborador"));
                AreaOrganizacional areaAnterior = organigrama.buscar(rs.getString("area_anterior"));
                AreaOrganizacional areaNueva = organigrama.buscar(rs.getString("area_nueva"));
                boolean revertido = rs.getBoolean("revertido");
                Movimiento movimiento = new Movimiento(
                        id,
                        colaborador,
                        rs.getString("tipo"),
                        areaAnterior,
                        areaNueva,
                        rs.getString("puesto_anterior"),
                        rs.getString("puesto_nuevo"),
                        rs.getBoolean("activo_anterior"),
                        rs.getBoolean("activo_nuevo"),
                        rs.getTimestamp("fecha").toLocalDateTime(),
                        revertido);
                if (colaborador != null) {
                    colaborador.historial.agregar(movimiento);
                }
                if (!movimiento.revertido) {
                    pila.apilar(movimiento);
                }
                if (id > maxId) {
                    maxId = id;
                }
            }
        }
        return maxId;
    }
}
