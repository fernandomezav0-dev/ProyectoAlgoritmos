/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;

import estructuras.ListaDoble;
import javax.swing.table.DefaultTableModel;
import modelo.Colaborador;
import modelo.Movimiento;
import patrones.ISistemaRRHH;
import util.Catalogos;
import util.Interfaz;

/**
 *
 * @author FERNANDO
 */
public class JFrameReportesRRHH extends javax.swing.JFrame {

    private final ISistemaRRHH servicio;
    private final Runnable alVolver;
    private ListaDoble.Nodo<Movimiento> nodoActual;
    private int posicionActual;
    private int totalHistorial;

    public JFrameReportesRRHH(ISistemaRRHH servicio) {
        this(servicio, null);
    }

    public JFrameReportesRRHH(ISistemaRRHH servicio, Runnable alVolver) {
        this.servicio = servicio;
        this.alVolver = alVolver;
        initComponents();
        Interfaz.preparar(this, tblResultados, txtDetalle);
        Interfaz.botonPrimario(btnPorAreaEstado);
        Interfaz.areas(cmbArea, servicio, true);
        Interfaz.opciones(cmbEstado, new String[]{"Todos", "ACTIVO", "INACTIVO"});
        setSize(1220, 760);
        setLocationRelativeTo(null);
        mostrarConteoPorArea();
    }

    private void reiniciarHistorial() {
        nodoActual = null;
        posicionActual = 0;
        totalHistorial = 0;
        actualizarNavegacion();
    }

    private void actualizarNavegacion() {
        btnAnterior.setEnabled(nodoActual != null && nodoActual.anterior != null);
        btnSiguiente.setEnabled(nodoActual != null && nodoActual.siguiente != null);
    }

    public final void mostrarPorAreaYEstado() {
        reiniciarHistorial();
        String codigoArea = Interfaz.codigo(cmbArea);
        String estado = Interfaz.seleccionado(cmbEstado);
        DefaultTableModel modelo = Interfaz.tabla(
                tblResultados,
                "Código",
                "DNI",
                "Colaborador",
                "Puesto",
                "Área",
                "Ingreso",
                "Estado"
        );
        int[] total = {0};
        servicio.getColaboradores().inorden(c -> {
            boolean coincideArea = "Todas".equals(codigoArea)
                    || (c.area != null && codigoArea.equals(c.area.codigo));
            boolean coincideEstado = "Todos".equals(estado)
                    || ("ACTIVO".equals(estado) && c.activo)
                    || ("INACTIVO".equals(estado) && !c.activo);
            if (coincideArea && coincideEstado) {
                modelo.addRow(Interfaz.fila(c));
                total[0]++;
            }
        });
        txtDetalle.setText(
                "Colaboradores por área y estado\n"
                + "Área: " + Interfaz.seleccionado(cmbArea) + "\n"
                + "Estado: " + estado + "\n"
                + "Coincidencias: " + total[0]
        );
        txtDetalle.setCaretPosition(0);
    }

    public final void mostrarConteoPorArea() {
        reiniciarHistorial();
        DefaultTableModel modelo = Interfaz.tabla(
                tblResultados,
                "Nivel",
                "Código",
                "Área",
                "Tipo",
                "Estado",
                "Colaboradores activos"
        );
        int[] sumaActivos = {0};
        int[] totalAreas = {0};
        servicio.getOrganigrama().niveles((area, nivel) -> {
            int activos = servicio.cantidadActivos(area);
            modelo.addRow(new Object[]{
                nivel,
                area.codigo,
                area.nombre,
                area.tipo,
                area.activa ? "ACTIVA" : "INACTIVA",
                activos
            });
            sumaActivos[0] += activos;
            totalAreas[0]++;
        });
        txtDetalle.setText(
                "Conteo de colaboradores por área\n"
                + "Áreas revisadas: " + totalAreas[0] + "\n"
                + "Colaboradores activos: " + sumaActivos[0] + "\n"
                + "Total en AVL: " + servicio.getColaboradores().size()
        );
        txtDetalle.setCaretPosition(0);
    }

