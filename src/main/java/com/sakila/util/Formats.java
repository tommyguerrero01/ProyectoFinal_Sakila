package com.sakila.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Utilidades de formato para la interfaz de consola: dinero, fechas, textos de
 * ancho fijo y numeros.
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class Formats {

    /** Formato de moneda con dos decimales. */
    private static final DecimalFormat DINERO = new DecimalFormat("#,##0.00");

    /** Constructor privado: clase de utilidades, no se instancia. */
    private Formats() {
        // Clase utilitaria.
    }

    /**
     * Da formato de dinero (dos decimales y separador de miles) a un monto.
     *
     * @param monto valor a formatear (puede ser nulo)
     * @return el monto formateado o <code>"-"</code> si es nulo
     */
    public static String dinero(BigDecimal monto) {
        return monto == null ? "-" : DINERO.format(monto);
    }

    /**
     * Da formato de dinero a un monto expresado como double.
     *
     * @param monto valor numerico
     * @return el monto formateado con dos decimales
     */
    public static String dinero(double monto) {
        return DINERO.format(monto);
    }

    /**
     * Redondea un monto a dos decimales con redondeo bancario hacia arriba.
     *
     * @param monto monto original
     * @return monto redondeado
     */
    public static BigDecimal redondear(BigDecimal monto) {
        return monto == null ? null : monto.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Convierte una fecha y hora a texto para la consola.
     *
     * @param valor fecha y hora
     * @return texto <code>aaaa-MM-dd HH:mm</code> o <code>"-"</code> si es nulo
     */
    public static String fechaHora(LocalDateTime valor) {
        if (valor == null) {
            return "-";
        }
        return valor.format(Validators.FMT_FECHA_HORA).substring(0, 16);
    }

    /**
     * Convierte una fecha a texto para la consola.
     *
     * @param valor fecha
     * @return texto <code>aaaa-MM-dd</code> o <code>"-"</code> si es nulo
     */
    public static String fecha(LocalDate valor) {
        return valor == null ? "-" : valor.format(Validators.FMT_FECHA);
    }

    /**
     * Recorta o rellena un texto para que ocupe exactamente un ancho.
     *
     * @param texto texto original
     * @param ancho ancho deseado en caracteres
     * @return el texto ajustado al ancho
     */
    public static String ajustar(String texto, int ancho) {
        String valor = texto == null ? "-" : texto;
        if (valor.length() > ancho) {
            return ancho <= 3 ? valor.substring(0, ancho) : valor.substring(0, ancho - 3) + "...";
        }
        StringBuilder sb = new StringBuilder(valor);
        while (sb.length() < ancho) {
            sb.append(' ');
        }
        return sb.toString();
    }

    /**
     * Recorta un texto a un ancho maximo sin agregar puntos suspensivos.
     *
     * @param texto texto original
     * @param ancho ancho maximo
     * @return el texto recortado
     */
    public static String recortar(String texto, int ancho) {
        String valor = texto == null ? "" : texto;
        return valor.length() <= ancho ? valor : valor.substring(0, ancho);
    }

    /**
     * Pone en mayuscula la primera letra de cada palabra de un texto.
     *
     * @param texto texto original
     * @return el texto con formato de titulo
     */
    public static String titulo(String texto) {
        if (texto == null || texto.isEmpty()) {
            return texto;
        }
        StringBuilder sb = new StringBuilder();
        boolean inicioPalabra = true;
        for (char c : texto.toCharArray()) {
            if (Character.isWhitespace(c)) {
                inicioPalabra = true;
                sb.append(c);
            } else if (inicioPalabra) {
                sb.append(Character.toUpperCase(c));
                inicioPalabra = false;
            } else {
                sb.append(Character.toLowerCase(c));
            }
        }
        return sb.toString();
    }
}
