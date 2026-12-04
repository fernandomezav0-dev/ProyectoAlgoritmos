/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package reportes;

import java.io.IOException;
import java.nio.file.Path;
import patrones.ISistemaRRHH;
import util.ExportadorReportes.Seccion;

/**
 *
 * @author FERNANDO
 */
public interface IExportadorFormato {

    void exportar(ISistemaRRHH servicio, Seccion[] secciones, Path destino) throws IOException;
}
