/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicios;

import java.sql.SQLException;
import java.util.Locale;
import modelo.AreaOrganizacional;
import modelo.Colaborador;
import patrones.EntidadFactory;
import persistencia.IUnitOfWork;
import persistencia.JdbcUnitOfWork;
import util.Catalogos;

/**
 *
 * @author FERNANDO
 */
public final class ColaboradorService {

    private final ContextoRRHH ctx;

    public ColaboradorService(ContextoRRHH ctx) {
        this.ctx = ctx;
    }

    public Colaborador buscar(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }
        return ctx.colaboradores.buscar(codigo.trim().toUpperCase(Locale.ROOT));
    }

    public Colaborador registrar(String codigo, String dni, String nombres, String apellidos,
            String puesto, String codigoArea, String fecha) {
        String codArea = Catalogos.codigo(codigoArea, "AREA");
        AreaOrganizacional area = ctx.organigrama.buscar(codArea);
        if (area == null) {
            throw new IllegalArgumentException("El área indicada no existe.");
        }
        if (!area.activa) {
            throw new IllegalArgumentException("No se puede asignar un colaborador a un área inactiva.");
        }
        Colaborador colaborador = EntidadFactory.crearColaborador(codigo, dni, nombres, apellidos, puesto, area, fecha);
        if (ctx.colaboradores.buscar(colaborador.codigo) != null) {
            throw new IllegalArgumentException("Ya existe un colaborador con ese código.");
        }
        boolean[] dniDuplicado = {false};
        ctx.colaboradores.inorden(c -> {
            if (c.documento.equals(colaborador.documento)) {
                dniDuplicado[0] = true;
            }
        });
        if (dniDuplicado[0]) {
            throw new IllegalArgumentException("Ese DNI ya está registrado.");
        }
        try (IUnitOfWork uow = new JdbcUnitOfWork(ctx.conexionBD)) {
            uow.colaboradores().insertar(colaborador);
            uow.confirmar();
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo guardar el colaborador: " + ex.getMessage(), ex);
        }
        ctx.colaboradores.insertar(colaborador);
        return colaborador;
    }

    public void eliminar(String codigo) {
        String cod = Catalogos.codigo(codigo, "COL");
        Colaborador colaborador = ctx.colaboradores.buscar(cod);
        if (colaborador == null) {
            throw new IllegalArgumentException("El colaborador no existe.");
        }
        if (!colaborador.historial.estaVacia()) {
            throw new IllegalArgumentException("No se puede eliminar un colaborador con movimientos registrados. Usa una baja.");
        }
        boolean[] tieneSolicitudes = {false};
        ctx.solicitudes.recorrer(s -> {
            if (s.colaborador == colaborador) {
                tieneSolicitudes[0] = true;
            }
        });
        if (tieneSolicitudes[0]) {
            throw new IllegalArgumentException("No se puede eliminar un colaborador con solicitudes registradas. Usa una baja.");
        }
        try (IUnitOfWork uow = new JdbcUnitOfWork(ctx.conexionBD)) {
            uow.colaboradores().eliminar(colaborador.codigo);
            uow.confirmar();
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo eliminar el colaborador: " + ex.getMessage(), ex);
        }
        ctx.colaboradores.eliminar(colaborador.codigo);
    }
}
