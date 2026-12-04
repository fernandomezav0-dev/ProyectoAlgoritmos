/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;

import java.awt.Desktop;
import java.awt.FileDialog;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.swing.JCheckBox;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import patrones.ISistemaRRHH;
import util.ExportadorReportes;
import util.ExportadorReportes.Seccion;
import util.Interfaz;

/**
 *
 * @author FERNANDO
 */
public class JFrameExportarReportes extends javax.swing.JFrame {

    private final ISistemaRRHH servicio;
    private final Runnable alVolver;
    private boolean actualizandoChecks;

    public JFrameExportarReportes(ISistemaRRHH servicio) {
        this(servicio, null);
    }

    public JFrameExportarReportes(ISistemaRRHH servicio, Runnable alVolver) {
        this.servicio = servicio;
        this.alVolver = alVolver;
        initComponents();
        Interfaz.preparar(this, tblVistaPrevia, txtResumen);
        Interfaz.botonPrimario(btnExportar);
        txtCarpeta.setText(Paths.get("docs", "reportes").toAbsolutePath().normalize().toString());
        txtNombreArchivo.setText("Reporte_RRHH");
        chkTodos.setSelected(true);
        chkExcel.setSelected(true);
        chkPdf.setSelected(true);
        marcarTodasSecciones(true);
        setSize(1220, 760);
        setLocationRelativeTo(null);
        actualizarResumen();
    }

    private JCheckBox[] checksSecciones() {
        return new JCheckBox[]{
            chkResumen,
            chkOrganigrama,
            chkColaboradores,
            chkConteoAreas,
            chkMovimientos,
            chkSolicitudes
        };
    }

    private void marcarTodasSecciones(boolean valor) {
        actualizandoChecks = true;
        try {
            for (JCheckBox chk : checksSecciones()) {
                chk.setSelected(valor);
            }
        } finally {
            actualizandoChecks = false;
        }
    }

    private void sincronizarCheckTodos() {
        if (actualizandoChecks) {
            return;
        }
        boolean todosMarcados = true;
        for (JCheckBox chk : checksSecciones()) {
            if (!chk.isSelected()) {
                todosMarcados = false;
                break;
            }
        }
        actualizandoChecks = true;
        try {
            chkTodos.setSelected(todosMarcados);
        } finally {
            actualizandoChecks = false;
        }
        actualizarResumen();
    }

    private Seccion[] seccionesSeleccionadas() {
        Seccion[] catalogo = Seccion.values();
        JCheckBox[] checks = checksSecciones();
        int cantidad = 0;
        for (JCheckBox chk : checks) {
            if (chk.isSelected()) {
                cantidad++;
            }
        }
        Seccion[] resultado = new Seccion[cantidad];
        int pos = 0;
        for (int i = 0; i < checks.length; i++) {
            if (checks[i].isSelected()) {
                resultado[pos++] = catalogo[i];
            }
        }
        return resultado;
    }

    public final void actualizarResumen() {
        DefaultTableModel modelo = Interfaz.tabla(
                tblVistaPrevia,
                "Incluido",
                "Reporte",
                "Hoja Excel",
                "Registros"
        );
        Seccion[] catalogo = Seccion.values();
        JCheckBox[] checks = checksSecciones();
        int seleccionadas = 0;
        int totalRegistros = 0;
        for (int i = 0; i < catalogo.length; i++) {
            boolean activo = checks[i].isSelected();
            int registros = ExportadorReportes.contarRegistros(servicio, catalogo[i]);
            modelo.addRow(new Object[]{
                activo ? "Sí" : "No",
                catalogo[i].titulo,
                catalogo[i].hoja,
                registros
            });
            if (activo) {
                seleccionadas++;
                totalRegistros += registros;
            }
        }

        String nombreBase = limpiarNombre(txtNombreArchivo.getText());
        String carpeta = txtCarpeta.getText().trim();
        StringBuilder sb = new StringBuilder();
        sb.append("Resumen de exportación\n");
        sb.append("Reportes seleccionados: ").append(seleccionadas).append(" de ").append(catalogo.length).append('\n');
        sb.append("Total de filas a exportar: ").append(totalRegistros).append("\n\n");
        sb.append("Formatos activos\n");
        sb.append("- Excel (.xlsx): ").append(chkExcel.isSelected() ? "Sí" : "No").append('\n');
        sb.append("- PDF (.pdf): ").append(chkPdf.isSelected() ? "Sí" : "No").append("\n\n");
        sb.append("Archivos de salida previstos\n");
        if (chkExcel.isSelected()) {
            sb.append("• ").append(Paths.get(carpeta, nombreBase + ".xlsx")).append('\n');
        }
        if (chkPdf.isSelected()) {
            sb.append("• ").append(Paths.get(carpeta, nombreBase + ".pdf")).append('\n');
        }
        if (!chkExcel.isSelected() && !chkPdf.isSelected()) {
            sb.append("Selecciona al menos un formato (.xlsx o .pdf).");
        }
        txtResumen.setText(sb.toString());
        txtResumen.setCaretPosition(0);
    }

