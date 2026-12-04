/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;

import estructuras.AVLColaboradores;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import patrones.ISistemaRRHH;
import util.Interfaz;

/**
 *
 * @author FERNANDO
 */
public class JFramePrincipal extends javax.swing.JFrame {

    private final ISistemaRRHH servicio;

    public JFramePrincipal(ISistemaRRHH servicio) {
        this.servicio = servicio;
        initComponents();
        Interfaz.preparar(this, tblResumen, txtResumen);
        Interfaz.botonPrimario(btnOrganigrama);
        setSize(1220, 760);
        setLocationRelativeTo(null);
        cargarResumen();
    }

    public final void cargarResumen() {
        lblEstadoBD.setText("BD: " + servicio.getEstadoBaseDatos());
        int[] totalAreas = {0};
        servicio.getOrganigrama().niveles((area, nivel) -> totalAreas[0]++);
        AVLColaboradores avl = servicio.getColaboradores();

        DefaultTableModel modelo = Interfaz.tabla(
                tblResumen,
                "Estructura",
                "Tipo",
                "Registros",
                "Detalle"
        );
        modelo.addRow(new Object[]{
            "Organigrama",
            "Árbol general",
            totalAreas[0],
            "Raíz: " + servicio.getOrganigrama().raiz
        });
        modelo.addRow(new Object[]{
            "Colaboradores",
            "Árbol AVL",
            avl.size(),
            "Altura: " + avl.altura() + ", rotaciones: " + avl.rotaciones()
        });
        modelo.addRow(new Object[]{
            "Movimientos",
            "Pila LIFO",
            servicio.getMovimientos().size(),
            servicio.getMovimientos().estaVacia() ? "Sin registros" : "Cima: " + servicio.getMovimientos().ver()
        });
        modelo.addRow(new Object[]{
            "Solicitudes pendientes",
            "Cola de prioridad",
            servicio.getPendientes().size(),
            servicio.getPendientes().estaVacia()
                    ? "Sin pendientes"
                    : "Frente: SOL-" + servicio.getPendientes().ver().id + " (" + servicio.getPendientes().ver().tipo + ")"
        });
        modelo.addRow(new Object[]{
            "Solicitudes registradas",
            "Lista doble",
            servicio.getSolicitudes().size(),
            "Total en historial"
        });

        StringBuilder sb = new StringBuilder();
        sb.append("Árbol AVL de colaboradores\n");
        sb.append("Registrados: ").append(avl.size()).append('\n');
        sb.append("Altura: ").append(avl.altura()).append('\n');
        sb.append("Rotaciones: ").append(avl.rotaciones()).append('\n');
        sb.append("Balance correcto: ").append(avl.balanceValido() ? "Sí" : "No").append("\n\n");
        sb.append("Módulos disponibles\n");
        sb.append("1. Organigrama: árbol de áreas, ruta desde Empresa y recorridos BFS y Preorden.\n");
        sb.append("2. Áreas: registro de áreas, cambio de estado y eliminación de hojas.\n");
        sb.append("3. Colaboradores: registro, búsqueda y eliminación en AVL, más el esquema del árbol.\n");
        sb.append("4. Movimientos: registro en pila LIFO, consulta de la cima y reversión del último cambio.\n");
        sb.append("5. Solicitudes: cola por prioridad y atención de la solicitud del frente.\n");
        sb.append("6. Reportes: filtros por área y estado, conteos y recorrido del historial.\n");
        sb.append("7. Exportar: descarga de reportes individuales o consolidados en Excel (.xlsx) y PDF.");
        txtResumen.setText(sb.toString());
        txtResumen.setCaretPosition(0);
    }

