package com.sakila.models;

import com.sakila.data.annotations.Column;
import com.sakila.data.annotations.Table;

import java.time.LocalDateTime;
import java.io.Serializable;
import java.util.Objects;

/**
 * Modelo de la tabla <code>inventory</code> de la base de datos sakila: representa
 * las copias fisicas (inventario) de cada pelicula por tienda.
 *
 * <p>Es una clase POJO (Plain Old Java Object): solo guarda el estado de una
 * fila de la tabla y lo expone por medio de metodos getter y setter. Los
 * metodos <code>equals</code> y <code>hashCode</code> se basan en la llave
 * primaria.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
@Table(nombre = "inventory", etiqueta = "Inventario")
public class Inventory implements Serializable {

    /** Identificador de serializacion de la clase. */
    private static final long serialVersionUID = 1L;

    /** ID Inventario. */
    @Column(nombre = "inventory_id", etiqueta = "ID Inventario", llave = true, autoincremento = true, formulario = false, obligatorio = true, orden = 1)
    private Integer inventoryId;

    /** ID Pelicula. */
    @Column(nombre = "film_id", etiqueta = "ID Pelicula", referencia = "film", obligatorio = true, orden = 2)
    private Integer filmId;

    /** ID Tienda. */
    @Column(nombre = "store_id", etiqueta = "ID Tienda", referencia = "store", obligatorio = true, orden = 3)
    private Integer storeId;

    /** Ultima actualizacion. */
    @Column(nombre = "last_update", etiqueta = "Ultima actualizacion", formulario = false, insertable = false, actualizable = false, orden = 4)
    private LocalDateTime lastUpdate;


    /**
     * Constructor vacio requerido por el ORM para crear las instancias por
     * reflexion.
     */
    public Inventory() {
    }

    /**
     * Obtiene ID Inventario.
     *
     * @return ID Inventario
     */
    public Integer getInventoryId() {
        return inventoryId;
    }

    /**
     * Establece ID Inventario.
     *
     * @param inventoryId ID Inventario
     */
    public void setInventoryId(Integer inventoryId) {
        this.inventoryId = inventoryId;
    }

    /**
     * Obtiene ID Pelicula.
     *
     * @return ID Pelicula
     */
    public Integer getFilmId() {
        return filmId;
    }

    /**
     * Establece ID Pelicula.
     *
     * @param filmId ID Pelicula
     */
    public void setFilmId(Integer filmId) {
        this.filmId = filmId;
    }

    /**
     * Obtiene ID Tienda.
     *
     * @return ID Tienda
     */
    public Integer getStoreId() {
        return storeId;
    }

    /**
     * Establece ID Tienda.
     *
     * @param storeId ID Tienda
     */
    public void setStoreId(Integer storeId) {
        this.storeId = storeId;
    }

    /**
     * Obtiene Ultima actualizacion.
     *
     * @return Ultima actualizacion
     */
    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    /**
     * Establece Ultima actualizacion.
     *
     * @param lastUpdate Ultima actualizacion
     */
    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }


    /**
     * Compara dos Inventario por su llave primaria.
     *
     * @param otro objeto a comparar
     * @return <code>true</code> si representan el mismo registro
     */
    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (otro == null || getClass() != otro.getClass()) {
            return false;
        }
        Inventory que = (Inventory) otro;
        return Objects.equals(this.inventoryId, que.inventoryId);
    }

    /**
     * Calcula el codigo hash a partir de la llave primaria.
     *
     * @return el codigo hash del registro
     */
    @Override
    public int hashCode() {
        return Objects.hash(inventoryId);
    }
}
