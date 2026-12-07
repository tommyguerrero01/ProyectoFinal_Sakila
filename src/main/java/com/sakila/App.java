package com.sakila;

import com.sakila.config.AppConfig;
import com.sakila.data.JdbcHelper;
import com.sakila.exceptions.DataAccessException;
import com.sakila.reports.ReportService;
import com.sakila.views.MainView;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

/**
 * Punto de entrada de la aplicacion Sakila ORM Data Manager.
 *
 * <p>Uso:</p>
 * <pre>
 *   java -jar sakila-orm.jar              (interfaz de consola interactiva)
 *   java -jar sakila-orm.jar --reportes   (genera todos los reportes y sale)
 *   java -jar sakila-orm.jar --ayuda      (muestra la ayuda)
 * </pre>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class App {

    /** Constructor privado: clase de arranque. */
    private App() {
        // No se instancia.
    }

    /**
     * Metodo principal de la aplicacion.
     *
     * @param args argumentos de la linea de comandos
     */
    public static void main(String[] args) {
        configurarSalidaUtf8();
        String opcion = args.length > 0 ? args[0].trim().toLowerCase() : "";
        if ("--ayuda".equals(opcion) || "--help".equals(opcion) || "-h".equals(opcion)) {
            ayuda();
            return;
        }
        if ("--reportes".equals(opcion) || "-r".equals(opcion)) {
            generarReportes();
            return;
        }
        try {
            new MainView().iniciar();
        } catch (com.sakila.exceptions.FinDeEntradaException ex) {
            System.out.println("\nSesion finalizada.");
        } catch (DataAccessException ex) {
            System.err.println("[!] Error de base de datos: " + ex.getMessage());
            System.err.println("    Revise el archivo config/db.properties y que MySQL este iniciado.");
            System.exit(1);
        } catch (RuntimeException ex) {
            System.err.println("[!] Error inesperado: " + ex.getMessage());
            System.exit(2);
        }
    }

    /**
     * Configura la salida estandar en UTF-8 para que las tildes y la letra enie
     * se muestren correctamente en la consola.
     */
    private static void configurarSalidaUtf8() {
        try {
            PrintStream salida = new PrintStream(new FileOutputStream(FileDescriptor.out), true,
                    StandardCharsets.UTF_8.name());
            System.setOut(salida);
            PrintStream error = new PrintStream(new FileOutputStream(FileDescriptor.err), true,
                    StandardCharsets.UTF_8.name());
            System.setErr(error);
        } catch (Exception ex) {
            // Si falla, se usa la salida por defecto.
        }
    }

    /**
     * Genera el paquete completo de reportes sin abrir la consola interactiva.
     */
    private static void generarReportes() {
        System.out.println("Sakila ORM Data Manager - generacion de reportes");
        System.out.println("Conexion: " + AppConfig.get().descripcionConexion());
        try {
            String version = com.sakila.data.Db.get().probarConexion();
            System.out.println("Servidor: " + version);
            long tablas = JdbcHelper.consultaLong(
                    "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE()");
            System.out.println("Objetos de la base de datos: " + tablas);
            ReportService servicio = new ReportService();
            System.out.println("Generando archivos...");
            List<Path> archivos = servicio.generarPaqueteCompleto();
            System.out.println("[OK] Se generaron " + archivos.size() + " archivos.");
            for (Path archivo : archivos) {
                System.out.println("   - " + archivo.toAbsolutePath());
            }
        } catch (DataAccessException ex) {
            System.err.println("[!] No se pudieron generar los reportes: " + ex.getMessage());
            System.exit(1);
        } catch (RuntimeException ex) {
            System.err.println("[!] Error inesperado: " + ex.getMessage());
            System.exit(2);
        }
    }

    /**
     * Muestra la ayuda de la linea de comandos.
     */
    private static void ayuda() {
        System.out.println("Sakila ORM Data Manager 1.0.0");
        System.out.println("Proyecto final INF514 - Programacion II (Java) - UASD");
        System.out.println("Autor: Tommy Guerrero - Matricula 100538673");
        System.out.println();
        System.out.println("Uso:");
        System.out.println("  java -jar sakila-orm.jar              Interfaz de consola interactiva");
        System.out.println("  java -jar sakila-orm.jar --reportes   Genera todos los reportes (CSV y JSON)");
        System.out.println("  java -jar sakila-orm.jar --ayuda      Muestra esta ayuda");
        System.out.println();
        System.out.println("Configuracion: edite el archivo config/db.properties");
        System.out.println("  sakila.db.url      URL JDBC de MySQL");
        System.out.println("  sakila.db.user     usuario de la base de datos");
        System.out.println("  sakila.db.password contrasena");
        System.out.println("  sakila.report.dir  carpeta de salida de los reportes");
    }
}
