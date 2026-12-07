package com.sakila.data.dao;

import com.sakila.data.DataContext;
import com.sakila.models.FilmActor;

/**
 * Repositorio (DAO) de la tabla <code>film_actor</code>.
 *
 * <p>Hereda todo el CRUD generico y las reglas de la base de datos de
 * {@link com.sakila.data.DataContext}. Es una clase <code>final</code> y solo
 * agrega las consultas propias del negocio. Tambien agrega consultas con JOIN propias de la entidad.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class FilmActorDao extends DataContext<FilmActor> {

    /**
     * Crea el repositorio de la entidad Pelicula-Actor.
     */
    public FilmActorDao() {
        super(FilmActor.class);
    }

    /**
     * Devuelve las participaciones de una pelicula.
     *
     * @param filmId identificador de la pelicula
     * @return la lista de participaciones
     */
    public java.util.List<com.sakila.models.FilmActor> porPelicula(int filmId) {
        return buscarPor("film_id", filmId);
    }

    /**
     * Devuelve las participaciones de un actor.
     *
     * @param actorId identificador del actor
     * @return la lista de participaciones
     */
    public java.util.List<com.sakila.models.FilmActor> porActor(int actorId) {
        return buscarPor("actor_id", actorId);
    }


}
