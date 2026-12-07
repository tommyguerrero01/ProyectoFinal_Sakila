package com.sakila.data.dao;

import com.sakila.data.DataContext;
import com.sakila.models.Film;

/**
 * Repositorio (DAO) de la tabla <code>film</code>.
 *
 * <p>Hereda todo el CRUD generico y las reglas de la base de datos de
 * {@link com.sakila.data.DataContext}. Es una clase <code>final</code> y solo
 * agrega las consultas propias del negocio. Tambien agrega consultas con JOIN propias de la entidad.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class FilmDao extends DataContext<Film> {

    /**
     * Crea el repositorio de la entidad Pelicula.
     */
    public FilmDao() {
        super(Film.class);
    }

    /**
     * Devuelve las peliculas en las que participa un actor.
     *
     * @param actorId identificador del actor
     * @return la lista de peliculas del actor
     */
    public java.util.List<com.sakila.models.Film> porActor(int actorId) {
        return consultar("SELECT f.* FROM film f JOIN film_actor fa ON fa.film_id = f.film_id "
                + "WHERE fa.actor_id = ? ORDER BY f.title", actorId);
    }

    /**
     * Devuelve las peliculas de una categoria.
     *
     * @param categoryId identificador de la categoria
     * @return la lista de peliculas de la categoria
     */
    public java.util.List<com.sakila.models.Film> porCategoria(int categoryId) {
        return consultar("SELECT f.* FROM film f JOIN film_category fc ON fc.film_id = f.film_id "
                + "WHERE fc.category_id = ? ORDER BY f.title", categoryId);
    }

    /**
     * Devuelve las peliculas que tienen copias en una tienda.
     *
     * @param storeId identificador de la tienda
     * @return la lista de peliculas con inventario en la tienda
     */
    public java.util.List<com.sakila.models.Film> porTienda(int storeId) {
        return consultar("SELECT DISTINCT f.* FROM film f JOIN inventory i ON i.film_id = f.film_id "
                + "WHERE i.store_id = ? ORDER BY f.title", storeId);
    }


}
