/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package patrones;

import estructuras.AVLColaboradores;
import estructuras.ColaPrioridad;
import estructuras.ListaDoble;
import estructuras.Pila;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Locale;
import modelo.AreaOrganizacional;
import modelo.Colaborador;
import modelo.Movimiento;
import modelo.Organigrama;
import modelo.SolicitudRRHH;
import persistencia.ConexionBD;
import persistencia.IConexionBD;
import persistencia.IUnitOfWork;
import persistencia.JdbcUnitOfWork;
import util.Catalogos;

/**
 *
 * @author FERNANDO
 */
public final class SistemaRRHHFacade implements ISistemaRRHH {

    private static volatile SistemaRRHHFacade instancia;

    private final IConexionBD conexionBD;
    private final Organigrama organigrama = new Organigrama();
    private final AVLColaboradores colaboradores = new AVLColaboradores();
    private final ColaPrioridad pendientes = new ColaPrioridad();
    private final Pila<Movimiento> movimientos = new Pila<>();
    private final ListaDoble<SolicitudRRHH> solicitudes = new ListaDoble<>();
    private int secuenciaMovimiento;
    private int secuenciaSolicitud;

    private SistemaRRHHFacade(IConexionBD conexionBD) {
        if (conexionBD == null) {
            throw new IllegalArgumentException("Falta la conexión a la base de datos.");
        }
        this.conexionBD = conexionBD;
        inicializar();
    }

    public static SistemaRRHHFacade getInstancia() {
        if (instancia == null) {
            synchronized (SistemaRRHHFacade.class) {
                if (instancia == null) {
                    instancia = new SistemaRRHHFacade(ConexionBD.getInstancia());
                }
            }
        }
        return instancia;
    }

    public static SistemaRRHHFacade crearConConexion(IConexionBD conexion) {
        return new SistemaRRHHFacade(conexion);
    }

    private void inicializar() {
        int areasCargadas = cargarTodo();
        if (areasCargadas == 0) {
            cargarDatosIniciales();
        }
    }

    private void cargarDatosIniciales() {
        organigrama.reiniciar();
        colaboradores.limpiar();
        pendientes.limpiar();
        movimientos.limpiar();
        solicitudes.limpiar();
        secuenciaMovimiento = 0;
        secuenciaSolicitud = 0;

        AreaOrganizacional gOperaciones = EntidadFactory.crearArea("AREA-0001", "Gerencia de Operaciones", "Gerencia", "Carlos Mendoza", true);
        AreaOrganizacional gAdmin = EntidadFactory.crearArea("AREA-0002", "Gerencia de Administración", "Gerencia", "Lucía Paredes", true);
        AreaOrganizacional aTec = EntidadFactory.crearArea("AREA-0003", "Área de Tecnología", "Área", "Andrés Salazar", true);
        AreaOrganizacional aLog = EntidadFactory.crearArea("AREA-0004", "Área de Logística", "Área", "Valeria Rojas", true);
        AreaOrganizacional aRrhh = EntidadFactory.crearArea("AREA-0005", "Área de Talento Humano", "Área", "Sofía Torres", true);
        AreaOrganizacional eDev = EntidadFactory.crearArea("AREA-0006", "Equipo de Desarrollo", "Equipo", "Diego Navarro", true);

        organigrama.agregar(gOperaciones, organigrama.raiz);
        organigrama.agregar(gAdmin, organigrama.raiz);
        organigrama.agregar(aTec, gOperaciones);
        organigrama.agregar(aLog, gOperaciones);
        organigrama.agregar(aRrhh, gAdmin);
        organigrama.agregar(eDev, aTec);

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
            colaboradores.insertar(c);
        }

        Movimiento m1 = EntidadFactory.crearMovimiento(++secuenciaMovimiento, c7, "Cambio de área", eDev, c7.puesto, true);
        c7.area = eDev;
        c7.historial.agregar(m1);
        movimientos.apilar(m1);

        Movimiento m2 = EntidadFactory.crearMovimiento(++secuenciaMovimiento, c8, "Cambio de puesto", c8.area, "Analista", true);
        c8.puesto = "Analista";
        c8.historial.agregar(m2);
        movimientos.apilar(m2);

