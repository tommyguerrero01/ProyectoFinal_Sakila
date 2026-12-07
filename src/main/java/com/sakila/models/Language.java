package com.sakila.models;

import com.sakila.data.annotations.Column;
import com.sakila.data.annotations.Table;

import java.time.LocalDateTime;
import java.io.Serializable;
import java.util.Objects;

/**
 * Modelo de la tabla <code>language</code> de la base de datos sakila: representa
 * los idiomas disponibles para las peliculas.
 *
 * <p>Es una clase POJO (Plain Old Java Object): solo guarda el estado de una
 * fila de la tabla y lo expone por medio de metodos getter y setter. Los
 * metodos <code>equals</code> y <code>hashCode</code> se basan en la llave
 * primaria.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
@Table(nombre = "language", etiqueta = "Idioma")
public class Language implements Serializable {

    /** Identificador de serializacion de la clase. */
    private static final long serialVersionUID = 1L;

    /** ID Idioma. */
    @Column(nombre = "language_id", etiqueta = "ID Idioma", llave = true, autoincremento = true, formulario = false, obligatorio = true, orden = 1)
    private Integer languageId;

    /** Nombre. */
    @Column(nombre = "name", etiqueta = "Nombre", longitud = 20, obligatorio = true, orden = 2)
    private String name;

    /** Ultima actualizacion. */
    @Column(nombre = "last_update", etiqueta = "Ultima actualizacion", formulario = false, insertable = false, actualizable = false, orden = 3)
    private LocalDateTime lastUpdate;


    /**
     * Constructor vacio requerido por el ORM para crear las instancias por
     * reflexion.
     */
    public Language() {
    }

    /**
     * Obtiene ID Idioma.
     *
     * @return ID Idioma
     */
    public Integer getLanguageId() {
        return languageId;
    }

    /**
     * Establece ID Idioma.
     *
     * @param languageId ID Idioma
     */
    public void setLanguageId(Integer languageId) {
        this.languageId = languageId;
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
     * Compara dos Idioma por su llave primaria.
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
        Language que = (Language) otro;
        return Objects.equals(this.languageId, que.languageId);
    }

    /**
     * Calcula el codigo hash a partir de la llave primaria.
     *
     * @return el codigo hash del registro
     */
    @Override
    public int hashCode() {
        return Objects.hash(languageId);
    }
}
