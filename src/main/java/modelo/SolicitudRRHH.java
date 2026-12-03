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
public final class SolicitudRRHH {

    public final int id;
    public final int prioridad;
    public final Colaborador colaborador;
    public final String tipo;
    public final String sustento;
    public final Movimiento movimientoAsociado;
    public final LocalDateTime fecha;
    public LocalDateTime cierre;
    public String estado;

    public SolicitudRRHH(int id, Colaborador colaborador, String tipo, int prioridad,
            String sustento, Movimiento movimientoAsociado) {
        this(id, colaborador, tipo, prioridad, sustento, movimientoAsociado, LocalDateTime.now(), null, "PENDIENTE");
    }

    public SolicitudRRHH(int id, Colaborador colaborador, String tipo, int prioridad,
            String sustento, Movimiento movimientoAsociado,
            LocalDateTime fecha, LocalDateTime cierre, String estado) {
        this.id = id;
        this.colaborador = colaborador;
        this.tipo = tipo;
        this.prioridad = prioridad;
        this.sustento = sustento;
        this.movimientoAsociado = movimientoAsociado;
        this.fecha = fecha;
        this.cierre = cierre;
        this.estado = estado;
    }
}
