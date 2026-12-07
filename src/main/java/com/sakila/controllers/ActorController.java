package com.sakila.controllers;

import com.sakila.data.dao.ActorDao;
import com.sakila.data.dao.FilmDao;
import com.sakila.models.Actor;
import com.sakila.models.Film;

import java.util.List;

/**
 * Controlador MVC de los actores (tabla <code>actor</code>). Ademas del CRUD
 * permite consultar en que peliculas participa un actor y que actores salen en
 * una pelicula.
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class ActorController extends CrudController<Actor> {

    /** Repositorio de actores. */
    private final ActorDao actorDao;

    /** Repositorio de peliculas. */
    private final FilmDao peliculaDao = new FilmDao();

    /**
     * Crea el controlador de actores.
     */
    public ActorController() {
        super(new ActorDao());
        this.actorDao = (ActorDao) getDao();
    }

    /**
     * Devuelve las peliculas en las que participa un actor.
     *
     * @param actorId identificador del actor
     * @return la lista de peliculas
     */
    public List<Film> peliculasDe(int actorId) {
        return peliculaDao.porActor(actorId);
    }

    /**
     * Devuelve los actores de una pelicula.
     *
     * @param filmId identificador de la pelicula
     * @return la lista de actores
     */
    public List<Actor> dePelicula(int filmId) {
        return actorDao.porPelicula(filmId);
    }

    /**
     * Busca actores por apellido.
     *
     * @param apellido apellido o parte del apellido
     * @return la lista de coincidencias
     */
    public List<Actor> buscarPorApellido(String apellido) {
        return actorDao.buscarSimilar("last_name", apellido);
    }
}
