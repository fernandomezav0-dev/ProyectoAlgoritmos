/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Insets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import modelo.Colaborador;
import modelo.Movimiento;
import patrones.ISistemaRRHH;

/**
 *
 * @author FERNANDO
 */
public final class Interfaz {

    public static final Color FONDO = new Color(255, 255, 255);
    public static final Color SUPERFICIE = new Color(248, 250, 252);
    public static final Color TEXTO = new Color(23, 23, 23);
    public static final Color TEXTO_SECUNDARIO = new Color(71, 85, 105);
    public static final Color BORDE = new Color(229, 229, 229);
    public static final Color ACENTO = new Color(29, 78, 216);
    public static final Color PRIMARIO = new Color(15, 23, 42);
    public static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static boolean inicializado;

    private Interfaz() {
    }

    public static void tema() {
        if (inicializado) {
            return;
        }
        FlatLightLaf.setup();
        Font base = new Font("Segoe UI", Font.PLAIN, 13);
        Font negrita = new Font("Segoe UI", Font.BOLD, 13);
        Font cabecera = new Font("Segoe UI", Font.BOLD, 12);
        UIManager.put("defaultFont", base);
        UIManager.put("Label.font", base);
        UIManager.put("Button.font", negrita);
        UIManager.put("TextField.font", base);
        UIManager.put("ComboBox.font", base);
        UIManager.put("Table.font", base);
        UIManager.put("TableHeader.font", cabecera);
        UIManager.put("Tree.font", base);
        UIManager.put("Panel.background", FONDO);
        UIManager.put("Viewport.background", FONDO);
        UIManager.put("ScrollPane.background", FONDO);
        UIManager.put("SplitPane.background", FONDO);
        UIManager.put("OptionPane.background", FONDO);
        UIManager.put("Label.foreground", TEXTO);
        UIManager.put("TextField.background", FONDO);
        UIManager.put("TextField.foreground", TEXTO);
        UIManager.put("TextArea.background", SUPERFICIE);
        UIManager.put("TextArea.foreground", TEXTO);
        UIManager.put("ComboBox.background", FONDO);
        UIManager.put("ComboBox.foreground", TEXTO);
        UIManager.put("Button.background", FONDO);
        UIManager.put("Button.foreground", PRIMARIO);
        UIManager.put("Button.hoverBackground", new Color(241, 245, 249));
        UIManager.put("Button.pressedBackground", new Color(226, 232, 240));
        UIManager.put("Button.borderColor", BORDE);
        UIManager.put("Button.focusedBorderColor", ACENTO);
        UIManager.put("Button.default.background", PRIMARIO);
        UIManager.put("Button.default.foreground", FONDO);
        UIManager.put("Button.default.hoverBackground", new Color(30, 41, 59));
        UIManager.put("Button.default.pressedBackground", new Color(51, 65, 85));
        UIManager.put("Button.margin", new Insets(6, 14, 6, 14));
        UIManager.put("Component.arc", 8);
        UIManager.put("Button.arc", 8);
        UIManager.put("TextComponent.arc", 6);
        UIManager.put("Component.borderColor", BORDE);
        UIManager.put("Component.focusColor", ACENTO);
        UIManager.put("Component.focusedBorderColor", ACENTO);
        UIManager.put("Component.focusWidth", 2);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("Table.background", FONDO);
        UIManager.put("Table.foreground", TEXTO);
        UIManager.put("Table.alternateRowColor", SUPERFICIE);
        UIManager.put("Table.selectionBackground", ACENTO);
        UIManager.put("Table.selectionForeground", FONDO);
        UIManager.put("Table.gridColor", BORDE);
        UIManager.put("Table.showHorizontalLines", Boolean.TRUE);
        UIManager.put("Table.showVerticalLines", Boolean.FALSE);
        UIManager.put("Table.rowHeight", 30);
        UIManager.put("TableHeader.background", SUPERFICIE);
        UIManager.put("TableHeader.foreground", TEXTO_SECUNDARIO);
        UIManager.put("TableHeader.bottomSeparatorColor", BORDE);
        UIManager.put("TableHeader.separatorColor", BORDE);
        UIManager.put("TableHeader.height", 34);
        UIManager.put("Tree.background", FONDO);
        UIManager.put("Tree.foreground", TEXTO);
        UIManager.put("Tree.selectionBackground", ACENTO);
        UIManager.put("Tree.selectionForeground", FONDO);
        UIManager.put("Tree.rowHeight", 26);
        inicializado = true;
    }