        SolicitudRRHH s1 = EntidadFactory.crearSolicitud(++secuenciaSolicitud, c6, "Permiso", 1,
                "Cita médica programada en clínica, adjunto orden de atención.", null);
        SolicitudRRHH s2 = EntidadFactory.crearSolicitud(++secuenciaSolicitud, c7, "Constancia", 2,
                "Constancia laboral por cambio de área para un trámite en el banco.", m1);
        SolicitudRRHH s3 = EntidadFactory.crearSolicitud(++secuenciaSolicitud, c8, "Vacaciones", 3,
                "Pedido de vacaciones pendientes de este periodo anual.", null);

        SolicitudRRHH[] solicitudesIniciales = {s1, s2, s3};
        for (SolicitudRRHH s : solicitudesIniciales) {
            solicitudes.agregar(s);
            pendientes.encolar(s);
        }

        AreaOrganizacional[] areasIniciales = {organigrama.raiz, gOperaciones, gAdmin, aTec, aLog, aRrhh, eDev};
        try (IUnitOfWork uow = new JdbcUnitOfWork(conexionBD)) {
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

    @Override
    public Organigrama getOrganigrama() {
        return organigrama;
    }

    @Override
    public AVLColaboradores getColaboradores() {
        return colaboradores;
    }

    @Override
    public ColaPrioridad getPendientes() {
        return pendientes;
    }

    @Override
    public Pila<Movimiento> getMovimientos() {
        return movimientos;
    }

    @Override
    public ListaDoble<SolicitudRRHH> getSolicitudes() {
        return solicitudes;
    }

    @Override
    public String getEstadoBaseDatos() {
        return conexionBD.getDescripcionMotor() + (conexionBD.estaDisponible() ? ", conectado" : ", desconectado");
    }

    @Override
    public AreaOrganizacional buscarArea(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }
        return organigrama.buscar(codigo.trim().toUpperCase(Locale.ROOT));
    }