    public final void mostrarOrganigramaBFS() {
        reiniciarHistorial();
        DefaultTableModel modelo = Interfaz.tabla(
                tblResultados,
                "Nivel",
                "Código",
                "Nombre",
                "Tipo",
                "Responsable",
                "Ruta"
        );
        StringBuilder traza = new StringBuilder();
        servicio.getOrganigrama().niveles((area, nivel) -> {
            modelo.addRow(new Object[]{
                nivel,
                area.codigo,
                area.nombre,
                area.tipo,
                area.responsable,
                servicio.getOrganigrama().ruta(area)
            });
            if (traza.length() > 0) {
                traza.append(" -> ");
            }
            traza.append(area.codigo);
        });
        txtDetalle.setText(
                "Recorrido BFS del organigrama\n"
                + traza
        );
        txtDetalle.setCaretPosition(0);
    }

    public final void mostrarInordenAVL() {
        reiniciarHistorial();
        DefaultTableModel modelo = Interfaz.tabla(
                tblResultados,
                "Código",
                "DNI",
                "Colaborador",
                "Puesto",
                "Área",
                "Ingreso",
                "Estado"
        );
        servicio.getColaboradores().inorden(c -> modelo.addRow(Interfaz.fila(c)));
        txtDetalle.setText(
                "Recorrido Inorden del árbol AVL\n"
                + "Total de nodos: " + servicio.getColaboradores().size() + "\n"
                + "Altura: " + servicio.getColaboradores().altura() + "\n"
                + "Rotaciones: " + servicio.getColaboradores().rotaciones() + "\n"
                + "Balance correcto: " + (servicio.getColaboradores().balanceValido() ? "Sí" : "No")
        );
        txtDetalle.setCaretPosition(0);
    }

    public final void mostrarPendientesPrioridad() {
        reiniciarHistorial();
        DefaultTableModel modelo = Interfaz.tabla(
                tblResultados,
                "ID",
                "Prioridad",
                "Colaborador",
                "Tipo",
                "Estado",
                "Registro"
        );
        servicio.getPendientes().recorrer(s -> modelo.addRow(new Object[]{
            "SOL-" + s.id,
            s.prioridad,
            s.colaborador.toString(),
            s.tipo,
            s.estado,
            Interfaz.formatoFecha(s.fecha)
        }));
        txtDetalle.setText(
                "Solicitudes pendientes por prioridad\n"
                + "En cola: " + servicio.getPendientes().size() + "\n"
                + "Frente: " + (servicio.getPendientes().estaVacia()
                        ? "Sin pendientes"
                        : "SOL-" + servicio.getPendientes().ver().id + " · " + servicio.getPendientes().ver().tipo)
        );
        txtDetalle.setCaretPosition(0);
    }

    public final void mostrarHistorial(String codigoTexto) {
        String codigo = Catalogos.codigo(codigoTexto, "COL");
        txtCodigoColaborador.setText(codigo);
        Colaborador colaborador = servicio.buscarColaborador(codigo);
        if (colaborador == null) {
            throw new IllegalArgumentException("Colaborador no encontrado: " + codigo);
        }
        DefaultTableModel modelo = Interfaz.tabla(
                tblResultados,
                "ID",
                "Tipo",
                "Área anterior",
                "Área nueva",
                "Puesto anterior",
                "Puesto nuevo",
                "Fecha",
                "Revertido"
        );
        colaborador.historial.recorrer(m -> modelo.addRow(new Object[]{
            "MOV-" + m.id,
            m.tipo,
            m.areaAnterior == null ? "-" : m.areaAnterior.codigo,
            m.areaNueva == null ? "-" : m.areaNueva.codigo,
            m.puestoAnterior == null ? "-" : m.puestoAnterior,
            m.puestoNuevo == null ? "-" : m.puestoNuevo,
            Interfaz.formatoFecha(m.fecha),
            m.revertido ? "Sí" : "No"
        }));
        nodoActual = colaborador.historial.primero();
        totalHistorial = colaborador.historial.size();
        posicionActual = nodoActual == null ? 0 : 1;
        mostrarNodoHistorial(colaborador);
    }

