package com.sakila.exceptions;

/**
 * Excepcion de acceso a datos. Envuelve los errores de JDBC
 * ({@link java.sql.SQLException}) o de configuracion de la conexion y agrega
 * un mensaje entendible para el usuario de la consola.
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public class DataAccessException extends RuntimeException {

    /** Identificador de serializacion de la clase. */
    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepcion con un mensaje descriptivo.
     *
     * @param mensaje descripcion del error de acceso a datos
     */
    public DataAccessException(String mensaje) {
        super(mensaje);
    }

    /**
     * Crea la excepcion indicando el mensaje y la causa tecnica.
     *
     * @param mensaje descripcion del error
     * @param causa   excepcion original (SQLException, ClassNotFoundException...)
     */
    public DataAccessException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
