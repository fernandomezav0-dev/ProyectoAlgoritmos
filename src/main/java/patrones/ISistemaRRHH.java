/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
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

/**
 *
 * @author FERNANDO
 */
public interface ISistemaRRHH {

    Organigrama getOrganigrama();

    AVLColaboradores getColaboradores();

    ColaPrioridad getPendientes();

    Pila<Movimiento> getMovimientos();

    ListaDoble<SolicitudRRHH> getSolicitudes();

    String getEstadoBaseDatos();

    AreaOrganizacional buscarArea(String codigo);

    Colaborador buscarColaborador(String codigo);

    AreaOrganizacional registrarArea(String codigo, String nombre, String tipo, String responsable, String padre, boolean activa);

    int cantidadActivos(AreaOrganizacional area);

    void cambiarEstadoArea(String codigo);

    void eliminarArea(String codigo);

    Colaborador registrarColaborador(String codigo, String dni, String nombres, String apellidos, String puesto, String codigoArea, String fecha);

    void eliminarColaborador(String codigo);

    Movimiento registrarMovimiento(String codigo, String tipo, String destino, String puesto);

    Movimiento revertirUltimo();

    Movimiento buscarMovimiento(int id);

    SolicitudRRHH registrarSolicitud(String codigo, String tipo, int prioridad, String sustento, String idMovimiento);

    SolicitudRRHH atenderSolicitud(String resolucion);

    void recargarDesdeBaseDatos();
}
