/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicios;

import java.sql.SQLException;
import modelo.AreaOrganizacional;
import modelo.Colaborador;
import modelo.Movimiento;
import modelo.SolicitudRRHH;
import patrones.EntidadFactory;
import persistencia.IUnitOfWork;
import persistencia.JdbcUnitOfWork;

/**
 *
 * @author FERNANDO
 */
public final class DatosInicialesService {

    private DatosInicialesService() {
    }

    public static void cargarSiVacio(ContextoRRHH ctx) {
        int areasCargadas = ctx.cargarTodo();
        if (areasCargadas > 0) {
            return;
        }
        ctx.limpiarTodo();

        AreaOrganizacional gOperaciones = EntidadFactory.crearArea("AREA-0001", "Gerencia de Operaciones", "Gerencia", "Carlos Mendoza", true);
        AreaOrganizacional gAdmin = EntidadFactory.crearArea("AREA-0002", "Gerencia de Administración", "Gerencia", "Lucía Paredes", true);
        AreaOrganizacional aTec = EntidadFactory.crearArea("AREA-0003", "Área de Tecnología", "Área", "Andrés Salazar", true);
        AreaOrganizacional aLog = EntidadFactory.crearArea("AREA-0004", "Área de Logística", "Área", "Valeria Rojas", true);
        AreaOrganizacional aRrhh = EntidadFactory.crearArea("AREA-0005", "Área de Talento Humano", "Área", "Sofía Torres", true);
        AreaOrganizacional eDev = EntidadFactory.crearArea("AREA-0006", "Equipo de Desarrollo", "Equipo", "Diego Navarro", true);

        ctx.organigrama.agregar(gOperaciones, ctx.organigrama.raiz);
        ctx.organigrama.agregar(gAdmin, ctx.organigrama.raiz);
        ctx.organigrama.agregar(aTec, gOperaciones);
        ctx.organigrama.agregar(aLog, gOperaciones);
        ctx.organigrama.agregar(aRrhh, gAdmin);
        ctx.organigrama.agregar(eDev, aTec);

        Colaborador c1 = EntidadFactory.crearColaborador("COL-0001", "70112233", "Carlos", "Mendoza", "Gerente", gOperaciones, "2021-03-15");
        Colaborador c2 = EntidadFactory.crearColaborador("COL-0002", "70223344", "Lucía", "Paredes", "Gerente", gAdmin, "2021-05-10");
        Colaborador c3 = EntidadFactory.crearColaborador("COL-0003", "70334455", "Andrés", "Salazar", "Jefe de área", aTec, "2022-01-20");
        Colaborador c4 = EntidadFactory.crearColaborador("COL-0004", "70445566", "Valeria", "Rojas", "Jefe de área", aLog, "2022-04-12");
        Colaborador c5 = EntidadFactory.crearColaborador("COL-0005", "70556677", "Sofía", "Torres", "Jefe de área", aRrhh, "2022-07-01");
        Colaborador c6 = EntidadFactory.crearColaborador("COL-0006", "70667788", "Diego", "Navarro", "Especialista", eDev, "2023-02-14");
        Colaborador c7 = EntidadFactory.crearColaborador("COL-0007", "70778899", "Camila", "Vargas", "Analista", aTec, "2023-09-05");
        Colaborador c8 = EntidadFactory.crearColaborador("COL-0008", "70889900", "Mateo", "Quispe", "Asistente", aRrhh, "2024-01-18");

        Colaborador[] iniciales = {c1, c2, c3, c4, c5, c6, c7, c8};
        for (Colaborador c : iniciales) {
            ctx.colaboradores.insertar(c);
        }

        Movimiento m1 = EntidadFactory.crearMovimiento(++ctx.secuenciaMovimiento, c7, "Cambio de área", eDev, c7.puesto, true);
        c7.area = eDev;
        c7.historial.agregar(m1);
        ctx.movimientos.apilar(m1);

        Movimiento m2 = EntidadFactory.crearMovimiento(++ctx.secuenciaMovimiento, c8, "Cambio de puesto", c8.area, "Analista", true);
        c8.puesto = "Analista";
        c8.historial.agregar(m2);
        ctx.movimientos.apilar(m2);

        SolicitudRRHH s1 = EntidadFactory.crearSolicitud(++ctx.secuenciaSolicitud, c6, "Permiso", 1,
                "Cita médica programada en clínica, adjunto orden de atención.", null);
        SolicitudRRHH s2 = EntidadFactory.crearSolicitud(++ctx.secuenciaSolicitud, c7, "Constancia", 2,
                "Constancia laboral por cambio de área para un trámite en el banco.", m1);
        SolicitudRRHH s3 = EntidadFactory.crearSolicitud(++ctx.secuenciaSolicitud, c8, "Vacaciones", 3,
                "Pedido de vacaciones pendientes de este periodo anual.", null);

        SolicitudRRHH[] solicitudesIniciales = {s1, s2, s3};
        for (SolicitudRRHH s : solicitudesIniciales) {
            ctx.solicitudes.agregar(s);
            ctx.pendientes.encolar(s);
        }

        AreaOrganizacional[] areasIniciales = {ctx.organigrama.raiz, gOperaciones, gAdmin, aTec, aLog, aRrhh, eDev};
        try (IUnitOfWork uow = new JdbcUnitOfWork(ctx.conexionBD)) {
            for (AreaOrganizacional a : areasIniciales) {
                uow.areas().insertar(a);
            }
            for (Colaborador c : iniciales) {
                uow.colaboradores().insertar(c);
            }
            uow.movimientos().insertar(m1);
            uow.movimientos().insertar(m2);
            for (SolicitudRRHH s : solicitudesIniciales) {
                uow.solicitudes().insertar(s);
            }
            uow.confirmar();
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudieron cargar los datos iniciales: " + ex.getMessage(), ex);
        }
    }
}
