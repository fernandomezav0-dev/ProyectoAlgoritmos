/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pruebas;

import estructuras.AVLColaboradores;
import estructuras.ColaPrioridad;
import estructuras.ListaDoble;
import estructuras.Pila;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import modelo.AreaOrganizacional;
import modelo.Colaborador;
import modelo.Movimiento;
import modelo.Organigrama;
import modelo.SolicitudRRHH;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import patrones.SistemaRRHHFacade;
import persistencia.ConexionBD;
import util.ExportadorReportes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 *
 * @author FERNANDO
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public final class SistemaRRHHTest {

    private static Path directorioTemporal;
    private static ConexionBD conexionPrueba;
    private static SistemaRRHHFacade sistema;

    @BeforeAll
    static void configurarBaseDatos() throws IOException {
        directorioTemporal = Files.createTempDirectory("rrhh_mariadb_test_");
        conexionPrueba = ConexionBD.crearParaDirectorio(directorioTemporal);
        sistema = SistemaRRHHFacade.crearConConexion(conexionPrueba);
    }

    @AfterAll
    static void detenerBaseDatos() {
        if (conexionPrueba != null) {
            conexionPrueba.detener();
        }
    }

    private Colaborador crearColaboradorPrueba(int numero, AreaOrganizacional area) {
        String codigo = String.format("COL-%04d", numero);
        String dni = String.format("%08d", 10000000 + numero);
        return new Colaborador(codigo, dni, "Nombre" + numero, "Apellido" + numero,
                "Analista", area, LocalDate.of(2023, 1, 1));
    }

    @Test
    @Order(1)
    void probarAvlRotacionesYEstres() {
        AreaOrganizacional area = new AreaOrganizacional("AREA-0001", "Base", "Área", "Resp", true);

        AVLColaboradores ll = new AVLColaboradores();
        ll.insertar(crearColaboradorPrueba(30, area));
        ll.insertar(crearColaboradorPrueba(20, area));
        ll.insertar(crearColaboradorPrueba(10, area));
        assertTrue(ll.balanceValido());
        assertEquals(1, ll.rotaciones());

        AVLColaboradores rr = new AVLColaboradores();
        rr.insertar(crearColaboradorPrueba(10, area));
        rr.insertar(crearColaboradorPrueba(20, area));
        rr.insertar(crearColaboradorPrueba(30, area));
        assertTrue(rr.balanceValido());
        assertEquals(1, rr.rotaciones());

        AVLColaboradores lr = new AVLColaboradores();
        lr.insertar(crearColaboradorPrueba(30, area));
        lr.insertar(crearColaboradorPrueba(10, area));
        lr.insertar(crearColaboradorPrueba(20, area));
        assertTrue(lr.balanceValido());
        assertEquals(2, lr.rotaciones());

        AVLColaboradores rl = new AVLColaboradores();
        rl.insertar(crearColaboradorPrueba(10, area));
        rl.insertar(crearColaboradorPrueba(30, area));
        rl.insertar(crearColaboradorPrueba(20, area));
        assertTrue(rl.balanceValido());
        assertEquals(2, rl.rotaciones());

        AVLColaboradores avl = new AVLColaboradores();
        for (int i = 1; i <= 150; i++) {
            int clave = ((i * 73) % 150) + 1;
            avl.insertar(crearColaboradorPrueba(clave, area));
            assertTrue(avl.balanceValido());
        }
        assertEquals(150, avl.size());
        assertTrue(avl.rotaciones() > 0);

        String[] anterior = {""};
        int[] recorridos = {0};
        avl.inorden(c -> {
            assertTrue(c.codigo.compareTo(anterior[0]) > 0);
            anterior[0] = c.codigo;
            recorridos[0]++;
        });
        assertEquals(150, recorridos[0]);

        for (int i = 1; i <= 150; i += 2) {
            avl.eliminar(String.format("COL-%04d", i));
            assertTrue(avl.balanceValido());
        }
        assertEquals(75, avl.size());

        for (int i = 2; i <= 150; i += 2) {
            avl.eliminar(String.format("COL-%04d", i));
            assertTrue(avl.balanceValido());
        }
        assertEquals(0, avl.size());
    }

    @Test
    @Order(2)
    void probarOrganigramaBfsDfsYRuta() {
        Organigrama org = new Organigrama();
        AreaOrganizacional g1 = new AreaOrganizacional("AREA-0001", "Gerencia A", "Gerencia", "Resp A", true);
        AreaOrganizacional g2 = new AreaOrganizacional("AREA-0002", "Gerencia B", "Gerencia", "Resp B", true);
        AreaOrganizacional a1 = new AreaOrganizacional("AREA-0003", "Área A1", "Área", "Resp A1", true);
        org.agregar(g1, org.raiz);
        org.agregar(g2, org.raiz);
        org.agregar(a1, g1);

        StringBuilder bfs = new StringBuilder();
        org.niveles((a, n) -> bfs.append(a.codigo).append(":").append(n).append(";"));
        assertEquals("AREA-0000:0;AREA-0001:1;AREA-0002:1;AREA-0003:2;", bfs.toString());

        StringBuilder dfs = new StringBuilder();
        org.preorden((a, n) -> dfs.append(a.codigo).append(":").append(n).append(";"));
        assertEquals("AREA-0000:0;AREA-0001:1;AREA-0003:2;AREA-0002:1;", dfs.toString());

        assertEquals("Empresa > Gerencia A > Área A1", org.ruta(a1));
        assertThrows(IllegalArgumentException.class, () -> org.eliminarHoja(g1));
        org.eliminarHoja(a1);
        assertNull(org.buscar("AREA-0003"));
    }

    @Test
    @Order(3)
    void probarListaDobleColaPrioridadYPila() {
        ListaDoble<String> lista = new ListaDoble<>();
        lista.agregar("A");
        lista.agregar("B");
        lista.agregar("C");
        assertEquals(3, lista.size());
        assertEquals("A", lista.primero().valor);
        assertEquals("B", lista.primero().siguiente.valor);
        assertEquals("C", lista.ultimo().valor);
        assertEquals("B", lista.ultimo().anterior.valor);
        assertTrue(lista.eliminar("B"));
        assertEquals("C", lista.primero().siguiente.valor);
        assertEquals("A", lista.ultimo().anterior.valor);

        AreaOrganizacional area = new AreaOrganizacional("AREA-0001", "Base", "Área", "Resp", true);
        Colaborador col = crearColaboradorPrueba(1, area);
        ColaPrioridad cola = new ColaPrioridad();
        assertThrows(IllegalArgumentException.class, cola::atender);
        cola.encolar(new SolicitudRRHH(1, col, "Vacaciones", 3, "Pedido de vacaciones para la primera quincena del mes.", null));
        cola.encolar(new SolicitudRRHH(2, col, "Permiso", 1, "Permiso médico con cita programada en horas de mañana.", null));
        cola.encolar(new SolicitudRRHH(3, col, "Constancia", 2, "Constancia de trabajo solicitada para trámite bancario.", null));
        cola.encolar(new SolicitudRRHH(4, col, "Permiso", 1, "Permiso urgente por trámite familiar fuera de oficina.", null));
        assertEquals(2, cola.atender().id);
        assertEquals(4, cola.atender().id);
        assertEquals(3, cola.atender().id);
        assertEquals(1, cola.atender().id);
        assertTrue(cola.estaVacia());

        Pila<String> pila = new Pila<>();
        assertThrows(IllegalArgumentException.class, pila::desapilar);
        pila.apilar("M1");
        pila.apilar("M2");
        pila.apilar("M3");
        assertEquals("M3", pila.ver());
        assertEquals("M3", pila.desapilar());
        assertEquals("M2", pila.desapilar());
        assertEquals("M1", pila.desapilar());
        assertTrue(pila.estaVacia());
    }

    @Test
    @Order(4)
    void probarDatosInicialesYReglasDeNegocio() {
        assertTrue(conexionPrueba.estaDisponible());
        assertTrue(sistema.getEstadoBaseDatos().contains("MariaDB"));
        assertEquals(8, sistema.getColaboradores().size());
        assertEquals(2, sistema.getMovimientos().size());
        assertEquals(3, sistema.getPendientes().size());
        assertEquals(3, sistema.getSolicitudes().size());
        assertNotNull(sistema.buscarArea("AREA-0000"));
        assertNotNull(sistema.buscarArea("AREA-0006"));

        assertThrows(IllegalArgumentException.class, () ->
                sistema.registrarArea("A-1", "Invalida", "Área", "Resp", "AREA-0000", true));
        assertThrows(IllegalArgumentException.class, () ->
                sistema.registrarColaborador("C-1", "12345678", "Ana", "Gomez", "Analista", "AREA-0001", "2024-01-01"));
        assertThrows(IllegalArgumentException.class, () ->
                sistema.registrarColaborador("COL-0050", "70112233", "Ana", "Gomez", "Analista", "AREA-0001", "2024-01-01"));
        assertThrows(IllegalArgumentException.class, () ->
                sistema.registrarColaborador("COL-0050", "80112233", "Ana", "Gomez", "Analista", "AREA-0001",
                        LocalDate.now().plusDays(1).toString()));
        assertThrows(IllegalArgumentException.class, () ->
                sistema.registrarSolicitud("COL-0001", "Permiso", 2, "Muy corto", null));

        assertThrows(IllegalArgumentException.class, () -> sistema.cambiarEstadoArea("AREA-0000"));
        assertThrows(IllegalArgumentException.class, () -> sistema.eliminarArea("AREA-0000"));
        assertThrows(IllegalArgumentException.class, () -> sistema.cambiarEstadoArea("AREA-0001"));
        assertThrows(IllegalArgumentException.class, () -> sistema.eliminarArea("AREA-0001"));
        assertThrows(IllegalArgumentException.class, () -> sistema.eliminarArea("AREA-0006"));

        AreaOrganizacional padreTemp = sistema.registrarArea("AREA-0080", "Área Temporal", "Área", "Resp", "AREA-0002", true);
        AreaOrganizacional hijaTemp = sistema.registrarArea("AREA-0081", "Equipo Temporal", "Equipo", "Resp", "AREA-0080", true);
        assertThrows(IllegalArgumentException.class, () -> sistema.cambiarEstadoArea("AREA-0080"));
        sistema.cambiarEstadoArea("AREA-0081");
        assertFalse(hijaTemp.activa);
        assertThrows(IllegalArgumentException.class, () ->
                sistema.registrarColaborador("COL-0080", "81112233", "Luis", "Diaz", "Analista", "AREA-0081", "2024-02-01"));
        sistema.cambiarEstadoArea("AREA-0080");
        assertFalse(padreTemp.activa);
        assertThrows(IllegalArgumentException.class, () -> sistema.cambiarEstadoArea("AREA-0081"));
        sistema.cambiarEstadoArea("AREA-0080");
        sistema.cambiarEstadoArea("AREA-0081");
        sistema.eliminarArea("AREA-0081");
        sistema.eliminarArea("AREA-0080");
        assertNull(sistema.buscarArea("AREA-0080"));

        Colaborador colTemp = sistema.registrarColaborador("COL-0085", "82223344", "Elena", "Castro", "Asistente", "AREA-0004", "2024-03-10");
        sistema.eliminarColaborador("COL-0085");
        assertNull(sistema.buscarColaborador(colTemp.codigo));

        Colaborador colBaja = sistema.registrarColaborador("COL-0086", "83334455", "Marco", "Rios", "Analista", "AREA-0004", "2024-04-01");
        Movimiento movBaja = sistema.registrarMovimiento("COL-0086", "Baja", null, null);
        assertFalse(colBaja.activo);
        assertThrows(IllegalArgumentException.class, () -> sistema.eliminarColaborador("COL-0086"));
        assertThrows(IllegalArgumentException.class, () ->
                sistema.registrarColaborador("COL-0087", "83334455", "Otro", "Nombre", "Analista", "AREA-0004", "2024-05-01"));
        assertThrows(IllegalArgumentException.class, () ->
                sistema.registrarSolicitud("COL-0086", "Vacaciones", 1, "Solicitud invalida para colaborador de baja.", null));

        SolicitudRRHH solBaja = sistema.registrarSolicitud("COL-0086", "Constancia", 1,
                "Constancia de cese laboral para trámite en la AFP.", String.valueOf(movBaja.id));
        SolicitudRRHH atendida1 = sistema.atenderSolicitud("APROBADA");
        assertEquals("APROBADA", atendida1.estado);
        assertNotNull(atendida1.cierre);
        if (atendida1.id != solBaja.id) {
            SolicitudRRHH atendida2 = sistema.atenderSolicitud("APROBADA");
            assertEquals(solBaja.id, atendida2.id);
        }
        assertThrows(IllegalArgumentException.class, () -> sistema.revertirUltimo());

        Movimiento movReinc = sistema.registrarMovimiento("COL-0086", "Reincorporación", "AREA-0004", "Especialista");
        assertTrue(colBaja.activo);
        assertEquals("Especialista", colBaja.puesto);
        Movimiento movRevertido = sistema.revertirUltimo();
        assertEquals(movReinc.id, movRevertido.id);
        assertTrue(movRevertido.revertido);
        assertFalse(colBaja.activo);
        assertEquals("Analista", colBaja.puesto);
    }

    @Test
    @Order(5)
    void probarPersistenciaRealEnMariaDB() {
        AreaOrganizacional nuevaArea = sistema.registrarArea("AREA-0099", "Equipo QA", "Equipo", "Laura Vega", "AREA-0003", true);
        Colaborador nuevoCol = sistema.registrarColaborador("COL-0099", "89990011", "Pedro", "Silva", "Analista", "AREA-0099", "2024-06-15");
        Movimiento nuevoMov = sistema.registrarMovimiento("COL-0099", "Cambio de puesto", null, "Especialista");
        SolicitudRRHH nuevaSol = sistema.registrarSolicitud("COL-0099", "Constancia", 1,
                "Constancia de ascenso laboral para actualizar el legajo.", String.valueOf(nuevoMov.id));

        int totalColaboradoresAntes = sistema.getColaboradores().size();
        int totalMovimientosPilaAntes = sistema.getMovimientos().size();
        int totalPendientesAntes = sistema.getPendientes().size();
        int totalSolicitudesAntes = sistema.getSolicitudes().size();

        SistemaRRHHFacade segundaInstancia = SistemaRRHHFacade.crearConConexion(conexionPrueba);

        AreaOrganizacional areaRecargada = segundaInstancia.buscarArea(nuevaArea.codigo);
        assertNotNull(areaRecargada);
        assertEquals("Equipo QA", areaRecargada.nombre);
        assertEquals("AREA-0003", areaRecargada.padre.codigo);

        Colaborador colRecargado = segundaInstancia.buscarColaborador(nuevoCol.codigo);
        assertNotNull(colRecargado);
        assertEquals("89990011", colRecargado.documento);
        assertEquals("Especialista", colRecargado.puesto);
        assertEquals("AREA-0099", colRecargado.area.codigo);
        assertEquals(1, colRecargado.historial.size());

        assertEquals(totalColaboradoresAntes, segundaInstancia.getColaboradores().size());
        assertEquals(totalMovimientosPilaAntes, segundaInstancia.getMovimientos().size());
        assertEquals(totalPendientesAntes, segundaInstancia.getPendientes().size());
        assertEquals(totalSolicitudesAntes, segundaInstancia.getSolicitudes().size());
        assertEquals(nuevoMov.id, segundaInstancia.getMovimientos().ver().id);

        Movimiento movRecargado = segundaInstancia.buscarMovimiento(nuevoMov.id);
        assertNotNull(movRecargado);
        assertEquals("Cambio de puesto", movRecargado.tipo);

        SolicitudRRHH[] solEncontrada = {null};
        segundaInstancia.getSolicitudes().recorrer(s -> {
            if (s.id == nuevaSol.id) {
                solEncontrada[0] = s;
            }
        });
        assertNotNull(solEncontrada[0]);
        assertEquals("PENDIENTE", solEncontrada[0].estado);
        assertNotNull(solEncontrada[0].movimientoAsociado);
        assertEquals(nuevoMov.id, solEncontrada[0].movimientoAsociado.id);
    }

    @Test
    @Order(6)
    void probarExportacionExcelYPdf() throws IOException {
        Path carpetaSalida = directorioTemporal.resolve("exportaciones");
        Path archivoXlsx = carpetaSalida.resolve("consolidado.xlsx");
        Path archivoPdf = carpetaSalida.resolve("consolidado.pdf");

        ExportadorReportes.exportarExcel(sistema, ExportadorReportes.Seccion.values(), archivoXlsx);
        ExportadorReportes.exportarPdf(sistema, ExportadorReportes.Seccion.values(), archivoPdf);

        assertTrue(Files.exists(archivoXlsx));
        assertTrue(Files.size(archivoXlsx) > 1000);
        assertTrue(Files.exists(archivoPdf));
        assertTrue(Files.size(archivoPdf) > 1000);

        Path individualPdf = carpetaSalida.resolve("organigrama.pdf");
        ExportadorReportes.exportarPdf(sistema, new ExportadorReportes.Seccion[]{ExportadorReportes.Seccion.ORGANIGRAMA}, individualPdf);
        assertTrue(Files.exists(individualPdf));
        assertTrue(Files.size(individualPdf) > 500);
    }
}
