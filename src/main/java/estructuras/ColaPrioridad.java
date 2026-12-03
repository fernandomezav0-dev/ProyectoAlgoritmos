/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package estructuras;

import java.util.function.Consumer;
import modelo.SolicitudRRHH;

/**
 *
 * @author FERNANDO
 */
public final class ColaPrioridad {

    private static final class Nodo {

        final SolicitudRRHH valor;
        Nodo siguiente;

        Nodo(SolicitudRRHH valor) {
            this.valor = valor;
        }
    }

    private Nodo frente;
    private int cantidad;

    public void encolar(SolicitudRRHH valor) {
        Nodo nuevo = new Nodo(valor);
        if (frente == null || valor.prioridad < frente.valor.prioridad) {
            nuevo.siguiente = frente;
            frente = nuevo;
        } else {
            Nodo actual = frente;
            while (actual.siguiente != null && actual.siguiente.valor.prioridad <= valor.prioridad) {
                actual = actual.siguiente;
            }
            nuevo.siguiente = actual.siguiente;
            actual.siguiente = nuevo;
        }
        cantidad++;
    }

    public SolicitudRRHH ver() {
        if (frente == null) {
            throw new IllegalArgumentException("No hay solicitudes pendientes.");
        }
        return frente.valor;
    }

    public SolicitudRRHH atender() {
        SolicitudRRHH valor = ver();
        frente = frente.siguiente;
        cantidad--;
        return valor;
    }

    public int size() {
        return cantidad;
    }

    public boolean estaVacia() {
        return cantidad == 0;
    }

    public void limpiar() {
        frente = null;
        cantidad = 0;
    }

    public void recorrer(Consumer<SolicitudRRHH> accion) {
        for (Nodo n = frente; n != null; n = n.siguiente) {
            accion.accept(n.valor);
        }
    }
}
