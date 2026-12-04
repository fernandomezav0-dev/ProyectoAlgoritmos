/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package reportes;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;
import estructuras.AVLColaboradores;
import estructuras.ListaDoble;
import java.awt.Color;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import patrones.ISistemaRRHH;
import util.ExportadorReportes.Seccion;

/**
 *
 * @author FERNANDO
 */
public final class ExportadorPdf implements IExportadorFormato {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    public void exportar(ISistemaRRHH servicio, Seccion[] secciones, Path destino) throws IOException {
        if (destino.getParent() != null) {
            Files.createDirectories(destino.getParent());
        }
        String fechaEmision = LocalDateTime.now().format(FORMATO_FECHA);
        String tituloGlobal = secciones.length == 1
                ? secciones[0].titulo
                : "Reporte consolidado de Recursos Humanos (" + secciones.length + " secciones)";

        Document doc = new Document(PageSize.A4.rotate(), 34, 34, 78, 46);
        try (OutputStream out = Files.newOutputStream(destino)) {
            PdfWriter writer = PdfWriter.getInstance(doc, out);
            writer.setPageEvent(new EncabezadoPiePdf(tituloGlobal, fechaEmision, servicio.getEstadoBaseDatos()));
            doc.open();

            Font fSeccion = new Font(Font.HELVETICA, 12, Font.BOLD, new Color(15, 23, 42));
            Font fMeta = new Font(Font.HELVETICA, 8.5f, Font.NORMAL, new Color(71, 85, 105));
            Font fPieTabla = new Font(Font.HELVETICA, 8.5f, Font.BOLD, new Color(15, 23, 42));
            Font fCabecera = new Font(Font.HELVETICA, 8.5f, Font.BOLD, Color.WHITE);
            Font fCelda = new Font(Font.HELVETICA, 8f, Font.NORMAL, new Color(23, 23, 23));

            agregarIndicadores(doc, servicio);

            for (int idx = 0; idx < secciones.length; idx++) {
                Seccion seccion = secciones[idx];
                if (idx > 0) {
                    doc.newPage();
                }
                TablaReporte tabla = ConstructorReportes.construir(servicio, seccion);

                Paragraph pTit = new Paragraph((idx + 1) + ". " + seccion.titulo, fSeccion);
                pTit.setSpacingBefore(idx == 0 ? 10 : 4);
                pTit.setSpacingAfter(2);
                doc.add(pTit);

                Paragraph pSub = new Paragraph(tabla.descripcion, fMeta);
                pSub.setSpacingAfter(8);
                doc.add(pSub);

                doc.add(construirTablaPdf(tabla, fCabecera, fCelda, fMeta));

                Paragraph pPie = new Paragraph(tabla.pie, fPieTabla);
                pPie.setSpacingBefore(6);
                pPie.setSpacingAfter(4);
                doc.add(pPie);
            }
            doc.close();
        } catch (DocumentException ex) {
            throw new IOException("No se pudo generar el archivo PDF: " + ex.getMessage(), ex);
        }
    }

    private PdfPTable construirTablaPdf(TablaReporte tabla, Font fCab, Font fCelda, Font fMeta) throws DocumentException {
        PdfPTable pdfTable = new PdfPTable(tabla.columnas.length);
        pdfTable.setWidthPercentage(100);
        pdfTable.setHeaderRows(1);
        if (tabla.pesosPdf != null && tabla.pesosPdf.length == tabla.columnas.length) {
            pdfTable.setWidths(tabla.pesosPdf);
        }
        for (String col : tabla.columnas) {
            PdfPCell cell = new PdfPCell(new Phrase(col, fCab));
            cell.setBackgroundColor(new Color(15, 23, 42));
            cell.setBorderColor(new Color(30, 41, 59));
            cell.setPadding(5.5f);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            pdfTable.addCell(cell);
        }
        int filaIdx = 0;
        for (ListaDoble.Nodo<String[]> n = tabla.filas.primero(); n != null; n = n.siguiente) {
            Color fondo = (filaIdx % 2 == 1) ? new Color(248, 250, 252) : Color.WHITE;
            String[] valores = n.valor;
            for (int i = 0; i < tabla.columnas.length; i++) {
                String val = i < valores.length && valores[i] != null ? valores[i] : "";
                PdfPCell cell = new PdfPCell(new Phrase(val, fCelda));
                cell.setBackgroundColor(fondo);
                cell.setBorderColor(new Color(226, 232, 240));
                cell.setPadding(5f);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                pdfTable.addCell(cell);
            }
            filaIdx++;
        }
        if (filaIdx == 0) {
            PdfPCell vacio = new PdfPCell(new Phrase("No hay registros disponibles en esta sección.", fMeta));
            vacio.setColspan(tabla.columnas.length);
            vacio.setHorizontalAlignment(Element.ALIGN_CENTER);
            vacio.setPadding(10);
            vacio.setBorderColor(new Color(226, 232, 240));
            pdfTable.addCell(vacio);
        }
        return pdfTable;
    }

