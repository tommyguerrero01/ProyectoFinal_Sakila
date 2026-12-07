package com.sakila.exceptions;

/**
 * Excepcion de negocio que se lanza cuando un dato no cumple las reglas de
 * validacion (expresiones regulares, llaves foraneas, campos obligatorios,
 * reglas del modelo, etc.).
 *
 * <p>Es una excepcion no verificada (hereda de {@link RuntimeException}) para
 * que las capas de vista no tengan que declarar <code>throws</code> en todos
 * los metodos, pero el mensaje siempre esta redactado para mostrarse al
 * usuario final.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public class ValidationException extends RuntimeException {

    /** Identificador de serializacion de la clase. */
    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepcion con un mensaje para el usuario.
     *
     * @param mensaje descripcion del problema de validacion
     */
    public ValidationException(String mensaje) {
        super(mensaje);
    }

    /**
     * Crea la excepcion con un mensaje y la causa original.
     *
     * @param mensaje descripcion del problema
     * @param causa   excepcion que origino el problema
     */
    public ValidationException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
