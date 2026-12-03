/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;

import estructuras.AVLColaboradores;
import java.time.LocalDate;
import javax.swing.table.DefaultTableModel;
import modelo.Colaborador;
import patrones.ISistemaRRHH;
import util.Catalogos;
import util.Interfaz;

/**
 *
 * @author FERNANDO
 */
public class JFrameColaborador extends javax.swing.JFrame {

    private final ISistemaRRHH servicio;
    private final Runnable alVolver;

    public JFrameColaborador(ISistemaRRHH servicio) {
        this(servicio, null);
    }

    public JFrameColaborador(ISistemaRRHH servicio, Runnable alVolver) {
        this.servicio = servicio;
        this.alVolver = alVolver;
        initComponents();
        Interfaz.preparar(this, tblColaboradores, txtDetalle);
        Interfaz.botonPrimario(btnRegistrar);
        Interfaz.opciones(cmbPuesto, Catalogos.PUESTOS);
        txtFecha.setText(LocalDate.now().toString());
        tblColaboradores.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarSeleccion();
            }
        });
        setSize(1220, 760);
        setLocationRelativeTo(null);
        cargarDatos();
    }

    public final void cargarDatos() {
        Interfaz.areas(cmbArea, servicio);
        DefaultTableModel modelo = Interfaz.tabla(
                tblColaboradores,
                "Código",
                "DNI",
                "Colaborador",
                "Puesto",
                "Área",
                "Ingreso",
                "Estado"
        );
        servicio.getColaboradores().inorden(c -> modelo.addRow(Interfaz.fila(c)));
        if (tblColaboradores.getRowCount() > 0) {
            tblColaboradores.setRowSelectionInterval(0, 0);
            mostrarSeleccion();
        } else {
            mostrarEsquemaAVL();
        }
    }

    private String codigoObjetivo() {
        String escrito = txtCodigo.getText().trim();
        if (!escrito.isEmpty()) {
            return escrito;
        }
        int fila = tblColaboradores.getSelectedRow();
        return fila >= 0 ? String.valueOf(tblColaboradores.getValueAt(fila, 0)) : "";
    }

    private void mostrarSeleccion() {
        int fila = tblColaboradores.getSelectedRow();
        if (fila < 0) {
            return;
        }
        String codigo = String.valueOf(tblColaboradores.getValueAt(fila, 0));
        Colaborador c = servicio.buscarColaborador(codigo);
        if (c != null) {
            mostrarColaborador(c);
        }
    }

    private void mostrarColaborador(Colaborador c) {
        StringBuilder sb = new StringBuilder();
        sb.append("Datos del colaborador\n");
        sb.append("Código: ").append(c.codigo).append('\n');
        sb.append("DNI: ").append(c.documento).append('\n');
        sb.append("Nombres: ").append(c.nombres).append('\n');
        sb.append("Apellidos: ").append(c.apellidos).append('\n');
        sb.append("Puesto: ").append(c.puesto).append('\n');
        sb.append("Área: ").append(c.area == null ? "-" : c.area).append('\n');
        sb.append("Ruta del área: ").append(c.area == null ? "-" : servicio.getOrganigrama().ruta(c.area)).append('\n');
        sb.append("Fecha de ingreso: ").append(c.ingreso == null ? "-" : c.ingreso).append('\n');
        sb.append("Estado: ").append(c.activo ? "ACTIVO" : "INACTIVO").append('\n');
        sb.append("Movimientos en historial: ").append(c.historial.size());
        txtDetalle.setText(sb.toString());
        txtDetalle.setCaretPosition(0);
    }

    public final void mostrarEsquemaAVL() {
        AVLColaboradores avl = servicio.getColaboradores();
        StringBuilder sb = new StringBuilder();
        sb.append("Esquema del árbol AVL\n");
        sb.append("Total: ").append(avl.size()).append('\n');
        sb.append("Altura: ").append(avl.altura()).append('\n');
        sb.append("Rotaciones: ").append(avl.rotaciones()).append('\n');
        sb.append("Balance correcto: ").append(avl.balanceValido() ? "Sí" : "No").append("\n\n");
        String esquema = avl.esquema();
        sb.append(esquema.isEmpty() ? "El árbol está vacío." : esquema);
        txtDetalle.setText(sb.toString());
        txtDetalle.setCaretPosition(0);
    }

    private void seleccionarEnTabla(String codigo) {
        for (int i = 0; i < tblColaboradores.getRowCount(); i++) {
            if (codigo.equals(String.valueOf(tblColaboradores.getValueAt(i, 0)))) {
                tblColaboradores.setRowSelectionInterval(i, i);
                tblColaboradores.scrollRectToVisible(tblColaboradores.getCellRect(i, 0, true));
                return;
            }
        }
    }

    private void limpiarFormulario() {
        txtCodigo.setText("");
        txtDocumento.setText("");
        txtNombres.setText("");
        txtApellidos.setText("");
        txtFecha.setText(LocalDate.now().toString());
        if (cmbPuesto.getItemCount() > 0) {
            cmbPuesto.setSelectedIndex(0);
        }
        if (cmbArea.getItemCount() > 0) {
            cmbArea.setSelectedIndex(0);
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
        lblDocumento = new javax.swing.JLabel();
        txtDocumento = new javax.swing.JTextField();
        lblNombres = new javax.swing.JLabel();
        txtNombres = new javax.swing.JTextField();
        lblApellidos = new javax.swing.JLabel();
        txtApellidos = new javax.swing.JTextField();
        lblPuesto = new javax.swing.JLabel();
        cmbPuesto = new javax.swing.JComboBox<>();
        lblArea = new javax.swing.JLabel();
        cmbArea = new javax.swing.JComboBox<>();
        lblFecha = new javax.swing.JLabel();
        txtFecha = new javax.swing.JTextField();
        splitContenido = new javax.swing.JSplitPane();
        scpColaboradores = new javax.swing.JScrollPane();
        tblColaboradores = new javax.swing.JTable();
        scpDetalle = new javax.swing.JScrollPane();
        txtDetalle = new javax.swing.JTextArea();
        pnlAcciones = new javax.swing.JPanel();
        btnRegistrar = new javax.swing.JButton();
        btnBuscar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnEsquema = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnVolver = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Colaboradores (AVL)");
        setMinimumSize(new java.awt.Dimension(1040, 660));
        getContentPane().setLayout(new java.awt.BorderLayout(12, 12));

        pnlSuperior.setBackground(new java.awt.Color(255, 255, 255));
        pnlSuperior.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(229, 229, 229)), javax.swing.BorderFactory.createEmptyBorder(16, 24, 16, 24)));
        pnlSuperior.setLayout(new java.awt.BorderLayout(0, 14));

        pnlEncabezado.setBackground(new java.awt.Color(255, 255, 255));
        pnlEncabezado.setLayout(new java.awt.GridLayout(2, 1, 0, 2));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 20));
        lblTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblTitulo.setText("Colaboradores");
        pnlEncabezado.add(lblTitulo);

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblSubtitulo.setForeground(new java.awt.Color(71, 85, 105));
        lblSubtitulo.setText("Registro, búsqueda y eliminación de colaboradores en el árbol AVL");
        pnlEncabezado.add(lblSubtitulo);

        pnlSuperior.add(pnlEncabezado, java.awt.BorderLayout.NORTH);

        pnlFormulario.setBackground(new java.awt.Color(248, 250, 252));
        pnlFormulario.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(229, 229, 229)), javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        pnlFormulario.setLayout(new java.awt.GridLayout(0, 8, 10, 10));

        lblCodigo.setText("Código (COL-0001)");
        pnlFormulario.add(lblCodigo);

        txtCodigo.setColumns(10);
        pnlFormulario.add(txtCodigo);

        lblDocumento.setText("DNI (8 dígitos)");
        pnlFormulario.add(lblDocumento);

        txtDocumento.setColumns(10);
        pnlFormulario.add(txtDocumento);

        lblNombres.setText("Nombres");
        pnlFormulario.add(lblNombres);

        txtNombres.setColumns(12);
        pnlFormulario.add(txtNombres);

        lblApellidos.setText("Apellidos");
        pnlFormulario.add(lblApellidos);

        txtApellidos.setColumns(12);
        pnlFormulario.add(txtApellidos);

        lblPuesto.setText("Puesto");
        pnlFormulario.add(lblPuesto);
        pnlFormulario.add(cmbPuesto);

        lblArea.setText("Área");
        pnlFormulario.add(lblArea);
        pnlFormulario.add(cmbArea);

        lblFecha.setText("Ingreso (AAAA-MM-DD)");
        pnlFormulario.add(lblFecha);

        txtFecha.setColumns(10);
        pnlFormulario.add(txtFecha);

        pnlSuperior.add(pnlFormulario, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlSuperior, java.awt.BorderLayout.NORTH);

        splitContenido.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        splitContenido.setDividerLocation(800);
        splitContenido.setResizeWeight(0.68);

        tblColaboradores.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Código", "DNI", "Colaborador", "Puesto", "Área", "Ingreso", "Estado"
            }
        ));
        scpColaboradores.setViewportView(tblColaboradores);

        splitContenido.setLeftComponent(scpColaboradores);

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

        btnBuscar.setText("Buscar AVL");
        btnBuscar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnBuscar);

        btnEliminar.setText("Eliminar");
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnEliminar);

        btnEsquema.setText("Ver esquema AVL");
        btnEsquema.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEsquemaActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnEsquema);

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
            Colaborador creado = servicio.registrarColaborador(
                    txtCodigo.getText(),
                    txtDocumento.getText(),
                    txtNombres.getText(),
                    txtApellidos.getText(),
                    Interfaz.seleccionado(cmbPuesto),
                    Interfaz.codigo(cmbArea),
                    txtFecha.getText()
            );
            cargarDatos();
            seleccionarEnTabla(creado.codigo);
            limpiarFormulario();
        });
    }//GEN-LAST:event_btnRegistrarActionPerformed

    private void btnBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarActionPerformed
        Interfaz.ejecutar(this, () -> {
            String codigo = Catalogos.codigo(codigoObjetivo(), "COL");
            Colaborador c = servicio.buscarColaborador(codigo);
            if (c == null) {
                throw new IllegalArgumentException("No se encontró el colaborador " + codigo + " en el AVL.");
            }
            seleccionarEnTabla(c.codigo);
            mostrarColaborador(c);
        });
    }//GEN-LAST:event_btnBuscarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        Interfaz.ejecutar(this, () -> {
            String codigo = codigoObjetivo();
            if (Interfaz.confirmar(this, "¿Eliminar al colaborador " + codigo + "?")) {
                servicio.eliminarColaborador(codigo);
                cargarDatos();
            }
        });
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnEsquemaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEsquemaActionPerformed
        mostrarEsquemaAVL();
    }//GEN-LAST:event_btnEsquemaActionPerformed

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
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnEsquema;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JButton btnVolver;
    private javax.swing.JComboBox<String> cmbArea;
    private javax.swing.JComboBox<String> cmbPuesto;
    private javax.swing.JLabel lblApellidos;
    private javax.swing.JLabel lblArea;
    private javax.swing.JLabel lblCodigo;
    private javax.swing.JLabel lblDocumento;
    private javax.swing.JLabel lblFecha;
    private javax.swing.JLabel lblNombres;
    private javax.swing.JLabel lblPuesto;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlFormulario;
    private javax.swing.JPanel pnlSuperior;
    private javax.swing.JScrollPane scpColaboradores;
    private javax.swing.JScrollPane scpDetalle;
    private javax.swing.JSplitPane splitContenido;
    private javax.swing.JTable tblColaboradores;
    private javax.swing.JTextField txtApellidos;
    private javax.swing.JTextField txtCodigo;
    private javax.swing.JTextArea txtDetalle;
    private javax.swing.JTextField txtDocumento;
    private javax.swing.JTextField txtFecha;
    private javax.swing.JTextField txtNombres;
    // End of variables declaration//GEN-END:variables
}
