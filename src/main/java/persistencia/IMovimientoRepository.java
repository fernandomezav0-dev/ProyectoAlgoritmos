/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package persistencia;

import estructuras.AVLColaboradores;
import estructuras.Pila;
import java.sql.SQLException;
import modelo.Movimiento;
import modelo.Organigrama;

/**
 *
 * @author FERNANDO
 */
public interface IMovimientoRepository {

    void insertar(Movimiento movimiento) throws SQLException;

    void marcarRevertido(int id) throws SQLException;

    int cargarTodos(Pila<Movimiento> pila, AVLColaboradores avl, Organigrama organigrama) throws SQLException;
}
