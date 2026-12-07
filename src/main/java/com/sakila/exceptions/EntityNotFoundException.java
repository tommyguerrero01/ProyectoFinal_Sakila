package com.sakila.exceptions;

/**
 * Excepcion que indica que un registro solicitado por su llave primaria no
 * existe en la base de datos.
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public class EntityNotFoundException extends RuntimeException {

    /** Identificador de serializacion de la clase. */
    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepcion con el mensaje que describe la entidad no encontrada.
     *
     * @param mensaje detalle del registro no encontrado
     */
    public EntityNotFoundException(String mensaje) {
        super(mensaje);
    }
}
