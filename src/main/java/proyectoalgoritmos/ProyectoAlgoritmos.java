/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package proyectoalgoritmos;

import javax.swing.SwingUtilities;
import patrones.SistemaRRHHFacade;
import util.Interfaz;
import vista.JFramePrincipal;

/**
 *
 * @author FERNANDO
 */
public final class ProyectoAlgoritmos {

    private ProyectoAlgoritmos() {
    }

    public static void main(String[] args) {
        Interfaz.tema();
        SwingUtilities.invokeLater(() -> new JFramePrincipal(SistemaRRHHFacade.getInstancia()).setVisible(true));
    }
}
