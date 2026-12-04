/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package reportes;

import estructuras.ListaDoble;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import patrones.ISistemaRRHH;
import util.ExportadorReportes.Seccion;

/**
 *
 * @author FERNANDO
 */
public final class ExportadorExcel implements IExportadorFormato {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    public void exportar(ISistemaRRHH servicio, Seccion[] secciones, Path destino) throws IOException {
        if (destino.getParent() != null) {
            Files.createDirectories(destino.getParent());
        }
        String fechaEmision = LocalDateTime.now().format(FORMATO_FECHA);

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            XSSFCellStyle estiloTitulo = crearEstiloBanner(wb, rgb(15, 23, 42), rgb(255, 255, 255), 14, true);
            XSSFCellStyle estiloSubtitulo = crearEstiloBanner(wb, rgb(241, 245, 249), rgb(51, 65, 85), 10, false);
            XSSFCellStyle estiloDescripcion = crearEstiloBanner(wb, rgb(248, 250, 252), rgb(71, 85, 105), 10, false);
            XSSFCellStyle estiloCabecera = crearEstiloCabecera(wb);
            XSSFCellStyle estiloCelda = crearEstiloDato(wb, false);
            XSSFCellStyle estiloCeldaPar = crearEstiloDato(wb, true);
            XSSFCellStyle estiloPie = crearEstiloPie(wb);

            for (Seccion seccion : secciones) {
                TablaReporte tabla = ConstructorReportes.construir(servicio, seccion);
                XSSFSheet hoja = wb.createSheet(seccion.hoja);
                hoja.setDisplayGridlines(true);

                int cols = tabla.columnas.length;
                escribirBanner(hoja, 0, 28, "SISTEMA DE GESTIÓN DE RECURSOS HUMANOS", estiloTitulo, cols);
                escribirBanner(hoja, 1, 20, "Reporte: " + seccion.titulo + "   |   Emitido: " + fechaEmision
                        + "   |   Base de datos: " + servicio.getEstadoBaseDatos(), estiloSubtitulo, cols);
                escribirBanner(hoja, 2, 20, tabla.descripcion, estiloDescripcion, cols);

                XSSFRow rCab = hoja.createRow(4);
                rCab.setHeightInPoints(22);
                for (int i = 0; i < cols; i++) {
                    XSSFCell cell = rCab.createCell(i);
                    cell.setCellValue(tabla.columnas[i]);
                    cell.setCellStyle(estiloCabecera);
                }

                int filaActual = 5;
                int totalFilas = 0;
                for (ListaDoble.Nodo<String[]> n = tabla.filas.primero(); n != null; n = n.siguiente) {
                    XSSFRow row = hoja.createRow(filaActual++);
                    row.setHeightInPoints(19);
                    XSSFCellStyle estilo = (totalFilas % 2 == 1) ? estiloCeldaPar : estiloCelda;
                    String[] valores = n.valor;
                    for (int i = 0; i < cols; i++) {
                        XSSFCell cell = row.createCell(i);
                        cell.setCellValue(i < valores.length && valores[i] != null ? valores[i] : "");
                        cell.setCellStyle(estilo);
                    }
                    totalFilas++;
                }

                escribirBanner(hoja, filaActual + 1, 20, tabla.pie, estiloPie, cols);
                hoja.createFreezePane(0, 5);
                for (int i = 0; i < cols; i++) {
                    hoja.autoSizeColumn(i);
                    int ancho = hoja.getColumnWidth(i) + 900;
                    hoja.setColumnWidth(i, Math.min(Math.max(ancho, 3600), 15000));
                }
            }

            try (OutputStream out = Files.newOutputStream(destino)) {
                wb.write(out);
            }
        }
    }

    private void escribirBanner(XSSFSheet hoja, int fila, float alto, String texto, XSSFCellStyle estilo, int cols) {
        XSSFRow row = hoja.createRow(fila);
        row.setHeightInPoints(alto);
        XSSFCell c0 = row.createCell(0);
        c0.setCellValue(texto);
        c0.setCellStyle(estilo);
        for (int i = 1; i < cols; i++) {
            row.createCell(i).setCellStyle(estilo);
        }
        if (cols > 1) {
            hoja.addMergedRegion(new CellRangeAddress(fila, fila, 0, cols - 1));
        }
    }

    private XSSFColor rgb(int r, int g, int b) {
        return new XSSFColor(new byte[]{(byte) r, (byte) g, (byte) b});
    }

    private XSSFCellStyle crearEstiloBanner(XSSFWorkbook wb, XSSFColor fondo, XSSFColor texto, int tamano, boolean negrita) {
        XSSFCellStyle st = wb.createCellStyle();
        st.setFillForegroundColor(fondo);
        st.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        st.setAlignment(HorizontalAlignment.LEFT);
        st.setVerticalAlignment(VerticalAlignment.CENTER);
        XSSFFont f = wb.createFont();
        f.setFontName("Calibri");
        f.setFontHeightInPoints((short) tamano);
        f.setBold(negrita);
        f.setColor(texto);
        st.setFont(f);
        return st;
    }

    private XSSFCellStyle crearEstiloCabecera(XSSFWorkbook wb) {
        XSSFCellStyle st = wb.createCellStyle();
        st.setFillForegroundColor(rgb(29, 78, 216));
        st.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        st.setAlignment(HorizontalAlignment.LEFT);
        st.setVerticalAlignment(VerticalAlignment.CENTER);
        aplicarBordeFino(st);
        XSSFFont f = wb.createFont();
        f.setFontName("Calibri");
        f.setFontHeightInPoints((short) 11);
        f.setBold(true);
        f.setColor(rgb(255, 255, 255));
        st.setFont(f);
        return st;
    }

    private XSSFCellStyle crearEstiloDato(XSSFWorkbook wb, boolean sombreado) {
        XSSFCellStyle st = wb.createCellStyle();
        if (sombreado) {
            st.setFillForegroundColor(rgb(248, 250, 252));
            st.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        }
        st.setAlignment(HorizontalAlignment.LEFT);
        st.setVerticalAlignment(VerticalAlignment.CENTER);
        aplicarBordeFino(st);
        XSSFFont f = wb.createFont();
        f.setFontName("Calibri");
        f.setFontHeightInPoints((short) 10);
        f.setColor(rgb(23, 23, 23));
        st.setFont(f);
        return st;
    }

    private XSSFCellStyle crearEstiloPie(XSSFWorkbook wb) {
        XSSFCellStyle st = wb.createCellStyle();
        st.setAlignment(HorizontalAlignment.LEFT);
        st.setVerticalAlignment(VerticalAlignment.CENTER);
        XSSFFont f = wb.createFont();
        f.setFontName("Calibri");
        f.setFontHeightInPoints((short) 10);
        f.setBold(true);
        f.setColor(rgb(71, 85, 105));
        st.setFont(f);
        return st;
    }

    private void aplicarBordeFino(XSSFCellStyle st) {
        XSSFColor gris = rgb(203, 213, 225);
        st.setBorderTop(BorderStyle.THIN);
        st.setBorderBottom(BorderStyle.THIN);
        st.setBorderLeft(BorderStyle.THIN);
        st.setBorderRight(BorderStyle.THIN);
        st.setTopBorderColor(gris);
        st.setBottomBorderColor(gris);
        st.setLeftBorderColor(gris);
        st.setRightBorderColor(gris);
    }
}
