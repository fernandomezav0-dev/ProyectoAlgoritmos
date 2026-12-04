/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicios;

import estructuras.ListaDoble;
import java.sql.SQLException;
import modelo.AreaOrganizacional;
import modelo.Colaborador;
import modelo.Movimiento;
import patrones.EntidadFactory;
import persistencia.IUnitOfWork;
import persistencia.JdbcUnitOfWork;
import util.Catalogos;

/**
 *
 * @author FERNANDO
 */
public final class MovimientoService {

    private final ContextoRRHH ctx;

    public MovimientoService(ContextoRRHH ctx) {
        this.ctx = ctx;
    }

    public Movimiento registrar(String codigo, String tipo, String destino, String puesto) {
        String cod = Catalogos.codigo(codigo, "COL");
        Colaborador colaborador = ctx.colaboradores.buscar(cod);
        if (colaborador == null) {
            throw new IllegalArgumentException("El colaborador no existe.");
        }
        String tipoValido = Catalogos.opcion(tipo, Catalogos.MOVIMIENTOS, "Tipo de movimiento");
        AreaOrganizacional areaNueva;
        String puestoNuevo;
        boolean activoNuevo;

        switch (tipoValido) {
            case "Cambio de área" -> {
                if (!colaborador.activo) {
                    throw new IllegalArgumentException("Solo un colaborador activo puede cambiar de área.");
                }
                areaNueva = ctx.organigrama.buscar(Catalogos.codigo(destino, "AREA"));
                if (areaNueva == null || !areaNueva.activa) {
                    throw new IllegalArgumentException("El área de destino debe existir y estar activa.");
                }
                if (areaNueva == colaborador.area) {
                    throw new IllegalArgumentException("El área de destino debe ser distinta a la actual.");
                }
                puestoNuevo = colaborador.puesto;
                activoNuevo = true;
            }
            case "Cambio de puesto" -> {
                if (!colaborador.activo) {
                    throw new IllegalArgumentException("Solo un colaborador activo puede cambiar de puesto.");
                }
                puestoNuevo = Catalogos.opcion(puesto, Catalogos.PUESTOS, "Puesto");
                if (puestoNuevo.equals(colaborador.puesto)) {
                    throw new IllegalArgumentException("El puesto nuevo debe ser distinto al actual.");
                }
                areaNueva = colaborador.area;
                activoNuevo = true;
            }
            case "Baja" -> {
                if (!colaborador.activo) {
                    throw new IllegalArgumentException("El colaborador ya está de baja.");
                }
                areaNueva = colaborador.area;
                puestoNuevo = colaborador.puesto;
                activoNuevo = false;
            }
            case "Reincorporación" -> {
                if (colaborador.activo) {
                    throw new IllegalArgumentException("Solo se puede reincorporar a un colaborador de baja.");
                }
                areaNueva = (destino == null || destino.isBlank())
                        ? colaborador.area
                        : ctx.organigrama.buscar(Catalogos.codigo(destino, "AREA"));
                if (areaNueva == null || !areaNueva.activa) {
                    throw new IllegalArgumentException("El área de reincorporación debe existir y estar activa.");
                }
                puestoNuevo = (puesto == null || puesto.isBlank())
                        ? colaborador.puesto
                        : Catalogos.opcion(puesto, Catalogos.PUESTOS, "Puesto");
                activoNuevo = true;
            }
            default -> throw new IllegalArgumentException("Tipo de movimiento no válido.");
        }

        Movimiento movimiento = EntidadFactory.crearMovimiento(
                ctx.secuenciaMovimiento + 1, colaborador, tipoValido, areaNueva, puestoNuevo, activoNuevo);
        AreaOrganizacional areaAnterior = colaborador.area;
        String puestoAnterior = colaborador.puesto;
        boolean activoAnterior = colaborador.activo;

        colaborador.area = areaNueva;
        colaborador.puesto = puestoNuevo;
        colaborador.activo = activoNuevo;

        try (IUnitOfWork uow = new JdbcUnitOfWork(ctx.conexionBD)) {
            uow.colaboradores().actualizarEstadoLaboral(colaborador);
            uow.movimientos().insertar(movimiento);
            uow.confirmar();
        } catch (SQLException ex) {
            colaborador.area = areaAnterior;
            colaborador.puesto = puestoAnterior;
            colaborador.activo = activoAnterior;
            throw new IllegalStateException("No se pudo registrar el movimiento: " + ex.getMessage(), ex);
        }

        ctx.secuenciaMovimiento++;
        colaborador.historial.agregar(movimiento);
        ctx.movimientos.apilar(movimiento);
        return movimiento;
    }

    public Movimiento revertirUltimo() {
        if (ctx.movimientos.estaVacia()) {
            throw new IllegalArgumentException("No hay movimientos para revertir.");
        }
        Movimiento ultimo = ctx.movimientos.ver();
        if ("Baja".equals(ultimo.tipo)) {
            boolean[] tieneSolicitudCerrada = {false};
            ctx.solicitudes.recorrer(s -> {
                if (s.movimientoAsociado == ultimo && !"PENDIENTE".equals(s.estado)) {
                    tieneSolicitudCerrada[0] = true;
                }
            });
            if (tieneSolicitudCerrada[0]) {
                throw new IllegalArgumentException("No se puede revertir una baja que tiene una solicitud cerrada.");
            }
        }
        AreaOrganizacional areaAnterior = ctx.organigrama.buscar(ultimo.areaAnterior.codigo);
        if (areaAnterior == null) {
            throw new IllegalArgumentException("El área anterior ya no existe.");
        }
        if (ultimo.activoAnterior && !areaAnterior.activa) {
            throw new IllegalArgumentException("No se puede revertir porque el área anterior está inactiva.");
        }

        Colaborador colaborador = ultimo.colaborador;
        AreaOrganizacional areaActual = colaborador.area;
        String puestoActual = colaborador.puesto;
        boolean activoActual = colaborador.activo;

        colaborador.area = areaAnterior;
        colaborador.puesto = ultimo.puestoAnterior;
        colaborador.activo = ultimo.activoAnterior;

        try (IUnitOfWork uow = new JdbcUnitOfWork(ctx.conexionBD)) {
            uow.colaboradores().actualizarEstadoLaboral(colaborador);
            uow.movimientos().marcarRevertido(ultimo.id);
            uow.confirmar();
        } catch (SQLException ex) {
            colaborador.area = areaActual;
            colaborador.puesto = puestoActual;
            colaborador.activo = activoActual;
            throw new IllegalStateException("No se pudo revertir el movimiento: " + ex.getMessage(), ex);
        }

        ultimo.revertido = true;
        ctx.movimientos.desapilar();
        return ultimo;
    }

    public Movimiento buscar(int id) {
        Movimiento[] encontrado = {null};
        ctx.colaboradores.inorden(c -> {
            if (encontrado[0] == null) {
                for (ListaDoble.Nodo<Movimiento> n = c.historial.primero(); n != null; n = n.siguiente) {
                    if (n.valor.id == id) {
                        encontrado[0] = n.valor;
                        break;
                    }
                }
            }
        });
        return encontrado[0];
    }
}
