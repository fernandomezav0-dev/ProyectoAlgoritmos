/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pruebas;

import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import modelo.Colaborador;
import patrones.ISistemaRRHH;
import patrones.SistemaRRHHFacade;
import persistencia.ConexionBD;
import util.Interfaz;
import vista.JFrameArea;
import vista.JFrameColaborador;
import vista.JFrameExportarReportes;
import vista.JFrameMovimientos;
import vista.JFrameOrganigrama;
import vista.JFramePrincipal;
import vista.JFrameReportesRRHH;
import vista.JFrameSolicitudesRRHH;

/**
 *
 * @author FERNANDO
 */
public final class CapturadorVentanas {

    private static final int ANCHO = 1220;
    private static final int ALTO = 760;

    private CapturadorVentanas() {
    }

    public static void main(String[] args) {
        Path carpeta = args != null && args.length > 0 ? Path.of(args[0]) : Path.of("docs", "capturas");
        try {
            capturar(SistemaRRHHFacade.getInstancia(), carpeta);
        } finally {
            ConexionBD.getInstancia().detener();
        }
    }

    public static void capturar(ISistemaRRHH servicio, Path carpeta) {
        try {
            Files.createDirectories(carpeta);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
        Runnable tarea = () -> {
            Interfaz.tema();
            guardar(new JFramePrincipal(servicio), carpeta.resolve("JFramePrincipal.png"));
            guardar(new JFrameArea(servicio), carpeta.resolve("JFrameArea.png"));

            JFrameOrganigrama organigrama = new JFrameOrganigrama(servicio);
            organigrama.seleccionarHojaDemo();
            guardar(organigrama, carpeta.resolve("JFrameOrganigrama.png"));

            JFrameColaborador colaborador = new JFrameColaborador(servicio);
            colaborador.mostrarEsquemaAVL();
            guardar(colaborador, carpeta.resolve("JFrameColaborador.png"));

            guardar(new JFrameMovimientos(servicio), carpeta.resolve("JFrameMovimientos.png"));
            guardar(new JFrameSolicitudesRRHH(servicio), carpeta.resolve("JFrameSolicitudesRRHH.png"));

            JFrameReportesRRHH reportes = new JFrameReportesRRHH(servicio);
            String codigoConHistorial = buscarColaboradorConHistorial(servicio);
            if (codigoConHistorial != null) {
                reportes.mostrarHistorial(codigoConHistorial);
            } else {
                reportes.mostrarConteoPorArea();
            }
            guardar(reportes, carpeta.resolve("JFrameReportesRRHH.png"));
            guardar(new JFrameExportarReportes(servicio), carpeta.resolve("JFrameExportarReportes.png"));
        };
        if (SwingUtilities.isEventDispatchThread()) {
            tarea.run();
        } else {
            try {
                SwingUtilities.invokeAndWait(tarea);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(ex);
            } catch (InvocationTargetException ex) {
                Throwable causa = ex.getCause();
                if (causa instanceof RuntimeException re) {
                    throw re;
                }
                throw new IllegalStateException(causa);
            }
        }
    }

    private static String buscarColaboradorConHistorial(ISistemaRRHH servicio) {
        String[] encontrado = {null};
        servicio.getColaboradores().inorden((Colaborador c) -> {
            if (encontrado[0] == null && !c.historial.estaVacia()) {
                encontrado[0] = c.codigo;
            }
        });
        return encontrado[0];
    }

    private static void guardar(JFrame ventana, Path destino) {
        try {
            ventana.pack();
            ventana.setSize(ANCHO, ALTO);
            ventana.doLayout();
            Container contenido = ventana.getContentPane();
            contenido.setSize(ANCHO, ALTO);
            maquetarRecursivo(contenido);

            BufferedImage imagen = new BufferedImage(ANCHO, ALTO, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = imagen.createGraphics();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2.setColor(Interfaz.FONDO);
                g2.fillRect(0, 0, ANCHO, ALTO);
                contenido.printAll(g2);
            } finally {
                g2.dispose();
            }
            ImageIO.write(imagen, "png", destino.toFile());
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        } finally {
            ventana.dispose();
        }
    }

    private static void maquetarRecursivo(Container contenedor) {
        contenedor.doLayout();
        for (Component hijo : contenedor.getComponents()) {
            if (hijo instanceof Container sub) {
                maquetarRecursivo(sub);
            }
        }
    }
}
