package com.sakila.views;

import com.sakila.exceptions.FinDeEntradaException;
import com.sakila.exceptions.ValidationException;
import com.sakila.util.Validators;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Entrada de datos por consola. Centraliza la lectura de lineas, la conversion
 * de tipos y la validacion con expresiones regulares, para que las vistas no
 * repitan ese codigo.
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class ConsoleInput {

    /** Lector compartido de la entrada estandar. */
    private static final Scanner SCANNER = new Scanner(System.in, "UTF-8");

    /** Constructor privado: clase de utilidades, no se instancia. */
    private ConsoleInput() {
        // Clase utilitaria.
    }

    /**
     * Lee una linea de la entrada, mostrando una etiqueta.
     *
     * @param etiqueta texto que se muestra al usuario
     * @return el texto escrito (sin espacios en los extremos)
     */
    public static String leer(String etiqueta) {
        System.out.print(etiqueta + ": ");
        System.out.flush();
        try {
            if (!SCANNER.hasNextLine()) {
                throw new FinDeEntradaException("Fin de la entrada de datos.");
            }
            return SCANNER.nextLine().trim();
        } catch (NoSuchElementException ex) {
            throw new FinDeEntradaException("Fin de la entrada de datos.");
        }
    }

    /**
     * Lee un texto obligatorio: repite la pregunta hasta que el usuario escriba
     * algo.
     *
     * @param etiqueta texto que se muestra al usuario
     * @return el texto escrito
     */
    public static String leerObligatorio(String etiqueta) {
        String valor = leer(etiqueta);
        while (valor == null || valor.isEmpty()) {
            System.out.println("  [X] Este dato es obligatorio.");
            valor = leer(etiqueta);
        }
        return valor;
    }

    /**
     * Lee un numero entero.
     *
     * @param etiqueta texto que se muestra al usuario
     * @param actual   valor actual (para editar); puede ser nulo
     * @return el numero escrito o el valor actual si se deja en blanco
     */
    public static Integer leerEntero(String etiqueta, Integer actual) {
        String sugerencia = actual == null ? "" : " [" + actual + "]";
        while (true) {
            String texto = leer(etiqueta + sugerencia);
            if (texto.isEmpty()) {
                return actual;
            }
            try {
                return Integer.valueOf(texto);
            } catch (NumberFormatException ex) {
                System.out.println("  [X] Escriba un numero entero valido.");
            }
        }
    }

    /**
     * Lee un numero decimal (monto de dinero).
     *
     * @param etiqueta texto que se muestra al usuario
     * @param actual   valor actual (para editar); puede ser nulo
     * @return el monto escrito o el valor actual si se deja en blanco
     */
    public static BigDecimal leerDecimal(String etiqueta, BigDecimal actual) {
        String sugerencia = actual == null ? "" : " [" + actual + "]";
        while (true) {
            String texto = leer(etiqueta + sugerencia);
            if (texto.isEmpty()) {
                return actual;
            }
            try {
                return Validators.validarMonto(texto);
            } catch (ValidationException ex) {
                System.out.println("  [X] " + ex.getMessage());
            }
        }
    }

    /**
     * Lee una fecha y hora en formato <code>aaaa-MM-dd HH:mm:ss</code>.
     *
     * @param etiqueta  texto que se muestra al usuario
     * @param actual    valor actual (para editar); puede ser nulo
     * @param omitible  indica si se permite dejar en blanco cuando no hay valor
     * @return la fecha y hora escrita o el valor actual
     */
    public static LocalDateTime leerFechaHora(String etiqueta, LocalDateTime actual, boolean omitible) {
        String sugerencia = actual == null ? "" : " [" + actual + "]";
        while (true) {
            String texto = leer(etiqueta + sugerencia);
            if (texto.isEmpty()) {
                if (actual == null && !omitible) {
                    System.out.println("  [X] Debe escribir una fecha y hora (aaaa-MM-dd HH:mm:ss).");
                    continue;
                }
                return actual;
            }
            try {
                return Validators.validarFechaHora(texto);
            } catch (ValidationException ex) {
                System.out.println("  [X] " + ex.getMessage());
            }
        }
    }

    /**
     * Lee un valor booleano (s/n).
     *
     * @param etiqueta texto que se muestra al usuario
     * @param actual   valor actual
     * @return el valor booleano elegido
     */
    public static Boolean leerBooleano(String etiqueta, Boolean actual) {
        String sugerencia = actual == null ? "" : " [" + (actual ? "S" : "N") + "]";
        while (true) {
            String texto = leer(etiqueta + " (S/N)" + sugerencia);
            if (texto.isEmpty()) {
                return actual == null ? Boolean.FALSE : actual;
            }
            if (texto.equalsIgnoreCase("s") || texto.equalsIgnoreCase("si")) {
                return Boolean.TRUE;
            }
            if (texto.equalsIgnoreCase("n") || texto.equalsIgnoreCase("no")) {
                return Boolean.FALSE;
            }
            System.out.println("  [X] Responda S o N.");
        }
    }

    /**
     * Lee un texto y lo valida con una expresion regular.
     *
     * @param etiqueta  texto que se muestra al usuario
     * @param patron    patron que debe cumplir
     * @param actual    valor actual (para editar); puede ser nulo
     * @param omitible  indica si se permite dejar en blanco cuando no hay valor
     * @param mensaje   mensaje de error si no cumple el patron
     * @return el texto validado o el valor actual
     */
    public static String leerValidado(String etiqueta, java.util.regex.Pattern patron, String actual,
                                      boolean omitible, String mensaje) {
        String sugerencia = actual == null ? "" : " [" + actual + "]";
        while (true) {
            String texto = leer(etiqueta + sugerencia);
            if (texto.isEmpty()) {
                if (actual == null && !omitible) {
                    System.out.println("  [X] Este dato es obligatorio.");
                    continue;
                }
                return actual;
            }
            if (Validators.coincide(patron, texto)) {
                return texto;
            }
            System.out.println("  [X] " + mensaje);
        }
    }

    /**
     * Pregunta si se confirma una accion.
     *
     * @param mensaje pregunta a mostrar
     * @return <code>true</code> si el usuario respondio S
     */
    public static boolean confirmar(String mensaje) {
        return leerBooleano(mensaje, Boolean.FALSE);
    }

    /**
     * Hace una pausa hasta que el usuario presione ENTER.
     */
    public static void pausa() {
        System.out.print("\nPresione ENTER para continuar...");
        System.out.flush();
        try {
            if (SCANNER.hasNextLine()) {
                SCANNER.nextLine();
            } else {
                throw new FinDeEntradaException("Fin de la entrada de datos.");
            }
        } catch (NoSuchElementException ex) {
            throw new FinDeEntradaException("Fin de la entrada de datos.");
        }
    }
}
