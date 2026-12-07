package com.sakila.views;

import java.util.ArrayList;
import java.util.List;

/**
 * Menu numerico de la consola. Muestra un titulo, una lista de opciones y
 * devuelve el numero elegido por el usuario.
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class Menu {

    /** Titulo que se muestra arriba de las opciones. */
    private final String titulo;

    /** Opciones del menu. */
    private final List<String> opciones = new ArrayList<String>();

    /** Texto de la opcion 0. */
    private String etiquetaCero = "Volver";

    /**
     * Crea un menu con su titulo.
     *
     * @param titulo titulo del menu
     */
    public Menu(String titulo) {
        this.titulo = titulo;
    }

    /**
     * Cambia el texto de la opcion 0 (por ejemplo "Salir" en el menu
     * principal).
     *
     * @param etiqueta texto de la opcion 0
     * @return este mismo menu, para encadenar llamadas
     */
    public Menu conSalida(String etiqueta) {
        this.etiquetaCero = etiqueta;
        return this;
    }

    /**
     * Agrega una opcion al final del menu.
     *
     * @param opcion texto de la opcion
     * @return este mismo menu, para encadenar llamadas
     */
    public Menu agregar(String opcion) {
        opciones.add(opcion);
        return this;
    }

    /**
     * Muestra el menu y lee la opcion elegida. La opcion 0 siempre sale.
     *
     * @return el numero de opcion elegido (0 para volver o salir)
     */
    public int mostrar() {
        System.out.println();
        System.out.println("+" + repetir('-', 74) + "+");
        System.out.println("| " + ajustar(titulo, 72) + " |");
        System.out.println("+" + repetir('-', 74) + "+");
        for (int i = 0; i < opciones.size(); i++) {
            System.out.println("| " + ajustar((i + 1) + ") " + opciones.get(i), 72) + " |");
        }
        System.out.println("| " + ajustar("0) " + etiquetaCero, 72) + " |");
        System.out.println("+" + repetir('-', 74) + "+");
        while (true) {
            String texto = ConsoleInput.leer("Opcion");
            try {
                int opcion = Integer.parseInt(texto);
                if (opcion >= 0 && opcion <= opciones.size()) {
                    return opcion;
                }
            } catch (NumberFormatException ex) {
                // Se vuelve a preguntar.
            }
            System.out.println("  [X] Opcion invalida. Escriba un numero entre 0 y " + opciones.size() + ".");
        }
    }

    /**
     * Repite un caracter para dibujar las lineas del menu.
     *
     * @param caracter caracter a repetir
     * @param veces    cantidad de repeticiones
     * @return el texto repetido
     */
    private static String repetir(char caracter, int veces) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < veces; i++) {
            sb.append(caracter);
        }
        return sb.toString();
    }

    /**
     * Ajusta un texto al ancho indicado, recortando si es necesario.
     *
     * @param texto texto original
     * @param ancho ancho deseado
     * @return el texto ajustado
     */
    private static String ajustar(String texto, int ancho) {
        String valor = texto == null ? "" : texto;
        if (valor.length() > ancho) {
            valor = valor.substring(0, ancho);
        }
        StringBuilder sb = new StringBuilder(valor);
        while (sb.length() < ancho) {
            sb.append(' ');
        }
        return sb.toString();
    }
}

