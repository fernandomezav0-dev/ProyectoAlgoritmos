/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import java.util.Locale;

/**
 *
 * @author FERNANDO
 */
public final class Catalogos {

    private Catalogos() {
    }

    public static final String[] TIPOS_AREA = {"Gerencia", "Área", "Equipo", "Puesto"};
    public static final String[] PUESTOS = {"Gerente", "Jefe de área", "Analista", "Asistente", "Especialista", "Practicante"};
    public static final String[] SOLICITUDES = {"Vacaciones", "Constancia", "Permiso", "Cambio de turno"};
    public static final String[] PRIORIDADES = {"Urgente", "Alta", "Normal"};
    public static final String[] ESTADOS = {"ACTIVO", "INACTIVO"};
    public static final String[] MOVIMIENTOS = {"Cambio de área", "Cambio de puesto", "Baja", "Reincorporación"};
    public static final String[] RESOLUCIONES = {"APROBADA", "RECHAZADA"};

    public static String obligatorio(String texto, String campo) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(campo + " es obligatorio.");
        }
        return texto.trim();
    }

    public static String codigo(String texto, String prefijo) {
        String c = obligatorio(texto, "Código").toUpperCase(Locale.ROOT);
        if (!c.matches(prefijo + "-[0-9]{4}")) {
            throw new IllegalArgumentException("Formato requerido: " + prefijo + "-0001.");
        }
        return c;
    }

    public static String opcion(String valor, String[] opciones, String campo) {
        for (String opcion : opciones) {
            if (opcion.equals(valor)) {
                return valor;
            }
        }
        throw new IllegalArgumentException(campo + " no válido.");
    }
}
