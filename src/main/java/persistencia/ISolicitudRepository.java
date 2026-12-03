/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package persistencia;

import estructuras.AVLColaboradores;
import estructuras.ColaPrioridad;
import estructuras.ListaDoble;
import java.sql.SQLException;
import modelo.SolicitudRRHH;

/**
 *
 * @author FERNANDO
 */
public interface ISolicitudRepository {

    void insertar(SolicitudRRHH solicitud) throws SQLException;

    void actualizarResolucion(SolicitudRRHH solicitud) throws SQLException;

    int cargarTodas(ListaDoble<SolicitudRRHH> solicitudes, ColaPrioridad pendientes, AVLColaboradores avl) throws SQLException;
}
