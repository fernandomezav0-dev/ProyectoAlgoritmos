/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicios;

import estructuras.ListaDoble;
import java.sql.SQLException;
import java.util.Locale;
import modelo.AreaOrganizacional;
import patrones.EntidadFactory;
import persistencia.IUnitOfWork;
import persistencia.JdbcUnitOfWork;
import util.Catalogos;

/**
 *
 * @author FERNANDO
 */
public final class AreaService {

    private final ContextoRRHH ctx;

    public AreaService(ContextoRRHH ctx) {
        this.ctx = ctx;
    }

    public AreaOrganizacional buscar(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }
        return ctx.organigrama.buscar(codigo.trim().toUpperCase(Locale.ROOT));
    }

    public AreaOrganizacional registrar(String codigo, String nombre, String tipo, String responsable, String padre, boolean activa) {
        AreaOrganizacional area = EntidadFactory.crearArea(codigo, nombre, tipo, responsable, activa);
        if (ctx.organigrama.buscar(area.codigo) != null) {
            throw new IllegalArgumentException("Ya existe un área con ese código.");
        }
        String codigoPadre = Catalogos.codigo(padre, "AREA");
        AreaOrganizacional areaPadre = ctx.organigrama.buscar(codigoPadre);
        if (areaPadre == null) {
            throw new IllegalArgumentException("El área padre no existe.");
        }
        if (!areaPadre.activa) {
            throw new IllegalArgumentException("El área padre debe estar activa.");
        }
        ctx.organigrama.agregar(area, areaPadre);
        try (IUnitOfWork uow = new JdbcUnitOfWork(ctx.conexionBD)) {
            uow.areas().insertar(area);
            uow.confirmar();
        } catch (SQLException ex) {
            ctx.organigrama.eliminarHoja(area);
            throw new IllegalStateException("No se pudo guardar el área: " + ex.getMessage(), ex);
        }
        return area;
    }

    public int cantidadActivos(AreaOrganizacional area) {
        if (area == null) {
            return 0;
        }
        int[] contador = {0};
        ctx.colaboradores.inorden(c -> {
            if (c.activo && c.area == area) {
                contador[0]++;
            }
        });
        return contador[0];
    }

    public void cambiarEstado(String codigo) {
        String cod = Catalogos.codigo(codigo, "AREA");
        AreaOrganizacional area = ctx.organigrama.buscar(cod);
        if (area == null) {
            throw new IllegalArgumentException("El área indicada no existe.");
        }
        if (area == ctx.organigrama.raiz) {
            throw new IllegalArgumentException("No se puede inactivar la empresa principal.");
        }
        boolean nuevoEstado = !area.activa;
        if (!nuevoEstado) {
            for (ListaDoble.Nodo<AreaOrganizacional> n = area.hijos.primero(); n != null; n = n.siguiente) {
                if (n.valor.activa) {
                    throw new IllegalArgumentException("No se puede inactivar un área con subáreas activas.");
                }
            }
            if (cantidadActivos(area) > 0) {
                throw new IllegalArgumentException("No se puede inactivar un área con colaboradores activos.");
            }
        } else if (area.padre != null && !area.padre.activa) {
            throw new IllegalArgumentException("No se puede reactivar el área mientras su padre esté inactivo.");
        }
        try (IUnitOfWork uow = new JdbcUnitOfWork(ctx.conexionBD)) {
            uow.areas().actualizarEstado(area.codigo, nuevoEstado);
            uow.confirmar();
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo actualizar el estado del área: " + ex.getMessage(), ex);
        }
        area.activa = nuevoEstado;
    }

    public void eliminar(String codigo) {
        String cod = Catalogos.codigo(codigo, "AREA");
        AreaOrganizacional area = ctx.organigrama.buscar(cod);
        if (area == null) {
            throw new IllegalArgumentException("El área indicada no existe.");
        }
        if (area == ctx.organigrama.raiz) {
            throw new IllegalArgumentException("No se puede eliminar la empresa principal.");
        }
        if (area.hijos.size() > 0) {
            throw new IllegalArgumentException("No se puede eliminar un área con subáreas.");
        }
        boolean[] tieneColaboradores = {false};
        boolean[] referenciadaEnMovimientos = {false};
        ctx.colaboradores.inorden(c -> {
            if (c.area == area) {
                tieneColaboradores[0] = true;
            }
            c.historial.recorrer(m -> {
                if (m.areaAnterior == area || m.areaNueva == area) {
                    referenciadaEnMovimientos[0] = true;
                }
            });
        });
        if (tieneColaboradores[0]) {
            throw new IllegalArgumentException("No se puede eliminar un área con colaboradores asignados.");
        }
        if (referenciadaEnMovimientos[0]) {
            throw new IllegalArgumentException("No se puede eliminar un área con movimientos registrados.");
        }
        try (IUnitOfWork uow = new JdbcUnitOfWork(ctx.conexionBD)) {
            uow.areas().eliminar(area.codigo);
            uow.confirmar();
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo eliminar el área: " + ex.getMessage(), ex);
        }
        ctx.organigrama.eliminarHoja(area);
    }
}
