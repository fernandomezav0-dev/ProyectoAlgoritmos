/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistencia;

import ch.vorburger.exec.ManagedProcessException;
import ch.vorburger.mariadb4j.DB;
import ch.vorburger.mariadb4j.DBConfiguration;
import ch.vorburger.mariadb4j.DBConfigurationBuilder;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 *
 * @author FERNANDO
 */
public final class ConexionBD implements IConexionBD {

    private static final String NOMBRE_BD = "rrhh_db";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";
    private static final String RUTA_SCHEMA = "sql/schema.sql";

    private static volatile ConexionBD instancia;

    private final Path directorioDatos;
    private DB baseDatos;
    private int puerto;
    private volatile boolean disponible;
    private boolean hookRegistrado;

    private ConexionBD(Path directorioDatos) {
        this.directorioDatos = directorioDatos.toAbsolutePath().normalize();
    }

    public static ConexionBD getInstancia() {
        if (instancia == null) {
            synchronized (ConexionBD.class) {
                if (instancia == null) {
                    instancia = new ConexionBD(Paths.get("datos", "mariadb"));
                }
            }
        }
        return instancia;
    }

    public static ConexionBD crearParaDirectorio(Path directorio) {
        if (directorio == null) {
            throw new IllegalArgumentException("Falta indicar el directorio de datos.");
        }
        return new ConexionBD(directorio);
    }

    private synchronized void iniciarSiNecesario() throws SQLException {
        if (disponible && baseDatos != null) {
            return;
        }
        try {
            Files.createDirectories(directorioDatos);
            boolean inicializado = Files.exists(directorioDatos.resolve("mysql"))
                    || Files.exists(directorioDatos.resolve("my.ini"));
            DBConfigurationBuilder configBuilder = DBConfigurationBuilder.newBuilder();
            configBuilder.setPort(0);
            configBuilder.setDataDir(directorioDatos.toString());
            configBuilder.setDeletingTemporaryBaseAndDataDirsOnShutdown(false);
            DBConfiguration config = configBuilder.build();
            puerto = config.getPort();
            baseDatos = BaseDatosPortable.abrirOCrear(config, inicializado);
            baseDatos.start();
            crearBaseDatosSiNoExiste();
            ejecutarSchema();
            disponible = true;
            if (!hookRegistrado) {
                Runtime.getRuntime().addShutdownHook(new Thread(this::detener));
                hookRegistrado = true;
            }
        } catch (ManagedProcessException | IOException ex) {
            detener();
            throw new SQLException("No se pudo iniciar MariaDB: " + ex.getMessage(), ex);
        }
    }

    private void crearBaseDatosSiNoExiste() throws SQLException {
        String urlServidor = "jdbc:mariadb://localhost:" + puerto + "/";
        try (Connection conn = DriverManager.getConnection(urlServidor, USUARIO, CLAVE);
                Statement st = conn.createStatement()) {
            st.execute("CREATE DATABASE IF NOT EXISTS " + NOMBRE_BD);
        }
    }

    private void ejecutarSchema() throws SQLException, IOException {
        String script = leerSchema();
        String[] sentencias = script.split(";");
        try (Connection conn = abrirConexionDirecta();
                Statement st = conn.createStatement()) {
            for (String sentencia : sentencias) {
                String sql = sentencia.trim();
                if (!sql.isEmpty()) {
                    st.execute(sql);
                }
            }
        }
    }

    private String leerSchema() throws IOException {
        InputStream in = ConexionBD.class.getClassLoader().getResourceAsStream(RUTA_SCHEMA);
        if (in == null) {
            throw new IOException("No se encontró el esquema SQL: " + RUTA_SCHEMA);
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                sb.append(linea).append('\n');
            }
        }
        return sb.toString();
    }

    private Connection abrirConexionDirecta() throws SQLException {
        String url = "jdbc:mariadb://localhost:" + puerto + "/" + NOMBRE_BD;
        return DriverManager.getConnection(url, USUARIO, CLAVE);
    }

    @Override
    public Connection obtenerConexion() throws SQLException {
        iniciarSiNecesario();
        return abrirConexionDirecta();
    }

    @Override
    public String getDescripcionMotor() {
        return "MariaDB 10.11 Portable (puerto " + puerto + ")";
    }

    @Override
    public boolean estaDisponible() {
        return disponible;
    }

    @Override
    public synchronized void detener() {
        disponible = false;
        if (baseDatos != null) {
            try {
                baseDatos.stop();
            } catch (ManagedProcessException ex) {
            } finally {
                baseDatos = null;
            }
        }
    }

    private static final class BaseDatosPortable extends DB {

        private BaseDatosPortable(DBConfiguration config) {
            super(config);
        }

        private static DB abrirOCrear(DBConfiguration config, boolean inicializado) throws ManagedProcessException {
            BaseDatosPortable db = new BaseDatosPortable(config);
            db.prepareDirectories();
            db.unpackEmbeddedDb();
            if (!inicializado) {
                db.install();
            }
            return db;
        }
    }
}
