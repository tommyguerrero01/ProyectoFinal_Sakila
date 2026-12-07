package com.sakila.exceptions;

/**
 * Excepcion que se lanza cuando la entrada de la consola se termina (por
 * ejemplo, cuando el programa se ejecuta con un archivo de entrada y ya no hay
 * mas lineas). Permite cerrar la aplicacion ordenadamente en lugar de quedar en
 * un ciclo infinito de lecturas vacias.
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public class FinDeEntradaException extends RuntimeException {

    /** Identificador de serializacion de la clase. */
    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepcion con un mensaje descriptivo.
     *
     * @param mensaje detalle del fin de la entrada
     */
    public FinDeEntradaException(String mensaje) {
        super(mensaje);
    }
}
