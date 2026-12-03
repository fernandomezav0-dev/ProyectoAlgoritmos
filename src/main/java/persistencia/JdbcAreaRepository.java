/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistencia;

import estructuras.ListaDoble;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import modelo.AreaOrganizacional;
import modelo.Organigrama;

/**
 *
 * @author FERNANDO
 */
public final class JdbcAreaRepository implements IAreaRepository {

    private static final class RegistroArea {

        final AreaOrganizacional area;
        final String codigoPadre;

        RegistroArea(AreaOrganizacional area, String codigoPadre) {
            this.area = area;
            this.codigoPadre = codigoPadre;
        }
    }

    private final Connection conexion;

    public JdbcAreaRepository(Connection conexion) {
        this.conexion = conexion;
    }

    @Override
    public void insertar(AreaOrganizacional area) throws SQLException {
        String sql = "INSERT INTO areas (codigo, nombre, tipo, responsable, codigo_padre, activa) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, area.codigo);
            ps.setString(2, area.nombre);
            ps.setString(3, area.tipo);
            ps.setString(4, area.responsable);
            if (area.padre == null) {
                ps.setNull(5, Types.VARCHAR);
            } else {
                ps.setString(5, area.padre.codigo);
            }
            ps.setBoolean(6, area.activa);
            ps.executeUpdate();
        }
    }

    @Override
    public void actualizarEstado(String codigo, boolean activa) throws SQLException {
        String sql = "UPDATE areas SET activa = ? WHERE codigo = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setBoolean(1, activa);
            ps.setString(2, codigo);
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM areas WHERE codigo = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        }
    }

    @Override
    public int cargarTodas(Organigrama organigrama) throws SQLException {
        String sql = "SELECT codigo, nombre, tipo, responsable, codigo_padre, activa FROM areas ORDER BY codigo ASC";
        ListaDoble<RegistroArea> pendientes = new ListaDoble<>();
        AreaOrganizacional raizCargada = null;
        int total = 0;
        try (PreparedStatement ps = conexion.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                AreaOrganizacional area = new AreaOrganizacional(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("tipo"),
                        rs.getString("responsable"),
                        rs.getBoolean("activa"));
                String codigoPadre = rs.getString("codigo_padre");
                if (codigoPadre == null) {
                    raizCargada = area;
                } else {
                    pendientes.agregar(new RegistroArea(area, codigoPadre));
                }
                total++;
            }
        }
        if (total == 0) {
            return 0;
        }
        organigrama.reiniciar();
        if (raizCargada != null) {
            organigrama.raiz = raizCargada;
        }
        boolean progreso = true;
        while (!pendientes.estaVacia() && progreso) {
            progreso = false;
            ListaDoble.Nodo<RegistroArea> actual = pendientes.primero();
            while (actual != null) {
                ListaDoble.Nodo<RegistroArea> siguiente = actual.siguiente;
                RegistroArea reg = actual.valor;
                AreaOrganizacional padre = organigrama.buscar(reg.codigoPadre);
                if (padre != null) {
                    organigrama.agregar(reg.area, padre);
                    pendientes.eliminar(reg);
                    progreso = true;
                }
                actual = siguiente;
            }
        }
        return total;
    }
}