    public static void preparar(JFrame ventana, JTable tabla, JTextArea detalle) {
        if (ventana != null) {
            ventana.setLocationRelativeTo(null);
            ventana.getContentPane().setBackground(FONDO);
        }
        if (tabla != null) {
            tabla.setRowHeight(30);
            tabla.setShowHorizontalLines(true);
            tabla.setShowVerticalLines(false);
            tabla.setGridColor(BORDE);
            tabla.setSelectionBackground(ACENTO);
            tabla.setSelectionForeground(FONDO);
            tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            tabla.setFillsViewportHeight(true);
            tabla.getTableHeader().setReorderingAllowed(false);
        }
        if (detalle != null) {
            detalle.setEditable(false);
            detalle.setLineWrap(true);
            detalle.setWrapStyleWord(true);
            detalle.setBackground(SUPERFICIE);
            detalle.setForeground(TEXTO);
            detalle.setFont(new Font("Consolas", Font.PLAIN, 12));
            detalle.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        }
    }

    public static void botonPrimario(JButton boton) {
        boton.setBackground(PRIMARIO);
        boton.setForeground(FONDO);
        boton.setFocusPainted(true);
    }

    public static DefaultTableModel tabla(JTable tabla, String... columnas) {
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla.setModel(modelo);
        return modelo;
    }

    public static void ejecutar(Component padre, Runnable accion) {
        try {
            accion.run();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(padre, ex.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            String mensaje = ex.getMessage() == null || ex.getMessage().isBlank()
                    ? ex.getClass().getSimpleName()
                    : ex.getMessage();
            JOptionPane.showMessageDialog(padre, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static boolean confirmar(Component padre, String mensaje) {
        return JOptionPane.showConfirmDialog(
                padre,
                mensaje,
                "Confirmar",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        ) == JOptionPane.YES_OPTION;
    }

    public static String seleccionado(JComboBox<String> combo) {
        Object valor = combo.getSelectedItem();
        return valor == null ? "" : valor.toString().trim();
    }

    public static String codigo(JComboBox<String> combo) {
        String valor = seleccionado(combo);
        int separador = valor.indexOf(" · ");
        return separador > 0 ? valor.substring(0, separador).trim() : valor;
    }

    public static void opciones(JComboBox<String> combo, String[] valores) {
        combo.removeAllItems();
        if (valores != null) {
            for (String valor : valores) {
                combo.addItem(valor);
            }
        }
    }

    public static void areas(JComboBox<String> combo, ISistemaRRHH servicio) {
        areas(combo, servicio, false);
    }

    public static void areas(JComboBox<String> combo, ISistemaRRHH servicio, boolean incluirTodas) {
        String previo = codigo(combo);
        combo.removeAllItems();
        if (incluirTodas) {
            combo.addItem("Todas");
        }
        servicio.getOrganigrama().niveles((area, nivel) -> combo.addItem(area.toString()));
        if (!previo.isEmpty()) {
            seleccionarCodigo(combo, previo);
        }
    }

    public static void seleccionarCodigo(JComboBox<String> combo, String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return;
        }
        for (int i = 0; i < combo.getItemCount(); i++) {
            String item = combo.getItemAt(i);
            if (item != null && (item.equals(codigo) || item.startsWith(codigo + " · "))) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    public static Object[] fila(Colaborador c) {
        return new Object[]{
            c.codigo,
            c.documento,
            c.nombres + " " + c.apellidos,
            c.puesto,
            c.area == null ? "" : c.area.toString(),
            c.ingreso == null ? "" : c.ingreso.toString(),
            c.activo ? "ACTIVO" : "INACTIVO"
        };
    }

    public static String describir(Movimiento m) {
        if (m == null) {
            return "Sin movimiento seleccionado.";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Movimiento: MOV-").append(m.id).append('\n');
        sb.append("Tipo: ").append(m.tipo).append('\n');
        sb.append("Fecha: ").append(formatoFecha(m.fecha)).append('\n');
        sb.append("Colaborador: ").append(m.colaborador).append('\n');
        sb.append("Área anterior: ").append(m.areaAnterior == null ? "-" : m.areaAnterior).append('\n');
        sb.append("Área nueva: ").append(m.areaNueva == null ? "-" : m.areaNueva).append('\n');
        sb.append("Puesto anterior: ").append(m.puestoAnterior == null ? "-" : m.puestoAnterior).append('\n');
        sb.append("Puesto nuevo: ").append(m.puestoNuevo == null ? "-" : m.puestoNuevo).append('\n');
        sb.append("Estado anterior: ").append(m.activoAnterior ? "ACTIVO" : "INACTIVO").append('\n');
        sb.append("Estado nuevo: ").append(m.activoNuevo ? "ACTIVO" : "INACTIVO").append('\n');
        sb.append("Revertido: ").append(m.revertido ? "Sí" : "No");
        return sb.toString();
    }

    public static String formatoFecha(LocalDateTime fecha) {
        return fecha == null ? "-" : fecha.format(FECHA_HORA);
    }
}
