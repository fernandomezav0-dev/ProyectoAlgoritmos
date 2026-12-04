/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package reportes;

import estructuras.AVLColaboradores;
import modelo.Colaborador;
import modelo.Movimiento;
import modelo.SolicitudRRHH;
import patrones.ISistemaRRHH;
import util.ExportadorReportes.Seccion;
import util.Interfaz;

/**
 *
 * @author FERNANDO
 */
public final class ConstructorReportes {

    private ConstructorReportes() {
    }

    public static TablaReporte construir(ISistemaRRHH servicio, Seccion seccion) {
        return switch (seccion) {
            case RESUMEN -> tablaResumen(servicio);
            case ORGANIGRAMA -> tablaOrganigrama(servicio);
            case COLABORADORES -> tablaColaboradores(servicio);
            case CONTEO_AREAS -> tablaConteoAreas(servicio);
            case MOVIMIENTOS -> tablaMovimientos(servicio);
            case SOLICITUDES -> tablaSolicitudes(servicio);
        };
    }

    private static TablaReporte tablaResumen(ISistemaRRHH servicio) {
        TablaReporte t = new TablaReporte(
                new String[]{"Estructura", "Tipo", "Registros", "Detalle"},
                new float[]{2.2f, 2.0f, 1.2f, 4.6f},
                "Estado actual de las estructuras de datos en memoria sincronizadas con MariaDB portable."
        );
        int[] totalAreas = {0};
        servicio.getOrganigrama().niveles((a, n) -> totalAreas[0]++);
        AVLColaboradores avl = servicio.getColaboradores();

        t.filas.agregar(new String[]{"Organigrama", "Árbol general", String.valueOf(totalAreas[0]), "Raíz: " + servicio.getOrganigrama().raiz});
        t.filas.agregar(new String[]{"Colaboradores", "Árbol AVL", String.valueOf(avl.size()),
            "Altura: " + avl.altura() + ", rotaciones: " + avl.rotaciones() + ", balance correcto: " + (avl.balanceValido() ? "Sí" : "No")});
        t.filas.agregar(new String[]{"Movimientos", "Pila LIFO", String.valueOf(servicio.getMovimientos().size()),
            servicio.getMovimientos().estaVacia() ? "Sin registros" : "Cima: " + servicio.getMovimientos().ver()});
        t.filas.agregar(new String[]{"Solicitudes pendientes", "Cola de prioridad", String.valueOf(servicio.getPendientes().size()),
            servicio.getPendientes().estaVacia() ? "Sin pendientes"
            : "Frente: SOL-" + servicio.getPendientes().ver().id + " (" + servicio.getPendientes().ver().tipo + ")"});
        t.filas.agregar(new String[]{"Solicitudes registradas", "Lista doble", String.valueOf(servicio.getSolicitudes().size()), "Historial completo"});
        t.pie = "Total de estructuras revisadas: " + t.filas.size() + " | Base de datos: " + servicio.getEstadoBaseDatos();
        return t;
    }

    private static TablaReporte tablaOrganigrama(ISistemaRRHH servicio) {
        TablaReporte t = new TablaReporte(
                new String[]{"Nivel", "Código", "Nombre", "Tipo", "Responsable", "Estado", "Ruta desde Empresa"},
                new float[]{0.7f, 1.2f, 2.0f, 1.1f, 1.6f, 1.0f, 3.4f},
                "Jerarquía empresarial obtenida con el recorrido por niveles (BFS) desde la raíz AREA-0000."
        );
        int[] activas = {0};
        int[] inactivas = {0};
        servicio.getOrganigrama().niveles((area, nivel) -> {
            if (area.activa) {
                activas[0]++;
            } else {
                inactivas[0]++;
            }
            t.filas.agregar(new String[]{
                String.valueOf(nivel),
                area.codigo,
                area.nombre,
                area.tipo,
                area.responsable,
                area.activa ? "ACTIVA" : "INACTIVA",
                servicio.getOrganigrama().ruta(area)
            });
        });
        t.pie = "Total de áreas: " + t.filas.size() + " | Activas: " + activas[0] + " | Inactivas: " + inactivas[0];
        return t;
    }

