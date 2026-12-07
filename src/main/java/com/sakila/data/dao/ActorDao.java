package com.sakila.data.dao;

import com.sakila.data.DataContext;
import com.sakila.models.Actor;

/**
 * Repositorio (DAO) de la tabla <code>actor</code>.
 *
 * <p>Hereda todo el CRUD generico y las reglas de la base de datos de
 * {@link com.sakila.data.DataContext}. Es una clase <code>final</code> y solo
 * agrega las consultas propias del negocio. Tambien agrega consultas con JOIN propias de la entidad.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class ActorDao extends DataContext<Actor> {

    /**
     * Crea el repositorio de la entidad Actor.
     */
    public ActorDao() {
        super(Actor.class);
    }

    /**
     * Devuelve los actores que participan en una pelicula.
     *
     * @param filmId identificador de la pelicula
     * @return la lista de actores de la pelicula
     */
    public java.util.List<com.sakila.models.Actor> porPelicula(int filmId) {
        return consultar("SELECT a.* FROM actor a JOIN film_actor fa ON fa.actor_id = a.actor_id "
                + "WHERE fa.film_id = ? ORDER BY a.first_name, a.last_name", filmId);
    }


}
