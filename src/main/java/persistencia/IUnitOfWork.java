/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package persistencia;

import java.sql.SQLException;

/**
 *
 * @author FERNANDO
 */
public interface IUnitOfWork extends AutoCloseable {

    IAreaRepository areas();

    IColaboradorRepository colaboradores();

    IMovimientoRepository movimientos();

    ISolicitudRepository solicitudes();

    void confirmar() throws SQLException;

    void revertir();

    @Override
    void close();
}
