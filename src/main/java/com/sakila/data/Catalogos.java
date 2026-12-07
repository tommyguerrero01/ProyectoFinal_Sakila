package com.sakila.data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Cache de catalogos para la interfaz de consola. Permite mostrar el nombre de
 * un registro referenciado por llave foranea (por ejemplo, en lugar de
 * <code>language_id = 1</code> muestra <code>1 - English</code>) y ofrecer la
 * lista de valores validos al capturar una llave foranea.
 *
 * <p>Usa un {@link HashMap} para guardar los catalogos ya consultados, de modo
 * que una tabla de 1000 peliculas no repita consultas de idioma.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class Catalogos {

    /** Cache por tabla: id &rarr; texto descriptivo. */
    private static final Map<String, Map<Integer, String>> CACHE =
            new HashMap<String, Map<Integer, String>>();

    /** Constructor privado: clase de utilidades, no se instancia. */
    private Catalogos() {
        // Clase utilitaria.
    }

    /**
     * Limpia la cache. Se llama despues de crear, modificar o eliminar
     * registros para que los textos mostrados esten actualizados.
     */
    public static synchronized void invalidar() {
        CACHE.clear();
    }

    /**
     * Devuelve el texto descriptivo de una llave foranea.
     *
     * @param tabla nombre de la tabla padre
     * @param id    valor de la llave
     * @return el texto descriptivo o el id como texto si no se encuentra
     */
    public static synchronized String describir(String tabla, Object id) {
        if (id == null) {
            return "-";
        }
        Map<Integer, String> valores = CACHE.get(tabla);
        if (valores == null) {
            valores = cargar(tabla);
            CACHE.put(tabla, valores);
        }
        String texto = valores.get(Integer.valueOf(id.toString()));
        return texto == null ? id.toString() : texto;
    }

    /**
     * Devuelve las opciones validas de una tabla padre en formato
     * <code>id=texto</code>, para mostrarlas en los formularios.
     *
     * @param tabla nombre de la tabla padre
     * @return texto con las opciones separadas por comas
     */
    public static synchronized String opciones(String tabla) {
        Map<Integer, String> valores = CACHE.get(tabla);
        if (valores == null) {
            valores = cargar(tabla);
            CACHE.put(tabla, valores);
        }
        StringBuilder texto = new StringBuilder();
        for (Map.Entry<Integer, String> entrada : valores.entrySet()) {
            if (texto.length() > 0) {
                texto.append(", ");
            }
            texto.append(entrada.getKey()).append('=').append(entrada.getValue());
        }
        return texto.length() == 0 ? "(sin registros)" : texto.toString();
    }

    /**
     * Carga en memoria el catalogo de una tabla.
     *
     * @param tabla nombre de la tabla
     * @return el mapa id &rarr; texto
     */
    private static Map<Integer, String> cargar(String tabla) {
        Map<Integer, String> valores = new HashMap<Integer, String>();
        String etiqueta = expresionEtiqueta(tabla);
        String sql = "SELECT " + tabla + "_id AS id, " + etiqueta + " AS texto FROM " + tabla
                + " ORDER BY texto LIMIT 500";
        List<Map<String, Object>> filas = JdbcHelper.consultar(sql);
        for (Map<String, Object> fila : filas) {
            Object id = fila.get("id");
            Object texto = fila.get("texto");
            if (id != null) {
                valores.put(Integer.valueOf(id.toString()), texto == null ? "" : texto.toString());
            }
        }
        return valores;
    }

    /**
     * Devuelve la expresion SQL que arma el texto descriptivo de una tabla.
     *
     * @param tabla nombre de la tabla
     * @return la expresion SQL de la etiqueta
     */
    private static String expresionEtiqueta(String tabla) {
        if ("actor".equals(tabla) || "customer".equals(tabla) || "staff".equals(tabla)) {
            return "CONCAT(first_name, ' ', last_name)";
        }
        if ("address".equals(tabla)) {
            return "address";
        }
        if ("category".equals(tabla) || "language".equals(tabla)) {
            return "name";
        }
        if ("city".equals(tabla)) {
            return "city";
        }
        if ("country".equals(tabla)) {
            return "country";
        }
        if ("film".equals(tabla)) {
            return "title";
        }
        if ("inventory".equals(tabla)) {
            return "CONCAT('Copia ', inventory_id)";
        }
        if ("rental".equals(tabla)) {
            return "CONCAT('Renta ', rental_id)";
        }
        if ("store".equals(tabla)) {
            return "CONCAT('Tienda ', store_id)";
        }
        return tabla + "_id";
    }
}
