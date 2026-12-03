/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;

import javax.swing.table.DefaultTableModel;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import modelo.AreaOrganizacional;
import patrones.ISistemaRRHH;
import util.Interfaz;

/**
 *
 * @author FERNANDO
 */
public class JFrameOrganigrama extends javax.swing.JFrame {

    private final ISistemaRRHH servicio;
    private final Runnable alVolver;

    public JFrameOrganigrama(ISistemaRRHH servicio) {
        this(servicio, null);
    }

    public JFrameOrganigrama(ISistemaRRHH servicio, Runnable alVolver) {
        this.servicio = servicio;
        this.alVolver = alVolver;
        initComponents();
        Interfaz.preparar(this, tblOrganigrama, txtDetalle);
        Interfaz.botonPrimario(btnNiveles);
        arbolOrganigrama.addTreeSelectionListener(e -> {
            Object seleccionado = arbolOrganigrama.getLastSelectedPathComponent();
            if (seleccionado instanceof DefaultMutableTreeNode nodo
                    && nodo.getUserObject() instanceof AreaOrganizacional area) {
                mostrarDetalle(area);
            }
        });
        tblOrganigrama.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int fila = tblOrganigrama.getSelectedRow();
                if (fila >= 0) {
                    AreaOrganizacional area = servicio.buscarArea(String.valueOf(tblOrganigrama.getValueAt(fila, 1)));
                    if (area != null) {
                        mostrarDetalle(area);
                    }
                }
            }
        });
        setSize(1220, 760);
        setLocationRelativeTo(null);
        cargarArbol();
        cargarRecorrido(true);
        mostrarDetalle(servicio.getOrganigrama().raiz);
    }

    private void cargarArbol() {
        DefaultMutableTreeNode raiz = construirNodo(servicio.getOrganigrama().raiz);
        arbolOrganigrama.setModel(new DefaultTreeModel(raiz));
        expandirArbol();
    }

    private DefaultMutableTreeNode construirNodo(AreaOrganizacional area) {
        DefaultMutableTreeNode nodo = new DefaultMutableTreeNode(area);
        area.hijos.recorrer(h -> nodo.add(construirNodo(h)));
        return nodo;
    }

    public final void cargarRecorrido(boolean porNiveles) {
        DefaultTableModel modelo = Interfaz.tabla(
                tblOrganigrama,
                "Nivel",
                "Código",
                "Nombre",
                "Tipo",
                "Responsable",
                "Estado"
        );
        if (porNiveles) {
            servicio.getOrganigrama().niveles((area, nivel) -> modelo.addRow(filaArea(area, nivel)));
        } else {
            servicio.getOrganigrama().preorden((area, nivel) -> modelo.addRow(filaArea(area, nivel)));
        }
    }

    private Object[] filaArea(AreaOrganizacional area, int nivel) {
        return new Object[]{
            nivel,
            area.codigo,
            area.nombre,
            area.tipo,
            area.responsable,
            area.activa ? "ACTIVA" : "INACTIVA"
        };
    }

    public final void expandirArbol() {
        for (int i = 0; i < arbolOrganigrama.getRowCount(); i++) {
            arbolOrganigrama.expandRow(i);
        }
    }

    public final void seleccionarHojaDemo() {
        expandirArbol();
        Object raizObj = arbolOrganigrama.getModel().getRoot();
        if (raizObj instanceof DefaultMutableTreeNode raiz) {
            DefaultMutableTreeNode hoja = buscarHoja(raiz);
            TreePath ruta = new TreePath(hoja.getPath());
            arbolOrganigrama.setSelectionPath(ruta);
            arbolOrganigrama.scrollPathToVisible(ruta);
            if (hoja.getUserObject() instanceof AreaOrganizacional area) {
                mostrarDetalle(area);
            }
        }
    }

    private DefaultMutableTreeNode buscarHoja(DefaultMutableTreeNode nodo) {
        if (nodo.getChildCount() == 0) {
            return nodo;
        }
        return buscarHoja((DefaultMutableTreeNode) nodo.getChildAt(nodo.getChildCount() - 1));
    }

    private void mostrarDetalle(AreaOrganizacional area) {
        StringBuilder bfs = new StringBuilder();
        servicio.getOrganigrama().niveles((a, n) -> {
            if (bfs.length() > 0) {
                bfs.append(" -> ");
            }
            bfs.append(a.codigo).append("(N").append(n).append(')');
        });
        StringBuilder pre = new StringBuilder();
        servicio.getOrganigrama().preorden((a, n) -> {
            if (pre.length() > 0) {
                pre.append(" -> ");
            }
            pre.append(a.codigo).append("(N").append(n).append(')');
        });

        StringBuilder sb = new StringBuilder();
        sb.append("Ruta desde Empresa\n");
        sb.append(servicio.getOrganigrama().ruta(area)).append("\n\n");
        sb.append("Área seleccionada\n");
        sb.append("Código: ").append(area.codigo).append('\n');
        sb.append("Nombre: ").append(area.nombre).append('\n');
        sb.append("Tipo: ").append(area.tipo).append('\n');
        sb.append("Responsable: ").append(area.responsable).append('\n');
        sb.append("Estado: ").append(area.activa ? "ACTIVA" : "INACTIVA").append('\n');
        sb.append("Subáreas: ").append(area.hijos.size()).append('\n');
        sb.append("Colaboradores activos: ").append(servicio.cantidadActivos(area)).append("\n\n");
        sb.append("Recorrido por niveles (BFS)\n");
        sb.append(bfs).append("\n\n");
        sb.append("Recorrido en preorden\n");
        sb.append(pre);
        txtDetalle.setText(sb.toString());
        txtDetalle.setCaretPosition(0);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlEncabezado = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        splitPrincipal = new javax.swing.JSplitPane();
        scpOrganigrama = new javax.swing.JScrollPane();
        tblOrganigrama = new javax.swing.JTable();
        splitInferior = new javax.swing.JSplitPane();
        scpArbol = new javax.swing.JScrollPane();
        arbolOrganigrama = new javax.swing.JTree();
        scpDetalle = new javax.swing.JScrollPane();
        txtDetalle = new javax.swing.JTextArea();
        pnlAcciones = new javax.swing.JPanel();
        btnNiveles = new javax.swing.JButton();
        btnPreorden = new javax.swing.JButton();
        btnExpandir = new javax.swing.JButton();
        btnVolver = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Organigrama");
        setMinimumSize(new java.awt.Dimension(1040, 660));
        getContentPane().setLayout(new java.awt.BorderLayout(12, 12));

        pnlEncabezado.setBackground(new java.awt.Color(255, 255, 255));
        pnlEncabezado.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(229, 229, 229)), javax.swing.BorderFactory.createEmptyBorder(16, 24, 14, 24)));
        pnlEncabezado.setLayout(new java.awt.GridLayout(2, 1, 0, 2));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 20));
        lblTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblTitulo.setText("Organigrama");
        pnlEncabezado.add(lblTitulo);

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblSubtitulo.setForeground(new java.awt.Color(71, 85, 105));
        lblSubtitulo.setText("Árbol de áreas, ruta desde Empresa y recorridos por niveles o preorden");
        pnlEncabezado.add(lblSubtitulo);

        getContentPane().add(pnlEncabezado, java.awt.BorderLayout.NORTH);

        splitPrincipal.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        splitPrincipal.setDividerLocation(260);
        splitPrincipal.setOrientation(javax.swing.JSplitPane.VERTICAL_SPLIT);
        splitPrincipal.setResizeWeight(0.42);

        tblOrganigrama.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Nivel", "Código", "Nombre", "Tipo", "Responsable", "Estado"
            }
        ));
        scpOrganigrama.setViewportView(tblOrganigrama);

        splitPrincipal.setTopComponent(scpOrganigrama);

        splitInferior.setDividerLocation(420);
        splitInferior.setResizeWeight(0.38);

        scpArbol.setViewportView(arbolOrganigrama);

        splitInferior.setLeftComponent(scpArbol);

        txtDetalle.setColumns(24);
        txtDetalle.setRows(10);
        scpDetalle.setViewportView(txtDetalle);

        splitInferior.setRightComponent(scpDetalle);

        splitPrincipal.setBottomComponent(splitInferior);

        getContentPane().add(splitPrincipal, java.awt.BorderLayout.CENTER);

        pnlAcciones.setBackground(new java.awt.Color(248, 250, 252));
        pnlAcciones.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, new java.awt.Color(229, 229, 229)), javax.swing.BorderFactory.createEmptyBorder(12, 24, 12, 24)));
        pnlAcciones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 4));

        btnNiveles.setText("Recorrido Niveles");
        btnNiveles.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNivelesActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnNiveles);

        btnPreorden.setText("Recorrido Preorden");
        btnPreorden.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPreordenActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnPreorden);

        btnExpandir.setText("Expandir árbol");
        btnExpandir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExpandirActionPerformed(evt);
            }
        });
        pnlAcciones.add(btnExpandir);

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

    private void btnNivelesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNivelesActionPerformed
        cargarRecorrido(true);
    }//GEN-LAST:event_btnNivelesActionPerformed

    private void btnPreordenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPreordenActionPerformed
        cargarRecorrido(false);
    }//GEN-LAST:event_btnPreordenActionPerformed

    private void btnExpandirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExpandirActionPerformed
        expandirArbol();
    }//GEN-LAST:event_btnExpandirActionPerformed

    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverActionPerformed
        if (alVolver != null) {
            alVolver.run();
        }
        dispose();
    }//GEN-LAST:event_btnVolverActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTree arbolOrganigrama;
    private javax.swing.JButton btnExpandir;
    private javax.swing.JButton btnNiveles;
    private javax.swing.JButton btnPreorden;
    private javax.swing.JButton btnVolver;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JScrollPane scpArbol;
    private javax.swing.JScrollPane scpDetalle;
    private javax.swing.JScrollPane scpOrganigrama;
    private javax.swing.JSplitPane splitInferior;
    private javax.swing.JSplitPane splitPrincipal;
    private javax.swing.JTable tblOrganigrama;
    private javax.swing.JTextArea txtDetalle;
    // End of variables declaration//GEN-END:variables
}