    private void abrirModulo(JFrame modulo) {
        modulo.setVisible(true);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlEncabezado = new javax.swing.JPanel();
        pnlTitulos = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        pnlEstado = new javax.swing.JPanel();
        lblEstadoBD = new javax.swing.JLabel();
        btnRecargar = new javax.swing.JButton();
        splitPrincipal = new javax.swing.JSplitPane();
        pnlTabla = new javax.swing.JPanel();
        lblResumenTabla = new javax.swing.JLabel();
        scpResumen = new javax.swing.JScrollPane();
        tblResumen = new javax.swing.JTable();
        pnlLateral = new javax.swing.JPanel();
        lblResumenLateral = new javax.swing.JLabel();
        scpGuia = new javax.swing.JScrollPane();
        txtResumen = new javax.swing.JTextArea();
        pnlAcciones = new javax.swing.JPanel();
        btnOrganigrama = new javax.swing.JButton();
        btnAreas = new javax.swing.JButton();
        btnColaboradores = new javax.swing.JButton();
        btnMovimientos = new javax.swing.JButton();
        btnSolicitudes = new javax.swing.JButton();
        btnReportes = new javax.swing.JButton();
        btnExportar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Sistema de RRHH - Panel principal");
        setMinimumSize(new java.awt.Dimension(1040, 660));
        getContentPane().setLayout(new java.awt.BorderLayout(16, 16));

        pnlEncabezado.setBackground(new java.awt.Color(255, 255, 255));
        pnlEncabezado.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(229, 229, 229)), javax.swing.BorderFactory.createEmptyBorder(18, 24, 16, 24)));
        pnlEncabezado.setLayout(new java.awt.BorderLayout(12, 8));

        pnlTitulos.setBackground(new java.awt.Color(255, 255, 255));
        pnlTitulos.setLayout(new java.awt.GridLayout(2, 1, 0, 4));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblTitulo.setText("Sistema de Gestión de RRHH");
        pnlTitulos.add(lblTitulo);

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSubtitulo.setForeground(new java.awt.Color(71, 85, 105));
        lblSubtitulo.setText("Módulos de áreas, colaboradores, movimientos, solicitudes y reportes");
        pnlTitulos.add(lblSubtitulo);

        pnlEncabezado.add(pnlTitulos, java.awt.BorderLayout.CENTER);

        pnlEstado.setBackground(new java.awt.Color(255, 255, 255));
        pnlEstado.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 6));

        lblEstadoBD.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblEstadoBD.setForeground(new java.awt.Color(29, 78, 216));
        lblEstadoBD.setText("BD: sin estado");
        pnlEstado.add(lblEstadoBD);

        btnRecargar.setText("Restablecer conexión");
        btnRecargar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRecargarActionPerformed(evt);
            }
        });
        pnlEstado.add(btnRecargar);

        pnlEncabezado.add(pnlEstado, java.awt.BorderLayout.EAST);

        getContentPane().add(pnlEncabezado, java.awt.BorderLayout.NORTH);

        splitPrincipal.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        splitPrincipal.setDividerLocation(740);
        splitPrincipal.setResizeWeight(0.65);

        pnlTabla.setBackground(new java.awt.Color(255, 255, 255));
        pnlTabla.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 4, 12));
        pnlTabla.setLayout(new java.awt.BorderLayout(0, 8));

        lblResumenTabla.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblResumenTabla.setForeground(new java.awt.Color(15, 23, 42));
        lblResumenTabla.setText("Estructuras en memoria");
        pnlTabla.add(lblResumenTabla, java.awt.BorderLayout.NORTH);

        tblResumen.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Estructura", "Tipo", "Registros", "Detalle"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scpResumen.setViewportView(tblResumen);

        pnlTabla.add(scpResumen, java.awt.BorderLayout.CENTER);

        splitPrincipal.setLeftComponent(pnlTabla);

        pnlLateral.setBackground(new java.awt.Color(255, 255, 255));
        pnlLateral.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 12, 4, 0));
        pnlLateral.setLayout(new java.awt.BorderLayout(0, 8));

        lblResumenLateral.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblResumenLateral.setForeground(new java.awt.Color(15, 23, 42));
        lblResumenLateral.setText("Estado del AVL y guía");
        pnlLateral.add(lblResumenLateral, java.awt.BorderLayout.NORTH);

        txtResumen.setColumns(24);
        txtResumen.setRows(12);
        scpGuia.setViewportView(txtResumen);

        pnlLateral.add(scpGuia, java.awt.BorderLayout.CENTER);

        splitPrincipal.setRightComponent(pnlLateral);

        getContentPane().add(splitPrincipal, java.awt.BorderLayout.CENTER);

        pnlAcciones.setBackground(new java.awt.Color(248, 250, 252));
        pnlAcciones.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, new java.awt.Color(229, 229, 229)), javax.swing.BorderFactory.createEmptyBorder(14, 24, 14, 24)));
        pnlAcciones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 4));

        btnOrganigrama.setText("Organigrama");
        btnOrganigrama.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOrganigramaActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnOrganigrama);

        btnAreas.setText("Áreas");
        btnAreas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAreasActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnAreas);

        btnColaboradores.setText("Colaboradores");
        btnColaboradores.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnColaboradoresActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnColaboradores);

        btnMovimientos.setText("Movimientos");
        btnMovimientos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMovimientosActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnMovimientos);

        btnSolicitudes.setText("Solicitudes");
        btnSolicitudes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSolicitudesActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnSolicitudes);

        btnReportes.setText("Reportes");
        btnReportes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReportesActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnReportes);

        btnExportar.setText("Exportar");
        btnExportar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportarActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnExportar);

        getContentPane().add(pnlAcciones, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnRecargarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRecargarActionPerformed
        Interfaz.ejecutar(this, () -> {
            servicio.recargarDesdeBaseDatos();
            cargarResumen();
            JOptionPane.showMessageDialog(this, "Conexión con la base de datos restablecida.", "Conexión", JOptionPane.INFORMATION_MESSAGE);
        });
    }//GEN-LAST:event_btnRecargarActionPerformed

    private void btnOrganigramaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOrganigramaActionPerformed
        abrirModulo(new JFrameOrganigrama(servicio, this::cargarResumen));
    }//GEN-LAST:event_btnOrganigramaActionPerformed

    private void btnAreasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAreasActionPerformed
        abrirModulo(new JFrameArea(servicio, this::cargarResumen));
    }//GEN-LAST:event_btnAreasActionPerformed

    private void btnColaboradoresActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnColaboradoresActionPerformed
        abrirModulo(new JFrameColaborador(servicio, this::cargarResumen));
    }//GEN-LAST:event_btnColaboradoresActionPerformed

    private void btnMovimientosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMovimientosActionPerformed
        abrirModulo(new JFrameMovimientos(servicio, this::cargarResumen));
    }//GEN-LAST:event_btnMovimientosActionPerformed

    private void btnSolicitudesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSolicitudesActionPerformed
        abrirModulo(new JFrameSolicitudesRRHH(servicio, this::cargarResumen));
    }//GEN-LAST:event_btnSolicitudesActionPerformed

    private void btnReportesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReportesActionPerformed
        abrirModulo(new JFrameReportesRRHH(servicio, this::cargarResumen));
    }//GEN-LAST:event_btnReportesActionPerformed

    private void btnExportarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarActionPerformed
        abrirModulo(new JFrameExportarReportes(servicio, this::cargarResumen));
    }//GEN-LAST:event_btnExportarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAreas;
    private javax.swing.JButton btnColaboradores;
    private javax.swing.JButton btnExportar;
    private javax.swing.JButton btnMovimientos;
    private javax.swing.JButton btnOrganigrama;
    private javax.swing.JButton btnRecargar;
    private javax.swing.JButton btnReportes;
    private javax.swing.JButton btnSolicitudes;
    private javax.swing.JLabel lblEstadoBD;
    private javax.swing.JLabel lblResumenLateral;
    private javax.swing.JLabel lblResumenTabla;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlEstado;
    private javax.swing.JPanel pnlLateral;
    private javax.swing.JPanel pnlTabla;
    private javax.swing.JPanel pnlTitulos;
    private javax.swing.JScrollPane scpGuia;
    private javax.swing.JScrollPane scpResumen;
    private javax.swing.JSplitPane splitPrincipal;
    private javax.swing.JTable tblResumen;
    private javax.swing.JTextArea txtResumen;
    // End of variables declaration//GEN-END:variables
}
