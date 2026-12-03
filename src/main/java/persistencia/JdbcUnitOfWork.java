/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistencia;

import java.sql.Connection;
import java.sql.SQLException;

/**
 *
 * @author FERNANDO
 */
public final class JdbcUnitOfWork implements IUnitOfWork {

    private final Connection conexion;
    private final IAreaRepository areaRepository;
    private final IColaboradorRepository colaboradorRepository;
    private final IMovimientoRepository movimientoRepository;
    private final ISolicitudRepository solicitudRepository;
    private boolean confirmado;
    private boolean cerrado;

    public JdbcUnitOfWork(IConexionBD conexionBD) throws SQLException {
        this.conexion = conexionBD.obtenerConexion();
        this.conexion.setAutoCommit(false);
        this.areaRepository = new JdbcAreaRepository(conexion);
        this.colaboradorRepository = new JdbcColaboradorRepository(conexion);
        this.movimientoRepository = new JdbcMovimientoRepository(conexion);
        this.solicitudRepository = new JdbcSolicitudRepository(conexion);
    }

    @Override
    public IAreaRepository areas() {
        return areaRepository;
    }

    @Override
    public IColaboradorRepository colaboradores() {
        return colaboradorRepository;
    }

    @Override
    public IMovimientoRepository movimientos() {
        return movimientoRepository;
    }

    @Override
    public ISolicitudRepository solicitudes() {
        return solicitudRepository;
    }

    @Override
    public void confirmar() throws SQLException {
        conexion.commit();
        confirmado = true;
    }

    @Override
    public void revertir() {
        if (!cerrado) {
            try {
                conexion.rollback();
            } catch (SQLException ex) {
            }
        }
    }

    @Override
    public void close() {
        if (!cerrado) {
            if (!confirmado) {
                revertir();
            }
            try {
                conexion.close();
            } catch (SQLException ex) {
            } finally {
                cerrado = true;
            }
        }
    }
}
