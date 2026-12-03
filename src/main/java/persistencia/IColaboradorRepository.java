/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package persistencia;

import estructuras.AVLColaboradores;
import java.sql.SQLException;
import modelo.Colaborador;
import modelo.Organigrama;

/**
 *
 * @author FERNANDO
 */
public interface IColaboradorRepository {

    void insertar(Colaborador colaborador) throws SQLException;

    void actualizarEstadoLaboral(Colaborador colaborador) throws SQLException;

    void eliminar(String codigo) throws SQLException;

    int cargarTodos(AVLColaboradores avl, Organigrama organigrama) throws SQLException;
}
