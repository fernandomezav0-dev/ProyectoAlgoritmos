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
public final class ListaDoble<T> {

    public static final class Nodo<T> {

        public final T valor;
        public Nodo<T> anterior;
        public Nodo<T> siguiente;

        Nodo(T valor) {
            this.valor = valor;
        }
    }

    private Nodo<T> primero;
    private Nodo<T> ultimo;
    private int cantidad;

    public Nodo<T> primero() {
        return primero;
    }

    public Nodo<T> ultimo() {
        return ultimo;
    }

    public int size() {
        return cantidad;
    }

    public boolean estaVacia() {
        return cantidad == 0;
    }

    public void agregar(T valor) {
        Nodo<T> nodo = new Nodo<>(valor);
        nodo.anterior = ultimo;
        if (ultimo == null) {
            primero = nodo;
        } else {
            ultimo.siguiente = nodo;
        }
        ultimo = nodo;
        cantidad++;
    }

    public boolean eliminar(T valor) {
        for (Nodo<T> n = primero; n != null; n = n.siguiente) {
            if (n.valor == valor) {
                if (n.anterior == null) {
                    primero = n.siguiente;
                } else {
                    n.anterior.siguiente = n.siguiente;
                }
                if (n.siguiente == null) {
                    ultimo = n.anterior;
                } else {
                    n.siguiente.anterior = n.anterior;
                }
                cantidad--;
                return true;
            }
        }
        return false;
    }

    public void limpiar() {
        primero = null;
        ultimo = null;
        cantidad = 0;
    }

    public void recorrer(Consumer<T> accion) {
        for (Nodo<T> n = primero; n != null; n = n.siguiente) {
            accion.accept(n.valor);
        }
    }
}
