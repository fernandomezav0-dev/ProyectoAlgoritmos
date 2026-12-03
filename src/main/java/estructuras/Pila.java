/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package estructuras;

import java.util.function.Consumer;

/**
 *
 * @author FERNANDO
 */
public final class Pila<T> {

    private static final class Nodo<T> {

        final T valor;
        final Nodo<T> siguiente;

        Nodo(T valor, Nodo<T> siguiente) {
            this.valor = valor;
            this.siguiente = siguiente;
        }
    }

    private Nodo<T> cima;
    private int cantidad;

    public void apilar(T valor) {
        cima = new Nodo<>(valor, cima);
        cantidad++;
    }

    public T ver() {
        if (cima == null) {
            throw new IllegalArgumentException("La pila está vacía.");
        }
        return cima.valor;
    }

    public T desapilar() {
        T valor = ver();
        cima = cima.siguiente;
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
        cima = null;
        cantidad = 0;
    }

    public void recorrer(Consumer<T> accion) {
        for (Nodo<T> n = cima; n != null; n = n.siguiente) {
            accion.accept(n.valor);
        }
    }
}
