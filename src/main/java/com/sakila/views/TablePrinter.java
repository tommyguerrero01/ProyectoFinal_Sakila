package com.sakila.views;

import com.sakila.util.Formats;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Impresor de tablas para la consola. Recibe listas de mapas
 * (columna &rarr; valor) y calcula el ancho de cada columna.
 *
 * <p>Usa comodines (<code>List&lt;? extends Map&lt;String, ?&gt;&gt;</code>) para
 * aceptar listas de entidades, de mapas de texto o de resultados de reportes
 * sin duplicar metodos.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class TablePrinter {

    /** Ancho maximo de una columna. */
    private static final int ANCHO_MAXIMO = 34;

    /** Constructor privado: clase de utilidades, no se instancia. */
    private TablePrinter() {
        // Clase utilitaria.
    }

    /**
     * Imprime una tabla con titulo.
     *
     * @param titulo titulo de la tabla
     * @param filas  filas a imprimir
     */
    public static void imprimir(String titulo, List<? extends Map<String, ?>> filas) {
        System.out.println();
        System.out.println("=== " + titulo + " ===");
        if (filas == null || filas.isEmpty()) {
            System.out.println("(sin registros)");
            return;
        }
        List<String> columnas = new ArrayList<String>(filas.get(0).keySet());
        List<Integer> anchos = calcularAnchos(columnas, filas);
        System.out.println(linea('+', '-', anchos));
        System.out.println(fila(columnas, anchos));
        System.out.println(linea('+', '=', anchos));
        for (Map<String, ?> fila : filas) {
            List<String> valores = new ArrayList<String>();
            for (String columna : columnas) {
                Object valor = fila.get(columna);
                valores.add(valor == null ? "-" : valor.toString());
            }
            System.out.println(fila(valores, anchos));
        }
        System.out.println(linea('+', '-', anchos));
        System.out.println("Total de registros: " + filas.size());
    }

    /**
     * Imprime un solo registro como pares etiqueta / valor.
     *
     * @param titulo titulo del detalle
     * @param datos  mapa con los datos del registro
     */
    public static void detalle(String titulo, Map<String, ?> datos) {
        System.out.println();
        System.out.println("=== " + titulo + " ===");
        int ancho = 0;
        for (Map.Entry<String, ?> entrada : datos.entrySet()) {
            ancho = Math.max(ancho, entrada.getKey().length());
        }
        StringBuilder separador = new StringBuilder();
        for (int i = 0; i < ancho + 42; i++) {
            separador.append('-');
        }
        System.out.println(separador);
        for (Map.Entry<String, ?> entrada : datos.entrySet()) {
            System.out.println(Formats.ajustar(entrada.getKey(), ancho) + " : "
                    + (entrada.getValue() == null ? "-" : entrada.getValue()));
        }
        System.out.println(separador);
    }

    /**
     * Imprime una tabla sin titulo.
     *
     * @param filas filas a imprimir
     */
    public static void imprimir(List<? extends Map<String, ?>> filas) {
        imprimir("Resultado", filas);
    }

    /**
     * Calcula el ancho de cada columna segun los datos.
     *
     * @param columnas nombres de las columnas
     * @param filas    filas de datos
     * @return la lista de anchos
     */
    private static List<Integer> calcularAnchos(List<String> columnas,
                                                List<? extends Map<String, ?>> filas) {
        List<Integer> anchos = new ArrayList<Integer>();
        for (String columna : columnas) {
            int ancho = columna.length();
            for (Map<String, ?> fila : filas) {
                Object valor = fila.get(columna);
                if (valor != null) {
                    ancho = Math.max(ancho, valor.toString().length());
                }
            }
            anchos.add(Math.min(ancho, ANCHO_MAXIMO));
        }
        return anchos;
    }

    /**
     * Arma una linea de separacion.
     *
     * @param esquina caracter de las esquinas
     * @param relleno caracter del relleno
     * @param anchos  anchos de las columnas
     * @return la linea dibujada
     */
    private static String linea(char esquina, char relleno, List<Integer> anchos) {
        StringBuilder sb = new StringBuilder();
        sb.append(esquina);
        for (Integer ancho : anchos) {
            for (int i = 0; i < ancho + 2; i++) {
                sb.append(relleno);
            }
            sb.append(esquina);
        }
        return sb.toString();
    }

    /**
     * Arma una fila con sus valores ajustados al ancho.
     *
     * @param valores textos de la fila
     * @param anchos  anchos de las columnas
     * @return la fila dibujada
     */
    private static String fila(List<String> valores, List<Integer> anchos) {
        StringBuilder sb = new StringBuilder();
        sb.append('|');
        for (int i = 0; i < anchos.size(); i++) {
            String valor = i < valores.size() ? valores.get(i) : "";
            sb.append(' ').append(Formats.ajustar(valor, anchos.get(i))).append(' ').append('|');
        }
        return sb.toString();
    }

    /**
     * Convierte cualquier valor en texto para las tablas.
     *
     * @param valor valor original
     * @return el texto formateado
     */
    public static String texto(Object valor) {
        if (valor == null) {
            return "-";
        }
        if (valor instanceof BigDecimal) {
            return Formats.dinero((BigDecimal) valor);
        }
        if (valor instanceof LocalDateTime) {
            return Formats.fechaHora((LocalDateTime) valor);
        }
        if (valor instanceof LocalDate) {
            return Formats.fecha((LocalDate) valor);
        }
        if (valor instanceof Timestamp) {
            return Formats.fechaHora(((Timestamp) valor).toLocalDateTime());
        }
        if (valor instanceof java.sql.Date) {
            return Formats.fecha(((java.sql.Date) valor).toLocalDate());
        }
        return valor.toString();
    }

    /**
     * Convierte una lista de mapas con valores de cualquier tipo en una lista
     * de mapas de texto (para exportar o imprimir sin columnas nulas).
     *
     * @param filas filas originales
     * @return las filas convertidas a texto
     */
    public static List<Map<String, String>> aTexto(List<? extends Map<String, ?>> filas) {
        List<Map<String, String>> resultado = new ArrayList<Map<String, String>>();
        for (Map<String, ?> fila : filas) {
            Map<String, String> nueva = new LinkedHashMap<String, String>();
            for (Map.Entry<String, ?> entrada : fila.entrySet()) {
                nueva.put(entrada.getKey(), texto(entrada.getValue()));
            }
            resultado.add(nueva);
        }
        return resultado;
    }
}