    private void mostrarNodoHistorial(Colaborador colaborador) {
        actualizarNavegacion();
        if (nodoActual == null) {
            txtDetalle.setText(
                    "Historial de movimientos (Lista doble)\n"
                    + "Colaborador: " + colaborador + "\n"
                    + "No tiene movimientos registrados."
            );
            txtDetalle.setCaretPosition(0);
            return;
        }
        if (posicionActual >= 1 && posicionActual <= tblResultados.getRowCount()) {
            tblResultados.setRowSelectionInterval(posicionActual - 1, posicionActual - 1);
            tblResultados.scrollRectToVisible(tblResultados.getCellRect(posicionActual - 1, 0, true));
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Historial de movimientos (Lista doble)\n");
        sb.append("Posición actual: ").append(posicionActual).append(" de ").append(totalHistorial).append('\n');
        sb.append("Tiene anterior: ").append(nodoActual.anterior != null ? "Sí" : "No").append('\n');
        sb.append("Tiene siguiente: ").append(nodoActual.siguiente != null ? "Sí" : "No").append("\n\n");
        sb.append(Interfaz.describir(nodoActual.valor));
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
        pnlFiltros = new javax.swing.JPanel();
        lblArea = new javax.swing.JLabel();
        cmbArea = new javax.swing.JComboBox<>();
        lblEstado = new javax.swing.JLabel();
        cmbEstado = new javax.swing.JComboBox<>();
        lblCodigo = new javax.swing.JLabel();
        txtCodigoColaborador = new javax.swing.JTextField();
        splitContenido = new javax.swing.JSplitPane();
        scpResultados = new javax.swing.JScrollPane();
        tblResultados = new javax.swing.JTable();
        scpDetalle = new javax.swing.JScrollPane();
        txtDetalle = new javax.swing.JTextArea();
        pnlAcciones = new javax.swing.JPanel();
        btnPorAreaEstado = new javax.swing.JButton();
        btnConteoArea = new javax.swing.JButton();
        btnOrganigramaBFS = new javax.swing.JButton();
        btnInordenAVL = new javax.swing.JButton();
        btnPendientes = new javax.swing.JButton();
        btnHistorial = new javax.swing.JButton();
        btnAnterior = new javax.swing.JButton();
        btnSiguiente = new javax.swing.JButton();
        btnExportar = new javax.swing.JButton();
        btnVolver = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Reportes de RRHH");
        setMinimumSize(new java.awt.Dimension(1040, 660));
        getContentPane().setLayout(new java.awt.BorderLayout(12, 12));

        pnlSuperior.setBackground(new java.awt.Color(255, 255, 255));
        pnlSuperior.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(229, 229, 229)), javax.swing.BorderFactory.createEmptyBorder(16, 24, 16, 24)));
        pnlSuperior.setLayout(new java.awt.BorderLayout(0, 14));

        pnlEncabezado.setBackground(new java.awt.Color(255, 255, 255));
        pnlEncabezado.setLayout(new java.awt.GridLayout(2, 1, 0, 2));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 20));
        lblTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblTitulo.setText("Reportes de RRHH");
        pnlEncabezado.add(lblTitulo);

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblSubtitulo.setForeground(new java.awt.Color(71, 85, 105));
        lblSubtitulo.setText("Consultas por área y estado, recorridos de estructuras e historial por colaborador");
        pnlEncabezado.add(lblSubtitulo);

        pnlSuperior.add(pnlEncabezado, java.awt.BorderLayout.NORTH);

        pnlFiltros.setBackground(new java.awt.Color(248, 250, 252));
        pnlFiltros.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(229, 229, 229)), javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        pnlFiltros.setLayout(new java.awt.GridLayout(1, 6, 12, 8));

        lblArea.setText("Área");
        pnlFiltros.add(lblArea);
        pnlFiltros.add(cmbArea);

        lblEstado.setText("Estado");
        pnlFiltros.add(lblEstado);
        pnlFiltros.add(cmbEstado);

        lblCodigo.setText("Colaborador (historial)");
        pnlFiltros.add(lblCodigo);

        txtCodigoColaborador.setColumns(10);
        pnlFiltros.add(txtCodigoColaborador);

        pnlSuperior.add(pnlFiltros, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlSuperior, java.awt.BorderLayout.NORTH);

        splitContenido.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        splitContenido.setDividerLocation(800);
        splitContenido.setResizeWeight(0.68);

        tblResultados.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Resultado"
            }
        ));
        scpResultados.setViewportView(tblResultados);

        splitContenido.setLeftComponent(scpResultados);

        txtDetalle.setColumns(24);
        txtDetalle.setRows(10);
        scpDetalle.setViewportView(txtDetalle);

        splitContenido.setRightComponent(scpDetalle);

        getContentPane().add(splitContenido, java.awt.BorderLayout.CENTER);

        pnlAcciones.setBackground(new java.awt.Color(248, 250, 252));
        pnlAcciones.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, new java.awt.Color(229, 229, 229)), javax.swing.BorderFactory.createEmptyBorder(12, 24, 12, 24)));
        pnlAcciones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 4));

        btnPorAreaEstado.setText("Por área y estado");
        btnPorAreaEstado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPorAreaEstadoActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnPorAreaEstado);

        btnConteoArea.setText("Conteo por área");
        btnConteoArea.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConteoAreaActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnConteoArea);

        btnOrganigramaBFS.setText("Organigrama BFS");
        btnOrganigramaBFS.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOrganigramaBFSActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnOrganigramaBFS);

        btnInordenAVL.setText("Inorden AVL");
        btnInordenAVL.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnInordenAVLActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnInordenAVL);

        btnPendientes.setText("Pendientes prioridad");
        btnPendientes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPendientesActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnPendientes);

        btnHistorial.setText("Historial");
        btnHistorial.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHistorialActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnHistorial);

        btnAnterior.setText("Anterior");
        btnAnterior.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAnteriorActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnAnterior);

        btnSiguiente.setText("Siguiente");
        btnSiguiente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSiguienteActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnSiguiente);

        btnExportar.setText("Exportar...");
        btnExportar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportarActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnExportar);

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

    private void btnPorAreaEstadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPorAreaEstadoActionPerformed
        mostrarPorAreaYEstado();
    }//GEN-LAST:event_btnPorAreaEstadoActionPerformed

    private void btnConteoAreaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConteoAreaActionPerformed
        mostrarConteoPorArea();
    }//GEN-LAST:event_btnConteoAreaActionPerformed

    private void btnOrganigramaBFSActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOrganigramaBFSActionPerformed
        mostrarOrganigramaBFS();
    }//GEN-LAST:event_btnOrganigramaBFSActionPerformed

    private void btnInordenAVLActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInordenAVLActionPerformed
        mostrarInordenAVL();
    }//GEN-LAST:event_btnInordenAVLActionPerformed

    private void btnPendientesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPendientesActionPerformed
        mostrarPendientesPrioridad();
    }//GEN-LAST:event_btnPendientesActionPerformed

    private void btnHistorialActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHistorialActionPerformed
        Interfaz.ejecutar(this, () -> mostrarHistorial(txtCodigoColaborador.getText()));
    }//GEN-LAST:event_btnHistorialActionPerformed

    private void btnAnteriorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAnteriorActionPerformed
        if (nodoActual != null && nodoActual.anterior != null) {
            nodoActual = nodoActual.anterior;
            posicionActual--;
            mostrarNodoHistorial(nodoActual.valor.colaborador);
        }
    }//GEN-LAST:event_btnAnteriorActionPerformed

    private void btnSiguienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSiguienteActionPerformed
        if (nodoActual != null && nodoActual.siguiente != null) {
            nodoActual = nodoActual.siguiente;
            posicionActual++;
            mostrarNodoHistorial(nodoActual.valor.colaborador);
        }
    }//GEN-LAST:event_btnSiguienteActionPerformed

    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverActionPerformed
        if (alVolver != null) {
            alVolver.run();
        }
        dispose();
    }//GEN-LAST:event_btnVolverActionPerformed

    private void btnExportarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarActionPerformed
        new JFrameExportarReportes(servicio, null).setVisible(true);
    }//GEN-LAST:event_btnExportarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAnterior;
    private javax.swing.JButton btnConteoArea;
    private javax.swing.JButton btnExportar;
    private javax.swing.JButton btnHistorial;
    private javax.swing.JButton btnInordenAVL;
    private javax.swing.JButton btnOrganigramaBFS;
    private javax.swing.JButton btnPendientes;
    private javax.swing.JButton btnPorAreaEstado;
    private javax.swing.JButton btnSiguiente;
    private javax.swing.JButton btnVolver;
    private javax.swing.JComboBox<String> cmbArea;
    private javax.swing.JComboBox<String> cmbEstado;
    private javax.swing.JLabel lblArea;
    private javax.swing.JLabel lblCodigo;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlFiltros;
    private javax.swing.JPanel pnlSuperior;
    private javax.swing.JScrollPane scpDetalle;
    private javax.swing.JScrollPane scpResultados;
    private javax.swing.JSplitPane splitContenido;
    private javax.swing.JTable tblResultados;
    private javax.swing.JTextField txtCodigoColaborador;
    private javax.swing.JTextArea txtDetalle;
    // End of variables declaration//GEN-END:variables
}
