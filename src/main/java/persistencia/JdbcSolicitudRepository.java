/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistencia;

import estructuras.AVLColaboradores;
import estructuras.ColaPrioridad;
import estructuras.ListaDoble;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import modelo.Colaborador;
import modelo.Movimiento;
import modelo.SolicitudRRHH;

/**
 *
 * @author FERNANDO
 */
public final class JdbcSolicitudRepository implements ISolicitudRepository {

    private final Connection conexion;

    public JdbcSolicitudRepository(Connection conexion) {
        this.conexion = conexion;
    }

    @Override
    public void insertar(SolicitudRRHH solicitud) throws SQLException {
        String sql = "INSERT INTO solicitudes_rrhh (id, codigo_colaborador, tipo, prioridad, sustento, id_movimiento, fecha, cierre, estado) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, solicitud.id);
            ps.setString(2, solicitud.colaborador.codigo);
            ps.setString(3, solicitud.tipo);
            ps.setInt(4, solicitud.prioridad);
            ps.setString(5, solicitud.sustento);
            if (solicitud.movimientoAsociado == null) {
                ps.setNull(6, Types.INTEGER);
            } else {
                ps.setInt(6, solicitud.movimientoAsociado.id);
            }
            ps.setTimestamp(7, Timestamp.valueOf(solicitud.fecha));
            if (solicitud.cierre == null) {
                ps.setNull(8, Types.TIMESTAMP);
            } else {
                ps.setTimestamp(8, Timestamp.valueOf(solicitud.cierre));
            }
            ps.setString(9, solicitud.estado);
            ps.executeUpdate();
        }
    }

    @Override
    public void actualizarResolucion(SolicitudRRHH solicitud) throws SQLException {
        String sql = "UPDATE solicitudes_rrhh SET estado = ?, cierre = ? WHERE id = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, solicitud.estado);
            if (solicitud.cierre == null) {
                ps.setNull(2, Types.TIMESTAMP);
            } else {
                ps.setTimestamp(2, Timestamp.valueOf(solicitud.cierre));
            }
            ps.setInt(3, solicitud.id);
            ps.executeUpdate();
        }
    }

    @Override
    public int cargarTodas(ListaDoble<SolicitudRRHH> solicitudes, ColaPrioridad pendientes, AVLColaboradores avl) throws SQLException {
        String sql = "SELECT id, codigo_colaborador, tipo, prioridad, sustento, id_movimiento, fecha, cierre, estado FROM solicitudes_rrhh ORDER BY id ASC";
        int maxId = 0;
        try (PreparedStatement ps = conexion.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                Colaborador colaborador = avl.buscar(rs.getString("codigo_colaborador"));
                int idMovimiento = rs.getInt("id_movimiento");
                Movimiento movimientoAsociado = null;
                if (!rs.wasNull() && colaborador != null) {
                    movimientoAsociado = buscarEnHistorial(colaborador, idMovimiento);
                }
                Timestamp tsCierre = rs.getTimestamp("cierre");
                LocalDateTime cierre = tsCierre == null ? null : tsCierre.toLocalDateTime();
                String estado = rs.getString("estado");
                SolicitudRRHH solicitud = new SolicitudRRHH(
                        id,
                        colaborador,
                        rs.getString("tipo"),
                        rs.getInt("prioridad"),
                        rs.getString("sustento"),
                        movimientoAsociado,
                        rs.getTimestamp("fecha").toLocalDateTime(),
                        cierre,
                        estado);
                solicitudes.agregar(solicitud);
                if ("PENDIENTE".equals(estado)) {
                    pendientes.encolar(solicitud);
                }
                if (id > maxId) {
                    maxId = id;
                }
            }
        }
        return maxId;
    }

    private Movimiento buscarEnHistorial(Colaborador colaborador, int idMovimiento) {
        for (ListaDoble.Nodo<Movimiento> n = colaborador.historial.primero(); n != null; n = n.siguiente) {
            if (n.valor.id == idMovimiento) {
                return n.valor;
            }
        }
        return null;
    }
}
