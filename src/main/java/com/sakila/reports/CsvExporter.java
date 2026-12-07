package com.sakila.reports;

import com.sakila.exceptions.DataAccessException;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Exportador de resultados a formato CSV (valores separados por punto y coma,
 * para que Excel en espanol los abra directamente).
 *
 * <p>Incluye la marca <code>BOM</code> de UTF-8 para que las tildes y la letra
 * enie se vean correctamente en Excel.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class CsvExporter {

    /** Separador de columnas. */
    private static final char SEPARADOR = ';';

    /** Formato de fecha para los valores exportados. */
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** Constructor privado: clase de utilidades, no se instancia. */
    private CsvExporter() {
        // Clase utilitaria.
    }

    /**
     * Exporta una lista de filas a un archivo CSV.
     *
     * @param nombre    nombre base del archivo (sin extension)
     * @param columnas  columnas a exportar, en orden
     * @param filas     filas a exportar
     * @param carpeta   carpeta de destino
     * @return la ruta del archivo generado
     */
    public static Path exportar(String nombre, List<String> columnas,
                                List<? extends Map<String, ?>> filas, String carpeta) {
        Path destino = Paths.get(carpeta, nombre + ".csv");
        try {
            Files.createDirectories(destino.getParent());
            try (BufferedWriter escritor = Files.newBufferedWriter(destino, StandardCharsets.UTF_8)) {
                escritor.write('\uFEFF');
                escritor.write(armarEncabezado(columnas));
                escritor.newLine();
                for (Map<String, ?> fila : filas) {
                    escritor.write(armarLinea(fila, columnas));
                    escritor.newLine();
                }
            }
            return destino;
        } catch (IOException ex) {
            throw new DataAccessException("No se pudo escribir el archivo " + destino.toAbsolutePath(), ex);
        }
    }

    /**
     * Arma una linea CSV a partir de las columnas de una fila.
     *
     * @param fila     mapa con los valores
     * @param columnas orden de las columnas
     * @return la linea CSV
     */
    private static String armarLinea(Map<String, ?> fila, List<String> columnas) {
        StringBuilder linea = new StringBuilder();
        for (int i = 0; i < columnas.size(); i++) {
            if (i > 0) {
                linea.append(SEPARADOR);
            }
            Object valor = fila.get(columnas.get(i));
            linea.append(escapar(texto(valor)));
        }
        return linea.toString();
    }

    /**
     * Arma la linea de encabezado del archivo CSV.
     *
     * @param columnas nombres de las columnas
     * @return la linea de encabezado
     */
    private static String armarEncabezado(List<String> columnas) {
        StringBuilder linea = new StringBuilder();
        for (int i = 0; i < columnas.size(); i++) {
            if (i > 0) {
                linea.append(SEPARADOR);
            }
            linea.append(escapar(columnas.get(i)));
        }
        return linea.toString();
    }

    /**
     * Convierte un valor a texto, aplicando el formato adecuado a fechas y
     * numeros.
     *
     * @param valor valor original
     * @return el texto del valor
     */
    private static String texto(Object valor) {
        if (valor == null) {
            return "";
        }
        if (valor instanceof LocalDateTime) {
            return ((LocalDateTime) valor).format(FECHA);
        }
        if (valor instanceof LocalDate) {
            return valor.toString();
        }
        if (valor instanceof java.sql.Timestamp) {
            return ((java.sql.Timestamp) valor).toLocalDateTime().format(FECHA);
        }
        if (valor instanceof java.sql.Date) {
            return valor.toString();
        }
        return valor.toString();
    }

    /**
     * Escapa un valor para CSV: encierra entre comillas si contiene el
     * separador, comillas o saltos de linea, y duplica las comillas internas.
     *
     * @param valor texto a escapar
     * @return el texto seguro para CSV
     */
    private static String escapar(String valor) {
        String texto = valor == null ? "" : valor;
        boolean necesitaComillas = texto.indexOf(SEPARADOR) >= 0 || texto.indexOf('"') >= 0
                || texto.indexOf('\n') >= 0 || texto.indexOf('\r') >= 0;
        if (!necesitaComillas) {
            return texto;
        }
        return '"' + texto.replace("\"", "\"\"") + '"';
    }
}
