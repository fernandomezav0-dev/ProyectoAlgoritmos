/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.time.LocalDateTime;

/**
 *
 * @author FERNANDO
 */
public final class Movimiento {

    public final int id;
    public final Colaborador colaborador;
    public final String tipo;
    public final String puestoAnterior;
    public final String puestoNuevo;
    public final AreaOrganizacional areaAnterior;
    public final AreaOrganizacional areaNueva;
    public final boolean activoAnterior;
    public final boolean activoNuevo;
    public final LocalDateTime fecha;
    public boolean revertido;

    public Movimiento(int id, Colaborador colaborador, String tipo,
            AreaOrganizacional areaNueva, String puestoNuevo, boolean activoNuevo) {
        this(id, colaborador, tipo, colaborador.area, areaNueva, colaborador.puesto, puestoNuevo,
                colaborador.activo, activoNuevo, LocalDateTime.now(), false);
    }

    public Movimiento(int id, Colaborador colaborador, String tipo,
            AreaOrganizacional areaAnterior, AreaOrganizacional areaNueva,
            String puestoAnterior, String puestoNuevo,
            boolean activoAnterior, boolean activoNuevo,
            LocalDateTime fecha, boolean revertido) {
        this.id = id;
        this.colaborador = colaborador;
        this.tipo = tipo;
        this.areaAnterior = areaAnterior;
        this.areaNueva = areaNueva;
        this.puestoAnterior = puestoAnterior;
        this.puestoNuevo = puestoNuevo;
        this.activoAnterior = activoAnterior;
        this.activoNuevo = activoNuevo;
        this.fecha = fecha;
        this.revertido = revertido;
    }

    @Override
    public String toString() {
        return "MOV-" + id + " · " + tipo + " · " + colaborador.codigo;
    }
}
