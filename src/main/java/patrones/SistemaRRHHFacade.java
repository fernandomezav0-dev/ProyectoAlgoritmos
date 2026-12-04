/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package patrones;

import estructuras.AVLColaboradores;
import estructuras.ColaPrioridad;
import estructuras.ListaDoble;
import estructuras.Pila;
import modelo.AreaOrganizacional;
import modelo.Colaborador;
import modelo.Movimiento;
import modelo.Organigrama;
import modelo.SolicitudRRHH;
import persistencia.ConexionBD;
import persistencia.IConexionBD;
import servicios.AreaService;
import servicios.ColaboradorService;
import servicios.ContextoRRHH;
import servicios.DatosInicialesService;
import servicios.MovimientoService;
import servicios.SolicitudService;

/**
 *
 * @author FERNANDO
 */
public final class SistemaRRHHFacade implements ISistemaRRHH {

    private static volatile SistemaRRHHFacade instancia;

    private final ContextoRRHH contexto;
    private final AreaService areaService;
    private final ColaboradorService colaboradorService;
    private final MovimientoService movimientoService;
    private final SolicitudService solicitudService;

    private SistemaRRHHFacade(IConexionBD conexionBD) {
        this.contexto = new ContextoRRHH(conexionBD);
        this.areaService = new AreaService(contexto);
        this.colaboradorService = new ColaboradorService(contexto);
        this.movimientoService = new MovimientoService(contexto);
        this.solicitudService = new SolicitudService(contexto, movimientoService);
        DatosInicialesService.cargarSiVacio(contexto);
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

    @Override
    public Organigrama getOrganigrama() {
        return contexto.organigrama;
    }

    @Override
    public AVLColaboradores getColaboradores() {
        return contexto.colaboradores;
    }

    @Override
    public ColaPrioridad getPendientes() {
        return contexto.pendientes;
    }

    @Override
    public Pila<Movimiento> getMovimientos() {
        return contexto.movimientos;
    }

    @Override
    public ListaDoble<SolicitudRRHH> getSolicitudes() {
        return contexto.solicitudes;
    }

    @Override
    public String getEstadoBaseDatos() {
        return contexto.getEstadoBaseDatos();
    }

    @Override
    public AreaOrganizacional buscarArea(String codigo) {
        return areaService.buscar(codigo);
    }

    @Override
    public Colaborador buscarColaborador(String codigo) {
        return colaboradorService.buscar(codigo);
    }

    @Override
    public AreaOrganizacional registrarArea(String codigo, String nombre, String tipo, String responsable, String padre, boolean activa) {
        return areaService.registrar(codigo, nombre, tipo, responsable, padre, activa);
    }

    @Override
    public int cantidadActivos(AreaOrganizacional area) {
        return areaService.cantidadActivos(area);
    }

    @Override
    public void cambiarEstadoArea(String codigo) {
        areaService.cambiarEstado(codigo);
    }

    @Override
    public void eliminarArea(String codigo) {
        areaService.eliminar(codigo);
    }

    @Override
    public Colaborador registrarColaborador(String codigo, String dni, String nombres, String apellidos,
            String puesto, String codigoArea, String fecha) {
        return colaboradorService.registrar(codigo, dni, nombres, apellidos, puesto, codigoArea, fecha);
    }

    @Override
    public void eliminarColaborador(String codigo) {
        colaboradorService.eliminar(codigo);
    }

    @Override
    public Movimiento registrarMovimiento(String codigo, String tipo, String destino, String puesto) {
        return movimientoService.registrar(codigo, tipo, destino, puesto);
    }

    @Override
    public Movimiento revertirUltimo() {
        return movimientoService.revertirUltimo();
    }

    @Override
    public Movimiento buscarMovimiento(int id) {
        return movimientoService.buscar(id);
    }

    @Override
    public SolicitudRRHH registrarSolicitud(String codigo, String tipo, int prioridad, String sustento, String idMovimiento) {
        return solicitudService.registrar(codigo, tipo, prioridad, sustento, idMovimiento);
    }

    @Override
    public SolicitudRRHH atenderSolicitud(String resolucion) {
        return solicitudService.atender(resolucion);
    }

    @Override
    public void recargarDesdeBaseDatos() {
        contexto.cargarTodo();
    }
}
