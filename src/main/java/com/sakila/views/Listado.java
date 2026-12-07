package com.sakila.views;

import com.sakila.data.Catalogos;
import com.sakila.data.EntityMeta;
import com.sakila.data.FieldMeta;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Utilidad para imprimir listas de entidades del modelo. Aprovecha los
 * metadatos para mostrar solo las primeras columnas y traducir las llaves
 * foraneas a su texto descriptivo.
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class Listado {

    /** Constructor privado: clase de utilidades, no se instancia. */
    private Listado() {
        // Clase utilitaria.
    }

    /**
     * Imprime una lista de entidades como tabla de consola.
     *
     * @param titulo titulo de la tabla
     * @param lista  entidades a mostrar
     * @param <T>    tipo de la entidad
     */
    public static <T> void imprimir(String titulo, List<T> lista) {
        if (lista == null || lista.isEmpty()) {
            System.out.println();
            System.out.println("=== " + titulo + " ===");
            System.out.println("(sin registros)");
            return;
        }
        TablePrinter.imprimir(titulo, filas(lista));
    }

    /**
     * Convierte una lista de entidades en filas para imprimir o exportar.
     *
     * @param lista entidades
     * @param <T>   tipo de la entidad
     * @return las filas con las columnas visibles
     */
    @SuppressWarnings("unchecked")
    public static <T> List<Map<String, Object>> filas(List<T> lista) {
        List<Map<String, Object>> filas = new ArrayList<Map<String, Object>>();
        if (lista == null || lista.isEmpty()) {
            return filas;
        }
        EntityMeta<T> meta = EntityMeta.de((Class<T>) lista.get(0).getClass());
        List<FieldMeta> campos = meta.camposParaListado(6);
        for (T entidad : lista) {
            Map<String, Object> fila = new LinkedHashMap<String, Object>();
            for (FieldMeta campo : campos) {
                Object valor = campo.leer(entidad);
                String texto = campo.formatear(entidad);
                if (valor != null && !campo.getReferencia().isEmpty()) {
                    texto = valor + " - " + Catalogos.describir(campo.getReferencia(), valor);
                }
                fila.put(campo.getEtiqueta(), texto);
            }
            filas.add(fila);
        }
        return filas;
    }

    /**
     * Convierte una lista de entidades en filas completas (todas las columnas),
     * para exportar.
     *
     * @param lista entidades
     * @param <T>   tipo de la entidad
     * @return las filas con todas las columnas visibles
     */
    @SuppressWarnings("unchecked")
    public static <T> List<Map<String, Object>> filasCompletas(List<T> lista) {
        List<Map<String, Object>> filas = new ArrayList<Map<String, Object>>();
        if (lista == null || lista.isEmpty()) {
            return filas;
        }
        EntityMeta<T> meta = EntityMeta.de((Class<T>) lista.get(0).getClass());
        for (T entidad : lista) {
            filas.add(new LinkedHashMap<String, Object>(meta.comoMapa(entidad)));
        }
        return filas;
    }

    /**
     * Convierte una lista de entidades en filas de exportacion con valores ya
     * formateados.
     *
     * @param lista entidades
     * @param <T>   tipo de la entidad
     * @return las filas con valores formateados
     */
    public static <T> List<Map<String, String>> exportables(List<T> lista) {
        return TablePrinter.aTexto(filasCompletas(lista));
    }
}
