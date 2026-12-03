/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import estructuras.ListaDoble;
import java.util.function.BiConsumer;

/**
 *
 * @author FERNANDO
 */
public final class Organigrama {

    public AreaOrganizacional raiz;

    public Organigrama() {
        reiniciar();
    }

    public void reiniciar() {
        raiz = new AreaOrganizacional("AREA-0000", "Empresa", "Empresa", "Dirección general", true);
    }

    public AreaOrganizacional buscar(String codigo) {
        return buscar(raiz, codigo);
    }

    private AreaOrganizacional buscar(AreaOrganizacional area, String codigo) {
        if (area.codigo.equals(codigo)) {
            return area;
        }
        for (ListaDoble.Nodo<AreaOrganizacional> n = area.hijos.primero(); n != null; n = n.siguiente) {
            AreaOrganizacional encontrada = buscar(n.valor, codigo);
            if (encontrada != null) {
                return encontrada;
            }
        }
        return null;
    }

    public void agregar(AreaOrganizacional area, AreaOrganizacional padre) {
        if (padre == null || buscar(padre.codigo) != padre) {
            throw new IllegalArgumentException("Padre inexistente.");
        }
        if (buscar(area.codigo) != null || area.padre != null) {
            throw new IllegalArgumentException("Área duplicada o ya vinculada.");
        }
        area.padre = padre;
        padre.hijos.agregar(area);
    }

    public void eliminarHoja(AreaOrganizacional area) {
        if (area == raiz || area.padre == null || area.hijos.size() > 0) {
            throw new IllegalArgumentException("No se puede eliminar la raíz o un área con hijas.");
        }
        area.padre.hijos.eliminar(area);
        area.padre = null;
    }

    public void niveles(BiConsumer<AreaOrganizacional, Integer> accion) {
        ListaDoble<AreaOrganizacional> pendientes = new ListaDoble<>();
        ListaDoble<Integer> profundidades = new ListaDoble<>();
        pendientes.agregar(raiz);
        profundidades.agregar(0);
        while (pendientes.size() > 0) {
            AreaOrganizacional a = pendientes.primero().valor;
            Integer nivel = profundidades.primero().valor;
            pendientes.eliminar(a);
            profundidades.eliminar(nivel);
            accion.accept(a, nivel);
            a.hijos.recorrer(h -> {
                pendientes.agregar(h);
                profundidades.agregar(nivel + 1);
            });
        }
    }

    public void preorden(BiConsumer<AreaOrganizacional, Integer> accion) {
        preorden(raiz, 0, accion);
    }

    private void preorden(AreaOrganizacional area, int nivel, BiConsumer<AreaOrganizacional, Integer> accion) {
        accion.accept(area, nivel);
        area.hijos.recorrer(h -> preorden(h, nivel + 1, accion));
    }

    public String ruta(AreaOrganizacional area) {
        return area.padre == null ? area.nombre : ruta(area.padre) + " > " + area.nombre;
    }
}