    private void agregarIndicadores(Document doc, ISistemaRRHH servicio) throws DocumentException {
        int[] totalAreas = {0};
        int[] areasActivas = {0};
        servicio.getOrganigrama().niveles((a, n) -> {
            totalAreas[0]++;
            if (a.activa) {
                areasActivas[0]++;
            }
        });
        int[] colActivos = {0};
        servicio.getColaboradores().inorden(c -> {
            if (c.activo) {
                colActivos[0]++;
            }
        });
        AVLColaboradores avl = servicio.getColaboradores();

        PdfPTable kpis = new PdfPTable(4);
        kpis.setWidthPercentage(100);
        kpis.setSpacingAfter(6);
        agregarTarjetaKpi(kpis, "Áreas registradas", totalAreas[0] + " (" + areasActivas[0] + " activas)");
        agregarTarjetaKpi(kpis, "Colaboradores en AVL", avl.size() + " (" + colActivos[0] + " activos)");
        agregarTarjetaKpi(kpis, "Estado del árbol AVL", "Altura " + avl.altura() + ", " + avl.rotaciones() + " rotaciones");
        agregarTarjetaKpi(kpis, "Movimientos y solicitudes",
                servicio.getMovimientos().size() + " en pila / " + servicio.getPendientes().size() + " pendientes");
        doc.add(kpis);
    }

    private void agregarTarjetaKpi(PdfPTable tabla, String etiqueta, String valor) {
        Font fEtiqueta = new Font(Font.HELVETICA, 7.5f, Font.BOLD, new Color(71, 85, 105));
        Font fValor = new Font(Font.HELVETICA, 9.5f, Font.BOLD, new Color(15, 23, 42));
        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(new Color(248, 250, 252));
        cell.setBorderColor(new Color(203, 213, 225));
        cell.setPadding(7);
        cell.addElement(new Paragraph(etiqueta, fEtiqueta));
        cell.addElement(new Paragraph(valor, fValor));
        tabla.addCell(cell);
    }

    private static final class EncabezadoPiePdf extends PdfPageEventHelper {

        private final String titulo;
        private final String fecha;
        private final String estadoBd;
        private final Font fEmpresa = new Font(Font.HELVETICA, 11, Font.BOLD, new Color(15, 23, 42));
        private final Font fSub = new Font(Font.HELVETICA, 8.5f, Font.NORMAL, new Color(71, 85, 105));
        private final Font fPie = new Font(Font.HELVETICA, 8f, Font.NORMAL, new Color(100, 116, 139));

        EncabezadoPiePdf(String titulo, String fecha, String estadoBd) {
            this.titulo = titulo;
            this.fecha = fecha;
            this.estadoBd = estadoBd;
        }

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            Rectangle pagina = document.getPageSize();
            float ancho = pagina.getWidth() - document.leftMargin() - document.rightMargin();

            PdfPTable header = new PdfPTable(2);
            try {
                header.setTotalWidth(ancho);
                header.setWidths(new float[]{6.8f, 3.2f});
            } catch (DocumentException ex) {
                return;
            }
            PdfPCell izq = new PdfPCell();
            izq.setBorder(Rectangle.BOTTOM);
            izq.setBorderColor(new Color(29, 78, 216));
            izq.setBorderWidthBottom(1.5f);
            izq.setPaddingBottom(6);
            izq.addElement(new Paragraph("Sistema de Gestión de Recursos Humanos", fEmpresa));
            izq.addElement(new Paragraph(titulo, fSub));
            header.addCell(izq);

            PdfPCell der = new PdfPCell();
            der.setBorder(Rectangle.BOTTOM);
            der.setBorderColor(new Color(29, 78, 216));
            der.setBorderWidthBottom(1.5f);
            der.setPaddingBottom(6);
            Paragraph pFecha = new Paragraph("Emitido: " + fecha, fSub);
            pFecha.setAlignment(Element.ALIGN_RIGHT);
            Paragraph pBd = new Paragraph(estadoBd, fSub);
            pBd.setAlignment(Element.ALIGN_RIGHT);
            der.addElement(pFecha);
            der.addElement(pBd);
            header.addCell(der);
            header.writeSelectedRows(0, -1, document.leftMargin(), pagina.getHeight() - 24, writer.getDirectContent());

            PdfPTable footer = new PdfPTable(2);
            try {
                footer.setTotalWidth(ancho);
                footer.setWidths(new float[]{7f, 3f});
            } catch (DocumentException ex) {
                return;
            }
            PdfPCell fIzq = new PdfPCell(new Phrase("Proyecto 6 · Algoritmos y Estructuras de Datos · Java 21 + MariaDB Portable", fPie));
            fIzq.setBorder(Rectangle.TOP);
            fIzq.setBorderColor(new Color(226, 232, 240));
            fIzq.setPaddingTop(4);
            footer.addCell(fIzq);

            PdfPCell fDer = new PdfPCell(new Phrase("Página " + writer.getPageNumber(), fPie));
            fDer.setHorizontalAlignment(Element.ALIGN_RIGHT);
            fDer.setBorder(Rectangle.TOP);
            fDer.setBorderColor(new Color(226, 232, 240));
            fDer.setPaddingTop(4);
            footer.addCell(fDer);
            footer.writeSelectedRows(0, -1, document.leftMargin(), 32, writer.getDirectContent());
        }
    }
}
