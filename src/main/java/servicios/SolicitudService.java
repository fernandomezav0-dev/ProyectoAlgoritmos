/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicios;

import java.sql.SQLException;
import java.time.LocalDateTime;
import modelo.Colaborador;
import modelo.Movimiento;
import modelo.SolicitudRRHH;
import patrones.EntidadFactory;
import persistencia.IUnitOfWork;
import persistencia.JdbcUnitOfWork;
import util.Catalogos;

/**
 *
 * @author FERNANDO
 */
public final class SolicitudService {

    private final ContextoRRHH ctx;
    private final MovimientoService movimientoService;

    public SolicitudService(ContextoRRHH ctx, MovimientoService movimientoService) {
        this.ctx = ctx;
        this.movimientoService = movimientoService;
    }

    public SolicitudRRHH registrar(String codigo, String tipo, int prioridad, String sustento, String idMovimiento) {
        String cod = Catalogos.codigo(codigo, "COL");
        Colaborador colaborador = ctx.colaboradores.buscar(cod);
        if (colaborador == null) {
            throw new IllegalArgumentException("El colaborador no existe.");
        }
        String tipoValido = Catalogos.opcion(tipo, Catalogos.SOLICITUDES, "Tipo de solicitud");
        if (!colaborador.activo && !"Constancia".equals(tipoValido)) {
            throw new IllegalArgumentException("Un colaborador de baja solo puede solicitar Constancia.");
        }
        Movimiento movimientoAsociado = null;
        if (idMovimiento != null && !idMovimiento.isBlank()) {
            int idMov;
            try {
                idMov = Integer.parseInt(idMovimiento.trim());
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("El ID de movimiento debe ser un número.");
            }
            Movimiento candidato = movimientoService.buscar(idMov);
            if (candidato == null) {
                throw new IllegalArgumentException("No existe el movimiento indicado.");
            }
            if (candidato.colaborador != colaborador) {
                throw new IllegalArgumentException("Ese movimiento no pertenece al colaborador.");
            }
            if (candidato.revertido) {
                throw new IllegalArgumentException("No se puede asociar un movimiento revertido.");
            }
            movimientoAsociado = candidato;
        }
        SolicitudRRHH solicitud = EntidadFactory.crearSolicitud(
                ctx.secuenciaSolicitud + 1, colaborador, tipoValido, prioridad, sustento, movimientoAsociado);
        try (IUnitOfWork uow = new JdbcUnitOfWork(ctx.conexionBD)) {
            uow.solicitudes().insertar(solicitud);
            uow.confirmar();
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo registrar la solicitud: " + ex.getMessage(), ex);
        }
        ctx.secuenciaSolicitud++;
        ctx.solicitudes.agregar(solicitud);
        ctx.pendientes.encolar(solicitud);
        return solicitud;
    }

    public SolicitudRRHH atender(String resolucion) {
        String res = Catalogos.opcion(resolucion, Catalogos.RESOLUCIONES, "Resolución");
        if (ctx.pendientes.estaVacia()) {
            throw new IllegalArgumentException("No hay solicitudes pendientes.");
        }
        SolicitudRRHH solicitud = ctx.pendientes.ver();
        String estadoAnterior = solicitud.estado;
        LocalDateTime cierreAnterior = solicitud.cierre;
        solicitud.estado = res;
        solicitud.cierre = LocalDateTime.now();
        try (IUnitOfWork uow = new JdbcUnitOfWork(ctx.conexionBD)) {
            uow.solicitudes().actualizarResolucion(solicitud);
            uow.confirmar();
        } catch (SQLException ex) {
            solicitud.estado = estadoAnterior;
            solicitud.cierre = cierreAnterior;
            throw new IllegalStateException("No se pudo atender la solicitud: " + ex.getMessage(), ex);
        }
        ctx.pendientes.atender();
        return solicitud;
    }
}
