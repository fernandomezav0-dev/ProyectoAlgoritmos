/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;

import javax.swing.table.DefaultTableModel;
import modelo.AreaOrganizacional;
import patrones.ISistemaRRHH;
import util.Catalogos;
import util.Interfaz;

/**
 *
 * @author FERNANDO
 */
public class JFrameArea extends javax.swing.JFrame {

    private final ISistemaRRHH servicio;
    private final Runnable alVolver;

    public JFrameArea(ISistemaRRHH servicio) {
        this(servicio, null);
    }

    public JFrameArea(ISistemaRRHH servicio, Runnable alVolver) {
        this.servicio = servicio;
        this.alVolver = alVolver;
        initComponents();
        Interfaz.preparar(this, tblAreas, txtDetalle);
        Interfaz.botonPrimario(btnRegistrar);
        Interfaz.opciones(cmbTipo, Catalogos.TIPOS_AREA);
        tblAreas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarSeleccion();
            }
        });
        setSize(1220, 760);
        setLocationRelativeTo(null);
        cargarDatos();
    }

    public final void cargarDatos() {
        Interfaz.areas(cmbPadre, servicio);
        DefaultTableModel modelo = Interfaz.tabla(
                tblAreas,
                "Nivel",
                "Código",
                "Nombre",
                "Tipo",
                "Responsable",
                "Padre",
                "Hijas",
                "Activos",
                "Estado"
        );
        servicio.getOrganigrama().niveles((area, nivel) -> modelo.addRow(new Object[]{
            nivel,
            area.codigo,
            area.nombre,
            area.tipo,
            area.responsable,
            area.padre == null ? "-" : area.padre.codigo,
            area.hijos.size(),
            servicio.cantidadActivos(area),
            area.activa ? "ACTIVA" : "INACTIVA"
        }));
        if (tblAreas.getRowCount() > 0) {
            tblAreas.setRowSelectionInterval(0, 0);
            mostrarSeleccion();
        } else {
            txtDetalle.setText("No hay áreas registradas.");
        }
    }

    private String codigoSeleccionado() {
        int fila = tblAreas.getSelectedRow();
        if (fila >= 0) {
            Object valor = tblAreas.getValueAt(fila, 1);
            if (valor != null) {
                return valor.toString();
            }
        }
        return txtCodigo.getText().trim();
    }

    private void mostrarSeleccion() {
        int fila = tblAreas.getSelectedRow();
        if (fila < 0) {
            return;
        }
        String codigo = String.valueOf(tblAreas.getValueAt(fila, 1));
        AreaOrganizacional area = servicio.buscarArea(codigo);
        if (area == null) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Detalle del área\n");
        sb.append("Código: ").append(area.codigo).append('\n');
        sb.append("Nombre: ").append(area.nombre).append('\n');
        sb.append("Tipo: ").append(area.tipo).append('\n');
        sb.append("Responsable: ").append(area.responsable).append('\n');
        sb.append("Estado: ").append(area.activa ? "ACTIVA" : "INACTIVA").append('\n');
        sb.append("Área padre: ").append(area.padre == null ? "Ninguno (raíz)" : area.padre).append('\n');
        sb.append("Subáreas: ").append(area.hijos.size()).append('\n');
        sb.append("Colaboradores activos: ").append(servicio.cantidadActivos(area)).append('\n');
        sb.append("Ruta: ").append(servicio.getOrganigrama().ruta(area));
        txtDetalle.setText(sb.toString());
        txtDetalle.setCaretPosition(0);
    }

    private void limpiarFormulario() {
        txtCodigo.setText("");
        txtNombre.setText("");
        txtResponsable.setText("");
        if (cmbTipo.getItemCount() > 0) {
            cmbTipo.setSelectedIndex(0);
        }
        if (cmbPadre.getItemCount() > 0) {
            cmbPadre.setSelectedIndex(0);
        }
        txtCodigo.requestFocusInWindow();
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
        lblNombre = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        lblTipo = new javax.swing.JLabel();
        cmbTipo = new javax.swing.JComboBox<>();
        lblResponsable = new javax.swing.JLabel();
        txtResponsable = new javax.swing.JTextField();
        lblPadre = new javax.swing.JLabel();
        cmbPadre = new javax.swing.JComboBox<>();
        splitContenido = new javax.swing.JSplitPane();
        scpAreas = new javax.swing.JScrollPane();
        tblAreas = new javax.swing.JTable();
        scpDetalle = new javax.swing.JScrollPane();
        txtDetalle = new javax.swing.JTextArea();
        pnlAcciones = new javax.swing.JPanel();
        btnRegistrar = new javax.swing.JButton();
        btnEstado = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnVolver = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Áreas de la empresa");
        setMinimumSize(new java.awt.Dimension(1040, 660));
        getContentPane().setLayout(new java.awt.BorderLayout(12, 12));

        pnlSuperior.setBackground(new java.awt.Color(255, 255, 255));
        pnlSuperior.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(229, 229, 229)), javax.swing.BorderFactory.createEmptyBorder(16, 24, 16, 24)));
        pnlSuperior.setLayout(new java.awt.BorderLayout(0, 14));

        pnlEncabezado.setBackground(new java.awt.Color(255, 255, 255));
        pnlEncabezado.setLayout(new java.awt.GridLayout(2, 1, 0, 2));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 20));
        lblTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblTitulo.setText("Áreas de la empresa");
        pnlEncabezado.add(lblTitulo);

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblSubtitulo.setForeground(new java.awt.Color(71, 85, 105));
        lblSubtitulo.setText("Registra áreas nuevas, cambia su estado o elimina áreas sin subáreas");
        pnlEncabezado.add(lblSubtitulo);

        pnlSuperior.add(pnlEncabezado, java.awt.BorderLayout.NORTH);

        pnlFormulario.setBackground(new java.awt.Color(248, 250, 252));
        pnlFormulario.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(229, 229, 229)), javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        pnlFormulario.setLayout(new java.awt.GridLayout(0, 6, 12, 10));

        lblCodigo.setText("Código (AREA-0001)");
        pnlFormulario.add(lblCodigo);

        txtCodigo.setColumns(12);
        pnlFormulario.add(txtCodigo);

        lblNombre.setText("Nombre del área");
        pnlFormulario.add(lblNombre);

        txtNombre.setColumns(16);
        pnlFormulario.add(txtNombre);

        lblTipo.setText("Tipo");
        pnlFormulario.add(lblTipo);
        pnlFormulario.add(cmbTipo);

        lblResponsable.setText("Responsable");
        pnlFormulario.add(lblResponsable);

        txtResponsable.setColumns(16);
        pnlFormulario.add(txtResponsable);

        lblPadre.setText("Área padre");
        pnlFormulario.add(lblPadre);
        pnlFormulario.add(cmbPadre);

        pnlSuperior.add(pnlFormulario, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlSuperior, java.awt.BorderLayout.NORTH);

        splitContenido.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        splitContenido.setDividerLocation(820);
        splitContenido.setResizeWeight(0.7);

        tblAreas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Nivel", "Código", "Nombre", "Tipo", "Responsable", "Padre", "Hijas", "Activos", "Estado"
            }
        ));
        scpAreas.setViewportView(tblAreas);

        splitContenido.setLeftComponent(scpAreas);

        txtDetalle.setColumns(24);
        txtDetalle.setRows(10);
        scpDetalle.setViewportView(txtDetalle);

        splitContenido.setRightComponent(scpDetalle);

        getContentPane().add(splitContenido, java.awt.BorderLayout.CENTER);

        pnlAcciones.setBackground(new java.awt.Color(248, 250, 252));
        pnlAcciones.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, new java.awt.Color(229, 229, 229)), javax.swing.BorderFactory.createEmptyBorder(12, 24, 12, 24)));
        pnlAcciones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 4));

        btnRegistrar.setText("Registrar");
        btnRegistrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnRegistrar);

        btnEstado.setText("Activar / Inactivar");
        btnEstado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEstadoActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnEstado);

        btnEliminar.setText("Eliminar hoja");
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnEliminar);

        btnLimpiar.setText("Limpiar");
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnLimpiar);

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
            servicio.registrarArea(
                    txtCodigo.getText(),
                    txtNombre.getText(),
                    Interfaz.seleccionado(cmbTipo),
                    txtResponsable.getText(),
                    Interfaz.codigo(cmbPadre),
                    true
            );
            cargarDatos();
            limpiarFormulario();
        });
    }//GEN-LAST:event_btnRegistrarActionPerformed

    private void btnEstadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEstadoActionPerformed
        Interfaz.ejecutar(this, () -> {
            String codigo = codigoSeleccionado();
            servicio.cambiarEstadoArea(codigo);
            cargarDatos();
        });
    }//GEN-LAST:event_btnEstadoActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        Interfaz.ejecutar(this, () -> {
            String codigo = codigoSeleccionado();
            if (Interfaz.confirmar(this, "¿Eliminar el área hoja " + codigo + "?")) {
                servicio.eliminarArea(codigo);
                cargarDatos();
            }
        });
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiarFormulario();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverActionPerformed
        if (alVolver != null) {
            alVolver.run();
        }
        dispose();
    }//GEN-LAST:event_btnVolverActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnEstado;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JButton btnVolver;
    private javax.swing.JComboBox<String> cmbPadre;
    private javax.swing.JComboBox<String> cmbTipo;
    private javax.swing.JLabel lblCodigo;
    private javax.swing.JLabel lblNombre;
    private javax.swing.JLabel lblPadre;
    private javax.swing.JLabel lblResponsable;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTipo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlFormulario;
    private javax.swing.JPanel pnlSuperior;
    private javax.swing.JScrollPane scpAreas;
    private javax.swing.JScrollPane scpDetalle;
    private javax.swing.JSplitPane splitContenido;
    private javax.swing.JTable tblAreas;
    private javax.swing.JTextField txtCodigo;
    private javax.swing.JTextArea txtDetalle;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtResponsable;
    // End of variables declaration//GEN-END:variables
}
