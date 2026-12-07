package com.sakila.views;

import com.sakila.exceptions.DataAccessException;
import com.sakila.exceptions.ValidationException;
import com.sakila.reports.ReportService;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Vista del modulo de reportes y estadisticas. Imprime los indicadores y
 * ofrece exportarlos a CSV o JSON.
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class ReportView {

    /** Servicio de reportes y estadisticas. */
    private final ReportService servicio = new ReportService();

    /**
     * Muestra el menu de reportes hasta que el usuario elija volver.
     */
    public void mostrar() {
        while (true) {
            int opcion = new Menu("REPORTES Y ESTADISTICAS")
                    .agregar("Listado de una tabla o vista")
                    .agregar("Exportar una tabla a CSV")
                    .agregar("Exportar una tabla a JSON")
                    .agregar("Exportar TODAS las tablas (CSV + JSON)")
                    .agregar("Resumen general del negocio")
                    .agregar("Estadisticas de peliculas en inventario")
                    .agregar("Aging de cuentas por cobrar")
                    .agregar("Aging de cuentas por cobrar por cliente")
                    .agregar("Rentas por tienda / ciudad / pais / cliente")
                    .agregar("Cobros por tienda / ciudad / pais / cliente")
                    .agregar("Peliculas mas rentadas")
                    .agregar("Actores y peliculas (resumen y ranking)")
                    .agregar("Rentas por categoria")
                    .agregar("Estado de las rentas abiertas")
                    .agregar("Generar paquete completo de reportes")
                    .mostrar();
            if (opcion == 0) {
                return;
            }
            try {
                switch (opcion) {
                    case 1:
                        listarTabla();
                        break;
                    case 2:
                        exportarTabla("csv");
                        break;
                    case 3:
                        exportarTabla("json");
                        break;
                    case 4:
                        exportarTodo();
                        break;
                    case 5:
                        mostrar("RESUMEN GENERAL", servicio.getEstadisticas().resumenGeneral(), "resumen_general");
                        break;
                    case 6:
                        mostrar("ESTADISTICAS DE PELICULAS EN INVENTARIO",
                                servicio.getEstadisticas().estadisticasPeliculas(), "estadisticas_peliculas");
                        break;
                    case 7:
                        mostrar("AGING DE CUENTAS POR COBRAR",
                                servicio.getEstadisticas().agingCuentasPorCobrar(), "aging_cuentas_por_cobrar");
                        break;
                    case 8:
                        mostrar("AGING DE CUENTAS POR COBRAR POR CLIENTE",
                                servicio.getEstadisticas().agingPorCliente(30), "aging_por_cliente");
                        break;
                    case 9:
                        submenuRentas();
                        break;
                    case 10:
                        submenuPagos();
                        break;
                    case 11:
                        mostrar("PELICULAS MAS RENTADAS", servicio.getEstadisticas().peliculasMasRentadas(20),
                                "peliculas_mas_rentadas");
                        break;
                    case 12:
                        mostrar("RESUMEN DE ACTORES", servicio.getEstadisticas().resumenActores(), "resumen_actores");
                        mostrar("ACTORES CON MAS PELICULAS",
                                servicio.getEstadisticas().actoresConMasPeliculas(20), "actores_con_mas_peliculas");
                        break;
                    case 13:
                        mostrar("RENTAS POR CATEGORIA", servicio.getEstadisticas().rentasPorCategoria(),
                                "rentas_por_categoria");
                        break;
                    case 14:
                        mostrar("ESTADO DE LAS RENTAS ABIERTAS",
                                servicio.getEstadisticas().estadoRentasAbiertas(), "estado_rentas_abiertas");
                        break;
                    case 15:
                        generarPaquete();
                        break;
                    default:
                        break;
                }
            } catch (ValidationException ex) {
                System.out.println("\n[!] " + ex.getMessage());
            } catch (DataAccessException ex) {
                System.out.println("\n[!] Error de base de datos: " + ex.getMessage());
            }
            ConsoleInput.pausa();
        }
    }

    /**
     * Muestra el submenu de rentas agrupadas.
     */
    private void submenuRentas() {
        int opcion = new Menu("RENTAS AGRUPADAS")
                .agregar("Por tienda")
                .agregar("Por ciudad")
                .agregar("Por pais")
                .agregar("Por cliente (top 30)")
                .mostrar();
        switch (opcion) {
            case 1:
                mostrar("RENTAS POR TIENDA", servicio.getEstadisticas().rentasPorTienda(), "rentas_por_tienda");
                break;
            case 2:
                mostrar("RENTAS POR CIUDAD", servicio.getEstadisticas().rentasPorCiudad(), "rentas_por_ciudad");
                break;
            case 3:
                mostrar("RENTAS POR PAIS", servicio.getEstadisticas().rentasPorPais(), "rentas_por_pais");
                break;
            case 4:
                mostrar("RENTAS POR CLIENTE", servicio.getEstadisticas().rentasPorCliente(30), "rentas_por_cliente");
                break;
            default:
                break;
        }
    }

    /**
     * Muestra el submenu de cobros agrupados.
     */
    private void submenuPagos() {
        int opcion = new Menu("COBROS AGRUPADOS")
                .agregar("Por tienda")
                .agregar("Por ciudad")
                .agregar("Por pais")
                .agregar("Por cliente (top 30)")
                .mostrar();
        switch (opcion) {
            case 1:
                mostrar("COBROS POR TIENDA", servicio.getEstadisticas().pagosPorTienda(), "pagos_por_tienda");
                break;
            case 2:
                mostrar("COBROS POR CIUDAD", servicio.getEstadisticas().pagosPorCiudad(), "pagos_por_ciudad");
                break;
            case 3:
                mostrar("COBROS POR PAIS", servicio.getEstadisticas().pagosPorPais(), "pagos_por_pais");
                break;
            case 4:
                mostrar("COBROS POR CLIENTE", servicio.getEstadisticas().pagosPorCliente(30), "pagos_por_cliente");
                break;
            default:
                break;
        }
    }

    /**
     * Lista una tabla o vista de la base de datos.
     */
    private void listarTabla() {
        String tabla = elegirTabla();
        if (tabla == null) {
            return;
        }
        List<Map<String, Object>> filas = servicio.listar(tabla);
        List<Map<String, Object>> muestra = filas;
        if (filas.size() > 25) {
            muestra = new ArrayList<Map<String, Object>>(filas.subList(0, 25));
        }
        TablePrinter.imprimir("Tabla " + tabla, TablePrinter.aTexto(muestra));
        if (filas.size() > muestra.size()) {
            System.out.println("Mostrando " + muestra.size() + " de " + filas.size() + " filas.");
        }
        if (ConsoleInput.confirmar("¿Desea exportar esta tabla?")) {
            exportarFilas(tabla, tabla, filas);
        }
    }

    /**
     * Exporta una tabla a un formato.
     *
     * @param formato formato de salida
     */
    private void exportarTabla(String formato) {
        String tabla = elegirTabla();
        if (tabla == null) {
            return;
        }
        Path archivo = servicio.exportar(tabla, formato, com.sakila.config.AppConfig.get().carpetaReportes() + "/tablas");
        System.out.println("\n[OK] Archivo generado: " + archivo.toAbsolutePath());
    }

    /**
     * Exporta todas las tablas y vistas.
     */
    private void exportarTodo() {
        if (!ConsoleInput.confirmar("¿Exportar todas las tablas y vistas a CSV y JSON?")) {
            return;
        }
        List<Path> archivos = servicio.exportarTodo("csv");
        archivos.addAll(servicio.exportarTodo("json"));
        System.out.println("\n[OK] Se generaron " + archivos.size() + " archivos.");
        for (Path archivo : archivos) {
            System.out.println("   - " + archivo.toAbsolutePath());
        }
    }

    /**
     * Genera el paquete completo de reportes.
     */
    private void generarPaquete() {
        if (!ConsoleInput.confirmar("¿Generar el paquete completo de reportes (tablas + estadisticas)?")) {
            return;
        }
        System.out.println("\nGenerando reportes...");
        List<Path> archivos = servicio.generarPaqueteCompleto();
        System.out.println("[OK] Se generaron " + archivos.size() + " archivos en la carpeta de reportes.");
    }

    /**
     * Pide al usuario que elija una tabla o vista.
     *
     * @return el nombre de la tabla elegida o <code>null</code>
     */
    private String elegirTabla() {
        List<String> tablas = servicio.tablas();
        Menu menu = new Menu("Seleccione la tabla o vista");
        for (String tabla : tablas) {
            menu.agregar(tabla);
        }
        int opcion = menu.mostrar();
        return opcion == 0 ? null : tablas.get(opcion - 1);
    }

    /**
     * Imprime un resultado estadistico y ofrece exportarlo.
     *
     * @param titulo  titulo del reporte
     * @param filas   filas del reporte
     * @param archivo nombre base del archivo de exportacion
     */
    private void mostrar(String titulo, List<Map<String, Object>> filas, String archivo) {
        TablePrinter.imprimir(titulo, TablePrinter.aTexto(filas));
        if (ConsoleInput.confirmar("¿Exportar este reporte a CSV o JSON?")) {
            exportarFilas(archivo, titulo, filas);
        }
    }

    /**
     * Pide el formato y exporta un conjunto de filas.
     *
     * @param nombre nombre base del archivo
     * @param titulo titulo del reporte
     * @param filas  filas a exportar
     */
    private void exportarFilas(String nombre, String titulo, List<Map<String, Object>> filas) {
        String formato = ConsoleInput.leer("Formato (csv/json)").toLowerCase();
        if (!"csv".equals(formato) && !"json".equals(formato)) {
            System.out.println("Formato no reconocido; no se exporto el reporte.");
            return;
        }
        Path archivo = servicio.exportarFilas(nombre, new ArrayList<String>(filas.get(0).keySet()), filas, formato);
        System.out.println("\n[OK] Reporte exportado: " + archivo.toAbsolutePath());
    }
}
