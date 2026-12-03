/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;

import javax.swing.table.DefaultTableModel;
import modelo.Movimiento;
import patrones.ISistemaRRHH;
import util.Catalogos;
import util.Interfaz;

/**
 *
 * @author FERNANDO
 */
public class JFrameMovimientos extends javax.swing.JFrame {

    private final ISistemaRRHH servicio;
    private final Runnable alVolver;

    public JFrameMovimientos(ISistemaRRHH servicio) {
        this(servicio, null);
    }

    public JFrameMovimientos(ISistemaRRHH servicio, Runnable alVolver) {
        this.servicio = servicio;
        this.alVolver = alVolver;
        initComponents();
        Interfaz.preparar(this, tblMovimientos, txtDetalle);
        Interfaz.botonPrimario(btnRegistrar);
        Interfaz.opciones(cmbTipo, Catalogos.MOVIMIENTOS);
        Interfaz.opciones(cmbPuestoNuevo, Catalogos.PUESTOS);
        tblMovimientos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarSeleccion();
            }
        });
        setSize(1220, 760);
        setLocationRelativeTo(null);
        cargarDatos();
    }

    public final void cargarDatos() {
        Interfaz.areas(cmbAreaDestino, servicio);
        DefaultTableModel modelo = Interfaz.tabla(
                tblMovimientos,
                "Posición",
                "ID",
                "Colaborador",
                "Tipo",
                "Área destino",
                "Puesto nuevo",
                "Fecha",
                "Estado"
        );
        int[] indice = {0};
        servicio.getMovimientos().recorrer(m -> {
            String posicion = indice[0] == 0 ? "CIMA" : String.valueOf(indice[0] + 1);
            modelo.addRow(new Object[]{
                posicion,
                "MOV-" + m.id,
                m.colaborador.toString(),
                m.tipo,
                m.areaNueva == null ? "-" : m.areaNueva.toString(),
                m.puestoNuevo == null ? "-" : m.puestoNuevo,
                Interfaz.formatoFecha(m.fecha),
                m.revertido ? "REVERTIDO" : "VIGENTE"
            });
            indice[0]++;
        });
        if (tblMovimientos.getRowCount() > 0) {
            tblMovimientos.setRowSelectionInterval(0, 0);
            mostrarSeleccion();
        } else {
            txtDetalle.setText("La pila de movimientos está vacía.");
        }
    }

    private void mostrarSeleccion() {
        int fila = tblMovimientos.getSelectedRow();
        if (fila < 0) {
            return;
        }
        String textoId = String.valueOf(tblMovimientos.getValueAt(fila, 1)).replace("MOV-", "");
        try {
            int id = Integer.parseInt(textoId);
            Movimiento m = servicio.buscarMovimiento(id);
            txtDetalle.setText(Interfaz.describir(m));
            txtDetalle.setCaretPosition(0);
        } catch (NumberFormatException ex) {
            txtDetalle.setText("No se pudo leer el identificador del movimiento.");
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlSuperior = new javax.swing.JPanel();
        pnlEncabezado = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        pnlFormulario = new javax.swing.JPanel();
        lblCodigo = new javax.swing.JLabel();
        txtCodigo = new javax.swing.JTextField();
        lblTipo = new javax.swing.JLabel();
        cmbTipo = new javax.swing.JComboBox<>();
        lblAreaDestino = new javax.swing.JLabel();
        cmbAreaDestino = new javax.swing.JComboBox<>();
        lblPuestoNuevo = new javax.swing.JLabel();
        cmbPuestoNuevo = new javax.swing.JComboBox<>();
        splitContenido = new javax.swing.JSplitPane();
        scpMovimientos = new javax.swing.JScrollPane();
        tblMovimientos = new javax.swing.JTable();
        scpDetalle = new javax.swing.JScrollPane();
        txtDetalle = new javax.swing.JTextArea();
        pnlAcciones = new javax.swing.JPanel();
        btnRegistrar = new javax.swing.JButton();
        btnVerCima = new javax.swing.JButton();
        btnRevertir = new javax.swing.JButton();
        btnVolver = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Movimientos (Pila LIFO)");
        setMinimumSize(new java.awt.Dimension(1040, 660));
        getContentPane().setLayout(new java.awt.BorderLayout(12, 12));

        pnlSuperior.setBackground(new java.awt.Color(255, 255, 255));
        pnlSuperior.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(229, 229, 229)), javax.swing.BorderFactory.createEmptyBorder(16, 24, 16, 24)));
        pnlSuperior.setLayout(new java.awt.BorderLayout(0, 14));

        pnlEncabezado.setBackground(new java.awt.Color(255, 255, 255));
        pnlEncabezado.setLayout(new java.awt.GridLayout(2, 1, 0, 2));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 20));
        lblTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblTitulo.setText("Movimientos de Personal");
        pnlEncabezado.add(lblTitulo);

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblSubtitulo.setForeground(new java.awt.Color(71, 85, 105));
        lblSubtitulo.setText("Registro de cambios en pila LIFO, consulta de la cima y reversión del último movimiento");
        pnlEncabezado.add(lblSubtitulo);

        pnlSuperior.add(pnlEncabezado, java.awt.BorderLayout.NORTH);

        pnlFormulario.setBackground(new java.awt.Color(248, 250, 252));
        pnlFormulario.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(229, 229, 229)), javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        pnlFormulario.setLayout(new java.awt.GridLayout(2, 4, 12, 10));

        lblCodigo.setText("Código colaborador (COL-0001)");
        pnlFormulario.add(lblCodigo);

        txtCodigo.setColumns(12);
        pnlFormulario.add(txtCodigo);

        lblTipo.setText("Tipo de movimiento");
        pnlFormulario.add(lblTipo);
        pnlFormulario.add(cmbTipo);

        lblAreaDestino.setText("Área destino");
        pnlFormulario.add(lblAreaDestino);
        pnlFormulario.add(cmbAreaDestino);

        lblPuestoNuevo.setText("Puesto nuevo");
        pnlFormulario.add(lblPuestoNuevo);
        pnlFormulario.add(cmbPuestoNuevo);

        pnlSuperior.add(pnlFormulario, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlSuperior, java.awt.BorderLayout.NORTH);

        splitContenido.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        splitContenido.setDividerLocation(800);
        splitContenido.setResizeWeight(0.68);

        tblMovimientos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Posición", "ID", "Colaborador", "Tipo", "Área destino", "Puesto nuevo", "Fecha", "Estado"
            }
        ));
        scpMovimientos.setViewportView(tblMovimientos);

        splitContenido.setLeftComponent(scpMovimientos);

        txtDetalle.setColumns(24);
        txtDetalle.setRows(10);
        scpDetalle.setViewportView(txtDetalle);

        splitContenido.setRightComponent(scpDetalle);

        getContentPane().add(splitContenido, java.awt.BorderLayout.CENTER);

        pnlAcciones.setBackground(new java.awt.Color(248, 250, 252));
        pnlAcciones.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, new java.awt.Color(229, 229, 229)), javax.swing.BorderFactory.createEmptyBorder(12, 24, 12, 24)));
        pnlAcciones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 4));

        btnRegistrar.setText("Registrar movimiento");
        btnRegistrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnRegistrar);

        btnVerCima.setText("Ver cima");
        btnVerCima.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVerCimaActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnVerCima);

        btnRevertir.setText("Revertir último");
        btnRevertir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRevertirActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnRevertir);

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

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
        Interfaz.ejecutar(this, () -> {
            Movimiento creado = servicio.registrarMovimiento(
                    txtCodigo.getText(),
                    Interfaz.seleccionado(cmbTipo),
                    Interfaz.codigo(cmbAreaDestino),
                    Interfaz.seleccionado(cmbPuestoNuevo)
            );
            cargarDatos();
            txtDetalle.setText(Interfaz.describir(creado));
            txtDetalle.setCaretPosition(0);
        });
    }//GEN-LAST:event_btnRegistrarActionPerformed

    private void btnVerCimaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVerCimaActionPerformed
        Interfaz.ejecutar(this, () -> {
            Movimiento cima = servicio.getMovimientos().ver();
            if (tblMovimientos.getRowCount() > 0) {
                tblMovimientos.setRowSelectionInterval(0, 0);
            }
            txtDetalle.setText("Cima de la pila\n\n" + Interfaz.describir(cima));
            txtDetalle.setCaretPosition(0);
        });
    }//GEN-LAST:event_btnVerCimaActionPerformed

    private void btnRevertirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRevertirActionPerformed
        Interfaz.ejecutar(this, () -> {
            Movimiento cima = servicio.getMovimientos().ver();
            if (Interfaz.confirmar(this, "¿Revertir el último movimiento (" + cima + ")?")) {
                Movimiento revertido = servicio.revertirUltimo();
                cargarDatos();
                txtDetalle.setText("Movimiento revertido\n\n" + Interfaz.describir(revertido));
                txtDetalle.setCaretPosition(0);
            }
        });
    }//GEN-LAST:event_btnRevertirActionPerformed

    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverActionPerformed
        if (alVolver != null) {
            alVolver.run();
        }
        dispose();
    }//GEN-LAST:event_btnVolverActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JButton btnRevertir;
    private javax.swing.JButton btnVerCima;
    private javax.swing.JButton btnVolver;
    private javax.swing.JComboBox<String> cmbAreaDestino;
    private javax.swing.JComboBox<String> cmbPuestoNuevo;
    private javax.swing.JComboBox<String> cmbTipo;
    private javax.swing.JLabel lblAreaDestino;
    private javax.swing.JLabel lblCodigo;
    private javax.swing.JLabel lblPuestoNuevo;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTipo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlFormulario;
    private javax.swing.JPanel pnlSuperior;
    private javax.swing.JScrollPane scpDetalle;
    private javax.swing.JScrollPane scpMovimientos;
    private javax.swing.JSplitPane splitContenido;
    private javax.swing.JTable tblMovimientos;
    private javax.swing.JTextField txtCodigo;
    private javax.swing.JTextArea txtDetalle;
    // End of variables declaration//GEN-END:variables
}
