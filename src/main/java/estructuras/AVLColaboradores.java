/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package estructuras;

import java.util.function.Consumer;
import modelo.Colaborador;

/**
 *
 * @author FERNANDO
 */
public final class AVLColaboradores {

    private static final class Nodo {

        Colaborador valor;
        Nodo izquierda;
        Nodo derecha;
        int altura = 1;

        Nodo(Colaborador valor) {
            this.valor = valor;
        }
    }

    private Nodo raiz;
    private int cantidad;
    private int rotaciones;

    private int altura(Nodo n) {
        return n == null ? 0 : n.altura;
    }

    private void actualizar(Nodo n) {
        n.altura = 1 + Math.max(altura(n.izquierda), altura(n.derecha));
    }

    private Nodo rotarDerecha(Nodo y) {
        Nodo x = y.izquierda;
        y.izquierda = x.derecha;
        x.derecha = y;
        actualizar(y);
        actualizar(x);
        rotaciones++;
        return x;
    }

    private Nodo rotarIzquierda(Nodo x) {
        Nodo y = x.derecha;
        x.derecha = y.izquierda;
        y.izquierda = x;
        actualizar(x);
        actualizar(y);
        rotaciones++;
        return y;
    }

    private Nodo balancear(Nodo n) {
        if (n == null) {
            return null;
        }
        actualizar(n);
        int balance = altura(n.izquierda) - altura(n.derecha);
        if (balance > 1) {
            if (altura(n.izquierda.izquierda) < altura(n.izquierda.derecha)) {
                n.izquierda = rotarIzquierda(n.izquierda);
            }
            return rotarDerecha(n);
        }
        if (balance < -1) {
            if (altura(n.derecha.derecha) < altura(n.derecha.izquierda)) {
                n.derecha = rotarDerecha(n.derecha);
            }
            return rotarIzquierda(n);
        }
        return n;
    }

    public Colaborador buscar(String codigo) {
        Nodo n = raiz;
        while (n != null) {
            int comparacion = codigo.compareTo(n.valor.codigo);
            if (comparacion == 0) {
                return n.valor;
            }
            n = comparacion < 0 ? n.izquierda : n.derecha;
        }
        return null;
    }

    public void insertar(Colaborador valor) {
        if (buscar(valor.codigo) != null) {
            throw new IllegalArgumentException("Código de colaborador duplicado.");
        }
        raiz = insertar(raiz, valor);
        cantidad++;
    }

    private Nodo insertar(Nodo n, Colaborador valor) {
        if (n == null) {
            return new Nodo(valor);
        }
        if (valor.codigo.compareTo(n.valor.codigo) < 0) {
            n.izquierda = insertar(n.izquierda, valor);
        } else {
            n.derecha = insertar(n.derecha, valor);
        }
        return balancear(n);
    }

    public void eliminar(String codigo) {
        if (buscar(codigo) == null) {
            throw new IllegalArgumentException("Colaborador inexistente.");
        }
        raiz = eliminar(raiz, codigo);
        cantidad--;
    }

    private Nodo eliminar(Nodo n, String codigo) {
        if (n == null) {
            return null;
        }
        int c = codigo.compareTo(n.valor.codigo);
        if (c < 0) {
            n.izquierda = eliminar(n.izquierda, codigo);
        } else if (c > 0) {
            n.derecha = eliminar(n.derecha, codigo);
        } else {
            if (n.izquierda == null) {
                return n.derecha;
            }
            if (n.derecha == null) {
                return n.izquierda;
            }
            Nodo sucesor = n.derecha;
            while (sucesor.izquierda != null) {
                sucesor = sucesor.izquierda;
            }
            n.valor = sucesor.valor;
            n.derecha = eliminar(n.derecha, sucesor.valor.codigo);
        }
        return balancear(n);
    }

    public void inorden(Consumer<Colaborador> accion) {
        inorden(raiz, accion);
    }

    private void inorden(Nodo n, Consumer<Colaborador> accion) {
        if (n != null) {
            inorden(n.izquierda, accion);
            accion.accept(n.valor);
            inorden(n.derecha, accion);
        }
    }

    public int size() {
        return cantidad;
    }

    public int altura() {
        return altura(raiz);
    }

    public int rotaciones() {
        return rotaciones;
    }

    public boolean balanceValido() {
        return verificar(raiz) >= 0;
    }

    private int verificar(Nodo n) {
        if (n == null) {
            return 0;
        }
        int i = verificar(n.izquierda);
        int d = verificar(n.derecha);
        if (i < 0 || d < 0 || Math.abs(i - d) > 1 || n.altura != 1 + Math.max(i, d)) {
            return -1;
        }
        return n.altura;
    }

    public void limpiar() {
        raiz = null;
        cantidad = 0;
        rotaciones = 0;
    }

    public String esquema() {
        StringBuilder s = new StringBuilder();
        esquema(raiz, "", s);
        return s.toString();
    }

    private void esquema(Nodo n, String prefijo, StringBuilder s) {
        if (n == null) {
            return;
        }
        s.append(prefijo).append(n.valor.codigo).append(" [h=").append(n.altura)
                .append(", b=").append(altura(n.izquierda) - altura(n.derecha)).append("]\n");
        if (n.izquierda != null) {
            esquema(n.izquierda, prefijo + "  I: ", s);
        }
        if (n.derecha != null) {
            esquema(n.derecha, prefijo + "  D: ", s);
        }
    }
}
