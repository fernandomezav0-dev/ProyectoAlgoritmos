/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import estructuras.ListaDoble;

/**
 *
 * @author FERNANDO
 */
public final class AreaOrganizacional {

    public final String codigo;
    public String nombre;
    public String tipo;
    public String responsable;
    public boolean activa;
    public AreaOrganizacional padre;
    public final ListaDoble<AreaOrganizacional> hijos = new ListaDoble<>();

    public AreaOrganizacional(String codigo, String nombre, String tipo, String responsable, boolean activa) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.tipo = tipo;
        this.responsable = responsable;
        this.activa = activa;
    }

    @Override
    public String toString() {
        return codigo + " · " + nombre;
    }
}
