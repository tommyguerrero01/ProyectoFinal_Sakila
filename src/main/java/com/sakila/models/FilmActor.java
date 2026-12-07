package com.sakila.models;

import com.sakila.data.annotations.Column;
import com.sakila.data.annotations.Table;

import java.time.LocalDateTime;
import java.io.Serializable;
import java.util.Objects;

/**
 * Modelo de la tabla <code>film_actor</code> de la base de datos sakila: representa
 * la composicion entre peliculas y actores (llave primaria compuesta).
 *
 * <p>Es una clase POJO (Plain Old Java Object): solo guarda el estado de una
 * fila de la tabla y lo expone por medio de metodos getter y setter. Los
 * metodos <code>equals</code> y <code>hashCode</code> se basan en la llave
 * primaria.
 * <p>Esta tabla tiene llave primaria compuesta (actorId, filmId), que
 * representa una relacion de composicion entre dos entidades.</p></p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
@Table(nombre = "film_actor", etiqueta = "Pelicula-Actor")
public class FilmActor implements Serializable {

    /** Identificador de serializacion de la clase. */
    private static final long serialVersionUID = 1L;

    /** ID Actor. */
    @Column(nombre = "actor_id", etiqueta = "ID Actor", llave = true, referencia = "actor", obligatorio = true, orden = 1)
    private Integer actorId;

    /** ID Pelicula. */
    @Column(nombre = "film_id", etiqueta = "ID Pelicula", llave = true, referencia = "film", obligatorio = true, orden = 2)
    private Integer filmId;

    /** Ultima actualizacion. */
    @Column(nombre = "last_update", etiqueta = "Ultima actualizacion", formulario = false, insertable = false, actualizable = false, orden = 3)
    private LocalDateTime lastUpdate;


    /**
     * Constructor vacio requerido por el ORM para crear las instancias por
     * reflexion.
     */
    public FilmActor() {
    }

    /**
     * Obtiene ID Actor.
     *
     * @return ID Actor
     */
    public Integer getActorId() {
        return actorId;
    }

    /**
     * Establece ID Actor.
     *
     * @param actorId ID Actor
     */
    public void setActorId(Integer actorId) {
        this.actorId = actorId;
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
     * Compara dos Pelicula-Actor por su llave primaria.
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
        FilmActor que = (FilmActor) otro;
        return Objects.equals(this.actorId, que.actorId) && Objects.equals(this.filmId, que.filmId);
    }

    /**
     * Calcula el codigo hash a partir de la llave primaria.
     *
     * @return el codigo hash del registro
     */
    @Override
    public int hashCode() {
        return Objects.hash(actorId, filmId);
    }
}
