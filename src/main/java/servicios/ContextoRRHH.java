/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicios;

import estructuras.AVLColaboradores;
import estructuras.ColaPrioridad;
import estructuras.ListaDoble;
import estructuras.Pila;
import java.sql.SQLException;
import modelo.Movimiento;
import modelo.Organigrama;
import modelo.SolicitudRRHH;
import persistencia.IConexionBD;
import persistencia.IUnitOfWork;
import persistencia.JdbcUnitOfWork;

/**
 *
 * @author FERNANDO
 */
public final class ContextoRRHH {

    public final IConexionBD conexionBD;
    public final Organigrama organigrama = new Organigrama();
    public final AVLColaboradores colaboradores = new AVLColaboradores();
    public final ColaPrioridad pendientes = new ColaPrioridad();
    public final Pila<Movimiento> movimientos = new Pila<>();
    public final ListaDoble<SolicitudRRHH> solicitudes = new ListaDoble<>();
    public int secuenciaMovimiento;
    public int secuenciaSolicitud;

    public ContextoRRHH(IConexionBD conexionBD) {
        if (conexionBD == null) {
            throw new IllegalArgumentException("Falta la conexión a la base de datos.");
        }
        this.conexionBD = conexionBD;
    }

    public void limpiarTodo() {
        organigrama.reiniciar();
        colaboradores.limpiar();
        pendientes.limpiar();
        movimientos.limpiar();
        solicitudes.limpiar();
        secuenciaMovimiento = 0;
        secuenciaSolicitud = 0;
    }

    public int cargarTodo() {
        limpiarTodo();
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

    public String getEstadoBaseDatos() {
        return conexionBD.getDescripcionMotor() + (conexionBD.estaDisponible() ? ", conectado" : ", desconectado");
    }
}
