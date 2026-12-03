/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package patrones;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import modelo.AreaOrganizacional;
import modelo.Colaborador;
import modelo.Movimiento;
import modelo.SolicitudRRHH;
import util.Catalogos;

/**
 *
 * @author FERNANDO
 */
public final class EntidadFactory {

    private EntidadFactory() {
    }

    public static AreaOrganizacional crearArea(String codigo, String nombre, String tipo, String responsable, boolean activa) {
        String cod = Catalogos.codigo(codigo, "AREA");
        String nom = Catalogos.obligatorio(nombre, "Nombre");
        String tip = Catalogos.opcion(tipo, Catalogos.TIPOS_AREA, "Tipo de área");
        String resp = Catalogos.obligatorio(responsable, "Responsable");
        return new AreaOrganizacional(cod, nom, tip, resp, activa);
    }

    public static Colaborador crearColaborador(String codigo, String dni, String nombres, String apellidos,
            String puesto, AreaOrganizacional area, String fecha) {
        String cod = Catalogos.codigo(codigo, "COL");
        String doc = Catalogos.obligatorio(dni, "DNI");
        if (!doc.matches("[0-9]{8}")) {
            throw new IllegalArgumentException("El DNI debe tener 8 dígitos.");
        }
        String nom = Catalogos.obligatorio(nombres, "Nombres");
        String ape = Catalogos.obligatorio(apellidos, "Apellidos");
        String pue = Catalogos.opcion(puesto, Catalogos.PUESTOS, "Puesto");
        if (area == null) {
            throw new IllegalArgumentException("El área indicada no existe.");
        }
        String textoFecha = Catalogos.obligatorio(fecha, "Fecha de ingreso");
        LocalDate ingreso;
        try {
            ingreso = LocalDate.parse(textoFecha);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Fecha no válida. Usa el formato AAAA-MM-DD.");
        }
        if (ingreso.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de ingreso no puede ser futura.");
        }
        return new Colaborador(cod, doc, nom, ape, pue, area, ingreso);
    }

    public static Movimiento crearMovimiento(int id, Colaborador colaborador, String tipo,
            AreaOrganizacional areaNueva, String puestoNuevo, boolean activoNuevo) {
        if (colaborador == null) {
            throw new IllegalArgumentException("El colaborador no existe.");
        }
        String tip = Catalogos.opcion(tipo, Catalogos.MOVIMIENTOS, "Tipo de movimiento");
        if (areaNueva == null) {
            throw new IllegalArgumentException("El área de destino no existe.");
        }
        String pue = Catalogos.opcion(puestoNuevo, Catalogos.PUESTOS, "Puesto");
        return new Movimiento(id, colaborador, tip, areaNueva, pue, activoNuevo);
    }

    public static SolicitudRRHH crearSolicitud(int id, Colaborador colaborador, String tipo,
            int prioridad, String sustento, Movimiento movimientoAsociado) {
        if (colaborador == null) {
            throw new IllegalArgumentException("El colaborador no existe.");
        }
        String tip = Catalogos.opcion(tipo, Catalogos.SOLICITUDES, "Tipo de solicitud");
        if (prioridad < 1 || prioridad > Catalogos.PRIORIDADES.length) {
            throw new IllegalArgumentException("Prioridad no válida.");
        }
        String sus = Catalogos.obligatorio(sustento, "Sustento");
        if (sus.length() < 20) {
            throw new IllegalArgumentException("El sustento debe tener al menos 20 caracteres.");
        }
        return new SolicitudRRHH(id, colaborador, tip, prioridad, sus, movimientoAsociado);
    }
}
