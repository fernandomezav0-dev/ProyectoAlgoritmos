/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import java.io.IOException;
import java.nio.file.Path;
import patrones.ISistemaRRHH;
import reportes.ConstructorReportes;
import reportes.ExportadorExcel;
import reportes.ExportadorPdf;
import reportes.IExportadorFormato;

/**
 *
 * @author FERNANDO
 */
public final class ExportadorReportes {

    public enum Seccion {
        RESUMEN("Resumen general", "Resumen"),
        ORGANIGRAMA("Organigrama por niveles (BFS)", "Organigrama"),
        COLABORADORES("Colaboradores ordenados (Inorden AVL)", "Colaboradores"),
        CONTEO_AREAS("Conteo de colaboradores por área", "Conteo_Areas"),
        MOVIMIENTOS("Movimientos internos (Pila LIFO)", "Movimientos"),
        SOLICITUDES("Solicitudes de RRHH (Cola e historial)", "Solicitudes");

        public final String titulo;
        public final String hoja;

        Seccion(String titulo, String hoja) {
            this.titulo = titulo;
            this.hoja = hoja;
        }
    }

    private static final IExportadorFormato EXCEL = new ExportadorExcel();
    private static final IExportadorFormato PDF = new ExportadorPdf();

    private ExportadorReportes() {
    }

    public static void exportarExcel(ISistemaRRHH servicio, Seccion[] secciones, Path destino) throws IOException {
        validar(servicio, secciones, destino);
        EXCEL.exportar(servicio, secciones, destino);
    }

    public static void exportarPdf(ISistemaRRHH servicio, Seccion[] secciones, Path destino) throws IOException {
        validar(servicio, secciones, destino);
        PDF.exportar(servicio, secciones, destino);
    }

    public static int contarRegistros(ISistemaRRHH servicio, Seccion seccion) {
        return ConstructorReportes.construir(servicio, seccion).filas.size();
    }

    private static void validar(ISistemaRRHH servicio, Seccion[] secciones, Path destino) {
        if (servicio == null) {
            throw new IllegalArgumentException("Falta el servicio de RRHH.");
        }
        if (secciones == null || secciones.length == 0) {
            throw new IllegalArgumentException("Selecciona al menos un reporte para exportar.");
        }
        if (destino == null) {
            throw new IllegalArgumentException("Indica el archivo de destino.");
        }
    }
}
