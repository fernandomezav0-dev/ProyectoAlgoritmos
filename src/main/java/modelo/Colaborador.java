/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import estructuras.ListaDoble;
import java.time.LocalDate;

/**
 *
 * @author FERNANDO
 */
public final class Colaborador {

    public final String codigo;
    public final String documento;
    public String nombres;
    public String apellidos;
    public String puesto;
    public AreaOrganizacional area;
    public final LocalDate ingreso;
    public boolean activo;
    public final ListaDoble<Movimiento> historial = new ListaDoble<>();

    public Colaborador(String codigo, String documento, String nombres, String apellidos,
            String puesto, AreaOrganizacional area, LocalDate ingreso) {
        this(codigo, documento, nombres, apellidos, puesto, area, ingreso, true);
    }

    public Colaborador(String codigo, String documento, String nombres, String apellidos,
            String puesto, AreaOrganizacional area, LocalDate ingreso, boolean activo) {
        this.codigo = codigo;
        this.documento = documento;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.puesto = puesto;
        this.area = area;
        this.ingreso = ingreso;
        this.activo = activo;
    }

    @Override
    public String toString() {
        return codigo + " · " + nombres + " " + apellidos;
    }
}