    private static TablaReporte tablaColaboradores(ISistemaRRHH servicio) {
        TablaReporte t = new TablaReporte(
                new String[]{"Código", "DNI", "Colaborador", "Puesto", "Área", "Ingreso", "Estado"},
                new float[]{1.1f, 1.1f, 2.2f, 1.4f, 2.2f, 1.1f, 0.9f},
                "Padrón de colaboradores ordenado por código mediante el recorrido inorden del árbol AVL."
        );
        int[] activos = {0};
        int[] inactivos = {0};
        servicio.getColaboradores().inorden((Colaborador c) -> {
            if (c.activo) {
                activos[0]++;
            } else {
                inactivos[0]++;
            }
            t.filas.agregar(new String[]{
                c.codigo,
                c.documento,
                c.nombres + " " + c.apellidos,
                c.puesto,
                c.area == null ? "-" : c.area.toString(),
                c.ingreso == null ? "-" : c.ingreso.toString(),
                c.activo ? "ACTIVO" : "INACTIVO"
            });
        });
        t.pie = "Total de colaboradores: " + t.filas.size() + " | Activos: " + activos[0] + " | De baja: " + inactivos[0];
        return t;
    }

    private static TablaReporte tablaConteoAreas(ISistemaRRHH servicio) {
        TablaReporte t = new TablaReporte(
                new String[]{"Nivel", "Código", "Área", "Tipo", "Responsable", "Estado", "Activos"},
                new float[]{0.8f, 1.3f, 2.6f, 1.2f, 2.0f, 1.1f, 1.0f},
                "Distribución del personal activo por cada nodo del organigrama."
        );
        int[] sumaActivos = {0};
        servicio.getOrganigrama().niveles((area, nivel) -> {
            int activos = servicio.cantidadActivos(area);
            sumaActivos[0] += activos;
            t.filas.agregar(new String[]{
                String.valueOf(nivel),
                area.codigo,
                area.nombre,
                area.tipo,
                area.responsable,
                area.activa ? "ACTIVA" : "INACTIVA",
                String.valueOf(activos)
            });
        });
        t.pie = "Áreas listadas: " + t.filas.size() + " | Suma de colaboradores activos: " + sumaActivos[0];
        return t;
    }

    private static TablaReporte tablaMovimientos(ISistemaRRHH servicio) {
        TablaReporte t = new TablaReporte(
                new String[]{"ID", "Colaborador", "Tipo", "Área anterior", "Área nueva", "Puesto anterior", "Puesto nuevo", "Fecha", "Revertido"},
                new float[]{0.8f, 1.9f, 1.3f, 1.1f, 1.1f, 1.2f, 1.2f, 1.3f, 0.9f},
                "Movimientos internos vigentes en la pila LIFO, mostrados desde la cima hacia la base."
        );
        servicio.getMovimientos().recorrer((Movimiento m) -> t.filas.agregar(new String[]{
            "MOV-" + m.id,
            m.colaborador == null ? "-" : m.colaborador.toString(),
            m.tipo,
            m.areaAnterior == null ? "-" : m.areaAnterior.codigo,
            m.areaNueva == null ? "-" : m.areaNueva.codigo,
            m.puestoAnterior == null ? "-" : m.puestoAnterior,
            m.puestoNuevo == null ? "-" : m.puestoNuevo,
            Interfaz.formatoFecha(m.fecha),
            m.revertido ? "Sí" : "No"
        }));
        t.pie = "Total de movimientos en pila: " + t.filas.size();
        return t;
    }

    private static TablaReporte tablaSolicitudes(ISistemaRRHH servicio) {
        TablaReporte t = new TablaReporte(
                new String[]{"ID", "Prioridad", "Colaborador", "Tipo", "Estado", "Sustento", "Registro", "Cierre"},
                new float[]{0.8f, 0.9f, 1.8f, 1.1f, 1.1f, 2.7f, 1.2f, 1.2f},
                "Registro completo de solicitudes de RRHH con su prioridad, estado y fecha de cierre."
        );
        int[] pend = {0};
        int[] aprob = {0};
        int[] rech = {0};
        servicio.getSolicitudes().recorrer((SolicitudRRHH s) -> {
            if ("PENDIENTE".equals(s.estado)) {
                pend[0]++;
            } else if ("APROBADA".equals(s.estado)) {
                aprob[0]++;
            } else if ("RECHAZADA".equals(s.estado)) {
                rech[0]++;
            }
            t.filas.agregar(new String[]{
                "SOL-" + s.id,
                nombrePrioridad(s.prioridad),
                s.colaborador == null ? "-" : s.colaborador.toString(),
                s.tipo,
                s.estado,
                s.sustento,
                Interfaz.formatoFecha(s.fecha),
                Interfaz.formatoFecha(s.cierre)
            });
        });
        t.pie = "Total de solicitudes: " + t.filas.size()
                + " | Pendientes: " + pend[0]
                + " | Aprobadas: " + aprob[0]
                + " | Rechazadas: " + rech[0];
        return t;
    }

    private static String nombrePrioridad(int prioridad) {
        return switch (prioridad) {
            case 1 -> "1 · Urgente";
            case 2 -> "2 · Alta";
            case 3 -> "3 · Normal";
            default -> String.valueOf(prioridad);
        };
    }
}