    @Override
    public Colaborador buscarColaborador(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }
        return colaboradores.buscar(codigo.trim().toUpperCase(Locale.ROOT));
    }

    @Override
    public AreaOrganizacional registrarArea(String codigo, String nombre, String tipo, String responsable, String padre, boolean activa) {
        AreaOrganizacional area = EntidadFactory.crearArea(codigo, nombre, tipo, responsable, activa);
        if (organigrama.buscar(area.codigo) != null) {
            throw new IllegalArgumentException("Ya existe un área con ese código.");
        }
        String codigoPadre = Catalogos.codigo(padre, "AREA");
        AreaOrganizacional areaPadre = organigrama.buscar(codigoPadre);
        if (areaPadre == null) {
            throw new IllegalArgumentException("El área padre no existe.");
        }
        if (!areaPadre.activa) {
            throw new IllegalArgumentException("El área padre debe estar activa.");
        }
        organigrama.agregar(area, areaPadre);
        try (IUnitOfWork uow = new JdbcUnitOfWork(conexionBD)) {
            uow.areas().insertar(area);
            uow.confirmar();
        } catch (SQLException ex) {
            organigrama.eliminarHoja(area);
            throw new IllegalStateException("No se pudo guardar el área: " + ex.getMessage(), ex);
        }
        return area;
    }

    @Override
    public int cantidadActivos(AreaOrganizacional area) {
        if (area == null) {
            return 0;
        }
        int[] contador = {0};
        colaboradores.inorden(c -> {
            if (c.activo && c.area == area) {
                contador[0]++;
            }
        });
        return contador[0];
    }

    @Override
    public void cambiarEstadoArea(String codigo) {
        String cod = Catalogos.codigo(codigo, "AREA");
        AreaOrganizacional area = organigrama.buscar(cod);
        if (area == null) {
            throw new IllegalArgumentException("El área indicada no existe.");
        }
        if (area == organigrama.raiz) {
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
        } else {
            if (area.padre != null && !area.padre.activa) {
                throw new IllegalArgumentException("No se puede reactivar el área mientras su padre esté inactivo.");
            }
        }
        try (IUnitOfWork uow = new JdbcUnitOfWork(conexionBD)) {
            uow.areas().actualizarEstado(area.codigo, nuevoEstado);
            uow.confirmar();
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo actualizar el estado del área: " + ex.getMessage(), ex);
        }
        area.activa = nuevoEstado;
    }

    @Override
    public void eliminarArea(String codigo) {
        String cod = Catalogos.codigo(codigo, "AREA");
        AreaOrganizacional area = organigrama.buscar(cod);
        if (area == null) {
            throw new IllegalArgumentException("El área indicada no existe.");
        }
        if (area == organigrama.raiz) {
            throw new IllegalArgumentException("No se puede eliminar la empresa principal.");
        }
        if (area.hijos.size() > 0) {
            throw new IllegalArgumentException("No se puede eliminar un área con subáreas.");
        }
        boolean[] tieneColaboradores = {false};
        boolean[] referenciadaEnMovimientos = {false};
        colaboradores.inorden(c -> {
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
        try (IUnitOfWork uow = new JdbcUnitOfWork(conexionBD)) {
            uow.areas().eliminar(area.codigo);
            uow.confirmar();
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo eliminar el área: " + ex.getMessage(), ex);
        }
        organigrama.eliminarHoja(area);
    }

    @Override
    public Colaborador registrarColaborador(String codigo, String dni, String nombres, String apellidos,
            String puesto, String codigoArea, String fecha) {
        String codArea = Catalogos.codigo(codigoArea, "AREA");
        AreaOrganizacional area = organigrama.buscar(codArea);
        if (area == null) {
            throw new IllegalArgumentException("El área indicada no existe.");
        }
        if (!area.activa) {
            throw new IllegalArgumentException("No se puede asignar un colaborador a un área inactiva.");
        }
        Colaborador colaborador = EntidadFactory.crearColaborador(codigo, dni, nombres, apellidos, puesto, area, fecha);
        if (colaboradores.buscar(colaborador.codigo) != null) {
            throw new IllegalArgumentException("Ya existe un colaborador con ese código.");
        }
        boolean[] dniDuplicado = {false};
        colaboradores.inorden(c -> {
            if (c.documento.equals(colaborador.documento)) {
                dniDuplicado[0] = true;
            }
        });
        if (dniDuplicado[0]) {
            throw new IllegalArgumentException("Ese DNI ya está registrado.");
        }
        try (IUnitOfWork uow = new JdbcUnitOfWork(conexionBD)) {
            uow.colaboradores().insertar(colaborador);
            uow.confirmar();
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo guardar el colaborador: " + ex.getMessage(), ex);
        }
        colaboradores.insertar(colaborador);
        return colaborador;
    }

    @Override
    public void eliminarColaborador(String codigo) {
        String cod = Catalogos.codigo(codigo, "COL");
        Colaborador colaborador = colaboradores.buscar(cod);
        if (colaborador == null) {
            throw new IllegalArgumentException("El colaborador no existe.");
        }
        if (!colaborador.historial.estaVacia()) {
            throw new IllegalArgumentException("No se puede eliminar un colaborador con movimientos registrados. Usa una baja.");
        }
        boolean[] tieneSolicitudes = {false};
        solicitudes.recorrer(s -> {
            if (s.colaborador == colaborador) {
                tieneSolicitudes[0] = true;
            }
        });
        if (tieneSolicitudes[0]) {
            throw new IllegalArgumentException("No se puede eliminar un colaborador con solicitudes registradas. Usa una baja.");
        }
        try (IUnitOfWork uow = new JdbcUnitOfWork(conexionBD)) {
            uow.colaboradores().eliminar(colaborador.codigo);
            uow.confirmar();
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo eliminar el colaborador: " + ex.getMessage(), ex);
        }
        colaboradores.eliminar(colaborador.codigo);
    }

    @Override
    public Movimiento registrarMovimiento(String codigo, String tipo, String destino, String puesto) {
        String cod = Catalogos.codigo(codigo, "COL");
        Colaborador colaborador = colaboradores.buscar(cod);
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
                areaNueva = organigrama.buscar(Catalogos.codigo(destino, "AREA"));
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
                        : organigrama.buscar(Catalogos.codigo(destino, "AREA"));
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
                secuenciaMovimiento + 1, colaborador, tipoValido, areaNueva, puestoNuevo, activoNuevo);
        AreaOrganizacional areaAnterior = colaborador.area;
        String puestoAnterior = colaborador.puesto;
        boolean activoAnterior = colaborador.activo;

        colaborador.area = areaNueva;
        colaborador.puesto = puestoNuevo;
        colaborador.activo = activoNuevo;

        try (IUnitOfWork uow = new JdbcUnitOfWork(conexionBD)) {
            uow.colaboradores().actualizarEstadoLaboral(colaborador);
            uow.movimientos().insertar(movimiento);
            uow.confirmar();
        } catch (SQLException ex) {
            colaborador.area = areaAnterior;
            colaborador.puesto = puestoAnterior;
            colaborador.activo = activoAnterior;
            throw new IllegalStateException("No se pudo registrar el movimiento: " + ex.getMessage(), ex);
        }

        secuenciaMovimiento++;
        colaborador.historial.agregar(movimiento);
        movimientos.apilar(movimiento);
        return movimiento;
    }

    @Override
    public Movimiento revertirUltimo() {
        if (movimientos.estaVacia()) {
            throw new IllegalArgumentException("No hay movimientos para revertir.");
        }
        Movimiento ultimo = movimientos.ver();
        if ("Baja".equals(ultimo.tipo)) {
            boolean[] tieneSolicitudCerrada = {false};
            solicitudes.recorrer(s -> {
                if (s.movimientoAsociado == ultimo && !"PENDIENTE".equals(s.estado)) {
                    tieneSolicitudCerrada[0] = true;
                }
            });
            if (tieneSolicitudCerrada[0]) {
                throw new IllegalArgumentException("No se puede revertir una baja que tiene una solicitud cerrada.");
            }
        }
        AreaOrganizacional areaAnterior = organigrama.buscar(ultimo.areaAnterior.codigo);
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

        try (IUnitOfWork uow = new JdbcUnitOfWork(conexionBD)) {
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
        movimientos.desapilar();
        return ultimo;
    }

    @Override
    public Movimiento buscarMovimiento(int id) {
        Movimiento[] encontrado = {null};
        colaboradores.inorden(c -> {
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

    @Override
    public SolicitudRRHH registrarSolicitud(String codigo, String tipo, int prioridad, String sustento, String idMovimiento) {
        String cod = Catalogos.codigo(codigo, "COL");
        Colaborador colaborador = colaboradores.buscar(cod);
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
            Movimiento candidato = buscarMovimiento(idMov);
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
                secuenciaSolicitud + 1, colaborador, tipoValido, prioridad, sustento, movimientoAsociado);
        try (IUnitOfWork uow = new JdbcUnitOfWork(conexionBD)) {
            uow.solicitudes().insertar(solicitud);
            uow.confirmar();
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo registrar la solicitud: " + ex.getMessage(), ex);
        }
        secuenciaSolicitud++;
        solicitudes.agregar(solicitud);
        pendientes.encolar(solicitud);
        return solicitud;
    }

    @Override
    public SolicitudRRHH atenderSolicitud(String resolucion) {
        String res = Catalogos.opcion(resolucion, Catalogos.RESOLUCIONES, "Resolución");
        if (pendientes.estaVacia()) {
            throw new IllegalArgumentException("No hay solicitudes pendientes.");
        }
        SolicitudRRHH solicitud = pendientes.ver();
        String estadoAnterior = solicitud.estado;
        LocalDateTime cierreAnterior = solicitud.cierre;
        solicitud.estado = res;
        solicitud.cierre = LocalDateTime.now();
        try (IUnitOfWork uow = new JdbcUnitOfWork(conexionBD)) {
            uow.solicitudes().actualizarResolucion(solicitud);
            uow.confirmar();
        } catch (SQLException ex) {
            solicitud.estado = estadoAnterior;
            solicitud.cierre = cierreAnterior;
            throw new IllegalStateException("No se pudo atender la solicitud: " + ex.getMessage(), ex);
        }
        pendientes.atender();
        return solicitud;
    }

    @Override
    public void recargarDesdeBaseDatos() {
        cargarTodo();
    }

    private int cargarTodo() {
        organigrama.reiniciar();
        colaboradores.limpiar();
        pendientes.limpiar();
        movimientos.limpiar();
        solicitudes.limpiar();
        try (IUnitOfWork uow = new JdbcUnitOfWork(conexionBD)) {
            int areasCargadas = uow.areas().cargarTodas(organigrama);
            uow.colaboradores().cargarTodos(colaboradores, organigrama);
            secuenciaMovimiento = uow.movimientos().cargarTodos(movimientos, colaboradores, organigrama);
            secuenciaSolicitud = uow.solicitudes().cargarTodas(solicitudes, pendientes, colaboradores);
            uow.confirmar();
            return areasCargadas;
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudieron leer los datos de MariaDB: " + ex.getMessage(), ex);
        }
    }
}
