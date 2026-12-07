package com.sakila.data;

import java.util.List;

/**
 * Interfaz que define el estandar CRUD (Create, Read, Update, Delete) que deben
 * cumplir todos los repositorios de datos del sistema, tal como lo pide el
 * requerimiento del proyecto.
 *
 * <p>Los nombres siguen el estandar HTTP usado por el profesor:</p>
 * <ul>
 *   <li><b>post</b>    &rarr; crear un registro nuevo (Create)</li>
 *   <li><b>get</b>     &rarr; leer uno o varios registros (Read / Search)</li>
 *   <li><b>put</b>     &rarr; actualizar un registro existente (Update)</li>
 *   <li><b>delete</b>  &rarr; eliminar un registro por su llave (Delete)</li>
 * </ul>
 *
 * <p>La interfaz es generica para que el mismo contrato sirva a todas las
 * entidades del modelo (Film, Actor, Customer, Rental, etc.).</p>
 *
 * @param <T> tipo de entidad que administra el repositorio
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public interface iDatapost<T> {

    /**
     * Crea un registro nuevo en la base de datos. Si la llave primaria es
     * <code>AUTO_INCREMENT</code>, la base de datos la asigna y el objeto
     * recibido se actualiza con el valor generado.
     *
     * @param entidad objeto a insertar
     * @return la misma entidad con su llave primaria asignada
     */
    T post(T entidad);

    /**
     * Actualiza un registro existente, identificandolo por su llave primaria.
     *
     * @param entidad objeto con los valores nuevos
     * @return la entidad actualizada
     */
    T put(T entidad);

    /**
     * Busca un registro por su llave primaria (admite uno o varios valores
     * cuando la llave es compuesta).
     *
     * @param llaves valores de la llave primaria, en el orden de la tabla
     * @return la entidad encontrada
     */
    T get(Object... llaves);

    /**
     * Devuelve todos los registros de la tabla.
     *
     * @return la lista completa de entidades
     */
    List<T> get();

    /**
     * Devuelve las primeras filas de la tabla.
     *
     * @param limite cantidad maxima de filas
     * @return la lista de entidades
     */
    List<T> getPrimeros(int limite);

    /**
     * Devuelve los registros que cumplen una condicion SQL.
     *
     * <p>La condicion se recibe con marcadores <code>?</code> y sus valores por
     * separado, nunca concatenando datos escritos por el usuario. Esto evita la
     * inyeccion SQL.</p>
     *
     * @param condicion  condicion SQL (por ejemplo <code>"title LIKE ?"</code>)
     * @param parametros valores de los marcadores
     * @return la lista de entidades que cumplen la condicion
     */
    List<T> get(String condicion, Object... parametros);

    /**
     * Elimina un registro por su llave primaria.
     *
     * @param llaves valores de la llave primaria
     * @return <code>true</code> si se elimino una fila
     */
    boolean delete(Object... llaves);
}
