package com.sakila.models;

import com.sakila.data.annotations.Column;
import com.sakila.data.annotations.Table;

import java.time.LocalDateTime;
import java.io.Serializable;
import java.util.Objects;

/**
 * Modelo de la tabla <code>category</code> de la base de datos sakila: representa
 * las categorias de las peliculas.
 *
 * <p>Es una clase POJO (Plain Old Java Object): solo guarda el estado de una
 * fila de la tabla y lo expone por medio de metodos getter y setter. Los
 * metodos <code>equals</code> y <code>hashCode</code> se basan en la llave
 * primaria.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
@Table(nombre = "category", etiqueta = "Categoria")
public class Category implements Serializable {

    /** Identificador de serializacion de la clase. */
    private static final long serialVersionUID = 1L;

    /** ID Categoria. */
    @Column(nombre = "category_id", etiqueta = "ID Categoria", llave = true, autoincremento = true, formulario = false, obligatorio = true, orden = 1)
    private Integer categoryId;

    /** Nombre. */
    @Column(nombre = "name", etiqueta = "Nombre", longitud = 25, obligatorio = true, orden = 2)
    private String name;

    /** Ultima actualizacion. */
    @Column(nombre = "last_update", etiqueta = "Ultima actualizacion", formulario = false, insertable = false, actualizable = false, orden = 3)
    private LocalDateTime lastUpdate;


    /**
     * Constructor vacio requerido por el ORM para crear las instancias por
     * reflexion.
     */
    public Category() {
    }

    /**
     * Obtiene ID Categoria.
     *
     * @return ID Categoria
     */
    public Integer getCategoryId() {
        return categoryId;
    }

    /**
     * Establece ID Categoria.
     *
     * @param categoryId ID Categoria
     */
    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    /**
     * Obtiene Nombre.
     *
     * @return Nombre
     */
    public String getName() {
        return name;
    }

    /**
     * Establece Nombre.
     *
     * @param name Nombre
     */
    public void setName(String name) {
        this.name = name;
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
     * Compara dos Categoria por su llave primaria.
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
        Category que = (Category) otro;
        return Objects.equals(this.categoryId, que.categoryId);
    }

    /**
     * Calcula el codigo hash a partir de la llave primaria.
     *
     * @return el codigo hash del registro
     */
    @Override
    public int hashCode() {
        return Objects.hash(categoryId);
    }
}
