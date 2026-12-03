/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;

import javax.swing.table.DefaultTableModel;
import modelo.SolicitudRRHH;
import patrones.ISistemaRRHH;
import util.Catalogos;
import util.Interfaz;

/**
 *
 * @author FERNANDO
 */
public class JFrameSolicitudesRRHH extends javax.swing.JFrame {

    private final ISistemaRRHH servicio;
    private final Runnable alVolver;
    private boolean soloPendientes = true;

    public JFrameSolicitudesRRHH(ISistemaRRHH servicio) {
        this(servicio, null);
    }

    public JFrameSolicitudesRRHH(ISistemaRRHH servicio, Runnable alVolver) {
        this.servicio = servicio;
        this.alVolver = alVolver;
        initComponents();
        Interfaz.preparar(this, tblSolicitudes, txtDetalle);
        Interfaz.botonPrimario(btnRegistrar);
        Interfaz.opciones(cmbTipo, Catalogos.SOLICITUDES);
        Interfaz.opciones(cmbPrioridad, Catalogos.PRIORIDADES);
        Interfaz.opciones(cmbResolucion, Catalogos.RESOLUCIONES);
        tblSolicitudes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarSeleccion();
            }
        });
        setSize(1220, 760);
        setLocationRelativeTo(null);
        cargarDatos();
    }

    public final void cargarDatos() {
        DefaultTableModel modelo = Interfaz.tabla(
                tblSolicitudes,
                "ID",
                "Prioridad",
                "Colaborador",
                "Tipo",
                "Estado",
                "Movimiento",
                "Registro",
                "Cierre"
        );
        if (soloPendientes) {
            servicio.getPendientes().recorrer(s -> modelo.addRow(filaSolicitud(s)));
        } else {
            servicio.getSolicitudes().recorrer(s -> modelo.addRow(filaSolicitud(s)));
        }
        btnAlternar.setText(soloPendientes ? "Ver todas" : "Ver pendientes");
        if (tblSolicitudes.getRowCount() > 0) {
            tblSolicitudes.setRowSelectionInterval(0, 0);
            mostrarSeleccion();
        } else {
            txtDetalle.setText(soloPendientes ? "No hay solicitudes pendientes en la cola." : "No hay solicitudes registradas.");
        }
    }

    private Object[] filaSolicitud(SolicitudRRHH s) {
        return new Object[]{
            "SOL-" + s.id,
            etiquetaPrioridad(s.prioridad),
            s.colaborador.toString(),
            s.tipo,
            s.estado,
            s.movimientoAsociado == null ? "-" : "MOV-" + s.movimientoAsociado.id,
            Interfaz.formatoFecha(s.fecha),
            Interfaz.formatoFecha(s.cierre)
        };
    }

    private String etiquetaPrioridad(int prioridad) {
        return switch (prioridad) {
            case 1 -> "1 · Urgente";
            case 2 -> "2 · Alta";
            default -> "3 · Normal";
        };
    }

    private int prioridadSeleccionada() {
        return cmbPrioridad.getSelectedIndex() + 1;
    }

    private SolicitudRRHH buscarPorId(int id) {
        SolicitudRRHH[] encontrada = {null};
        servicio.getSolicitudes().recorrer(s -> {
            if (s.id == id) {
                encontrada[0] = s;
            }
        });
        return encontrada[0];
    }

    private void mostrarSeleccion() {
        int fila = tblSolicitudes.getSelectedRow();
        if (fila < 0) {
            return;
        }
        String textoId = String.valueOf(tblSolicitudes.getValueAt(fila, 0)).replace("SOL-", "");
        try {
            SolicitudRRHH s = buscarPorId(Integer.parseInt(textoId));
            if (s != null) {
                mostrarSolicitud("Detalle de solicitud", s);
            }
        } catch (NumberFormatException ex) {
            txtDetalle.setText("No se pudo interpretar el identificador de la solicitud.");
        }
    }

    private void mostrarSolicitud(String encabezado, SolicitudRRHH s) {
        StringBuilder sb = new StringBuilder();
        sb.append(encabezado).append('\n');
        sb.append("Solicitud: SOL-").append(s.id).append('\n');
        sb.append("Prioridad: ").append(etiquetaPrioridad(s.prioridad)).append('\n');
        sb.append("Estado: ").append(s.estado).append('\n');
        sb.append("Tipo: ").append(s.tipo).append('\n');
        sb.append("Colaborador: ").append(s.colaborador).append('\n');
        sb.append("Movimiento: ").append(s.movimientoAsociado == null ? "Ninguno" : s.movimientoAsociado).append('\n');
        sb.append("Registro: ").append(Interfaz.formatoFecha(s.fecha)).append('\n');
        sb.append("Cierre: ").append(Interfaz.formatoFecha(s.cierre)).append("\n\n");
        sb.append("Sustento:\n").append(s.sustento);
        txtDetalle.setText(sb.toString());
        txtDetalle.setCaretPosition(0);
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
        lblPrioridad = new javax.swing.JLabel();
        cmbPrioridad = new javax.swing.JComboBox<>();
        lblMovimiento = new javax.swing.JLabel();
        txtIdMovimiento = new javax.swing.JTextField();
        lblSustento = new javax.swing.JLabel();
        txtSustento = new javax.swing.JTextField();
        lblResolucion = new javax.swing.JLabel();
        cmbResolucion = new javax.swing.JComboBox<>();
        splitContenido = new javax.swing.JSplitPane();
        scpSolicitudes = new javax.swing.JScrollPane();
        tblSolicitudes = new javax.swing.JTable();
        scpDetalle = new javax.swing.JScrollPane();
        txtDetalle = new javax.swing.JTextArea();
        pnlAcciones = new javax.swing.JPanel();
        btnRegistrar = new javax.swing.JButton();
        btnVerFrente = new javax.swing.JButton();
        btnAtender = new javax.swing.JButton();
        btnAlternar = new javax.swing.JButton();
        btnVolver = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Solicitudes de RRHH");
        setMinimumSize(new java.awt.Dimension(1040, 660));
        getContentPane().setLayout(new java.awt.BorderLayout(12, 12));

        pnlSuperior.setBackground(new java.awt.Color(255, 255, 255));
        pnlSuperior.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(229, 229, 229)), javax.swing.BorderFactory.createEmptyBorder(16, 24, 16, 24)));
        pnlSuperior.setLayout(new java.awt.BorderLayout(0, 14));

        pnlEncabezado.setBackground(new java.awt.Color(255, 255, 255));
        pnlEncabezado.setLayout(new java.awt.GridLayout(2, 1, 0, 2));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 20));
        lblTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblTitulo.setText("Solicitudes de RRHH");
        pnlEncabezado.add(lblTitulo);

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblSubtitulo.setForeground(new java.awt.Color(71, 85, 105));
        lblSubtitulo.setText("Registro y atención por orden de prioridad (Urgente, Alta y Normal)");
        pnlEncabezado.add(lblSubtitulo);

        pnlSuperior.add(pnlEncabezado, java.awt.BorderLayout.NORTH);

        pnlFormulario.setBackground(new java.awt.Color(248, 250, 252));
        pnlFormulario.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(229, 229, 229)), javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        pnlFormulario.setLayout(new java.awt.GridLayout(2, 6, 10, 10));

        lblCodigo.setText("Código colaborador");
        pnlFormulario.add(lblCodigo);

        txtCodigo.setColumns(10);
        pnlFormulario.add(txtCodigo);

        lblTipo.setText("Tipo solicitud");
        pnlFormulario.add(lblTipo);
        pnlFormulario.add(cmbTipo);

        lblPrioridad.setText("Prioridad");
        pnlFormulario.add(lblPrioridad);
        pnlFormulario.add(cmbPrioridad);

        lblMovimiento.setText("ID movimiento (opcional)");
        pnlFormulario.add(lblMovimiento);

        txtIdMovimiento.setColumns(10);
        pnlFormulario.add(txtIdMovimiento);

        lblSustento.setText("Sustento (>= 20 car.)");
        pnlFormulario.add(lblSustento);

        txtSustento.setColumns(18);
        pnlFormulario.add(txtSustento);

        lblResolucion.setText("Resolución al atender");
        pnlFormulario.add(lblResolucion);
        pnlFormulario.add(cmbResolucion);

        pnlSuperior.add(pnlFormulario, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlSuperior, java.awt.BorderLayout.NORTH);

        splitContenido.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        splitContenido.setDividerLocation(800);
        splitContenido.setResizeWeight(0.68);

        tblSolicitudes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Prioridad", "Colaborador", "Tipo", "Estado", "Movimiento", "Registro", "Cierre"
            }
        ));
        scpSolicitudes.setViewportView(tblSolicitudes);

        splitContenido.setLeftComponent(scpSolicitudes);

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

        btnVerFrente.setText("Ver frente");
        btnVerFrente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVerFrenteActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnVerFrente);

        btnAtender.setText("Atender frente");
        btnAtender.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAtenderActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnAtender);

        btnAlternar.setText("Ver pendientes / todas");
        btnAlternar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAlternarActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnAlternar);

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
            SolicitudRRHH creada = servicio.registrarSolicitud(
                    txtCodigo.getText(),
                    Interfaz.seleccionado(cmbTipo),
                    prioridadSeleccionada(),
                    txtSustento.getText(),
                    txtIdMovimiento.getText()
            );
            txtSustento.setText("");
            txtIdMovimiento.setText("");
            cargarDatos();
            mostrarSolicitud("Solicitud registrada", creada);
        });
    }//GEN-LAST:event_btnRegistrarActionPerformed

    private void btnVerFrenteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVerFrenteActionPerformed
        Interfaz.ejecutar(this, () -> {
            SolicitudRRHH frente = servicio.getPendientes().ver();
            mostrarSolicitud("Frente de la cola", frente);
        });
    }//GEN-LAST:event_btnVerFrenteActionPerformed

    private void btnAtenderActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAtenderActionPerformed
        Interfaz.ejecutar(this, () -> {
            SolicitudRRHH atendida = servicio.atenderSolicitud(Interfaz.seleccionado(cmbResolucion));
            cargarDatos();
            mostrarSolicitud("Solicitud atendida", atendida);
        });
    }//GEN-LAST:event_btnAtenderActionPerformed

    private void btnAlternarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAlternarActionPerformed
        soloPendientes = !soloPendientes;
        cargarDatos();
    }//GEN-LAST:event_btnAlternarActionPerformed

    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverActionPerformed
        if (alVolver != null) {
            alVolver.run();
        }
        dispose();
    }//GEN-LAST:event_btnVolverActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAlternar;
    private javax.swing.JButton btnAtender;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JButton btnVerFrente;
    private javax.swing.JButton btnVolver;
    private javax.swing.JComboBox<String> cmbPrioridad;
    private javax.swing.JComboBox<String> cmbResolucion;
    private javax.swing.JComboBox<String> cmbTipo;
    private javax.swing.JLabel lblCodigo;
    private javax.swing.JLabel lblMovimiento;
    private javax.swing.JLabel lblPrioridad;
    private javax.swing.JLabel lblResolucion;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblSustento;
    private javax.swing.JLabel lblTipo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlFormulario;
    private javax.swing.JPanel pnlSuperior;
    private javax.swing.JScrollPane scpDetalle;
    private javax.swing.JScrollPane scpSolicitudes;
    private javax.swing.JSplitPane splitContenido;
    private javax.swing.JTable tblSolicitudes;
    private javax.swing.JTextField txtCodigo;
    private javax.swing.JTextArea txtDetalle;
    private javax.swing.JTextField txtIdMovimiento;
    private javax.swing.JTextField txtSustento;
    // End of variables declaration//GEN-END:variables
}
