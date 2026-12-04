/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package reportes;

import estructuras.ListaDoble;

/**
 *
 * @author FERNANDO
 */
public final class TablaReporte {

    public final String[] columnas;
    public final float[] pesosPdf;
    public final String descripcion;
    public String pie = "";
    public final ListaDoble<String[]> filas = new ListaDoble<>();

    public TablaReporte(String[] columnas, float[] pesosPdf, String descripcion) {
        this.columnas = columnas;
        this.pesosPdf = pesosPdf;
        this.descripcion = descripcion;
    }
}
