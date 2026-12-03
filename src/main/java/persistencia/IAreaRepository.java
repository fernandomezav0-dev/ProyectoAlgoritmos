/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package persistencia;

import java.sql.SQLException;
import modelo.AreaOrganizacional;
import modelo.Organigrama;

/**
 *
 * @author FERNANDO
 */
public interface IAreaRepository {

    void insertar(AreaOrganizacional area) throws SQLException;

    void actualizarEstado(String codigo, boolean activa) throws SQLException;

    void eliminar(String codigo) throws SQLException;

    int cargarTodas(Organigrama organigrama) throws SQLException;
}
