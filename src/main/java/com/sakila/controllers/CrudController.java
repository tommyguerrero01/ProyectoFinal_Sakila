package com.sakila.controllers;

import com.sakila.data.DataContext;
import com.sakila.exceptions.ValidationException;

import java.util.ArrayList;
import java.util.List;

/**
 * Controlador base del patron MVC para los objetos del modelo.
 *
 * <p>Mantiene la lista de objetos de la entidad (la <b>List interface</b> que
 * pide el requerimiento), coordina las operaciones con el repositorio
 * ({@link DataContext}) y concentra las validaciones de negocio antes de
 * escribir en la base de datos.</p>
 *
 * <p>Los controladores concretos son <code>final</code> y solo declaran sus
 * reglas de negocio y las consultas propias de la entidad.</p>
 *
 * @param <T> tipo de entidad administrada
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public abstract class CrudController<T> {

    /** Repositorio de datos de la entidad. */
    private final DataContext<T> dao;

    /** Lista de objetos del modelo (cache en memoria de la vista). */
    private final List<T> lista = new ArrayList<T>();

    /**
     * Crea el controlador para un repositorio determinado.
     *
     * @param dao repositorio de la entidad
     */
    protected CrudController(DataContext<T> dao) {
        this.dao = dao;
    }

    /**
     * Repositorio que usa el controlador.
     *
     * @return el repositorio de datos
     */
    public final DataContext<T> getDao() {
        return dao;
    }

    /**
     * Etiqueta de la entidad para mostrar en pantalla.
     *
     * @return la etiqueta de la entidad
     */
    public final String getEtiqueta() {
        return dao.getEtiqueta();
    }

    /**
     * Nombre de la tabla de la entidad.
     *
     * @return el nombre de la tabla
     */
    public final String getTabla() {
        return dao.getTabla();
    }

    /**
     * Devuelve la lista de objetos del modelo, recargandola desde la base de
     * datos.
     *
     * @return la lista de entidades
     */
    public List<T> listar() {
        recargar();
        return new ArrayList<T>(lista);
    }

    /**
     * Devuelve la lista en memoria sin consultar la base de datos.
     *
     * @return la lista actual de entidades
     */
    public List<T> getLista() {
        return new ArrayList<T>(lista);
    }

    /**
     * Vuelve a cargar la lista de objetos desde la base de datos.
     */
    public final void recargar() {
        lista.clear();
        lista.addAll(dao.get());
    }

    /**
     * Busca una entidad por su llave primaria.
     *
     * @param llaves valores de la llave primaria
     * @return la entidad encontrada
     */
    public T obtener(Object... llaves) {
        return dao.get(llaves);
    }

    /**
     * Crea una entidad nueva aplicando primero las validaciones de negocio.
     *
     * @param entidad objeto a crear
     * @return la entidad creada con su llave asignada
     */
    public T crear(T entidad) {
        validar(entidad);
        T creada = dao.post(entidad);
        recargar();
        return creada;
    }

    /**
     * Actualiza una entidad existente aplicando las validaciones de negocio.
     *
     * @param entidad objeto con los valores nuevos
     * @return la entidad actualizada
     */
    public T actualizar(T entidad) {
        validar(entidad);
        T actualizada = dao.put(entidad);
        recargar();
        return actualizada;
    }

    /**
     * Elimina una entidad por su llave primaria.
     *
     * @param llaves valores de la llave primaria
     * @return <code>true</code> si se elimino el registro
     */
    public boolean eliminar(Object... llaves) {
        boolean eliminado = dao.delete(llaves);
        recargar();
        return eliminado;
    }

    /**
     * Cuenta los registros de la entidad.
     *
     * @return el total de registros
     */
    public long contar() {
        return dao.contar();
    }

    /**
     * Hook de validacion de negocio. Las clases hijas lo sobrescriben para
     * agregar sus propias reglas; por defecto no hace nada.
     *
     * @param entidad entidad a validar
     * @throws ValidationException si la entidad no cumple las reglas
     */
    protected void validar(T entidad) {
        if (entidad == null) {
            throw new ValidationException("La entidad no puede ser nula.");
        }
    }
}
