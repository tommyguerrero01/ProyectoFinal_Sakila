package com.sakila.config;

import com.sakila.exceptions.DataAccessException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Configuracion de la aplicacion. Lee el archivo <code>db.properties</code> y
 * permite sobrescribir cada valor por variables de entorno o propiedades de la
 * JVM, de modo que el mismo JAR funcione en cualquier computadora.
 *
 * <p>Orden de prioridad (el primero que exista gana):</p>
 * <ol>
 *   <li>Propiedad de la JVM: <code>-Dsakila.db.user=root</code></li>
 *   <li>Variable de entorno: <code>SAKILA_DB_USER=root</code></li>
 *   <li>Archivo externo: <code>./config/db.properties</code></li>
 *   <li>Archivo incluido en el JAR: <code>/db.properties</code></li>
 * </ol>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class AppConfig {

    /** Nombre del archivo de configuracion. */
    private static final String ARCHIVO = "db.properties";

    /** Unica instancia de la configuracion. */
    private static AppConfig instancia;

    /** Valores leidos del archivo de propiedades. */
    private final Properties propiedades = new Properties();

    /**
     * Constructor privado: carga el archivo de configuracion una sola vez.
     */
    private AppConfig() {
        cargar();
    }

    /**
     * Obtiene la configuracion unica de la aplicacion.
     *
     * @return la instancia de configuracion
     */
    public static synchronized AppConfig get() {
        if (instancia == null) {
            instancia = new AppConfig();
        }
        return instancia;
    }

    /**
     * Carga las propiedades desde el archivo externo (si existe) o desde el
     * classpath (el que viene dentro del JAR).
     */
    private void cargar() {
        Path externo = Paths.get("config", ARCHIVO);
        if (Files.isReadable(externo)) {
            try (InputStream in = Files.newInputStream(externo)) {
                propiedades.load(in);
                return;
            } catch (IOException ex) {
                throw new DataAccessException("No se pudo leer " + externo.toAbsolutePath(), ex);
            }
        }
        try (InputStream in = AppConfig.class.getResourceAsStream("/" + ARCHIVO)) {
            if (in == null) {
                throw new DataAccessException("No se encontro el archivo " + ARCHIVO + " en el classpath.");
            }
            propiedades.load(in);
        } catch (IOException ex) {
            throw new DataAccessException("No se pudo leer " + ARCHIVO + " del classpath.", ex);
        }
    }

    /**
     * Busca un valor aplicando el orden de prioridad documentado en la clase.
     *
     * @param clave nombre de la propiedad (por ejemplo <code>sakila.db.url</code>)
     * @param porDefecto valor a usar si la propiedad no esta definida
     * @return el valor encontrado o el valor por defecto
     */
    private String valor(String clave, String porDefecto) {
        String sistema = System.getProperty(clave);
        if (sistema != null && !sistema.trim().isEmpty()) {
            return sistema.trim();
        }
        String entorno = System.getenv(clave.toUpperCase().replace('.', '_'));
        if (entorno != null && !entorno.trim().isEmpty()) {
            return entorno.trim();
        }
        String archivo = propiedades.getProperty(clave);
        if (archivo != null && !archivo.trim().isEmpty()) {
            return archivo.trim();
        }
        return porDefecto;
    }

    /**
     * URL JDBC de conexion a MySQL.
     *
     * @return la URL configurada
     */
    public String url() {
        return valor("sakila.db.url", "jdbc:mysql://localhost:3306/sakila?useSSL=false&serverTimezone=UTC");
    }

    /**
     * Usuario de la base de datos.
     *
     * @return el usuario configurado
     */
    public String usuario() {
        return valor("sakila.db.user", "root");
    }

    /**
     * Contrasena de la base de datos.
     *
     * @return la contrasena configurada
     */
    public String clave() {
        return valor("sakila.db.password", "");
    }

    /**
     * Nombre de la clase del driver JDBC.
     *
     * @return el driver configurado
     */
    public String driver() {
        return valor("sakila.db.driver", "com.mysql.cj.jdbc.Driver");
    }

    /**
     * Carpeta donde se guardan los reportes exportados.
     *
     * @return la ruta de la carpeta de salida
     */
    public String carpetaReportes() {
        return valor("sakila.report.dir", "salidas");
    }

    /**
     * Cantidad de filas por pagina en los listados de consola.
     *
     * @return el tamano de pagina configurado
     */
    public int filasPorPagina() {
        try {
            return Integer.parseInt(valor("sakila.page.size", "15"));
        } catch (NumberFormatException ex) {
            return 15;
        }
    }

    /**
     * Descripcion corta de la conexion (sin mostrar la contrasena).
     *
     * @return texto con el usuario y la URL configurados
     */
    public String descripcionConexion() {
        return usuario() + " @ " + url();
    }
}
