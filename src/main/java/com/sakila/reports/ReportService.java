package com.sakila.reports;

import com.sakila.config.AppConfig;
import com.sakila.data.JdbcHelper;
import com.sakila.exceptions.ValidationException;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Servicio de reportes. Permite listar cualquier tabla o vista de sakila,
 * exportarla a CSV y JSON, y generar el paquete completo de reportes
 * estadisticos.
 *
 * <p>El nombre de la tabla se valida con una expresion regular y contra el
 * catalogo de la base de datos, de modo que no se pueda inyectar SQL.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class ReportService {

    /** Patron de nombres de tabla validos. */
    private static final Pattern TABLA_VALIDA = Pattern.compile("^[A-Za-z][A-Za-z0-9_]{0,63}$");

    /** Servicio de estadisticas. */
    private final StatisticsService estadisticas = new StatisticsService();

    /**
     * Devuelve el servicio de estadisticas.
     *
     * @return el servicio de estadisticas
     */
    public StatisticsService getEstadisticas() {
        return estadisticas;
    }

    /**
     * Devuelve las tablas y vistas de la base de datos sakila.
     *
     * @return la lista de nombres de tablas y vistas
     */
    public List<String> tablas() {
        List<String> nombres = new ArrayList<String>();
        List<Map<String, Object>> filas = JdbcHelper.consultar(
                "SELECT table_name AS nombre, table_type AS tipo FROM information_schema.tables "
                        + "WHERE table_schema = DATABASE() ORDER BY table_type, table_name");
        for (Map<String, Object> fila : filas) {
            nombres.add(String.valueOf(fila.get("nombre")));
        }
        return nombres;
    }

    /**
     * Comprueba si un nombre corresponde a una tabla o vista existente.
     *
     * @param tabla nombre de la tabla
     * @return <code>true</code> si existe
     */
    public boolean existe(String tabla) {
        if (tabla == null || !TABLA_VALIDA.matcher(tabla).matches()) {
            return false;
        }
        return JdbcHelper.consultaLong(
                "SELECT COUNT(*) FROM information_schema.tables "
                        + "WHERE table_schema = DATABASE() AND table_name = ?", tabla) > 0;
    }

    /**
     * Devuelve las columnas de una tabla o vista.
     *
     * @param tabla nombre de la tabla
     * @return la lista de columnas
     */
    public List<String> columnas(String tabla) {
        validarTabla(tabla);
        return JdbcHelper.columnas("SELECT * FROM " + tabla);
    }

    /**
     * Devuelve todas las filas de una tabla o vista.
     *
     * @param tabla nombre de la tabla
     * @return la lista de filas (columna &rarr; valor)
     */
    public List<Map<String, Object>> listar(String tabla) {
        validarTabla(tabla);
        return JdbcHelper.consultar("SELECT * FROM " + tabla);
    }

    /**
     * Exporta una tabla o vista a CSV o JSON.
     *
     * @param tabla   nombre de la tabla
     * @param formato formato de salida (<code>csv</code> o <code>json</code>)
     * @param carpeta carpeta de destino
     * @return la ruta del archivo generado
     */
    public Path exportar(String tabla, String formato, String carpeta) {
        validarTabla(tabla);
        List<String> columnas = columnas(tabla);
        List<Map<String, Object>> filas = listar(tabla);
        if ("csv".equalsIgnoreCase(formato)) {
            return CsvExporter.exportar(tabla, columnas, filas, carpeta);
        }
        if ("json".equalsIgnoreCase(formato)) {
            return JsonExporter.exportar(tabla, columnas, filas, carpeta);
        }
        throw new ValidationException("Formato no soportado: " + formato + ". Use csv o json.");
    }

    /**
     * Exporta todas las tablas y vistas de sakila.
     *
     * @param formato formato de salida (<code>csv</code> o <code>json</code>)
     * @return la lista de archivos generados
     */
    public List<Path> exportarTodo(String formato) {
        List<Path> archivos = new ArrayList<Path>();
        String carpeta = AppConfig.get().carpetaReportes();
        for (String tabla : tablas()) {
            archivos.add(exportar(tabla, formato, carpeta + "/tablas"));
        }
        return archivos;
    }

    /**
     * Exporta un conjunto de filas estadisticas a CSV o JSON.
     *
     * @param nombre  nombre base del archivo
     * @param columnas columnas a exportar
     * @param filas   filas a exportar
     * @param formato formato de salida
     * @return la ruta del archivo generado
     */
    public Path exportarFilas(String nombre, List<String> columnas,
                              List<? extends Map<String, ?>> filas, String formato) {
        String carpeta = AppConfig.get().carpetaReportes() + "/estadisticas";
        if ("csv".equalsIgnoreCase(formato)) {
            return CsvExporter.exportar(nombre, columnas, filas, carpeta);
        }
        if ("json".equalsIgnoreCase(formato)) {
            return JsonExporter.exportar(nombre, columnas, filas, carpeta);
        }
        throw new ValidationException("Formato no soportado: " + formato + ". Use csv o json.");
    }

    /**
     * Genera el paquete completo de reportes: todas las tablas en CSV y JSON y
     * los indicadores estadisticos en ambos formatos.
     *
     * @return la lista de archivos generados
     */
    public List<Path> generarPaqueteCompleto() {
        List<Path> archivos = new ArrayList<Path>();
        archivos.addAll(exportarTodo("csv"));
        archivos.addAll(exportarTodo("json"));
        archivos.addAll(exportarEstadisticas("csv"));
        archivos.addAll(exportarEstadisticas("json"));
        return archivos;
    }

    /**
     * Exporta todos los indicadores estadisticos a un formato.
     *
     * @param formato formato de salida (<code>csv</code> o <code>json</code>)
     * @return la lista de archivos generados
     */
    public List<Path> exportarEstadisticas(String formato) {
        List<Path> archivos = new ArrayList<Path>();
        List<Map<String, Object>> resumen = estadisticas.resumenGeneral();
        archivos.add(exportarFilas("resumen_general", new ArrayList<String>(resumen.get(0).keySet()),
                resumen, formato));

        List<Map<String, Object>> peliculas = estadisticas.estadisticasPeliculas();
        archivos.add(exportarFilas("estadisticas_peliculas",
                new ArrayList<String>(peliculas.get(0).keySet()), peliculas, formato));

        List<Map<String, Object>> aging = estadisticas.agingCuentasPorCobrar();
        archivos.add(exportarFilas("aging_cuentas_por_cobrar", columnasDe(aging), aging, formato));

        List<Map<String, Object>> agingCliente = estadisticas.agingPorCliente(30);
        archivos.add(exportarFilas("aging_por_cliente", columnasDe(agingCliente), agingCliente, formato));

        List<Map<String, Object>> rentasTienda = estadisticas.rentasPorTienda();
        archivos.add(exportarFilas("rentas_por_tienda", columnasDe(rentasTienda), rentasTienda, formato));

        List<Map<String, Object>> rentasCiudad = estadisticas.rentasPorCiudad();
        archivos.add(exportarFilas("rentas_por_ciudad", columnasDe(rentasCiudad), rentasCiudad, formato));

        List<Map<String, Object>> rentasPais = estadisticas.rentasPorPais();
        archivos.add(exportarFilas("rentas_por_pais", columnasDe(rentasPais), rentasPais, formato));

        List<Map<String, Object>> rentasCliente = estadisticas.rentasPorCliente(30);
        archivos.add(exportarFilas("rentas_por_cliente", columnasDe(rentasCliente), rentasCliente, formato));

        List<Map<String, Object>> pagosTienda = estadisticas.pagosPorTienda();
        archivos.add(exportarFilas("pagos_por_tienda", columnasDe(pagosTienda), pagosTienda, formato));

        List<Map<String, Object>> pagosCiudad = estadisticas.pagosPorCiudad();
        archivos.add(exportarFilas("pagos_por_ciudad", columnasDe(pagosCiudad), pagosCiudad, formato));

        List<Map<String, Object>> pagosPais = estadisticas.pagosPorPais();
        archivos.add(exportarFilas("pagos_por_pais", columnasDe(pagosPais), pagosPais, formato));

        List<Map<String, Object>> pagosCliente = estadisticas.pagosPorCliente(30);
        archivos.add(exportarFilas("pagos_por_cliente", columnasDe(pagosCliente), pagosCliente, formato));

        List<Map<String, Object>> topPeliculas = estadisticas.peliculasMasRentadas(20);
        archivos.add(exportarFilas("peliculas_mas_rentadas", columnasDe(topPeliculas), topPeliculas, formato));

        List<Map<String, Object>> topActores = estadisticas.actoresConMasPeliculas(20);
        archivos.add(exportarFilas("actores_con_mas_peliculas", columnasDe(topActores), topActores, formato));

        List<Map<String, Object>> resumenActores = estadisticas.resumenActores();
        archivos.add(exportarFilas("resumen_actores", new ArrayList<String>(resumenActores.get(0).keySet()),
                resumenActores, formato));

        List<Map<String, Object>> categorias = estadisticas.rentasPorCategoria();
        archivos.add(exportarFilas("rentas_por_categoria", columnasDe(categorias), categorias, formato));

        List<Map<String, Object>> estado = estadisticas.estadoRentasAbiertas();
        archivos.add(exportarFilas("estado_rentas_abiertas", new ArrayList<String>(estado.get(0).keySet()),
                estado, formato));
        return archivos;
    }

    /**
     * Obtiene las columnas de una lista de filas.
     *
     * @param filas filas de datos
     * @return la lista de columnas
     */
    private List<String> columnasDe(List<? extends Map<String, ?>> filas) {
        return filas.isEmpty() ? new ArrayList<String>() : new ArrayList<String>(filas.get(0).keySet());
    }

    /**
     * Valida que el nombre de la tabla exista y tenga un formato seguro.
     *
     * @param tabla nombre de la tabla
     */
    private void validarTabla(String tabla) {
        if (tabla == null || !TABLA_VALIDA.matcher(tabla).matches()) {
            throw new ValidationException("Nombre de tabla invalido: " + tabla);
        }
        if (!existe(tabla)) {
            throw new ValidationException("La tabla o vista '" + tabla + "' no existe en la base de datos.");
        }
    }
}
