package com.sakila.reports;

import com.sakila.exceptions.DataAccessException;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Exportador de resultados a formato JSON. Se implementa a mano (sin librerias
 * externas) para que el proyecto solo dependa del driver de MySQL.
 *
 * <p>El JSON generado es un arreglo de objetos, con dos espacios de
 * indentacion, listo para abrirse en un navegador o consumirse desde otra
 * aplicacion.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class JsonExporter {

    /** Constructor privado: clase de utilidades, no se instancia. */
    private JsonExporter() {
        // Clase utilitaria.
    }

    /**
     * Exporta una lista de filas a un archivo JSON.
     *
     * @param nombre   nombre base del archivo (sin extension)
     * @param columnas columnas a exportar, en orden
     * @param filas    filas a exportar
     * @param carpeta  carpeta de destino
     * @return la ruta del archivo generado
     */
    public static Path exportar(String nombre, List<String> columnas,
                                List<? extends Map<String, ?>> filas, String carpeta) {
        Path destino = Paths.get(carpeta, nombre + ".json");
        try {
            Files.createDirectories(destino.getParent());
            try (BufferedWriter escritor = Files.newBufferedWriter(destino, StandardCharsets.UTF_8)) {
                escritor.write(generar(columnas, filas));
                escritor.newLine();
            }
            return destino;
        } catch (IOException ex) {
            throw new DataAccessException("No se pudo escribir el archivo " + destino.toAbsolutePath(), ex);
        }
    }

    /**
     * Genera el texto JSON de un conjunto de filas.
     *
     * @param columnas columnas a exportar
     * @param filas    filas a exportar
     * @return el documento JSON
     */
    public static String generar(List<String> columnas, List<? extends Map<String, ?>> filas) {
        StringBuilder json = new StringBuilder();
        json.append("[\n");
        for (int i = 0; i < filas.size(); i++) {
            Map<String, ?> fila = filas.get(i);
            json.append("  {\n");
            for (int j = 0; j < columnas.size(); j++) {
                Object valor = fila.get(columnas.get(j));
                json.append("    ").append(cadena(columnas.get(j))).append(": ").append(valorJson(valor));
                json.append(j < columnas.size() - 1 ? ",\n" : "\n");
            }
            json.append(i < filas.size() - 1 ? "  },\n" : "  }\n");
        }
        json.append("]");
        return json.toString();
    }

    /**
     * Convierte un valor al literal JSON que le corresponde.
     *
     * @param valor valor original
     * @return el literal JSON
     */
    private static String valorJson(Object valor) {
        if (valor == null) {
            return "null";
        }
        if (valor instanceof Number) {
            if (valor instanceof BigDecimal) {
                return ((BigDecimal) valor).toPlainString();
            }
            return valor.toString();
        }
        if (valor instanceof Boolean) {
            return valor.toString();
        }
        if (valor instanceof LocalDateTime) {
            return cadena(valor.toString().replace('T', ' '));
        }
        if (valor instanceof LocalDate) {
            return cadena(valor.toString());
        }
        if (valor instanceof java.sql.Timestamp) {
            return cadena(((java.sql.Timestamp) valor).toLocalDateTime().toString().replace('T', ' '));
        }
        return cadena(valor.toString());
    }

    /**
     * Escapa un texto para que sea un literal JSON valido.
     *
     * @param texto texto original
     * @return el texto entre comillas y con los caracteres escapados
     */
    private static String cadena(String texto) {
        if (texto == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 32) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                    break;
            }
        }
        return sb.append('"').toString();
    }

    /**
     * Devuelve las columnas presentes en las filas (cuando no se conocen de
     * antemano).
     *
     * @param filas filas de datos
     * @return la lista de columnas en el orden de la primera fila
     */
    public static List<String> columnas(List<? extends Map<String, ?>> filas) {
        List<String> columnas = new ArrayList<String>();
        if (!filas.isEmpty()) {
            columnas.addAll(filas.get(0).keySet());
        }
        return columnas;
    }
}