    private String limpiarNombre(String texto) {
        String limpio = texto == null ? "" : texto.trim().replaceAll("[^a-zA-Z0-9._-]", "_");
        if (limpio.endsWith(".xlsx")) {
            limpio = limpio.substring(0, limpio.length() - 5);
        } else if (limpio.endsWith(".pdf")) {
            limpio = limpio.substring(0, limpio.length() - 4);
        }
        return limpio.isBlank() ? "Reporte_RRHH" : limpio;
    }

    private void ejecutarExportacion() {
        Seccion[] secciones = seccionesSeleccionadas();
        if (secciones.length == 0) {
            throw new IllegalArgumentException("Marca al menos un reporte para exportar.");
        }
        if (!chkExcel.isSelected() && !chkPdf.isSelected()) {
            throw new IllegalArgumentException("Marca al menos un formato: Excel (.xlsx) o PDF (.pdf).");
        }

        String extensionSugerida = chkExcel.isSelected() ? ".xlsx" : ".pdf";
        String nombreSugerido = limpiarNombre(txtNombreArchivo.getText()) + extensionSugerida;
        FileDialog dialogo = new FileDialog(this, "Guardar reporte", FileDialog.SAVE);
        String carpetaActual = txtCarpeta.getText().trim();
        if (!carpetaActual.isBlank()) {
            dialogo.setDirectory(carpetaActual);
        }
        dialogo.setFile(nombreSugerido);
        dialogo.setVisible(true);

        if (dialogo.getDirectory() == null || dialogo.getFile() == null) {
            return;
        }

        Path carpeta = Paths.get(dialogo.getDirectory()).toAbsolutePath().normalize();
        String nombreBase = limpiarNombre(dialogo.getFile());
        txtCarpeta.setText(carpeta.toString());
        txtNombreArchivo.setText(nombreBase);

        StringBuilder generados = new StringBuilder();
        try {
            if (chkExcel.isSelected()) {
                Path destinoXlsx = carpeta.resolve(nombreBase + ".xlsx");
                ExportadorReportes.exportarExcel(servicio, secciones, destinoXlsx);
                generados.append("- ").append(destinoXlsx).append('\n');
            }
            if (chkPdf.isSelected()) {
                Path destinoPdf = carpeta.resolve(nombreBase + ".pdf");
                ExportadorReportes.exportarPdf(servicio, secciones, destinoPdf);
                generados.append("- ").append(destinoPdf).append('\n');
            }
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo completar la exportación: " + ex.getMessage(), ex);
        }

        actualizarResumen();
        JOptionPane.showMessageDialog(
                this,
                "Exportación completada.\n\nArchivos generados:\n" + generados,
                "Exportación lista",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlEncabezado = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        splitPrincipal = new javax.swing.JSplitPane();
        pnlOpciones = new javax.swing.JPanel();
        pnlSecciones = new javax.swing.JPanel();
        lblSecciones = new javax.swing.JLabel();
        chkTodos = new javax.swing.JCheckBox();
        chkResumen = new javax.swing.JCheckBox();
        chkOrganigrama = new javax.swing.JCheckBox();
        chkColaboradores = new javax.swing.JCheckBox();
        chkConteoAreas = new javax.swing.JCheckBox();
        chkMovimientos = new javax.swing.JCheckBox();
        chkSolicitudes = new javax.swing.JCheckBox();
        pnlFormatos = new javax.swing.JPanel();
        lblFormatos = new javax.swing.JLabel();
        chkExcel = new javax.swing.JCheckBox();
        chkPdf = new javax.swing.JCheckBox();
        lblNombre = new javax.swing.JLabel();
        txtNombreArchivo = new javax.swing.JTextField();
        lblCarpeta = new javax.swing.JLabel();
        pnlRuta = new javax.swing.JPanel();
        txtCarpeta = new javax.swing.JTextField();
        btnElegirCarpeta = new javax.swing.JButton();
        pnlDerecha = new javax.swing.JPanel();
        lblVistaPrevia = new javax.swing.JLabel();
        splitDerecha = new javax.swing.JSplitPane();
        scpVistaPrevia = new javax.swing.JScrollPane();
        tblVistaPrevia = new javax.swing.JTable();
        scpResumen = new javax.swing.JScrollPane();
        txtResumen = new javax.swing.JTextArea();
        pnlAcciones = new javax.swing.JPanel();
        btnExportar = new javax.swing.JButton();
        btnAbrirCarpeta = new javax.swing.JButton();
        btnVolver = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Exportar reportes - Excel y PDF");
        setMinimumSize(new java.awt.Dimension(1040, 660));
        getContentPane().setLayout(new java.awt.BorderLayout(12, 12));

        pnlEncabezado.setBackground(new java.awt.Color(255, 255, 255));
        pnlEncabezado.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(229, 229, 229)), javax.swing.BorderFactory.createEmptyBorder(16, 24, 16, 24)));
        pnlEncabezado.setLayout(new java.awt.GridLayout(2, 1, 0, 4));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 20));
        lblTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblTitulo.setText("Exportar reportes de RRHH");
        pnlEncabezado.add(lblTitulo);

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblSubtitulo.setForeground(new java.awt.Color(71, 85, 105));
        lblSubtitulo.setText("Elige uno o varios módulos y genera documentos con encabezado en Excel (.xlsx) y PDF (.pdf)");
        pnlEncabezado.add(lblSubtitulo);

        getContentPane().add(pnlEncabezado, java.awt.BorderLayout.NORTH);

        splitPrincipal.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        splitPrincipal.setDividerLocation(470);
        splitPrincipal.setResizeWeight(0.42);

        pnlOpciones.setBackground(new java.awt.Color(255, 255, 255));
        pnlOpciones.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 4, 12));
        pnlOpciones.setLayout(new java.awt.BorderLayout(0, 12));

        pnlSecciones.setBackground(new java.awt.Color(248, 250, 252));
        pnlSecciones.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(229, 229, 229)), javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        pnlSecciones.setLayout(new java.awt.GridLayout(8, 1, 0, 6));

        lblSecciones.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblSecciones.setForeground(new java.awt.Color(15, 23, 42));
        lblSecciones.setText("Reportes a incluir");
        pnlSecciones.add(lblSecciones);

        chkTodos.setFont(new java.awt.Font("Segoe UI", 1, 13));
        chkTodos.setText("Exportar todo (consolidado)");
        chkTodos.setOpaque(false);
        chkTodos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkTodosActionPerformed(evt);
            }
        });
        pnlSecciones.add(chkTodos);

        chkResumen.setText("Resumen general del sistema");
        chkResumen.setOpaque(false);
        chkResumen.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkSeccionActionPerformed(evt);
            }
        });
        pnlSecciones.add(chkResumen);

        chkOrganigrama.setText("Organigrama por niveles (BFS)");
        chkOrganigrama.setOpaque(false);
        chkOrganigrama.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkSeccionActionPerformed(evt);
            }
        });
        pnlSecciones.add(chkOrganigrama);

        chkColaboradores.setText("Colaboradores ordenados (Inorden AVL)");
        chkColaboradores.setOpaque(false);
        chkColaboradores.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkSeccionActionPerformed(evt);
            }
        });
        pnlSecciones.add(chkColaboradores);

        chkConteoAreas.setText("Conteo de colaboradores por área");
        chkConteoAreas.setOpaque(false);
        chkConteoAreas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkSeccionActionPerformed(evt);
            }
        });
        pnlSecciones.add(chkConteoAreas);

        chkMovimientos.setText("Movimientos internos (Pila LIFO)");
        chkMovimientos.setOpaque(false);
        chkMovimientos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkSeccionActionPerformed(evt);
            }
        });
        pnlSecciones.add(chkMovimientos);

        chkSolicitudes.setText("Solicitudes de RRHH (Cola e historial)");
        chkSolicitudes.setOpaque(false);
        chkSolicitudes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkSeccionActionPerformed(evt);
            }
        });
        pnlSecciones.add(chkSolicitudes);

        pnlOpciones.add(pnlSecciones, java.awt.BorderLayout.NORTH);

        pnlFormatos.setBackground(new java.awt.Color(248, 250, 252));
        pnlFormatos.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(229, 229, 229)), javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        pnlFormatos.setLayout(new java.awt.GridLayout(7, 1, 0, 6));

        lblFormatos.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblFormatos.setForeground(new java.awt.Color(15, 23, 42));
        lblFormatos.setText("Formato y destino");
        pnlFormatos.add(lblFormatos);

        chkExcel.setText("Exportar a Excel (.xlsx)");
        chkExcel.setOpaque(false);
        chkExcel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkFormatoActionPerformed(evt);
            }
        });
        pnlFormatos.add(chkExcel);

        chkPdf.setText("Exportar a PDF (.pdf)");
        chkPdf.setOpaque(false);
        chkPdf.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkFormatoActionPerformed(evt);
            }
        });
        pnlFormatos.add(chkPdf);

        lblNombre.setText("Nombre base del archivo");
        pnlFormatos.add(lblNombre);

        txtNombreArchivo.setColumns(20);
        pnlFormatos.add(txtNombreArchivo);

        lblCarpeta.setText("Carpeta de salida");
        pnlFormatos.add(lblCarpeta);

        pnlRuta.setOpaque(false);
        pnlRuta.setLayout(new java.awt.BorderLayout(8, 0));

        txtCarpeta.setEditable(false);
        pnlRuta.add(txtCarpeta, java.awt.BorderLayout.CENTER);

        btnElegirCarpeta.setText("Examinar...");
        btnElegirCarpeta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnElegirCarpetaActionPerformed(evt);
            }
        });
        pnlRuta.add(btnElegirCarpeta, java.awt.BorderLayout.EAST);

        pnlFormatos.add(pnlRuta);

        pnlOpciones.add(pnlFormatos, java.awt.BorderLayout.CENTER);

        splitPrincipal.setLeftComponent(pnlOpciones);

        pnlDerecha.setBackground(new java.awt.Color(255, 255, 255));
        pnlDerecha.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 12, 4, 0));
        pnlDerecha.setLayout(new java.awt.BorderLayout(0, 8));

        lblVistaPrevia.setFont(new java.awt.Font("Segoe UI", 1, 14));
        lblVistaPrevia.setForeground(new java.awt.Color(15, 23, 42));
        lblVistaPrevia.setText("Contenido y archivos previstos");
        pnlDerecha.add(lblVistaPrevia, java.awt.BorderLayout.NORTH);

        splitDerecha.setDividerLocation(290);
        splitDerecha.setOrientation(javax.swing.JSplitPane.VERTICAL_SPLIT);
        splitDerecha.setResizeWeight(0.55);

        tblVistaPrevia.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Incluido", "Reporte", "Hoja Excel", "Registros"
            }
        ));
        scpVistaPrevia.setViewportView(tblVistaPrevia);

        splitDerecha.setTopComponent(scpVistaPrevia);

        txtResumen.setColumns(24);
        txtResumen.setRows(8);
        scpResumen.setViewportView(txtResumen);

        splitDerecha.setBottomComponent(scpResumen);

        pnlDerecha.add(splitDerecha, java.awt.BorderLayout.CENTER);

        splitPrincipal.setRightComponent(pnlDerecha);

        getContentPane().add(splitPrincipal, java.awt.BorderLayout.CENTER);

        pnlAcciones.setBackground(new java.awt.Color(248, 250, 252));
        pnlAcciones.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, new java.awt.Color(229, 229, 229)), javax.swing.BorderFactory.createEmptyBorder(12, 24, 12, 24)));
        pnlAcciones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 4));

        btnExportar.setText("Exportar seleccionados");
        btnExportar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportarActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnExportar);

        btnAbrirCarpeta.setText("Abrir carpeta");
        btnAbrirCarpeta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAbrirCarpetaActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnAbrirCarpeta);

        btnVolver.setText("Volver");
        btnVolver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVolverActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnVolver);

        getContentPane().add(pnlAcciones, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void chkTodosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkTodosActionPerformed
        if (actualizandoChecks) {
            return;
        }
        marcarTodasSecciones(chkTodos.isSelected());
        actualizarResumen();
    }//GEN-LAST:event_chkTodosActionPerformed

    private void chkSeccionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkSeccionActionPerformed
        sincronizarCheckTodos();
    }//GEN-LAST:event_chkSeccionActionPerformed

    private void chkFormatoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkFormatoActionPerformed
        actualizarResumen();
    }//GEN-LAST:event_chkFormatoActionPerformed

    private void btnElegirCarpetaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnElegirCarpetaActionPerformed
        String extension = chkExcel.isSelected() ? ".xlsx" : ".pdf";
        FileDialog dialogo = new FileDialog(this, "Elegir carpeta y nombre del reporte", FileDialog.SAVE);
        String carpetaActual = txtCarpeta.getText().trim();
        if (!carpetaActual.isBlank()) {
            dialogo.setDirectory(carpetaActual);
        }
        dialogo.setFile(limpiarNombre(txtNombreArchivo.getText()) + extension);
        dialogo.setVisible(true);
        if (dialogo.getDirectory() != null) {
            txtCarpeta.setText(Paths.get(dialogo.getDirectory()).toAbsolutePath().normalize().toString());
            if (dialogo.getFile() != null && !dialogo.getFile().isBlank()) {
                txtNombreArchivo.setText(limpiarNombre(dialogo.getFile()));
            }
            actualizarResumen();
        }
    }//GEN-LAST:event_btnElegirCarpetaActionPerformed

    private void btnExportarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarActionPerformed
        Interfaz.ejecutar(this, this::ejecutarExportacion);
    }//GEN-LAST:event_btnExportarActionPerformed

    private void btnAbrirCarpetaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAbrirCarpetaActionPerformed
        Interfaz.ejecutar(this, () -> {
            Path carpeta = Paths.get(txtCarpeta.getText().trim());
            try {
                Files.createDirectories(carpeta);
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(carpeta.toFile());
                }
            } catch (IOException ex) {
                throw new IllegalStateException("No se pudo abrir la carpeta: " + ex.getMessage(), ex);
            }
        });
    }//GEN-LAST:event_btnAbrirCarpetaActionPerformed

    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverActionPerformed
        if (alVolver != null) {
            alVolver.run();
        }
        dispose();
    }//GEN-LAST:event_btnVolverActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAbrirCarpeta;
    private javax.swing.JButton btnElegirCarpeta;
    private javax.swing.JButton btnExportar;
    private javax.swing.JButton btnVolver;
    private javax.swing.JCheckBox chkColaboradores;
    private javax.swing.JCheckBox chkConteoAreas;
    private javax.swing.JCheckBox chkExcel;
    private javax.swing.JCheckBox chkMovimientos;
    private javax.swing.JCheckBox chkOrganigrama;
    private javax.swing.JCheckBox chkPdf;
    private javax.swing.JCheckBox chkResumen;
    private javax.swing.JCheckBox chkSolicitudes;
    private javax.swing.JCheckBox chkTodos;
    private javax.swing.JLabel lblCarpeta;
    private javax.swing.JLabel lblFormatos;
    private javax.swing.JLabel lblNombre;
    private javax.swing.JLabel lblSecciones;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblVistaPrevia;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlDerecha;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlFormatos;
    private javax.swing.JPanel pnlOpciones;
    private javax.swing.JPanel pnlRuta;
    private javax.swing.JPanel pnlSecciones;
    private javax.swing.JScrollPane scpResumen;
    private javax.swing.JScrollPane scpVistaPrevia;
    private javax.swing.JSplitPane splitDerecha;
    private javax.swing.JSplitPane splitPrincipal;
    private javax.swing.JTable tblVistaPrevia;
    private javax.swing.JTextField txtCarpeta;
    private javax.swing.JTextField txtNombreArchivo;
    private javax.swing.JTextArea txtResumen;
    // End of variables declaration//GEN-END:variables
}
